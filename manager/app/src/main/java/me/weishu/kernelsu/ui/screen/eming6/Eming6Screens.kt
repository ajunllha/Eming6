package me.weishu.kernelsu.ui.screen.eming6

import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import me.weishu.kernelsu.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.navigation3.Route

private val Bg = Color(0xFF000000)
private val CardBg = Color(0x3B111111)
private val CardBg2 = Color(0x3B1A0D0D)
private val Red = Color(0xFFFF2A2A)
private val RedDark = Color(0xFF8F1010)
private val White = Color(0xFFF5F5F5)
private val Gray = Color(0xFF9A9A9A)
private val Green = Color(0xFF4ADE80)

private suspend fun runRoot(cmd: String): String = withContext(Dispatchers.IO) {
    try {
        val r = Shell.cmd(cmd).exec()
        (r.out + r.err).joinToString("\n").ifBlank { "(无输出, exit=${r.code})" }
    } catch (e: Exception) {
        "执行失败: ${e.message}"
    }
}

@Composable
private fun BrandTitle(size: Int = 34) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text("慈浸", color = White, fontSize = size.sp, fontWeight = FontWeight.Bold)
        Text("寒", color = Red, fontSize = size.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Avatar(size: Dp = 84.dp) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(Color(0xFF1C1C1C))
            .border(2.dp, Red, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("慈", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Box(
            Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(8.dp)
                .clip(CircleShape).background(Red)
        )
    }
}

@Composable
private fun GridCard(title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        modifier = modifier.border(1.dp, Color(0xFF2A1111), RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(sub, color = Gray, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.size(width = 28.dp, height = 3.dp).background(Red, RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
fun Eming6Home(navigator: Navigator, bottomInnerPadding: Dp) {
    val pager = LocalMainPagerState.current
    var showFiles by remember { mutableStateOf(false) }
    val working = remember { runCatching { Natives.isManager }.getOrDefault(false) }
    val kernel = remember { System.getProperty("os.version") ?: "-" }
    if (showFiles) {
        Eming6FileManager(onBack = { showFiles = false })
        return
    }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.cijinhan_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 56.dp, bottom = bottomInnerPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(44.dp)
            Column(Modifier.padding(start = 12.dp)) {
BrandTitle(24)
                Text("ROOT MANAGER · 慈浸寒", color = Gray, fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg2),
            modifier = Modifier.fillMaxWidth().border(1.dp, RedDark, RoundedCornerShape(20.dp)),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(if (working) "🛡 工作中" else "🛡 未激活", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (working) "ROOT 已激活 · 权限最高" else "ROOT 未激活 · 请刷入对应 KMI 模块后重启",
                    color = Gray, fontSize = 13.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text("Kernel  $kernel", color = Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Text("● SU ${runCatching { Natives.version }.getOrDefault(0)}", color = Green, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GridCard("终端", "执行 Shell 命令", Modifier.weight(1f)) { pager.animateToPage(1) }
            GridCard("文件管理", "浏览系统目录", Modifier.weight(1f)) { showFiles = true }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GridCard("模块", "模块管理", Modifier.weight(1f)) { pager.animateToPage(2) }
            GridCard("日志", "查看运行记录", Modifier.weight(1f)) { navigator.push(Route.Sulog) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GridCard("安装 / 刷入", "刷入模块或修补镜像", Modifier.weight(1f)) { navigator.push(Route.Install) }
            GridCard("超级用户", "应用 Root 授权", Modifier.weight(1f)) { pager.animateToPage(1) }
        }
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("系统信息", color = White, fontWeight = FontWeight.Bold)
                InfoRow("设备", "${Build.MANUFACTURER} ${Build.MODEL}")
                InfoRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                InfoRow("架构", Build.SUPPORTED_ABIS.firstOrNull() ?: "-")
                InfoRow("包名", "com.cijinhan.yuwvwuw5")
            }
        }
    }
    }
}

@Composable
private fun InfoRow(k: String, v: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(k, color = Gray, fontSize = 13.sp)
        Text(v, color = White, fontSize = 13.sp)
    }
}

@Composable
fun Eming6FileManager(onBack: () -> Unit) {
    var path by remember { mutableStateOf("/data/adb") }
    var out by remember { mutableStateOf("点刷新列出目录（root）") }
    val scope = rememberCoroutineScope()
    fun refresh() {
        scope.launch { out = runRoot("ls -la '$path' 2>&1 | head -n 200") }
    }
    LaunchedEffect(Unit) { refresh() }
    Column(Modifier.fillMaxSize().background(Bg).padding(18.dp)) {
        Spacer(Modifier.height(36.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = White, fontSize = 28.sp, modifier = Modifier.clickable { onBack() }.padding(end = 12.dp))
            Text("文件管理", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = path, onValueChange = { path = it }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = White, unfocusedTextColor = White,
                focusedBorderColor = Red, unfocusedBorderColor = Color(0xFF333333),
            ),
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { refresh() }, shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedDark),
        ) { Text("刷新", color = White) }
        Spacer(Modifier.height(12.dp))
        Text(
            out, color = Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        )
    }
}

/** 终端页：上方切换 终端 / 超级用户，超级用户核心功能保留。 */
@Composable
fun Eming6TerminalPage(bottomInnerPadding: Dp, superUserContent: @Composable () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.cijinhan_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(48.dp))
        Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for ((i, label) in listOf("终端", "超级用户").withIndex()) {
                Box(
                    Modifier.clip(RoundedCornerShape(18.dp))
                        .background(if (tab == i) RedDark else CardBg)
                        .clickable { tab = i }
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                ) { Text(label, color = White, fontWeight = FontWeight.Bold) }
            }
        }
        if (tab == 0) Eming6Terminal(bottomInnerPadding) else Box(Modifier.fillMaxSize()) { superUserContent() }
    }
    }
}

@Composable
private fun Eming6Terminal(bottomInnerPadding: Dp) {
    var path by remember { mutableStateOf("/sdcard") }
    var entries by remember { mutableStateOf<List<String>>(emptyList()) }
    var out by remember { mutableStateOf("点文件后选择读取或执行，选执行再弹输入框") }
    var menuFile by remember { mutableStateOf<String?>(null) }
    var execFile by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun refresh() {
        scope.launch {
            val r = runRoot("ls -1ap '$path' 2>&1 | head -n 300")
            entries = r.lines().filter { it.isNotBlank() && it != "./" }
        }
    }
    fun exec(cmd: String) {
        if (cmd.isBlank()) return
        scope.launch { out = "$ " + cmd + "\n" + runRoot(cmd) }
    }
    LaunchedEffect(path) { refresh() }
    menuFile?.let { full ->
        AlertDialog(
            onDismissRequest = { menuFile = null },
            title = { Text(full.substringAfterLast('/')) },
            text = { Text(full) },
            confirmButton = {
                TextButton(onClick = { menuFile = null; input = ""; execFile = full }) { Text("执行") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        menuFile = null
                        scope.launch { out = runRoot("cat '" + full + "' 2>&1 | head -n 200") }
                    }) { Text("读取") }
                    TextButton(onClick = { menuFile = null }) { Text("取消") }
                }
            },
        )
    }
    execFile?.let { full ->
        AlertDialog(
            onDismissRequest = { execFile = null },
            title = { Text("执行 " + full.substringAfterLast('/')) },
            text = {
                OutlinedTextField(
                    value = input, onValueChange = { input = it }, singleLine = true,
                    placeholder = { Text("输入参数，可留空") }, modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    execFile = null
                    val base = if (full.endsWith(".sh")) "sh '" + full + "'" else "'" + full + "'"
                    exec(if (input.isBlank()) base else base + " " + input)
                    input = ""
                }) { Text("执行") }
            },
            dismissButton = { TextButton(onClick = { execFile = null }) { Text("取消") } },
        )
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(14.dp))
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(path, color = White, fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                TextButton(onClick = { path = path.substringBeforeLast('/', "/").ifBlank { "/" } }) { Text("上级", color = White) }
                TextButton(onClick = { refresh() }) { Text("刷新", color = White) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg), modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(8.dp)) {
                for (name in entries) {
                    val isDir = name.endsWith("/")
                    Text(
                        (if (isDir) "📁 " else "📄 ") + name,
                        color = if (name.endsWith(".sh")) Green else White,
                        fontSize = 14.sp, fontFamily = FontFamily.Monospace,
                        modifier = Modifier.fillMaxWidth().clickable {
                            val full = if (path == "/") "/" + name.trimEnd('/') else path + "/" + name.trimEnd('/')
                            if (isDir) path = full else menuFile = full
                        }.padding(vertical = 7.dp, horizontal = 8.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg), modifier = Modifier.fillMaxWidth().height(150.dp).padding(bottom = 4.dp)) {
            Text(out, color = Green, fontSize = 12.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp))
        }
        Spacer(Modifier.height(bottomInnerPadding + 16.dp))
    }
}
