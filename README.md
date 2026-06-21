# ATV Digital Human - Android TV 虚拟数字人应用

## 项目概述

本项目是一个面向Android TV/GTV平台的虚拟数字人应用，集成了3D渲染和AI Agent多角色交互系统。用户可以在电视大屏上与虚拟数字人进行自然对话，体验智能化的餐厅服务场景。

## 核心特性

### 🎭 多角色数字人
- **前台迎宾**: 欢迎顾客，引导入座
- **菜单推荐**: 根据口味偏好推荐菜品
- **厨师介绍**: 展示厨师信息和拿手好菜
- **订座客服**: 处理预订查询和安排

### 🤖 AI Agent 系统
- 支持OpenAI GPT-4等多模型接入
- 可配置的API密钥和端点
- 温度参数调节，控制创造性程度
- 流式响应支持，提升用户体验

### 🎨 3D渲染引擎
- 基于Three.js的跨平台3D渲染
- 支持多种3D模型格式(GLTF/GLB/OBJ)
- 自适应画质，优化TV设备性能
- 实时光照和阴影效果

### 📺 TV优化界面
- 10英尺UI设计，适合远距离观看
- 焦点导航优化，支持遥控器操作
- 大字体和高对比度色彩
- 深色主题，减少眼睛疲劳

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose for TV
- **3D引擎**: Three.js (通过WebView集成)
- **后端**: OpenAI API (可配置)
- **目标平台**: Android TV API 21+ (推荐API 34)

## 快速开始

### 环境要求

- JDK 17+
- Android Studio Hedgehog或更高版本
- Android SDK API 34
- Gradle 8.0+

### 构建步骤

1. 克隆项目仓库
   ```bash
   git clone https://github.com/nicholasgasior/atv-digital-human.git
   cd atv-digital-human
   ```

2. 打开Android Studio并导入项目

3. 同步Gradle依赖

4. 配置API密钥
   - 运行应用
   - 进入设置菜单
   - 输入您的OpenAI API Key

5. 构建并运行
   ```bash
   ./gradlew assembleDebug
   ```

## 项目结构

```
atv-digital-human/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/digitalhuman/
│   │   │   ├── MainActivity.kt          # 主活动
│   │   │   ├── SettingsActivity.kt      # 设置界面
│   │   │   ├── agent/                   # AI Agent模块
│   │   │   │   ├── AgentService.kt      # Agent服务
│   │   │   │   └── RestaurantScenarioManager.kt # 场景管理
│   │   │   ├── model/                   # 3D模型模块
│   │   │   │   └── ModelLoader.kt       # 模型加载器
│   │   │   ├── render/                  # 渲染模块
│   │   │   └── ui/theme/               # UI主题
│   │   ├── res/                         # 资源文件
│   │   ├── assets/                      # 静态资源
│   │   │   ├── models/                  # 3D模型目录
│   │   │   └── prompts/                 # AI提示词
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts                     # 项目级构建配置
├── settings.gradle.kts                  # 项目设置
└── README.md                            # 本文件
```

## 自定义配置

### 添加新的数字人角色

1. 在`RestaurantScenarioManager.kt`中添加新的角色数据类
2. 在`MainActivity.kt`的角色选择界面添加对应的UI元素
3. 配置角色的提示词和行为逻辑

### 更换3D模型

1. 将GLTF/GLB格式模型放入`assets/models/`目录
2. 修改`ModelLoader.kt`中的模型加载路径
3. 在UI中更新模型引用

### 配置不同的AI提供商

1. 在`SettingsActivity.kt`中支持更多API端点
2. 修改`AgentService.kt`中的请求格式
3. 添加对不同AI模型的适配层

## 开发路线图

### Phase 1: 基础架构 (Week 1-2) ✅
- [x] 项目初始化
- [x] 基础UI框架
- [x] Git版本控制
- [ ] 构建系统配置

### Phase 2: 核心功能 (Week 3-4)
- [ ] 3D渲染引擎集成
- [ ] AI Agent服务对接
- [ ] 多角色管理系统
- [ ] 对话历史记录

### Phase 3: 场景优化 (Week 5-6)
- [ ] 餐馆场景完整实现
- [ ] 语音交互支持
- [ ] 个性化推荐算法
- [ ] 性能优化

### Phase 4: 测试发布 (Week 7-8)
- [ ] 多设备兼容性测试
- [ ] 用户反馈收集
- [ ] Play Store上架准备
- [ ] 文档完善

## 贡献指南

欢迎提交Issue和Pull Request来帮助改进这个项目。

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 详见[LICENSE](LICENSE)文件

## 联系方式

- 项目维护者: ATV Digital Human Contributors
- Email: atv-digital-human@proton.me
- GitHub: [nicholasgasior](https://github.com/nicholasgasior)

---

*最后更新: 2026年6月*
