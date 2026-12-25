# Mythos核心：SDK与运行时

Mythos 是一个多媒体处理程序。它将不同功能封装为任务节点，通过组装任务节点得到工作流。SDK 模块 `mythos-sdk` 主要包含数据抽象和接口定义，运行时模块 `mythos-runtime` 包含 Mythos 的核心功能。二者存在 `mythos-runtime -> mythos-sdk` 的单向依赖。

## 1. 文件资源抽象

Mythos 中各种功能都是对数据的操作。Mythos 将一切数据都抽象为文件资源，以 `FileHandle` 作为工作流中的轻量句柄，以 `Refer` 记录其存取方式，以 `FileRecord` 作为框架按 `contentId` 聚合的记录。其优势在于：

- [1] 将文件和文件的存取方式进行解耦。
- [2] 适合在本地线程/进程间以及本地和远程服务之间传输。

相关代码位于 `net.s1lentm4ple.mythos.sdk.file` 下。

### 1.1. 表层抽象

Mythos 中文件资源的表层抽象，目标是在默认路径上对业务隐藏"获得二进制流"的细节，同时保留显式查看 refer 的能力。表层由 `FileHandle`、`FileRecord`、`Refer` 三类对象组成。

#### 1.1.1. FileHandle

调用方持有的轻量句柄。包含如下方法与字段：

- `contentId`：文件身份标识，可为 provisional 或 canonical；框架可在转正时替换。
- `declaredMetadata`：本视图对文件内容的声明元数据，由构造方写入。
- `getContent()`：无参数获取二进制流，委托 `FileAccess`。
- `getRefers()`：无参数获取 refer 快照，委托 `FileAccess`。

#### 1.1.2. FileRecord

框架按 `contentId` 聚合的记录。包含如下字段：

- `contentId`：聚合记录的身份，canonical，不可变。
- `refs`：该 `contentId` 下 refer 的无序集合，不可变。
- `observedMetadata`：内容级实测事实，由框架在读取后写入。

#### 1.1.3. Refer

纯数据访问路径。包含如下字段：

- `type`：`ReferType`，解析策略，取值 `LOCAL_FILE`、`URL`、`OBJECT_STORAGE`、`MEMORY`。
- `url`：定位符。
- `assertion`：可空，来源身份断言，包含 `size`、`digest`、`version`。
- `hints`：解析辅助参数，默认空 `Metadata`。

#### 1.1.X. 设计决策

- **\[D-1\] 纯数据类**
  - 结论：`FileHandle`、`FileRecord`、`Refer` 的构造不依赖任何服务或解析组件。
  - 影响：SDK 类型可独立构造和测试，解析逻辑留在 runtime。

- **\[D-2\] 可序列化**
  - 结论：`FileHandle`、`FileRecord` 可序列化以便跨进程传输。
  - 影响：数据对象内不引入不可序列化的运行时引用。

- **\[D-3\] Refer 由框架托管**
  - 结论：`FileHandle` 不持有 refer；refer 由框架以 `contentId` 聚合为 `FileRecord`；多 refer 之间不做强一致保证。
  - 影响：`getRefers()` 通过 `FileAccess` 向框架查询。

- **\[D-4\] 调用方契约**
  - 结论：以 `handle.getContent()` / `handle.getRefers()` 获取内容，无 `loader.load(handle)`；默认隐藏解析路径，同时允许显式查看。
  - 影响：`FileHandle` 方法委托 `FileAccess` SPI，SDK 不包含解析逻辑。

- **\[D-5\] contentId 可变性**
- 结论：`FileHandle.contentId` 可变，允许 provisional -> canonical 就地转正；`FileRecord.contentId` 不可变，只能为 canonical。句柄不实现 `equals()` / `hashCode()`，记录以 `contentId` 实现 `equals()` / `hashCode()`。
  - 影响：句柄身份需显式比较 `contentId`，不作为哈希集合 key；记录可作为以 `contentId` 为键的稳定标识，其 refs 与 `observedMetadata` 的更新通过替换记录实现。

- **\[D-6\] FileRecord 更新方式**
- 结论：`FileRecord` 采用 copy-on-write 更新。`refs` 保持不可变无序集合；`observedMetadata` 保持可变容器，其键值默认通过 `setAndLock()` 实现仅一次写入。框架基于当前 `FileRecord` 构造新对象后，将新对象写回注册表替换旧记录。
  - 影响：已持有旧 `FileRecord` 或 refer 快照的调用方不受后续更新影响；`observedMetadata` 可在原位累积实测事实；provisional -> canonical 通过更换 `contentId` 键并替换记录实现，不修改既有 `FileRecord.contentId` 字段。



### 1.2. 底层实现

`FileHandle.getContent()` / `getRefers()` 委托 `FileAccess`。`FileAccess` 按 `contentId` 从注册表取得 `FileRecord`，再通过解析机制从 `refs` 打开二进制流。

#### 1.2.1. FileAccess

runtime 提供 `RuntimeFileAccess` 实现 `FileAccess` 并注册到 `FileAccessHolder`。`getContent()` 接收 `FileHandle`，从注册表取得 `FileRecord`，交由解析机制打开内容，并包装为测量流。

#### 1.2.2. 注册表

`FileRecordRegistry` 以 `contentId` 为键保存 `FileRecord`，并负责其变更：
- 提供 `get()`、`put()`、`putIfAbsent()`、`remove()`，底层使用 `ConcurrentHashMap`。
- `addRefers()`、`removeRefers()` 采用 copy-on-write，保持 refs 无序且不可变。
- `observe()` 通过 `observedMetadata.update()` 批量写入实测事实，每个键仅一次写入。
- 写路径串行化，避免并发读改写丢失更新。
- 维护 `refer -> contentId` 反向索引，支持按 refer 查找记录和覆盖后清理。
- 记录 provisional 创建时间，支持 TTL 回收。

#### 1.2.3. 解析机制

`ContentResolverDispatcher` 按 resolver 顺序遍历 `FileRecord.refs`，返回实际使用的 `Refer` 和内容流。`ReferResolver` 负责打开具体内容。

> 当前提供 `LOCAL_FILE` 和 `MEMORY` 解析器，`URL`、`OBJECT_STORAGE` 作为后续扩展。

`MemoryResolver` 和 `MemoryWriter` 共享 `MemoryContentStore`，读写使用同一份内存内容。

#### 1.2.4. 内容实测与转正

`MeasuredInputStream` 在读取时计算 `size` 和 SHA-256 digest，EOF 后交给 `ContentPromoter`：
- 校验实际使用的 `Refer.assertion`。
- 将 `size`、`digest` 写入 `observedMetadata`。
- provisional 时生成 canonical id，替换注册表记录并回写 `FileHandle.contentId`。

#### 1.2.5. 写入与物化

`FileMaterializer` 将输入流测量后写入目标，并返回 canonical `FileHandle`：
- `WriteRequest` 描述目标，`WritePolicy` 控制目标已存在时失败或覆盖。
- `ReferWriter` 抽象写入器，当前提供 `LocalFileWriter` 和 `MemoryWriter`。
- 相同 canonical id 只保留一个 `FileRecord`，后续写入追加 refer。
- 覆盖时通过反向索引移除旧 refer。

#### 1.2.6. 安全边界

`LocalPathPolicy` 限制本地路径必须位于允许根目录内，并通过 `normalize()` 防止路径穿越。

#### 1.2.7. 生命周期管理

`FileLifecycleManager` 提供：
- provisional 记录 TTL 回收。
- 内存总量限制与 LRU 淘汰。

#### 1.2.x. 设计决策

- **\[D-1\] FileRecordRegistry 单一具体类**
  - 结论：`FileRecordRegistry` 同时负责存储与更新，不拆接口或仓储。
  - 影响：结构简单；当前仅有内存存储时避免过度抽象。

- **\[D-2\] observedMetadata 批量原子写入**
  - 结论：一次观测的多个 metadata 键值对通过 `Metadata.update()` 整体写入，全部成功或全部失败。
  - 影响：调用方不会看到部分观测结果；每个键仍仅一次写入。

- **\[D-3\] ReferResolver 解析抽象**
  - 结论：解析器实现 `ReferResolver`，以 `supports()` 判断类型，以 `resolve()` 打开内容。
  - 影响：新增 `URL`、`OBJECT_STORAGE` 解析器时沿用同一接口。

- **\[D-4\] MemoryResolver 大小限制**
  - 结论：内存内容超过 `maxEntryBytes` 时拒绝存储，不生成 refer。
  - 影响：超限内容不会进入内存注册表。

- **\[D-5\] 测量与转正时机**
  - 结论：内容 `size` 与 digest 在流读取过程中计算，EOF 后统一校验和转正。
  - 影响：未读完整流不会写入实测事实或转正。

- **\[D-6\] provisional 转 canonical 方式**
  - 结论：通过 `put()`、`remove()` 和 `setContentId()` 完成转正，不维护别名表。
  - 影响：注册表保持单一事实来源。

- **\[D-7\] assertion 校验范围**
  - 结论：当前仅校验 `size` 与 `digest`。
  - 影响：`version` 留待语义明确后再处理。

- **\[D-8\] 内容去重与覆盖策略**
  - 结论：按 canonical id 去重；`WritePolicy` 控制 `FAIL_IF_EXISTS` 或 `REPLACE`。
  - 影响：相同内容合并 refer，覆盖行为由调用方显式选择。

- **\[D-9\] refer 反向索引**
  - 结论：注册表维护 `refer -> contentId` 映射，覆盖后清理旧 refer。
  - 影响：refer 与内容映射保持一致。

- **\[D-10\] MemoryContentStore 共享**
  - 结论：内存解析和写入共享同一存储，执行总量限制和 LRU 淘汰。
  - 影响：读写一致，内存占用受控。

- **\[D-11\] 本地路径安全**
  - 结论：本地读写必须通过 `LocalPathPolicy` 校验允许根目录。
  - 影响：越界路径在 IO 前被拒绝。

- **\[D-12\] 生命周期管理**
  - 结论：provisional 记录按 TTL 回收，内存内容按 LRU 淘汰。
  - 影响：避免无效记录和内存内容无限增长。

## 2. 算子与工作流



