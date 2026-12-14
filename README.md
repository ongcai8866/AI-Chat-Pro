# AI Chat Pro Android

包名：`com.aichatpro.app`

## 项目内容
- Android 原生 Activity + WebView 本地界面
- ChatGPT / DeepSeek 融合式深色 UI，支持浅色主题
- 自定义 OpenAI Chat Completions 兼容接口
- 模型 ID、Base URL、API Key、系统提示词可在应用内配置
- 本地保存聊天历史
- 不需要前端 JavaScript 直接访问远端 API，由 Android 原生网络桥接发起 HTTPS 请求

## 构建 APK
1. 安装 Android Studio（建议稳定版）和 Android SDK Platform 35。
2. 用 Android Studio 打开本项目根目录。
3. 等待 Gradle Sync 完成。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常生成在 `app/build/outputs/apk/debug/app-debug.apk`。

也可以在安装了 JDK 17、Android SDK 和 Gradle 的环境中运行：
`gradle assembleDebug`

## 配置 API
启动 App 后点击“设置”，填写：
- API Base URL：例如 `https://api.deepseek.com/v1`
- API Key：你的服务商密钥
- 模型 ID：服务商当前支持的模型 ID

接口需要兼容 `POST /chat/completions`，并返回 OpenAI Chat Completions 格式的 `choices[0].message.content`。
如果服务商给的是完整 `/chat/completions` 地址，也可以直接填写完整地址。

## 安全说明
- 请只使用 HTTPS API 地址。
- 本版本将 API Key 保存在应用本地 WebView localStorage 中；这不是硬件级密钥保险箱。不要在共享设备上保存密钥。
- 更高安全等级的正式发布版本应增加 Android Keystore 加密存储，并优先通过自有后端代理 API 请求。
- 当前版本使用非流式响应；未实现图片上传、语音、Markdown 渲染、账号同步或推送通知。
- 请勿将 APK 或 API Key 提交到公开仓库。

## 技术说明
本项目是独立实现的聊天客户端，不包含 ChatGPT 或 DeepSeek 的专有 UI 源码，也不附带任何模型服务额度或 API Key。
