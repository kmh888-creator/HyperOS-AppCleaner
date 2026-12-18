# HyperOS 组件清理 (HyperOS-AppCleaner)

一个面向小米 / Redmi / Poco **HyperOS（及部分 MIUI）** 的预装组件管理工具。
通过 **Shizuku** 或 **Root(su)** 下发 Android 原生 `pm` 命令，对广告、推广、数据上报及个人取舍类组件进行**用户级卸载**，并支持一键恢复。

> 原理参考 Canta / UAD：并不删除 `system` 分区内的文件，而是对当前用户 (`--user 0`) 卸载，因此可以随时还原。

## 功能

- **双权限通道**：优先使用 Shizuku（无需 Root），未安装 Shizuku 时回退到 Root。
- **分组清单**：
  - *推荐*：系统广告、MSA 广告服务、使用统计上报、内容中心/看点、画报、桌面搜索框、快应用框架、黄页等。
  - *可选*：浏览器、视频、音乐、云盘、游戏中心、传送门、用户反馈等个人取舍类组件。
- **过滤视图**：全部 / 推荐 / 可选 / 已卸载。
- **卸载 / 恢复**：批量执行 `pm uninstall --user 0 <pkg>` 与 `cmd package install-existing <pkg>`。
- **安全边界**：桌面、系统界面、小米账户、云服务、查找设备、手机管家等核心组件**不进入可操作清单**，避免误删导致卡米。

## 明确不动的组件

以下功能属于日常高频使用，**不会被列出、也无法在本工具内卸载**（见 `Catalog.PROTECTED`）：

| 分类 | 包名 |
| --- | --- |
| 互联协同 | `com.xiaomi.mirror`、`com.xiaomi.mi_connect_service`、`com.milink.service`、`com.miui.mishare.connectivity` |
| 人车家 | `com.miui.carlink`、`com.xiaomi.mis`、`com.xiaomi.digitalkey` |
| NFC / 钱包 / 支付 | `com.mipay.wallet`、`com.miui.tsmclient`、`com.miui.nextpay`、`org.mipay.android.manager`、`com.xiaomi.payment` |

也就是说，卸载广告后门禁卡、公交卡、小米互传、多屏协同、CarWith 等都能正常继续用。

## 工作原理

| 操作 | 命令 |
| --- | --- |
| 列出系统预装（含已卸载当前用户） | `pm list packages -s -u` |
| 列出当前已安装系统应用 | `pm list packages -s` |
| 用户级卸载 | `pm uninstall --user 0 <包名>` |
| 恢复预装 | `cmd package install-existing <包名>` |

- **Shizuku 模式**：经由 Shizuku 服务端开启 shell 进程执行命令。
- **Root 模式**：通过 `su -c "<命令>"` 执行。

## 使用步骤

1. 安装本应用 APK。
2. 准备提权环境（二选一）：
   - **Shizuku**：启动 Shizuku（通过无线调试或 Root 运行），在应用内授权；或
   - **Root**：设备已解锁并获取 Root 权限。
3. 在列表中勾选要清理的组件，点击「卸载所选」；如需还原，切换到「已卸载」或直接勾选后点击「恢复所选」。

## ⚠️ 风险提示（务必阅读）

- 卸载前**务必备份重要数据**。虽然本工具只做用户级卸载，仍可能因组件依赖导致个别功能异常。
- 包名随 **HyperOS / MIUI 版本、机型、国行/国际版** 不同而变化；设备上不存在的包会被自动跳过。
- 本工具**不会**也**不应**用于移除核心系统组件。若你自行通过 `pm disable` / 删除 system 文件等方式操作，可能导致**卡米（开机停留在 Logo）**、无法 OTA、失去保修；由此产生的后果由操作者自行承担。
- 清单整理自公开社区资料（见下方参考），不保证覆盖每一个广告入口，也不保证与最新系统版本完全一致。

## 从源码构建

环境要求：JDK 17、Android SDK（compileSdk 34 / build-tools 34.0.0）、Gradle 8.7。

```bash
# 方式一：Android Studio 直接打开本仓库，同步后构建
# 方式二：命令行（已安装 Gradle 8.7）
gradle :app:assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

## 清单来源

- [ADB 卸载小米预装系统应用（Hyper OS 2）— 哔哩哔哩](https://www.bilibili.com/opus/1073374956499238916)
- [HyperOS 可去系统包 — Lessthread's Blog](https://blog.lessthread.top/posts/hyperos%E5%8F%AF%E5%8E%BB%E7%B3%BB%E7%BB%9F%E5%8C%85/)
- [Xiaomi Bloatware Removal Tool Guide 2026 — GadgetSpeak](https://www.gadgetspeak.net/xiaomi-bloatware-removal-tool-guide/)

## License

MIT License，详见 [LICENSE](LICENSE)。本项目为爱好者自制工具，与小米公司无任何关联。
