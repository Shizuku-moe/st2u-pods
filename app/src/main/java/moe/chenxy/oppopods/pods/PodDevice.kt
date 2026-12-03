package moe.chenxy.oppopods.pods

/**
 * 设备名闸门 —— 5 处调用点（两个 hook、HeadsetStateDispatcher、SettingsHeadsetHook、
 * DevicePickerPage）保持原签名不变，内部改由 [PodProfiles] 判定。
 *
 * 这样新增型号只需在档案表里加一条，不必再逐个改这些闸门。
 */
fun isSupportedPodName(name: String?): Boolean = PodProfiles.byName(name) != null

/** 取设备名对应的机型档案；未收录返回 null。 */
fun podProfileFor(name: String?): PodProfile? = PodProfiles.byName(name)
