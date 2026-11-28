# Neon Shield APK 安装说明

## 文件
- `Neon Shield.apk` — 已签名的安装包（25KB，包名 com.youlong.shield，版本 1.1 / versionCode 2，minSdk 23 / targetSdk 34）
- 如果手机上装的是旧版（深色霓虹界面、副标题「游龙安全护盾」），用这个新版覆盖安装即可升级到白底绿色的卡巴斯基风格界面。
- `debug.jks` — 签名密钥（如需重新签名，密码 123456）

## 安装
把 APK 传到 OPPO 手机，点击安装。ColorOS 默认会拦截未知来源安装，需要在提示里选择「继续安装/允许未知来源」。

## 首次使用（必须按顺序）
1. 打开 App，会看到 4 个权限项，逐项点「去授权」：
   - **无障碍服务** — 在系统无障碍列表里找到「Neon Shield」，打开。这是监听音量键的核心。
   - **悬浮窗** — 允许显示在其他应用上层。这是跨应用弹出病毒窗口的核心。
   - **使用情况访问** — 允许访问使用情况。
   - **忽略电池优化** — 防止后台被杀。
2. 四项授权后回到 App，点「▶ 开启实时守护」。

## 触发流程
- **触发即扫描**：音量键三连击或点「扫描本机应用」→ 后台扫描本机已安装应用的包名 → 与 virus-db.json 比对 → 只有命中才弹出风险窗口，弹窗内容（名称/包名/类型/危险等级/特征/建议）全部读取命中那条的真实数据；未命中则提示「未发现匹配的风险」，不弹窗。
- **命中后**：5 秒倒计时 → 点「立即删除」或超时 → 跳转删除页面（进度动画）→ 点「前往应用详情手动卸载」→ 打开系统应用详情页，在那里点「卸载」真正移除应用。
- 说明：App 没有静默卸载其他应用的权限，最后一步只能跳系统详情页手动卸载。要让某个应用被识别，把它的真实包名写进 virus-db.json 某条目的 `package` 字段即可。
- **方式 B（按钮）**：App 首页「直接弹出病毒发现窗口」，用于验证后续流程。

## ⚠️ 关于音量键的重要说明
Android 系统把音量键当作系统级按键，多数机型（尤其 ColorOS 深度定制系统）**不会把音量键事件分发给第三方 App 的无障碍服务**。因此「后台按音量键触发」在 OPPO ColorOS 上很可能不生效——这是系统限制，不是代码问题。
- 若音量键触发无效，请用方式 B 按钮验证病毒发现窗口 + 删除页面是否正常。
- 要在真机上稳定实现音量键触发，通常需要：系统签名权限、 rooted/Xposed hook、或厂商白名单合作，标准 SDK 无法保证。

## 病毒库（已接入）
- 数据源：GitHub 仓库 `GuardSentry/riskdb` 的 `virus-db.json`
  - 主地址：`https://raw.githubusercontent.com/GuardSentry/riskdb/main/virus-db.json`
  - 备用镜像：`https://cdn.jsdelivr.net/gh/GuardSentry/riskdb@main/virus-db.json`（主地址失败时自动切换）
- App 启动时自动拉取，成功后缓存到本机；断网或拉取失败时使用上次缓存；首次使用且无网络时库为空，不预置任何示例条目，避免误报。
- 主界面「病毒特征库」卡片显示版本号、更新时间、条数和来源；点「检查病毒库更新」可手动拉取。
- 病毒弹窗的名称、包名、类型、危险等级、特征、建议均来自库内条目，不再是随机演示数据。
- 当前仓库里是两条示例条目，仅用于跑通流程；要真正防护，需持续往 `virus-db.json` 里维护真实风险包名。
- 注意：只比对包名，不做文件扫描、不查杀进程，属于风险提示工具，不是杀毒引擎。

## 源码
`src/main/java/com/youlong/shield/` 下是完整 Android 源码：
- MainActivity — 授权引导 + 深色霓虹界面
- ShieldAccessibilityService — 无障碍服务监听音量键
- ShieldForegroundService — 前台服务保活
- OverlayHelper / OverlayActions / VirusCountdown — 跨应用悬浮窗病毒窗口
- DeleteActivity / DeleteView / DeleteTicker — 删除进度页面
- BootReceiver — 开机自启（仅在用户开启守护后）
