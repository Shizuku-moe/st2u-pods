# st2upods

**为小米 HyperOS 提供 MOONDROP 水月雨 太空漫游 2 Ultra（MD-TWS-043）的系统级耳机控制**

[![Platform](https://img.shields.io/badge/Platform-Android-green?style=flat-square&logo=android)](https://android.com)
[![LSPosed](https://img.shields.io/badge/Framework-LSPosed-blueviolet?style=flat-square)](https://github.com/LSPosed/LSPosed)
[![HyperOS](https://img.shields.io/badge/ROM-HyperOS-orange?style=flat-square)](https://hyperos.mi.com)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square)](LICENSE)

版本 **1.0** ｜ 包名 `st2upods.app` ｜ 默认语言 简体中文

<p align="center">
  <img src="screenshots/01-light.png" width="30%" />
  <img src="screenshots/02-dark.png" width="30%" />
  <img src="screenshots/04-card.png" width="30%" />
</p>

---

## 这是什么

小米系统对自家耳机有完整的系统级支持：通知栏卡片、超级岛、融合设备中心、设置里的高级耳机页。
第三方耳机接上去，这些位置要么不出现，要么显示不出电量。

本项目是一个 **LSPosed 模块**，把太空漫游 2 Ultra 接进这套体系：模块直接通过经典蓝牙 SPP
与耳机用 GAIA v4 协议通信，读取电量、切换降噪与增益，再把数据喂给系统各处的显示层。

**不需要官方 App 常驻**（实际上两者不能同时运行，见下文）。

---

## 功能

### 耳机控制

- **降噪三档** — 通透 / 降噪 / 关闭，切换顺序与耳机机身按键一致
- **左右耳电量** — 直接读取耳机 GAIA 电量（该型号无充电盒）
- **输出增益** — 低 / 中 / 高三档
- **状态同步** — 长按耳机切换降噪后，界面跟随更新

### HyperOS 集成

| 位置 | 表现 |
|---|---|
| **通知栏卡片** | 产品图 + `Space Travel 2 Ultra` + 左右耳电量 + 切换降噪 / 断开连接 |
| **超级岛** | 连接时弹出电量，**5 秒后自动收起**（也可手动划掉，通知卡片保留） |
| **融合设备中心** | 耳机入口卡片，显示电量 |
| **系统设置** | 接入高级耳机页面与蓝牙设备详情页 |

### 界面

- 简体中文 / 繁體中文 / English（首次安装默认简体中文）
- 浅色 / 暗色双套产品图，暗色模式自动切换黑底渲染
- 关于页保留作者、修改者、仓库与许可信息

---

## 适配范围

**仅支持 MOONDROP 太空漫游 2 Ultra（MD-TWS-043）。**

命令字、档位枚举与电量解析均经真机抓包确认，详见
[docs/PROTOCOL.md](docs/PROTOCOL.md)；超级岛相关的实现细节与踩坑记录见
[docs/ISLAND.md](docs/ISLAND.md)。

---

## 系统要求

- 小米 / Redmi 设备，运行 **HyperOS**（Android 15 及以上）
- **LSPosed** API ≥ 101，设备已 root
- 超级岛相关功能以 HyperOS 3 为主要适配目标

---

## 安装

1. 安装 APK；
2. 在 LSPosed 中启用模块，并勾选以下作用域：

   ```
   com.android.bluetooth
   com.xiaomi.bluetooth
   com.milink.service
   com.android.systemui
   com.android.settings
   ```

3. 重启作用域或直接重启手机；
4. 连接耳机，模块会自动接管。

> 首次启用后建议重启一次手机，确保所有作用域进程都加载到模块。

---

## ⚠️ 与官方 App 的冲突

**官方 MOONDROP App 与本模块不能同时使用。**

太空漫游 2 Ultra 的 SPP 通道同一时间只服务一个客户端。官方 App 在后台运行时会抢占通道，
模块连接失败（日志表现为 `RFCOMM connect failed`）。

使用本模块前请先在系统设置或多任务中**强制停止官方 App**。

---

## 已知限制

| 项目 | 说明 |
|---|---|
| 超级岛的产品图 | 系统原生那条岛的产品图由 ROM 按设备型号绘制，模块无法替换；因此模块模式下会拦掉它，改由模块自己发岛 |
| 卡片与岛共用内容 | HyperOS 3 中两者都读 `iconTextInfo`，无法做到「卡片有全名、岛里只有电量」 |
| 急速连续切换 | 下发降噪后 900ms 内忽略耳机回报，避免滞后回声覆盖状态 |
| 空间音频 / 头部跟踪、EQ | 该型号不支持，界面不提供 |
| 指示灯 | 该型号不支持（`00 1D 26 01` 无回应），功能已移除 |

---

## 常见问题

**更新模块后，卡片和超级岛都不见了？**

重启一次手机，或在 LSPosed 里「强行停止作用域内的应用」。

原因：模块版本之间资源 ID 可能变化，而 `com.xiaomi.bluetooth` 等进程是长期运行的，
仍持有旧版本的资源表，取产品图时会失败（日志 `product bitmap unavailable`）。
重启进程即可恢复。

**通知栏有卡片，但超级岛不弹？**

检查设置里的「超级岛」是否为「模块」模式、「超级岛显示时机」是否勾选了「连接时」。

**模块显示已激活，但连接耳机没反应？**

官方 MOONDROP App 可能正在后台占用 SPP 通道，强制停止它再试。

---

## 构建

环境：JDK 21、Android SDK 37、Gradle 9.4.1、AGP 9.1。

```bash
# local.properties 指向本机 SDK
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew :app:assembleRelease
```

> **两个必须注意的构建约束**
>
> - AGP 9 需要显式声明 `compileSdkMinor = 0`，否则版本化平台 `platforms;android-37.0`
>   无法解析，构建停在 `Failed to find Platform SDK`。
> - release 必须保持 `isShrinkResources = false`。资源压缩会删掉 hook 通过
>   `R.string.xxx` 访问的字符串，导致超级岛构建时抛 `Resources$NotFoundException`。

---

## 致谢与许可

本模块是在 [PuddingPods](https://github.com/lingbai-rong/PuddingPods)（原为水月雨 PUDDING 适配）
基础上改造而来：

- **原作者**：融億 —— [酷安](http://www.coolapk.com/u/30640322) ｜ [GitHub](https://github.com/lingbai-rong/PuddingPods)
- **修改者**：ganshity —— [酷安](http://www.coolapk.com/u/21149771) ｜ [GitHub](https://github.com/Shizuku-moe)
- **本仓库**：<https://github.com/Shizuku-moe/st2u-pods>
- 上游参考：[OppoPods](https://github.com/1812z/OppoPods)、[HyperPods](https://github.com/Art-Chen/HyperPods)
- 界面组件：[Miuix](https://github.com/YuKongA/miuix)

本项目遵循 **GPL-3.0** 许可，详见 [LICENSE](LICENSE)。
