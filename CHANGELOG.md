# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2026-06-22

### Added
- Android TV应用基础架构(Leanback + Jetpack Compose for TV)
- 3D虚拟数字人渲染(Filament引擎)
- AI Agent多角色交互系统(4预设角色: 前台迎宾/菜单推荐/厨师介绍/订座客服)
- 动态角色加载机制(JSON配置文件)
- 语音输入支持(Media3 ExoPlayer)
- AES-GCM加密存储API密钥(Android Keystore)
- 隐私政策页面
- Terms of Service页面
- Play Store合规清单(INTERNET权限声明/数据收集声明)

### Security
- API密钥加密存储(Keystore-backed AES-GCM)
- HTTPS-only网络通信
- 无硬编码敏感数据
- ProGuard/R8代码混淆

### Optimized
- APK体积优化(ProGuard minifyEnabled=true)
- R8资源收缩(shrinkResources=true)
- 移除未使用依赖

### Changed
- targetSdk=35, minSdk=23(Android 6.0+)
- 支持Android TV和Google TV(GTV)

## [Unreleased]
- 计划: GTV专用优化
- 计划: 更多AI角色模板
- 计划: 多语言支持(i18n)
