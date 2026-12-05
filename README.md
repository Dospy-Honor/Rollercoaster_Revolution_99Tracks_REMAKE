# Rollercoaster Revolution 99 Tracks — Android port

面向 Android 的移植与扩展工程。目前先保留原版 Java 字节码与定点物理，
用小型 Java ME 兼容层接入 Android；后续逐块替换为可维护的游戏源码。

**公开仓库和自动构建 APK 均不包含原版游戏代码、美术、声音或关卡。**
首次运行 APK 时，在手机上选择自己持有的原版 JAR；应用校验文件后在本机转换，
此后离线运行。没有上传原包的步骤，也不需要在电脑安装 Android Studio、SDK 或模拟器。

## 下载和运行

1. 打开仓库 **Actions → Android APK**，选择成功的构建。
2. 下载 `rollercoaster-android-debug` 构建产物并解压，安装其中的 APK。
3. 首次启动选择本项目对应的原版 JAR。

当前只接受已分析的 **Rollercoaster Revolution 99 Tracks 1.1.17 S60v5**：

```text
SHA-256: d48d69fbcfcce27be07e67ff830e8d51fe56470d3054a4d832d6baf349d8a7be
```

最低 Android 8.0（API 26）。原版以 640×360 逻辑画布绘制，再等比例缩放并留黑边；
触摸坐标反向映射，保留原版菜单、加速与刹车按钮。
倾斜控制通过 Android 加速度计接入原版传感器逻辑，在原版设置中开启。

首次转换需要短暂等待。原包、转换缓存、进度保存在应用私有目录。
卸载应用会清除这些内容。

## 工程结构

| 目录 | 用途 |
|---|---|
| `runtime/` | 与 Android 无关的 MIDP 绘图、输入、音频、传感器和 RMS 接口 |
| `app/` | Android Canvas、MediaPlayer、传感器、生命周期及本机 JAR 转换 |
| `desktop/` | Java2D 验证后端，直接运行相同原版字节码 |
| `tools/` | 校验、导入和赛道控制点导出工具 |
| `vendor/` | 仅限本地的原包位置；Git 忽略原包及其派生数据 |

这是一套针对该游戏的移植兼容层，并非完整的通用 J2ME 模拟器。
当前保留的原版逻辑不是已经还原、整理完毕的源码。

## 无 Android SDK 的电脑端验证

需要现有 JDK 17 和 Python 3，无第三方 Python 依赖。

```powershell
python tools/check.py
python tools/import_game.py '你的原版游戏.jar'
python tools/desktop.py
```

最后一个命令打开电脑端验证窗口：鼠标对应触摸，方向键和 Enter 对应按键。
桌面验证后端的声音为静音计时实现；实际声音使用 Android MediaPlayer，需手机验证。

无窗口截图：

```powershell
python tools/desktop.py --headless build/desktop/boot.png
```

导出 99 关的轨道控制点（包含尚未解释的轨道标志和尾部数据）：

```powershell
python tools/tracks.py vendor/original.jar --output build/tracks.json
```

导出的控制点还需原版的插值与轨道类型处理，不能直接当成最终渲染曲线。

## 云端构建

推送 `main` 或手动运行 Actions 即可构建。版本固定为 JDK 17、Gradle 8.9、
Android Gradle Plugin 8.7.3、compile/target SDK 35。
云端先执行 SDK 无关检查，再执行 DEX 转换单元测试、APK 编译与 Android lint。
没有原包也能构建完整适配 APK，原包由手机首次运行时提供。

## 当前验证边界

- 桌面验证已运行原版语言选择、声音询问、标题动画、中文菜单、选车及印加神庙第一关；触摸加速可驱动车辆。
- 99 关数据已成功解析为控制点。
- 自动检查覆盖八种精灵变换、透明度、图像锚点、平移裁剪和存档读写。
- Android 实机的画面、声音、倾斜方向及后台恢复仍需验证，电脑端成功不等于实机全部通过。
- 还没有加入新关卡、编辑器或高清资源。

## 第三方组件

手机内转换使用 AOSP dx 的独立分发：
`com.jakewharton.android.repackaged:dalvik-dx:14.0.0_r21`，Apache-2.0。
上游：https://github.com/JakeWharton/dalvik-dx

原版游戏的代码和资源权利属于各自权利人，不属于本仓库适配代码的授权范围。
