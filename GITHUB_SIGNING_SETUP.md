# GitHub Release 签名配置

为让 `android-release.yml` 生成正式签名 APK，请在仓库 Settings -> Secrets and variables -> Actions 中添加以下 Secrets：

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

## 生成 `ANDROID_KEYSTORE_BASE64`

在本地执行（将路径替换为你的 keystore 文件路径）：

```bash
base64 -w 0 "/path/to/release.jks"
```

复制输出全文，保存到 `ANDROID_KEYSTORE_BASE64`。

## 工作流行为

- 触发方式：
  - `push` tag（`v*`）
  - 手动触发 `workflow_dispatch`
- 流程：
  1. 校验 secrets 是否齐全
  2. 解码 keystore 到 runner 临时目录
  3. 使用环境变量注入签名配置并执行 `assembleRelease`
  4. 创建 GitHub Release 并上传 APK 附件

## 可选：阿里云 OSS 同步（默认关闭）

你可以先不配置，工作流会自动跳过 OSS 上传步骤。  
要启用时，在 Actions Secrets 添加：

- `OSS_ENABLED`：设置为 `true`
- `OSS_ACCESS_KEY_ID`
- `OSS_ACCESS_KEY_SECRET`
- `OSS_BUCKET`（例如 `your-download-bucket`）
- `OSS_ENDPOINT`（例如 `https://oss-cn-hangzhou.aliyuncs.com`）
- `OSS_PREFIX`（可选，默认 `lyricnotebook/releases`）

启用后每次发布会额外上传两份：

- 版本文件：`<OSS_PREFIX>/<tag>/lyricnotebook-<tag>.apk`
- 固定地址：`<OSS_PREFIX>/latest.apk`

## 安全建议

- 不要将 keystore 或密码提交到仓库。
- 如果 keystore/密码已在公开仓库暴露，请立即轮换密钥并更新 secrets。
