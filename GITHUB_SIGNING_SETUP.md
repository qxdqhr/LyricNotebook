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

## 安全建议

- 不要将 keystore 或密码提交到仓库。
- 如果 keystore/密码已在公开仓库暴露，请立即轮换密钥并更新 secrets。
