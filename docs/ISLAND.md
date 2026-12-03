# HyperOS 超级岛 / 通知卡片 实现笔记

记录「连接耳机时弹出的超级岛与通知栏卡片」在 **HyperOS 3** 上的实际行为与踩坑结论，
全部来自真机验证（日志 + 截图），供后续维护参考。

---

## 1. 两条并行的岛

| 来源 | 触发 | 内容 | 能否自定义 |
|---|---|---|---|
| **ROM 原生** | 系统检测到蓝牙耳机连接，发 `headset_wear_notification` | 产品图由 ROM 按设备型号（`fakeDeviceId`）绘制 | 图无法替换 |
| **本模块** | `RfcommController` 连接成功后广播 → `MiBluetoothToastHook` 发焦点通知 | `iconTextInfo` 里的图标/标题/内容 | 完全可控 |

模块通过 `BluetoothUpstreamHeadsetHook` 在「模块岛模式」下吞掉 ROM 那条
（`invokeStatusBar` → `result = null`），避免出现两个岛。

> **注意**：`MiuiBluetoothNotification` 位于 `BluetoothExtension.apk`（`com.xiaomi.bluetooth`），
> 不在 `Bluetooth.apk`（`com.android.bluetooth`）里。hook 必须装进前者。

---

## 2. 连接弹窗走的是 `showNewConnectedToast`，不是 `invokeStatusBar`

实测日志：连接时 `invokeStatusBar` **从未被调用**，`MiuiBluetoothNotificationApi.showNewConnectedToast`
才是入口，它内部再调 `showConnectedToast(...)` 绘制岛。

因此：

- 要在「模块岛模式」下屏蔽 ROM 的岛 → hook `showNewConnectedToast`，`result = null` 并跳过后续调用
- `invokeStatusBar` 的拦截只对「佩戴/摘下」那条岛有效

---

## 3. `param_island` 被忽略，全部内容由 `iconTextInfo` 驱动

即使把 `param_island.bigIslandArea` 改成一左一右两个文本节点，
屏幕上（胶囊与展开卡片）仍然显示 `iconTextInfo` 的内容。

**结论：通知栏卡片与岛共用同一份 `iconTextInfo`，无法做到「卡片有图有全名、岛里只有电量」。**

---

## 4. 岛必须有图片节点

| 配置 | 结果 |
|---|---|
| 只有文本节点 | 不渲染（日志 `expandedIslandWidth: -79`） |
| `maxSize = false` | 不渲染 |
| 图片节点（可用 1×1 透明位图占位）+ 文本 | 正常渲染 |

给岛用透明占位图、卡片用真实产品图时，要**注册两个不同的图片 key**：

```kotlin
val logo  = createPicture("key_headset", headsetIcon)     // 卡片图标
val blank = createPicture("key_blank", transparentIcon)   // 岛内占位
```

---

## 5. 收起胶囊但保留通知：用 `dismissIsland`

`islandTimeout`、`expandedTime`、`enableFloat = false` 这三个参数**都不生效**。

正确做法：延时后用**相同 tag / id** 重发一份焦点通知，只把
`miui.focus.param` 里的 `param_island.dismissIsland` 置为 `true`：

```kotlin
val json = JSONObject(focusExtras.getString("miui.focus.param"))
val island = json.getJSONObject("param_v2").getJSONObject("param_island")
island.put("dismissIsland", true)
json.put("param_v2", pv2)
// 重发同一通知
```

> **错误做法**：重发一份**不带焦点参数**的通知。那样胶囊确实消失，
> 但整条通知（含卡片、按钮）会被系统一起删掉。

---

## 6. 焦点通知必须用当前用户发布

```kotlin
// ❌ 反射取 UserHandle.ALL → SystemUI 解析出 appUid = -1，岛数据被丢弃
// ✅ 当前用户
notificationManager.notifyAsUser(tag, id, notification, Process.myUserHandle())
```

失败时的系统日志：

```
E DynamicIslandWindowViewImpl: updateDynamicIslandDataList: -1|com.xiaomi.bluetooth|10003|…   false
E DynamicIslandWindowViewImpl: assert: currentUserId=0, appUid=-1, result=false
```

---

## 7. 不能开启资源压缩

`isShrinkResources = true` 会删掉 hook 里通过 `R.string.xxx` 取值的字符串，
导致 `createPodsNotification` 抛：

```
android.content.res.Resources$NotFoundException: String resource ID #0x7f0b0033
```

岛构建直接中断。**release 构建必须 `isShrinkResources = false`。**

---

## 8. 调试提示

模块的日志级别过滤在 HyperOS 3 上不生效，`Log.d` 永远写不出来。
排查岛相关问题时，临时把关键日志改成 `Log.i` / `Log.w`。

观察系统侧行为：

```bash
adb shell settings get secure focus_notifs        # 已登记的焦点通知键
adb shell settings get system notification_focus_protocol
adb logcat | grep -E "DynamicIsland|FocusPlugin"
```
