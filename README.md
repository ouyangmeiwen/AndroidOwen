# 小步清单 · Windows 开发命令手册

Java + XML + SQLite，支持 Android 6.0 及以上。应用无需联网。任务保存在应用私有数据库 `tasks.db` 中，卸载会清空数据。

以下命令在 **Windows PowerShell** 执行。默认项目路径为 `D:\github\AndroidOwen`，换目录后请修改第一行。首次使用离线包请先看第 2 节，手机连接问题看第 3 节。

## 1. 日常开发流程

修改代码后，连接一台已授权的手机，保持解锁。整段复制执行即可。编译或安装失败时会停止，避免误用旧包。

```powershell
Set-Location D:\github\AndroidOwen
adb devices -l
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
if ($LASTEXITCODE -ne 0) { throw "编译失败" }
adb install -r .\build\OwenTasks.apk
if ($LASTEXITCODE -ne 0) { throw "安装失败" }
adb shell am start -W -n cn.owen.tasks/.MainActivity
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\logs.ps1
```

看到 `Success` 表示安装完成。操作手机观察日志，按 **Ctrl+C** 停止监听。只想看日志时，直接运行 `adb logcat -v time -s Owen`。

## 2. 首次准备与离线编译

完整离线包包含 JDK 17、Android SDK 35 平台文件及构建工具压缩包。仅复制 Git 源码不会包含 `.tools`。ADB 需单独安装，电脑打包时无需连接手机。

如果解压项目后 `.tools` 中只有 ZIP 文件，先执行一次以下命令。本机已经解压时跳过。

```powershell
Set-Location D:\github\AndroidOwen
Get-ChildItem .tools/*.zip | ForEach-Object { tar.exe -xf $_.FullName -C .tools }
```

检查工具、编译并查看 APK 文件。

```powershell
& ".\.tools\jdk-17.0.21.1+2\bin\java.exe" -version
Test-Path .\.tools\android-35\android.jar
.\.tools\android-15\aapt2.exe version
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
Get-Item .\build\OwenTasks.apk
```

脚本自动进行签名校验。需要单独检查 APK 时执行以下命令。

```powershell
.\.tools\android-15\aapt2.exe dump badging .\build\OwenTasks.apk
& ".\.tools\jdk-17.0.21.1+2\bin\java.exe" -jar .\.tools\android-15\lib\apksigner.jar verify --verbose .\build\OwenTasks.apk
```

**保留原项目的 `debug.jks`。** 脚本首次运行会自动生成练习用密钥，请勿用于正式发布。离线包不含私钥，新解压目录生成的签名与旧 APK 可能不同。若遇到 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`，请使用原密钥重新打包，避免因卸载丢失数据。

## 3. ADB 与小米 14 连接

在手机「设置 → 我的设备 → 全部参数与信息」中连续点击 OS 版本 7 次，再到「设置 → 更多设置 → 开发者选项」开启 USB 调试。用数据线连接，选择「传输文件」，解锁手机并允许自己的电脑调试。安装 APK 时按需开启「USB 安装」。

```powershell
adb version
Get-Command adb
adb devices
adb devices -l
```

| 现象 | 处理方式 |
| --- | --- |
| 序列号后显示 device | 可以安装、启动和查看日志 |
| unauthorized | 解锁手机并允许 USB 调试，必要时撤销旧授权后重新连接 |
| offline 或列表为空 | 重启 ADB 服务，检查数据线、USB 接口和驱动 |
| INSTALL_FAILED_USER_RESTRICTED | 检查小米的 USB 安装开关、手机安装确认弹窗及设备管理限制 |
| more than one device/emulator | 用下方命令指定设备，运行日志脚本时只连接一台设备 |

重启 ADB 服务会中断本机其他 ADB 会话。

```powershell
adb kill-server
adb start-server
adb devices -l
```

PowerShell 提示找不到 adb 时，检查默认安装路径并临时更新当前窗口的 PATH。若文件不存在，请先安装 Android SDK Platform-Tools。若刚更新过用户 PATH，请完全退出并重开 VS Code 或终端。

```powershell
$platformTools = "$env:LOCALAPPDATA\Android\Sdk\platform-tools"
Test-Path "$platformTools\adb.exe"
$env:Path = "$platformTools;$env:Path"
adb version
```

## 4. 安装、启动与检查

以下命令可独立使用。`-r` 表示保留数据覆盖安装，前提是签名兼容。

```powershell
# 从任意目录安装
adb install -r D:\github\AndroidOwen\build\OwenTasks.apk

# 增量安装异常时，从项目根目录改用普通安装
adb install --no-incremental -r .\build\OwenTasks.apk

# 多设备时指定序列号，按 adb devices 输出替换
adb -s 76f64993 install -r .\build\OwenTasks.apk

# 确认包已安装、启动应用、查看进程号
adb shell pm path cn.owen.tasks
adb shell am start -n cn.owen.tasks/.MainActivity
adb shell pidof -s cn.owen.tasks
```

## 5. 日志捕获与崩溃排查

在项目根目录选择一种方式执行。脚本先读取手机缓冲区，再持续监听，文件保存到 `build\logs\Owen-年月日-时分秒.log`。缓冲区可能包含上次运行的记录。

```powershell
# 实时显示并保存，按 Ctrl+C 结束
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\logs.ps1

# 只导出当前缓冲区，导出后退出
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\logs.ps1 -Dump

# 查看最近保存的文件
Get-ChildItem .\build\logs\*.log | Sort-Object LastWriteTime -Descending | Select-Object -First 5
```

直接使用 ADB 时，以下监听命令请逐条运行。

```powershell
# 项目日志，带时间
adb logcat -v time -s Owen

# 只获取最近的日志快照，按标签过滤
adb logcat -d -s Owen

# 当前应用进程的全部标签，先启动应用，每次进程重启后重新取 PID
$appPid = adb shell pidof -s cn.owen.tasks
if ($appPid) { adb logcat --pid=$appPid }

# 全设备错误、崩溃缓冲区、全部日志
adb logcat "*:E"
adb logcat -b crash
adb logcat
```

`Owen` 仅记录应用主动输出的事件。排查闪退时请同时查看崩溃缓冲区。系统日志可能包含其他应用的信息，分享前请检查隐私内容。

| 动作 | 日志事件 |
| --- | --- |
| 启动、切换前后台、退出 | onCreate、onStart、onResume、onPause、onStop、onRestart、onDestroy |
| 数据库 | db.create、db.open、db.close、db.error |
| 编辑、输入、校验、取消 | editor.open、editor.changed、editor.save、editor.invalid、editor.cancel、editor.dismiss |
| 新增、修改、勾选 | task.create、task.update、task.toggle、task.toggled |
| 删除 | delete.request、delete.cancel、delete.dismiss、delete.confirm、task.delete |
| 筛选、刷新 | filter.select、list.refresh |

新建弹窗使用临时 ID `-1`，保存成功后查看 `task.create` 中的实际 ID。输入变更只记录事件，不记录任务正文。在 Java 代码中增加日志可使用以下写法。

```java
import static cn.owen.tasks.Events.log;

// 在方法内调用
log("task.refresh.request");
```

## 6. 筛选测试与真机检查

先成功执行一次 build.ps1，再运行以下测试。使用最近生成的编译目录，无需手机。

```powershell
$jdk = ".\.tools\jdk-17.0.21.1+2\bin"
$work = Get-ChildItem build -Directory |
    Where-Object { Test-Path "$($_.FullName)\classes\cn\owen\tasks\TaskFilter.class" } |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (!$work) { throw "请先编译项目" }
$classes = Join-Path $work.FullName "classes"
& "$jdk\javac.exe" -cp $classes -d build tests/TaskFilterTest.java
if ($LASTEXITCODE -ne 0) { throw "测试编译失败" }
& "$jdk\java.exe" -cp "build;$classes" cn.owen.tasks.TaskFilterTest
```

预期输出为 `6 filter checks passed`。真机可在飞行模式下新增两条测试任务、完成一条，切换三个筛选项，重启应用检查数据是否保留，最后编辑并删除测试任务。

## 7. 源码与断点调试

- [主布局](app/src/main/res/layout/activity_main.xml) 和 [MainActivity](app/src/main/java/cn/owen/tasks/MainActivity.java) 负责页面、事件和后台读写调度。
- [TaskAdapter](app/src/main/java/cn/owen/tasks/TaskAdapter.java) 复用列表行，[TaskEditor](app/src/main/java/cn/owen/tasks/TaskEditor.java) 处理输入和删除确认，[TaskFilter](app/src/main/java/cn/owen/tasks/TaskFilter.java) 定义筛选条件。
- [Task](app/src/main/java/cn/owen/tasks/data/Task.java) 定义数据，[TaskStore](app/src/main/java/cn/owen/tasks/data/TaskStore.java) 管理 SQLite，[Events](app/src/main/java/cn/owen/tasks/Events.java) 统一日志标签。

离线脚本生成的 APK 可用 Logcat 查看事件。要打断点，请用 Android Studio 打开项目根目录，配置 JDK 17、SDK 35 和 Gradle 8.9，选择 debug 构建。首次同步需要下载依赖或已有缓存。Android Studio 默认签名可能与脚本不同。修改包名、版本或 SDK 参数时，需同步检查 app/build.gradle 和 build.ps1。

| Windows 默认快捷键 | 操作 |
| --- | --- |
| Ctrl+F8 | 切换断点 |
| Shift+F9 | 启动调试 |
| F8 / F7 / Shift+F8 | 单步跳过 / 进入 / 跳出 |
| F9 | 继续运行 |
| Alt+F8 | 计算表达式 |




cd D:\github\AndroidOwen

# 编译打包
powershell.exe -ExecutionPolicy Bypass -File .\build.ps1

# 安装
adb install -r .\build\OwenTasks.apk

# 启动应用
adb shell am start -n cn.owen.tasks/.MainActivity

# 查看日志
adb logcat -s Owen