# Neon Shield

Android 原生安全护盾 App。界面为白底 + 品牌绿的卡巴斯基风格，包名 `com.youlong.shield`，当前版本 v1.1（versionCode 2），最低 Android 6.0（API 23）。

> 这是个人学习/演示项目：不内置杀毒引擎，只按**包名**与云端特征库比对做风险提示。不收集、不上传任何个人数据。

## 功能

- **权限引导**：无障碍服务、悬浮窗、使用情况访问、忽略电池优化四项授权
- **跨应用弹窗**：发现风险时以悬浮窗形式在任何界面弹出
- **触发方式**：连按 3 次音量键（1.2 秒内），或首页「扫描本机应用」按钮
- **真实扫描**：扫描已安装应用包名，命中病毒库条目才弹窗；弹窗的名称/包名/类型/危险等级/特征/建议全部读取库中数据
- **云端病毒库**：启动时从 GitHub Raw 拉取 `virus-db.json`，失败自动切 jsdelivr 镜像；成功后本地缓存，断网时用缓存
- **删除流程**：四步骤清理动画 → 跳转系统应用详情页，由用户手动卸载（Android 不允许第三方 App 静默卸载其他应用）
- **保活**：前台服务 + 开机自启 + 电池优化白名单引导

## 目录结构

```
.
├── README.md                 本文件
├── INSTALL.md                手机安装与授权步骤
├── build.sh                  一键构建脚本（无需 Gradle）
├── .gitignore
├── Neon-Shield.apk           已编译签名的最新安装包
├── virus-db-template.json    病毒库模板
└── src/main/
    ├── AndroidManifest.xml
    ├── java/com/youlong/shield/   全部 Java 源码
    └── res/
        ├── values/           应用名称、主题配色
        ├── xml/              无障碍服务配置
        └── mipmap-*/         应用图标
```

## 病毒库

病毒库文件 `virus-db.json` 放在本仓库根目录，App 启动时联网拉取。

```json
{
  "version": 2026112801,
  "updated_at": "2026-11-28 21:50",
  "entries": [
    {
      "id": "VIR-0001",
      "package": "com.example.fake.lock",
      "name": "风险名称",
      "category": "风险类型",
      "risk": "高危",
      "score": 100,
      "desc": "特征描述",
      "advice": "处理建议",
      "added_at": "2026-11-28"
    }
  ]
}
```

关键字段：`package` 是唯一比对依据，必须是手机上真实存在的应用包名；`version` 每次改数据要递增，App 据此提示更新。**只存文字特征，不要上传 APK 样本。**

拉取地址在 `src/main/java/com/youlong/shield/VirusDb.java` 顶部：

```java
public static final String URL_PRIMARY = "https://raw.githubusercontent.com/GuardSentry/riskdb/main/virus-db.json";
public static final String URL_MIRROR  = "https://cdn.jsdelivr.net/gh/GuardSentry/riskdb@main/virus-db.json";
```

换仓库时改这两行即可。

## 自己构建 APK

需要 JDK 11+ 和 Android SDK（platform android-34 + build-tools 34.0.0），**不需要 Gradle**：

```bash
export ANDROID_HOME=/path/to/AndroidSdk   # 或 ANDROID_SDK_ROOT
./build.sh
```

脚本会编译资源、Java、dex，打包并用自动生成的调试密钥签名，产物为 `Neon-Shield.apk`。正式发布请替换成自己的签名密钥并妥善保管。

## 已知限制

- Android / ColorOS 通常把音量键当系统级按键处理，第三方无障碍服务**可能收不到**按键事件。若三连击无效，用首页「扫描本机应用」按钮验证流程。
- 无法静默卸载其他应用，最后一步必须跳转系统应用详情手动卸载。
- 按包名比对只能做风险提示，不能替代真正的杀毒引擎；特征库需要持续维护。

## 许可

个人学习项目，可自由修改使用。风险自负。
