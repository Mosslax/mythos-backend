# Mythos核心：SDK与运行时

Mythos 是一个多媒体处理程序。它将不同功能封装为任务节点，通过组装任务节点得到工作流。SDK 模块 `mythos-sdk` 主要包含数据抽象和接口定义，运行时模块 `mythos-runtime` 包含 Mythos 的核心功能。二者存在 `mythos-runtime -> mythos-sdk` 的单向依赖。

## 1. 文件资源抽象

Mythos 中各种功能都是对数据的操作。Mythos 将一切数据都抽象为文件资源，以 `FileHandle` 作为工作流中的轻量句柄，以 `Refer` 记录其存取方式，以 `FileRecord` 作为框架按 `contentId` 聚合的记录。其优势在于：

* [1] 将文件和文件的存取方式进行解耦。
* [2] 适合在本地线程/进程间以及本地和远程服务之间传输。

相关代码位于 `net.s1lentm4ple.mythos.sdk.file` 下。

### 1.1. 表层抽象

Mythos 中文件资源的表层抽象，目标是在默认路径上对业务隐藏"获得二进制流"的细节，同时保留显式查看 refer 的能力。表层由三类对象组成：

* `FileHandle`：调用方持有的轻量句柄，包含 `contentId` 和本视图的 `declaredMetadata`。
* `FileRecord`：框架按 `contentId` 聚合的记录，包含 refer 并集和内容级 `observedMetadata`。
* `Refer`：纯数据访问路径，包含 `type`、`url`、可选的 `assertion` 和 `hints`。

refer 表、解析组件以及每条 refer 的观测状态由框架管理。

* [1] **数据对象**：
    * [1.1] **纯数据类**： `FileHandle`、`FileRecord`、`Refer` 都是纯数据类，其构造不依赖任何服务或解析组件。
    * [1.2] **可序列化**： `FileHandle` 能被序列化以便在本地线程/进程间及本地与远程服务之间传输；`FileRecord` 可由框架序列化。每条 refer 的校验状态属于框架注册表，不附着在这些数据对象上。
    * [1.3] **Refer 由框架托管**：`FileHandle` 不持有 refer，也不负责 refer 的增删与一致性维护；`getRefers()` 向框架查询，框架以 `contentId` 为索引聚合为 `FileRecord`。多 refer 之间不做强一致保证：框架在登记时做廉价校验，接收方在读取时校验实际内容。
    * [1.4] **元数据分层**：声明元数据由构造方写入 `FileHandle`；观测元数据在 `getContent()` 完成读取后由框架写入 `FileRecord`，只记录与解析路径无关的实测事实。
* [2] **文件存取机制**：
    * [2.1] **无参数实例方法**：调用方以 `handle.getContent()` 获取二进制流，以 `handle.getRefers()` 获取 refer 快照，不使用 `loader.load(handle)` 的外部加载模式。主语是数据对象本身，而非加载器。
    * [2.2] **调用方默认无感知**：调用方可以不感知解析路径；框架默认隐藏细节，同时提供显式接口供调用方查看或选择 refer 。当读取完成并通过校验时，调用方可以认为内容与声明的 `contentId` 一致，与具体走哪条解析路径无关。
    * [2.3] **委托外部组件获取二进制流**： `getContent()` 和 `getRefers()` 的实现中不包含具体的解析逻辑，仅通过 `FileAccess` SPI 将请求分派到外部可替换的解析组件。

文件refer的数据类 `Refer` 也是纯数据类，包含 `type`、`url`、可选的 `assertion` 和 `hints`。

### 1.2. 底层实现

***TBA***

### 1.3. 懒加载机制

***TBA***

## 2. 算子与工作流



