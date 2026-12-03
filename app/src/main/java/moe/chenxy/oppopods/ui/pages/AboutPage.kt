package moe.chenxy.oppopods.ui.pages

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import moe.chenxy.oppopods.BuildConfig
import moe.chenxy.oppopods.R
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 本修改版仓库 */
private const val FORK_REPO = "https://github.com/Shizuku-moe/st2u-pods"

/** 原作者 */
private const val AUTHOR_NAME = "融億"
private const val AUTHOR_COOLAPK = "http://www.coolapk.com/u/30640322"
private const val AUTHOR_GITHUB = "https://github.com/lingbai-rong/PuddingPods"

/** 修改者 */
private const val MODIFIER_NAME = "ganshity"
private const val MODIFIER_COOLAPK = "http://www.coolapk.com/u/21149771"
private const val MODIFIER_GITHUB = "https://github.com/Shizuku-moe"

/**
 * 关于页：只保留必要信息。
 *
 * 原作者、修改者各占一行，行内并排「酷安」「GitHub」两个链接，点击拉起系统浏览器；
 * 最上方给出本修改版仓库地址。
 */
@Composable
fun AboutPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 12.dp,
            start = 12.dp,
            end = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card {
                BasicComponent(
                    title = stringResource(R.string.about_repo),
                    summary = FORK_REPO.removePrefix("https://"),
                    onClick = { openUrl(context, FORK_REPO) }
                )
                BasicComponent(
                    title = "st2upods v${BuildConfig.VERSION_NAME}",
                    summary = "MOONDROP Space Travel 2 Ultra"
                )
                CreditRow(
                    label = stringResource(R.string.about_author),
                    name = AUTHOR_NAME,
                    coolapk = AUTHOR_COOLAPK,
                    github = AUTHOR_GITHUB,
                )
                CreditRow(
                    label = stringResource(R.string.about_modifier),
                    name = MODIFIER_NAME,
                    coolapk = MODIFIER_COOLAPK,
                    github = MODIFIER_GITHUB,
                )
                BasicComponent(
                    title = stringResource(R.string.about_based_on),
                    summary = "OppoPods / HyperPods · GPL-3.0"
                )
            }
        }
    }
}

/** 一行「标签 + 名字 + 酷安 / GitHub 链接」，原作者与修改者共用。 */
@Composable
private fun CreditRow(
    label: String,
    name: String,
    coolapk: String,
    github: String,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 16.sp)
            Text(
                text = name,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
        LinkText("酷安") { openUrl(context, coolapk) }
        LinkText("GitHub") { openUrl(context, github) }
    }
}

@Composable
private fun LinkText(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 14.sp,
        color = MiuixTheme.colorScheme.primary,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

private fun openUrl(context: Context, url: String) {
    // AppLocale.Provider 会把 LocalContext 换成 createConfigurationContext 得到的
    // 非 Activity Context，此时必须带 NEW_TASK，否则抛异常并被静默吞掉。
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
}
