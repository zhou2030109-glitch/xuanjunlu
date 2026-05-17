# 玄君录

玄君录是一个纯本地的 Android 手账应用，用来记录成长、复盘争执、保存一起出去玩的时刻，也可以顺手管理待办和纪念日。

它不需要账号，不依赖服务器，也不包含网络权限。记录、图片、待办和纪念日都保存在设备本地。

## 功能

- 成长、吵架、一起出去玩、日常四类记录
- 标题、正文、日期、收藏和多图附件
- 记录册搜索、分类筛选、导入和导出 JSON 备份
- 轨迹统计：本月记录、连续天数、收藏页、分类和月份分布
- 待办板：立即、近日、稍后三档任务
- 纪念日：保存重要日期并显示倒计时
- 桌面小组件：显示当前记录概览

## 隐私

玄君录默认是离线应用，源码中没有远程 API、埋点或广告 SDK。Android 系统备份目前在 Manifest 中开启，因此用户设备如果启用了系统云备份，应用私有数据可能跟随系统设置备份或迁移。发布正式版前可以根据目标隐私策略调整 `app/src/main/res/xml/data_extraction_rules.xml` 和 `backup_rules.xml`。

建议用户定期通过“导出”生成 JSON 备份。卸载应用、清理应用数据或更换设备前，如果没有系统备份或手动备份，本地记录可能丢失。

## 构建

环境要求：

- JDK 17
- Android SDK，包含 compile SDK 36
- Windows、macOS 或 Linux

构建 debug APK：

```bash
./gradlew :app:assembleDebug
```

运行 lint：

```bash
./gradlew :app:lintDebug
```

Windows 项目路径如果包含中文或其他非 ASCII 字符，Android Gradle Plugin 可能拦截构建。本项目在 `gradle.properties` 中开启了 `android.overridePathCheck=true`，用于兼容这类本地路径。

## 项目结构

```text
app/        Android 原生应用源码
web/        早期浏览器本地版原型
gradle/     Gradle Wrapper 配置
```

主要 Android 代码在：

```text
app/src/main/java/com/codex/growthjournal/
```

## 发布说明

请不要把 `local.properties`、本地 SDK、debug APK、签名文件或个人备份数据提交到仓库。正式发布 APK/AAB 前，建议：

- 使用 release 签名
- 关闭 debug 构建标记
- 重新审视系统备份规则
- 跑通 `assembleDebug` 和 `lintDebug`

## License

MIT License. See [LICENSE](LICENSE).
