# engine-v2.1.0  /  2026-12-26

上游作者：ccch1mneyyy  
来源：[dsh-Go 605d874](https://github.com/ccch1mneyyy/dsh-Go/tree/605d8742fd3441e8242e39ae1f65b8e4abe0f572)

从上游选取 Android 相关运行时、客户端、声明及部分测试，没有复制无关应用或上游仓库历史。以下是引擎集成层新增或有变更的文件：

* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/phone/PhoneNotificationMarker.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/DshProcess.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/DshService.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/GuestSetup.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/ManagedSkillInstaller.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/NotebookCatalog.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/NotebookHost.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/NotebookSkillUpgrade.kt`
* `app/android/app/src/main/kotlin/io/github/ccch1mneyyy/dsh_app/runtime/RuntimeController.kt`

`RuntimeController` 和 `DshProcess` 管理本地 MCP 进程与工具配置。`NotebookHost` 绑定会话生命周期，`NotebookCatalog` 定义接口参数。`ManagedSkillInstaller` 和 `NotebookSkillUpgrade` 处理技能安装与迁移。`DshService`、`PhoneNotificationMarker` 处理引擎通知。

公开源码版与内部集成版本的区别：`NotebookHost` 使用可选宿主接口，`GuestSetup` 不带应用专用指令，`DshService` 使用通用宿主入口及系统图标。未提供实际笔记工具的应用侧实现。
