# 随写引擎源码

`engine-v2.1.0` 是随写使用的 DSH-Go 相关引擎组件及适配接口的源码版。**不包含随写 Android 应用或 OTA 安装包。** 此标签的版本号对应集成版本，不代表各上游依赖的版本号。

基于 [ccch1mneyyy / DSH-Go](https://github.com/ccch1mneyyy/dsh-Go/tree/605d8742fd3441e8242e39ae1f65b8e4abe0f572)，固定提交 `605d8742fd3441e8242e39ae1f65b8e4abe0f572`。本仓库是非官方衍生项目，与上游独立维护。

## 文件范围

| 路径 | 内容 |
| --- | --- |
| `runtime/agent-host` | 可单独运行的外部 Agent Host，不是完整的 Android 引擎 |
| `runtime/bridge`、`runtime/boot` | DSH 运行时桥接与启动逻辑 |
| `runtime/patches`、`runtime/locks` | Android 运行时补丁与固定依赖清单，不含安装完成的 Ubuntu 镜像 |
| `packages/dsh_client`、`packages/dsh_remote` | Dart 会话、附件、事件及远程通信组件 |
| `app/android/app/src/main/kotlin` | Android 运行时和本地 MCP 接口，依赖上游 Android 工程 |

此处没有应用界面、笔记数据库、手写引擎、画布、排版算法、应用技能包或签名材料。这里也不是独立的 Android 构建工程，不能从中构建随写 APK。

## 验证

安装 Node.js 22 或更高版本，在仓库根目录执行：

```sh
node runtime/agent-host/bin/dsh-go-agents.js --version
node --test runtime/tests/agent-host*.test.mjs
```

如需运行独立外部 Agent Host，参阅 [Host 说明](runtime/agent-host/README.md)。请勿公开服务启动时打印的本机连接信息。

使用 Dart 3.11 或更高的兼容版执行客户端测试：

```sh
cd packages/dsh_client
dart pub get
dart test
```

Android 端是针对上游固定版本的源码片段，依赖上游系统服务、资源和应用构建配置。公开版以 `NotebookProvider` 和 `NotebookEndpoint` 定义应用侧接口。未提供实现时不启动笔记 MCP，接口目录本身不授予任何笔记访问权限。宿主需校验会话和工作区授权、处理撤销与写入确认。

## 修改与许可

2026-12-26：运行时增加笔记 MCP 生命周期管理、调用身份检查、工具目录及技能迁移。源码版使用通用提示和宿主接口，不引用私有应用实现。详细文件见 [变更记录](CHANGES.md)，文件校验见 [SHA256SUMS](SHA256SUMS)。

引擎衍生代码按 [AGPL-3.0](LICENSE) 提供。保留上游及各文件已有版权和许可声明，另有许可的依赖按各自条款提供。参阅 [第三方声明](THIRD_PARTY_NOTICES.md) 和 [上游素材说明](ASSETS.md)。上游品牌和吉祥物未随本仓库提供。本项目不代表上游作者或任何模型服务商。
