package moe.chenxy.oppopods.pods

import moe.chenxy.oppopods.config.ConfigManager

/**
 * 由机型档案推导出的能力集合。
 *
 * 太空漫游 2 Ultra 的实际情况（实机验证）：
 *  - 噪声控制：三档（关闭 / 降噪 / 通透），**没有自适应、没有抗风噪**
 *  - 电量：只有左右耳，**没有充电盒**
 *  - 增益：支持
 *  - 指示灯：不支持
 *  - 空间音频 / 头部跟踪：不支持
 *
 * 因此这里只保留「档位集合」这一项真正会变的信息，其余能力直接以常量表达，
 * 不再通过布尔字段层层传递。
 */
data class DeviceCapabilities(
    val adaptiveSupported: Boolean,
    val spatialAudioSupported: Boolean,
    val spatialSoundSwitchSupported: Boolean,
    val ancImplementation: AncImplementation,
    /** 该机型实际可用的噪声档位（uiStatus 升序）。太空漫游 2 Ultra 为 [1,2,3]。 */
    val supportedNoiseUiStatuses: List<Int> = listOf(1, 2, 3),
    /** 命中的机型档案 id；未收录型号为 null。 */
    val profileId: String? = null,
)

fun detectDeviceCapabilities(
    deviceName: String,
    adaptiveOverride: Int = ConfigManager.CAPABILITY_OVERRIDE_AUTO,
    spatialAudioOverride: Int = ConfigManager.CAPABILITY_OVERRIDE_AUTO,
    spatialSoundSwitchOverride: Int = ConfigManager.CAPABILITY_OVERRIDE_AUTO,
    ancImplementationOverride: Int = ConfigManager.CAPABILITY_OVERRIDE_AUTO,
): DeviceCapabilities {
    val profile = PodProfiles.byName(deviceName)
    return DeviceCapabilities(
        adaptiveSupported = resolveCapability(
            override = adaptiveOverride,
            // 太空漫游 2 Ultra 没有自适应档，档案里不存在 uiStatus=4。
            autoDetected = profile?.supportsUiStatus(4) ?: false,
        ),
        spatialAudioSupported = resolveCapability(
            override = spatialAudioOverride,
            autoDetected = false,
        ),
        spatialSoundSwitchSupported = resolveCapability(
            override = spatialSoundSwitchOverride,
            autoDetected = false,
        ),
        ancImplementation = resolveAncImplementation(
            override = ancImplementationOverride,
            autoDetected = false,
        ),
        supportedNoiseUiStatuses = profile?.supportedUiStatuses ?: listOf(1, 2, 3),
        profileId = profile?.id,
    )
}

private fun resolveCapability(override: Int, autoDetected: Boolean): Boolean {
    return when (override) {
        ConfigManager.CAPABILITY_OVERRIDE_FORCE_ENABLED -> true
        ConfigManager.CAPABILITY_OVERRIDE_FORCE_DISABLED -> false
        else -> autoDetected
    }
}

private fun resolveAncImplementation(override: Int, autoDetected: Boolean): AncImplementation {
    return when (override) {
        ConfigManager.CAPABILITY_OVERRIDE_FORCE_ENABLED -> AncImplementation.COMPATIBLE
        ConfigManager.CAPABILITY_OVERRIDE_FORCE_DISABLED -> AncImplementation.STANDARD
        else -> if (autoDetected) AncImplementation.COMPATIBLE else AncImplementation.STANDARD
    }
}
