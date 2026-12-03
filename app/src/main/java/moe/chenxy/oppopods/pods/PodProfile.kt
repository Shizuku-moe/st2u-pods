package moe.chenxy.oppopods.pods

/**
 * 机型档案：本模块只服务 **MOONDROP 太空漫游 2 Ultra（MD-TWS-043）** 一台设备。
 *
 * 保留档案这一层（而不是把常量散落各处）是为了让「命令字 / 档位枚举 / 名称匹配」
 * 集中在一处：将来若换型号，改这里的三个字段即可。
 *
 * 实机抓包确认（2026-12-01，HyperOS 3）：
 *  - 传输：经典 SPP，PSM 0x0003，落 DLCI 2（SDP 记录 channel 1）
 *  - 帧格式：`FF 04 00 <paramLen> 00 1D <cmd> <sub> [params]`，paramLen 只数命令头之后的参数
 *  - 噪声控制：`00 1D 10 04 <mode>`，mode `01`=关闭 / `02`=降噪 / `04`=通透，且会回 `00 1D 11 …`
 *  - 电量：`00 1D 1A 00` / `00 1D 1A 01 01 02` → `00 1D 1B …`，**只有左右耳，没有充电盒**
 *  - 增益：`00 1D 1E 01` → `00 1D 1F 01 <wire>`，wire `2/1/0` = 低/中/高
 *  - 指示灯：`00 1D 26 01` 无任何回应 → 该型号不支持，模块整体不提供此功能
 */
data class PodProfile(
    /** 内部标识，用于日志与偏好键 */
    val id: String,
    /** 展示名 */
    val displayName: String,
    /** 设备名匹配片段。比较前统一转小写并去掉 `-` `_` 与空格 */
    val nameFragments: List<String>,
    /** 噪声控制命令字首字节，太空漫游 2 Ultra 为 `0x10` */
    val noiseCommandByte: Int,
    /** 噪声控制响应字首字节，实测为 `0x11` */
    val noiseResponseByte: Int,
    /** uiStatus（HyperOS 侧稳定编号）→ 耳机 wire 值。未列出的档位即不支持 */
    val noiseModes: Map<Int, Int>,
) {
    /** `00 1D <cmd> 04 <wire>`；该档位不支持时返回 null。 */
    fun setNoiseMode(mode: St2uGaia.NoiseMode): ByteArray? {
        val wire = noiseModes[mode.uiStatus] ?: return null
        return byteArrayOf(0x00, 0x1D, noiseCommandByte.toByte(), 0x04, wire.toByte())
    }

    /** `00 1D <cmd> 03` */
    val queryNoiseMode: ByteArray
        get() = byteArrayOf(0x00, 0x1D, noiseCommandByte.toByte(), 0x03)

    /** 把耳机回报的 wire 值翻回 UI 档位；未知值返回 null。 */
    fun noiseModeFromWire(wire: Int): St2uGaia.NoiseMode? =
        St2uGaia.NoiseMode.entries.firstOrNull { noiseModes[it.uiStatus] == wire }

    fun supportsUiStatus(uiStatus: Int): Boolean = noiseModes.containsKey(uiStatus)

    /** 该机型可用的档位（uiStatus 升序），供循环切换/通知按钮统一取用。 */
    val supportedUiStatuses: List<Int>
        get() = noiseModes.keys.sorted()
}

/**
 * 机型档案表。目前只有一条。
 */
object PodProfiles {

    /**
     * MOONDROP 太空漫游 2 Ultra / MD-TWS-043：三档，无自适应、无抗风噪。
     *
     * uiStatus 取值与 HyperOS 设定页一致：1=关闭 2=降噪 3=通透。
     */
    val SPACE_TRAVEL_2_ULTRA: PodProfile = PodProfile(
        id = "space_travel_2_ultra",
        displayName = "太空漫游 2 Ultra",
        nameFragments = listOf("spacetravel2ultra", "mdtws043"),
        noiseCommandByte = 0x10,
        noiseResponseByte = 0x11,
        noiseModes = mapOf(
            1 to 0x01, // 关闭
            2 to 0x02, // 降噪
            3 to 0x04, // 通透
        ),
    )

    val ALL: List<PodProfile> = listOf(SPACE_TRAVEL_2_ULTRA)

    /** 名称无法识别时的兜底档案。 */
    val DEFAULT: PodProfile = SPACE_TRAVEL_2_ULTRA

    /** 按设备名解析档案；未收录返回 null。 */
    fun byName(name: String?): PodProfile? {
        val normalized = normalize(name) ?: return null
        return ALL.firstOrNull { profile ->
            profile.nameFragments.any { fragment ->
                val f = normalize(fragment)
                f != null && normalized.contains(f)
            }
        }
    }

    private fun normalize(raw: String?): String? {
        val s = raw
            ?.lowercase()
            ?.replace("-", "")
            ?.replace("_", "")
            ?.replace(" ", "")
            ?: return null
        return s.ifEmpty { null }
    }
}
