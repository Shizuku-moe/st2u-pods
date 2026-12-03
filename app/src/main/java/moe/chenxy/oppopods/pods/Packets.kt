package moe.chenxy.oppopods.pods

/**
 * OPPO earphone RFCOMM protocol packet definitions.
 *
 * Packet format (Little Endian for multi-byte fields):
 * Header(AA) + TotalLen(1B) + Res(0000) + Cmd(2B) + Seq(1B) + PayLen(2B) + Payload
 */

/**
 * ANC mode values for OPPO earphones (used in SET commands).
 * OPPO payload is 01 01 [value], except Adaptive which uses 01 01 00 08.
 */
/** ANC protocol implementation variant. */
enum class AncImplementation {
    /** Standard: 0x01=Off, 0x02=NC. */
    STANDARD,
    /** Compatible: 0x01=NC, 0x02=Off. Used by some older devices. */
    COMPATIBLE;
}

/** Noise control mode enum for UI. */
enum class NoiseControlMode {
    OFF,
    NOISE_CANCELLATION,
    NOISE_CANCELLATION_SMART,
    NOISE_CANCELLATION_LIGHT,
    NOISE_CANCELLATION_MEDIUM,
    NOISE_CANCELLATION_DEEP,
    ADAPTIVE,
    TRANSPARENCY
}

fun NoiseControlMode.isNoiseCancellation(): Boolean {
    return when (this) {
        // ST2U exposes three ANC flavours under the single HyperOS "Noise cancellation" group.
        NoiseControlMode.NOISE_CANCELLATION,      // Basic ANC
        NoiseControlMode.ADAPTIVE,                // Adaptive ANC
        NoiseControlMode.NOISE_CANCELLATION_SMART // Wind-noise reduction
        -> true
        else -> false
    }
}

/** Battery component index in response payload. */
object BatteryComponent {
    const val LEFT = 1
    const val RIGHT = 2
    const val CASE = 3
}

/** Wearing-detection component/status values in active reports. */
enum class WearState(val value: Int) {
    DISCONNECTED(0x00),
    IN_CASE(0x04),
    REMOVED(0x05),
    WEARING(0x07);

    companion object {
        fun fromValue(value: Int): WearState? = entries.firstOrNull { it.value == value }
    }
}

data class WearStatus(
    val left: WearState? = null,
    val right: WearState? = null,
    val case: WearState? = null
)

/** Spatial audio mode values. */
object SpatialAudioMode {
    const val OFF = 0x00
    const val FIXED = 0x01
    const val HEAD_TRACKING = 0x02
}

/**
 * Master EQ preset IDs for OPPO Enco X3 ("大师调音" / Master Tuning).
 * Values are non-contiguous because other products in the same protocol family
 * use the missing slots (4..6).
 */
object EqPreset {
    const val AUTHENTIC = 0  // 至臻原音 (Authentic)
    const val DETAIL = 1     // 高清解析 (Detail)
    const val VOCAL = 2      // 纯享人声 (Vocal)
    const val BASS = 3       // 澎湃低音 (Bass)
    const val DYNAUDIO = 7   // 丹拿特调 (Dynaudio tuned)
    /** All supported presets, in UI display order. */
    val ALL: List<Int> = listOf(AUTHENTIC, DETAIL, VOCAL, BASS, DYNAUDIO)
}

/** Protocol command codes. */
object Cmd {
    /** Set ANC mode */
    const val SET_ANC = 0x0404
    /** Set spatial audio mode */
    const val SET_SPATIAL_AUDIO = 0x0422
    /** Query battery */
    const val QUERY_BATTERY = 0x0106
    /** Battery response from earphone */
    const val BATTERY_RESPONSE = 0x8106
    /** Query ANC mode */
    const val QUERY_ANC_MODE = 0x010C
    /** ANC mode response */
    const val ANC_MODE_RESPONSE = 0x810C
    /** ANC mode change notification */
    const val ANC_MODE_NOTIFY = 0x0204
    /** Batch parameter query */
    const val QUERY_STATUS = 0x010D
    /** Batch parameter query response */
    const val QUERY_STATUS_RESPONSE = 0x810D
    /** Spatial audio mode response */
    const val SET_SPATIAL_AUDIO_RESPONSE = 0x8422
    /** Spatial audio mode notification */
    const val SPATIAL_AUDIO_NOTIFY = 0x0510

    /** Set master EQ preset ("大师调音"). Payload `[presetId]`. */
    const val SET_EQ = 0x0406
    /** Query current EQ preset (no payload). */
    const val QUERY_EQ_PRESET = 0x010F
    /** Response to [QUERY_EQ_PRESET]. Payload `[status, preset]`. */
    const val EQ_PRESET_RESPONSE = 0x810F
    /** Unsolicited push notification when EQ preset changes. Payload `[preset]`. */
    const val EQ_PRESET_NOTIFY = 0x0504

    /** Query the bud's supported-notification bitmap (subscribe handshake step 1). */
    const val QUERY_NOTIFICATION_SUPPORT = 0x0200
    /** Reply to [QUERY_NOTIFICATION_SUPPORT]: `[status, count, id1, id2, …]`. */
    const val NOTIFICATION_SUPPORT_RESPONSE = 0x8200
    /** Subscribe to N notification IDs: payload `[count, id1, id2, …]` (handshake step 2). */
    const val REGISTER_MULTI_NOTIFICATION = 0x0205
}

/** Pre-built packets. */
/**
 * Parser for OPPO earphone battery response packets.
 *
 * Response packet format: AA + TotalLen + 0000 + Cmd(0x8106 = 06 81) + Seq + PayLen + Payload
 * Payload consists of pairs: [Index(1B), RawValue(1B)]
 *   Index: 1=Left, 2=Right, 3=Case
 *   RawValue: battery = value & 0x7F, charging = (value & 0x80) != 0
 */
object BatteryParser {

    data class BatteryInfo(
        val level: Int,
        val isCharging: Boolean
    )

    data class BatteryResult(
        val left: BatteryInfo?,
        val right: BatteryInfo?,
        val case: BatteryInfo?
    )

    /**
     * Parse a raw packet buffer for battery response (query response, Cmd=0x8106).
     * Returns null if the packet is not a valid battery response.
     */
    fun parse(data: ByteArray): BatteryResult? {
        // Minimum packet: AA + TotalLen + 00 00 + Cmd(2) + Seq(1) + PayLen(2) = 9 bytes header
        if (data.size < 9) return null
        if (data[0] != 0xAA.toByte()) return null

        // Check command = 0x8106 (stored as 06 81 in little endian at offsets 4,5)
        val cmdLow = data[4].toInt() and 0xFF
        val cmdHigh = data[5].toInt() and 0xFF
        val cmd = cmdLow or (cmdHigh shl 8)
        if (cmd != Cmd.BATTERY_RESPONSE) return null

        // PayLen at offsets 7,8 (little endian)
        val payLen = (data[7].toInt() and 0xFF) or ((data[8].toInt() and 0xFF) shl 8)
        val payloadStart = 9

        if (data.size < payloadStart + payLen) return null

        var left: BatteryInfo? = null
        var right: BatteryInfo? = null
        var case: BatteryInfo? = null

        var i = payloadStart
        while (i + 1 < payloadStart + payLen) {
            val index = data[i].toInt() and 0xFF
            val rawValue = data[i + 1].toInt() and 0xFF
            val level = rawValue and 0x7F
            val charging = (rawValue and 0x80) != 0
            val info = BatteryInfo(level, charging)

            when (index) {
                BatteryComponent.LEFT -> left = info
                BatteryComponent.RIGHT -> right = info
                BatteryComponent.CASE -> case = info
            }
            i += 2
        }

        return BatteryResult(left, right, case)
    }

    /**
     * Parse an active/unsolicited battery report (Cmd=0x0204, payload type=0x01).
     *
     * Active report format:
     * Payload[0] = 0x01 (report type: battery)
     * Payload[1] = count (number of index-value pairs)
     * Payload[2..] = [Index(1B), StatusValue(1B)] * count
     *
     * Returns null if the packet is not a valid active battery report.
     */
    fun parseActiveReport(data: ByteArray): BatteryResult? {
        if (data.size < 9) return null
        if (data[0] != 0xAA.toByte()) return null

        val cmdLow = data[4].toInt() and 0xFF
        val cmdHigh = data[5].toInt() and 0xFF
        val cmd = cmdLow or (cmdHigh shl 8)
        if (cmd != Cmd.ANC_MODE_NOTIFY) return null // 0x0204 = active status report

        val payLen = (data[7].toInt() and 0xFF) or ((data[8].toInt() and 0xFF) shl 8)
        val payloadStart = 9
        if (data.size < payloadStart + payLen) return null
        if (payLen < 2) return null

        // Check report type = 0x01 (battery)
        val reportType = data[payloadStart].toInt() and 0xFF
        if (reportType != 0x01) return null

        val count = data[payloadStart + 1].toInt() and 0xFF
        if (payLen < 2 + count * 2) return null

        var left: BatteryInfo? = null
        var right: BatteryInfo? = null
        var case: BatteryInfo? = null

        for (j in 0 until count) {
            val idx = payloadStart + 2 + j * 2
            if (idx + 1 >= data.size) break
            val index = data[idx].toInt() and 0xFF
            val rawValue = data[idx + 1].toInt() and 0xFF
            val level = rawValue and 0x7F
            val charging = (rawValue and 0x80) != 0
            val info = BatteryInfo(level, charging)

            when (index) {
                BatteryComponent.LEFT -> left = info
                BatteryComponent.RIGHT -> right = info
                BatteryComponent.CASE -> case = info
            }
        }

        return BatteryResult(left, right, case)
    }
}

/**
 * Parser for the EQ preset, handling both:
 *  - cmd 0x0504 (unsolicited change notification, payload `[preset]`)
 *  - cmd 0x810F (response to [Cmd.QUERY_EQ_PRESET], payload `[status, preset]`)
 *
 * Buds push 0x0504 whenever EQ changes but don't push initial state on connect,
 * so we query 0x010F at connect time and parse the 0x810F response here.
 */
/** Parser for active wearing-detection reports (Cmd=0x0204, payload type=0x02). */
/**
 * Parser for OPPO earphone ANC mode response/notification packets.
 *
 * Cmd: 0x810C (mode query response) or 0x0204 (mode change notification)
 * Scan payload for consecutive bytes 01 01 [Val1] with optional [Val2].
 * Val mapping: 0x08 0x00=Off, 0x02/0x80/0x40/0x20/0x10 0x00=NC,
 * 0x00 0x01/0x02=Transparency, 0x00 0x08=Adaptive.
 */
/**
 * Parser for Transparency vocal enhancement status.
 *
 * Status can appear in 0x0404 echoes or 0x0204 notifications. The payload may be
 * plain 01 01 00 [01/02] or wrapped like 00 03 01 01 00 [01/02].
 */
/**
 * Parser for the bud's "supported notification IDs" response (cmd 0x8200), the
 * reply to [Enums.QUERY_NOTIFICATION_SUPPORT]. Payload: `[status, count, id1, …]`.
 * Returns the raw advertised ID bytes; the caller picks which to subscribe to via
 * [Enums.registerMultiNotification]. The ID→feature mapping is the same across
 * OPPO buds, so subscribing the advertised list (minus the 0xFx debug channels)
 * enables the smart-mode current-strength notify (0x0204 type 03 key 04) read by
 * [SmartAncLevelParser] without hardcoding per-model IDs.
 */
/**
 * Parser for the noise-mode notification (cmd 0x0204 type 0x03) the bud pushes
 * once subscribed. We only care about **key 0x04** = the noise-reduction level
 * that smart mode (智能切换) is currently auto-applying, so the UI can show it
 * while the user is on the Smart sub-mode (e.g. "当前: 中度降噪").
 *
 * Payload shape: `03 <key> 01 <bitmap bytes>`. The bitmap uses the same bit
 * positions as the SET command: bit 4 = 深度, 5 = 中度, 6 = 轻度. Key 0x01
 * (the user-selected mode) is ignored here — that already flows through
 * [AncModeParser].
 */
