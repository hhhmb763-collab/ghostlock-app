package org.lsposed.lsprivilege.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.lsposed.lsprivilege.BuildConfig
import org.lsposed.lsprivilege.data.GithubSupport
import org.lsposed.lsprivilege.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())
    val listState = rememberLazyListState()
    val heroHeight = 300.dp
    val heroHeightPx = with(LocalDensity.current) { heroHeight.toPx() }
    val scrollProgress = remember(listState, heroHeightPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / heroHeightPx).coerceIn(0f, 1f)
        }
    }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = stringResource(R.string.about),
                titleColor = MiuixTheme.colorScheme.onSurface.copy(
                    alpha = ((scrollProgress.value - 0.35f) / 0.65f).coerceIn(0f, 1f),
                ),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = MiuixIcons.Back,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = pageContentPadding(
                paddingValues, top = 0.dp, bottom = 0.dp, horizontalMin = 0.dp,
            ),
        ) {
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier.graphicsLayer {
                            alpha = (1f - scrollProgress.value * 1.4f).coerceIn(0f, 1f)
                            translationY = scrollProgress.value * heroHeightPx * 0.18f
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Card(
                            modifier = Modifier.size(88.dp),
                            cornerRadius = 24.dp,
                            insideMargin = PaddingValues(0.dp),
                            colors = CardDefaults.defaultColors(
                                color = colorResource(R.color.launcher_icon_background),
                            ),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    modifier = Modifier.requiredSize(132.dp),
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            modifier = Modifier.padding(top = 12.dp),
                            fontSize = 35.sp,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            modifier = Modifier.padding(top = 4.dp),
                            fontSize = 14.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
            }

            item(key = "github-title") {
                SmallTitle(text = "更新与日志上传")
            }
            item(key = "github") {
                GithubSection()
            }

            item(key = "project-title") {
                SmallTitle(text = stringResource(R.string.about_project))
            }
            item(key = "source") {
                AboutLink(
                    title = stringResource(R.string.about_source_code),
                    summary = "github.com/LSPosed/LSPrivilege",
                    onClick = { uriHandler.openUri("https://github.com/LSPosed/LSPrivilege") },
                )
            }
            item(key = "origins-title") {
                SmallTitle(text = stringResource(R.string.about_origins))
            }
            item(key = "cybermeowfia") {
                AboutLink("CyberMeowfia", "github.com/NebuSec/CyberMeowfia") {
                    uriHandler.openUri("https://github.com/NebuSec/CyberMeowfia")
                }
            }
            item(key = "ghostlock-oneplus") {
                AboutLink("ghostlock-oneplus", "github.com/JoinChang/ghostlock-oneplus") {
                    uriHandler.openUri("https://github.com/JoinChang/ghostlock-oneplus")
                }
            }
            item(key = "popsicle") {
                AboutLink("CVE-2026-43499-popsicle", "github.com/x-spy/CVE-2026-43499-popsicle") {
                    uriHandler.openUri("https://github.com/x-spy/CVE-2026-43499-popsicle")
                }
            }

            item(key = "licenses-title") {
                SmallTitle(text = stringResource(R.string.about_open_source))
            }
            item(key = "license") {
                AboutLink("Apache License 2.0", "github.com/LSPosed/LSPrivilege/LICENSE") {
                    uriHandler.openUri("https://github.com/LSPosed/LSPrivilege/blob/main/LICENSE")
                }
            }
            item(key = "miuix") {
                AboutLink("miuix", "github.com/compose-miuix-ui/miuix") {
                    uriHandler.openUri("https://github.com/compose-miuix-ui/miuix")
                }
            }
            item(key = "shizuku") {
                AboutLink("Shizuku", "github.com/RikkaApps/Shizuku") {
                    uriHandler.openUri("https://github.com/RikkaApps/Shizuku")
                }
            }
            item(key = "config") {
                AboutLink("Typesafe Config", "github.com/lightbend/config") {
                    uriHandler.openUri("https://github.com/lightbend/config")
                }
            }
            item(key = "compress") {
                AboutLink("Apache Commons Compress", "commons.apache.org/proper/commons-compress") {
                    uriHandler.openUri("https://commons.apache.org/proper/commons-compress/")
                }
            }
            item(key = "copyright") {
                Text(
                    text = stringResource(R.string.opensource_info),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 16.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            item(key = "bottom-space") {
                Spacer(
                    Modifier
                        .height(24.dp)
                        .navigationBarsPadding()
                )
            }
        }
    }
}

@Composable
private fun AboutLink(title: String, summary: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
    ) {
        ArrowPreference(title = title, summary = summary, onClick = onClick)
    }
}


@Composable
private fun GithubSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("当前版本 v${BuildConfig.VERSION_NAME}") }
    var update by remember { mutableStateOf<GithubSupport.ReleaseInfo?>(null) }
    var busy by remember { mutableStateOf(false) }
    var autoUpload by remember { mutableStateOf(GithubSupport.autoUpload(context)) }
    var token by remember { mutableStateOf(GithubSupport.token(context)) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    ) {
        Column {
            ArrowPreference(
                title = "检测更新",
                summary = status,
                onClick = {
                    if (busy) return@ArrowPreference
                    busy = true
                    status = "正在检测..."
                    scope.launch {
                        val latest = withContext(Dispatchers.IO) { GithubSupport.latestRelease() }
                        busy = false
                        when {
                            latest == null -> status = "检测失败，请检查网络"
                            GithubSupport.isNewer(latest.tag, BuildConfig.VERSION_NAME) -> {
                                update = latest
                                status = "发现新版本 ${latest.tag}，点下方按钮下载安装"
                            }
                            else -> status = "已是最新版本 ${latest.tag}"
                        }
                    }
                },
            )
            update?.let { info ->
                TextButton(
                    text = if (busy) "下载中..." else "下载并安装 ${info.tag}",
                    onClick = {
                        if (busy || info.apkUrl.isEmpty()) return@TextButton
                        busy = true
                        scope.launch {
                            val file = withContext(Dispatchers.IO) {
                                GithubSupport.downloadApk(context, info.apkUrl, info.tag)
                            }
                            busy = false
                            if (file != null) {
                                GithubSupport.installApk(context, file)
                            } else {
                                Toast.makeText(context, "下载失败", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            SwitchPreference(
                checked = autoUpload,
                onCheckedChange = {
                    autoUpload = it
                    GithubSupport.setAutoUpload(context, it)
                },
                title = "报错日志自动上传 GitHub",
                summary = "提权失败后自动创建 Issue（需下方 Token）",
            )
            TextField(
                value = token,
                onValueChange = {
                    token = it
                    GithubSupport.setToken(context, it)
                },
                label = "GitHub Token（Issues 写入权限）",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Text(
                text = "Token 在 GitHub Settings → Developer settings → Fine-grained tokens 创建，" +
                    "只授权本仓库 Issues 读写，粘贴到这里即可，之后报错会自动上传不用复制。",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}
