package moe.chenxy.oppopods.ui.pages

import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import moe.chenxy.oppopods.R
import moe.chenxy.oppopods.config.ConfigManager
import moe.chenxy.oppopods.pods.AncImplementation
import moe.chenxy.oppopods.pods.DeviceCapabilities
import moe.chenxy.oppopods.pods.NoiseControlMode
import moe.chenxy.oppopods.pods.WearStatus
import moe.chenxy.oppopods.pods.detectDeviceCapabilities
import moe.chenxy.oppopods.ui.components.AncSwitch
import moe.chenxy.oppopods.ui.components.PodStatus
import moe.chenxy.oppopods.utils.miuiStrongToast.data.BatteryParams
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import moe.chenxy.oppopods.pods.EqPreset

@Composable
fun PodDetailPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    bottomContentPadding: Dp = 16.dp,
    podName: String,
    batteryParams: BatteryParams,
    wearStatus: WearStatus = WearStatus(),
    ancMode: NoiseControlMode,
    onAncModeChange: (NoiseControlMode) -> Unit,
    smartAncLevel: NoiseControlMode? = null,
    transparencyVocalEnhancement: Boolean = false,
    onTransparencyVocalEnhancementChange: (Boolean) -> Unit = {},
    spatialAudioMode: Int = ConfigManager.SPATIAL_AUDIO_OFF,
    onSpatialAudioModeChange: (Int) -> Unit = {},
    spatialAudioSupported: Boolean = false,
    spatialSoundSupported: Boolean = false,
    adaptiveModeEnabled: Boolean = true,
    eqPreset: Int = -1,
    onEqPresetChange: (Int) -> Unit = {},
    gainLevel: Int = 1,
    onGainLevelChange: (Int) -> Unit = {},
    boxImagePath: String? = null,
    showAppSettingsEntry: Boolean = false,
    onOpenAppSettings: () -> Unit = {},
    showSystemSettingsEntry: Boolean = false,
    onOpenSystemSettings: () -> Unit = {},
    /** 显式传入机型能力；为 null 时按设备名自动推导。 */
    capabilities: DeviceCapabilities? = null,
) {
    // 机型能力（充电盒电量 / 增益 / 指示灯 / 噪声档位集合）。
    // 默认从设备名推导，所以 MainUI → MainTabs → EarphonesTabPage 的调用链无需改动。
    val caps = capabilities ?: detectDeviceCapabilities(podName)

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = rememberPodImagePainter(boxImagePath),
                    contentDescription = "Earphones",
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .widthIn(max = 360.dp),
                    contentScale = ContentScale.FillWidth
                )
                Text(
                    text = podName,
                    modifier = Modifier.padding(top = 12.dp),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                podControlItems(
                    batteryParams = batteryParams,
                    wearStatus = wearStatus,
                    ancMode = ancMode,
                    onAncModeChange = onAncModeChange,
                    smartAncLevel = smartAncLevel,
                    transparencyVocalEnhancement = transparencyVocalEnhancement,
                    onTransparencyVocalEnhancementChange = onTransparencyVocalEnhancementChange,
                    spatialAudioMode = spatialAudioMode,
                    onSpatialAudioModeChange = onSpatialAudioModeChange,
                    spatialAudioSupported = spatialAudioSupported,
                    spatialSoundSupported = spatialSoundSupported,
                    adaptiveModeEnabled = adaptiveModeEnabled,
                    eqPreset = eqPreset,
                    onEqPresetChange = onEqPresetChange,
                    gainLevel = gainLevel,
                    onGainLevelChange = onGainLevelChange,
                    showAppSettingsEntry = showAppSettingsEntry,
                    onOpenAppSettings = onOpenAppSettings,
                    showSystemSettingsEntry = showSystemSettingsEntry,
                    onOpenSystemSettings = onOpenSystemSettings,
                    bottomContentPadding = bottomContentPadding,
                    caps = caps
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Image(
                painter = rememberPodImagePainter(boxImagePath),
                contentDescription = "Earphones",
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .padding(vertical = 16.dp),
                contentScale = ContentScale.FillWidth
            )
        }

        podControlItems(
            batteryParams = batteryParams,
            wearStatus = wearStatus,
            ancMode = ancMode,
            onAncModeChange = onAncModeChange,
            smartAncLevel = smartAncLevel,
            transparencyVocalEnhancement = transparencyVocalEnhancement,
            onTransparencyVocalEnhancementChange = onTransparencyVocalEnhancementChange,
            spatialAudioMode = spatialAudioMode,
            onSpatialAudioModeChange = onSpatialAudioModeChange,
            spatialAudioSupported = spatialAudioSupported,
            spatialSoundSupported = spatialSoundSupported,
            adaptiveModeEnabled = adaptiveModeEnabled,
            eqPreset = eqPreset,
            onEqPresetChange = onEqPresetChange,
            gainLevel = gainLevel,
            onGainLevelChange = onGainLevelChange,
            showAppSettingsEntry = showAppSettingsEntry,
            onOpenAppSettings = onOpenAppSettings,
            showSystemSettingsEntry = showSystemSettingsEntry,
            onOpenSystemSettings = onOpenSystemSettings,
            bottomContentPadding = bottomContentPadding,
            caps = caps
        )
    }
}

/**
 * 产品图。
 *
 * 用户自定义图优先；否则使用内置透明产品图，并**按当前主题**在浅色/暗色两版之间切换：
 * 暗色模式下用 `img_box_dark`（整体压暗、略偏冷），避免亮灰产品在深色背景上过曝突兀。
 *
 * 判定用的是 `LocalConfiguration.uiMode`——`AppTheme` 在用户强制浅/深色时会覆盖它，
 * 因此这里跟随的是**应用实际主题**，而不是系统深色开关。
 */
@Composable
private fun rememberPodImagePainter(path: String?): Painter {
    val isDark = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val custom = remember(path) {
        path?.let {
            runCatching { BitmapFactory.decodeFile(it) }
                .getOrNull()
                ?.let { bitmap -> BitmapPainter(bitmap.asImageBitmap()) }
        }
    }
    return custom ?: painterResource(
        if (isDark) R.drawable.img_box_dark else R.drawable.img_box
    )
}

private fun LazyListScope.podControlItems(
    batteryParams: BatteryParams,
    wearStatus: WearStatus,
    ancMode: NoiseControlMode,
    onAncModeChange: (NoiseControlMode) -> Unit,
    smartAncLevel: NoiseControlMode?,
    transparencyVocalEnhancement: Boolean,
    onTransparencyVocalEnhancementChange: (Boolean) -> Unit,
    spatialAudioMode: Int,
    onSpatialAudioModeChange: (Int) -> Unit,
    spatialAudioSupported: Boolean,
    spatialSoundSupported: Boolean,
    adaptiveModeEnabled: Boolean,
    eqPreset: Int,
    onEqPresetChange: (Int) -> Unit,
    gainLevel: Int,
    onGainLevelChange: (Int) -> Unit,
    showAppSettingsEntry: Boolean,
    onOpenAppSettings: () -> Unit,
    showSystemSettingsEntry: Boolean,
    onOpenSystemSettings: () -> Unit,
    bottomContentPadding: Dp,
    caps: DeviceCapabilities
) {
    val spatialAudioValues = listOf(
        ConfigManager.SPATIAL_AUDIO_OFF,
        ConfigManager.SPATIAL_AUDIO_FIXED,
        ConfigManager.SPATIAL_AUDIO_HEAD_TRACKING,
    )

    item {
        Card(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            PodStatus(
                batteryParams = batteryParams,
                wearStatus = wearStatus,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
            )
        }
    }

    item {
        Card(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            AncSwitch(
                ancStatus = ancMode,
                onAncModeChange = onAncModeChange
            )
        }
    }

    // 增益三档（太空漫游 2 Ultra 支持；指示灯该型号无回应，功能整体移除）
    item {
        Card(
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            val gainOptions = listOf(
                stringResource(R.string.gain_low),
                stringResource(R.string.gain_medium),
                stringResource(R.string.gain_high),
            )
            GainSegmentedRow(
                title = stringResource(R.string.gain_title),
                summary = stringResource(R.string.gain_summary),
                labels = gainOptions,
                selectedIndex = gainLevel.coerceIn(0, 2),
                onSelected = { onGainLevelChange(it.coerceIn(0, 2)) }
            )
        }
    }

    if (showAppSettingsEntry) {
        item {
            Card(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                BasicComponent(
                    title = stringResource(R.string.app_settings_entry),
                    summary = stringResource(R.string.app_settings_entry_summary),
                    onClick = onOpenAppSettings
                )
            }
        }
    }

    if (showSystemSettingsEntry) {
        item {
            Card(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 0.dp)
            ) {
                BasicComponent(
                    title = stringResource(R.string.system_headset_settings_entry),
                    summary = stringResource(R.string.system_headset_settings_entry_summary),
                    onClick = onOpenSystemSettings
                )
            }
        }
    }

    item {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(bottomContentPadding))
    }
}

/**
 * 增益三档分段按钮（低 / 中 / 高）。
 *
 * 与「降噪强度」那一行保持同一套视觉语言：底层用 TabRowWithContour 画选中胶囊，
 * 上层叠一排文字负责显示档位名并按选中态换色。相比原来的下拉菜单，
 * 三档可以一眼看全、一次点到。
 */
@Composable
private fun GainSegmentedRow(
    title: String,
    summary: String,
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = summary,
            fontSize = 12.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val rowModifier = Modifier.fillMaxWidth(if (maxWidth >= 480.dp) 0.8f else 1f)

            TabRowWithContour(
                tabs = labels.map { "" },
                selectedTabIndex = selectedIndex,
                onTabSelected = onSelected,
                modifier = rowModifier,
                minWidth = 0.dp,
                maxWidth = 98.dp,
                height = 45.dp,
                itemSpacing = 9.dp
            )

            Row(
                modifier = rowModifier.height(45.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                labels.forEachIndexed { index, label ->
                    val isSelected = index == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(45.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) {
                                MiuixTheme.colorScheme.primary
                            } else {
                                MiuixTheme.colorScheme.onBackground
                            }
                        )
                    }
                    if (index != labels.lastIndex) {
                        Spacer(modifier = Modifier.size(9.dp))
                    }
                }
            }
        }
    }
}
