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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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
    var rebootMenu by remember { mutableStateOf(false) }
    var rebootConfirm by remember { mutableStateOf<Pair<String,String>?>(null) }
    val homeScope = rememberCoroutineScope()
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
            Spacer(Modifier.weight(1f))
            Box {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(CardBg)
                        .border(1.dp, RedDark, CircleShape).clickable { rebootMenu = true },
                    contentAlignment = Alignment.Center,
                ) { Text("⏻", color = White, fontSize = 20.sp) }
                DropdownMenu(expanded = rebootMenu, onDismissRequest = { rebootMenu = false }) {
                    for ((label, cmd) in listOf(
                        "重启" to "svc power reboot || reboot",
                        "软重启" to "killall zygote64 zygote 2>/dev/null; setprop ctl.restart zygote",
                        "Recovery" to "reboot recovery",
                        "Fastboot" to "reboot bootloader",
                        "关机" to "svc power shutdown || reboot -p",
                    )) {
                        DropdownMenuItem(text = { Text(label) }, onClick = { rebootMenu = false; rebootConfirm = label to cmd })
                    }
                }
            }
        }
        rebootConfirm?.let { (label, cmd) ->
            AlertDialog(
                onDismissRequest = { rebootConfirm = null },
                title = { Text(label) }, text = { Text("确定要$label 吗？") },
                confirmButton = { TextButton(onClick = { rebootConfirm = null; homeScope.launch { runRoot(cmd) } }) { Text("确定") } },
                dismissButton = { TextButton(onClick = { rebootConfirm = null }) { Text("取消") } },
            )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Eming6Terminal(bottomInnerPadding: Dp) {
    var paths by remember { mutableStateOf(listOf("/sdcard", "/data/adb")) }
    var active by remember { mutableStateOf(0) }
    var entries by remember { mutableStateOf(listOf<List<String>>(emptyList(), emptyList())) }
    var out by remember { mutableStateOf("点文件选择执行，再弹输入框；长按更多") }
    var menuFile by remember { mutableStateOf<String?>(null) }
    var execFile by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var sortAsc by remember { mutableStateOf(true) }
    var newName by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun refreshPane(i: Int) {
        scope.launch {
            val r = runRoot("ls -1ap '" + paths[i] + "' 2>&1 | head -n 300")
            val list = r.lines().filter { it.isNotBlank() && it != "./" }
                .let { if (sortAsc) it.sorted() else it.sortedDescending() }
            entries = entries.toMutableList().also { it[i] = list }
        }
    }
    fun refreshAll() { refreshPane(0); refreshPane(1) }
    fun setPath(i: Int, p: String) { paths = paths.toMutableList().also { it[i] = p }; active = i }
    fun exec(cmd: String) { if (cmd.isNotBlank()) scope.launch { out = "$ " + cmd + "\n" + runRoot(cmd) } }
    LaunchedEffect(paths, sortAsc) { refreshAll() }
    menuFile?.let { full ->
        AlertDialog(
            onDismissRequest = { menuFile = null },
            title = { Text(full.substringAfterLast('/')) }, text = { Text(full) },
            confirmButton = { TextButton(onClick = { menuFile = null; input = ""; execFile = full }) { Text("执行") } },
            dismissButton = {
                Row {
                    TextButton(onClick = { menuFile = null; scope.launch { out = runRoot("cat '" + full + "' 2>&1 | head -n 200") } }) { Text("读取") }
                    TextButton(onClick = { menuFile = null; out = full }) { Text("复制路径") }
                    TextButton(onClick = { menuFile = null }) { Text("取消") }
                }
            },
        )
    }
    execFile?.let { full ->
        AlertDialog(
            onDismissRequest = { execFile = null },
            title = { Text("执行 " + full.substringAfterLast('/')) },
            text = { OutlinedTextField(value = input, onValueChange = { input = it }, singleLine = true, placeholder = { Text("输入参数，可留空") }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    execFile = null
                    val base = if (full.endsWith(".sh")) "sh '" + full + "'" else "'" + full + "'"
                    exec(if (input.isBlank()) base else base + " " + input); input = ""
                }) { Text("执行") }
            },
            dismissButton = { TextButton(onClick = { execFile = null }) { Text("取消") } },
        )
    }
    if (showSearch) {
        AlertDialog(
            onDismissRequest = { showSearch = false }, title = { Text("搜索") },
            text = { OutlinedTextField(value = search, onValueChange = { search = it }, singleLine = true, placeholder = { Text("文件名关键词") }) },
            confirmButton = { TextButton(onClick = { showSearch = false }) { Text("确定") } },
            dismissButton = { TextButton(onClick = { search = ""; showSearch = false }) { Text("清除") } },
        )
    }
    newName?.let { kind ->
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { newName = null }, title = { Text("新建" + kind) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, placeholder = { Text("名称") }) },
            confirmButton = {
                TextButton(onClick = {
                    val full = paths[active] + "/" + name
                    exec(if (kind == "文件夹") "mkdir -p '" + full + "'" else "touch '" + full + "'")
                    newName = null; refreshAll()
                }) { Text("创建") }
            },
            dismissButton = { TextButton(onClick = { newName = null }) { Text("取消") } },
        )
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
        Spacer(Modifier.height(10.dp))
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0..1) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    modifier = Modifier.weight(1f).fillMaxSize()
                        .border(if (active == i) 1.dp else 0.dp, if (active == i) Red else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { active = i },
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Text(paths[i], color = White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            Text("📁 ../", color = Gray, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable {
                                setPath(i, paths[i].substringBeforeLast('/', "/").ifBlank { "/" })
                            }.padding(vertical = 6.dp, horizontal = 4.dp))
                            for (name in entries[i].filter { search.isBlank() || it.contains(search, true) }) {
                                val isDir = name.endsWith("/")
                                Text(
                                    (if (isDir) "📁 " else if (name.endsWith(".sh")) "📜 " else "📄 ") + name,
                                    color = if (name.endsWith(".sh")) Green else White,
                                    fontSize = 12.sp, fontFamily = FontFamily.Monospace, maxLines = 1,
                                    modifier = Modifier.fillMaxWidth().combinedClickable(
                                        onClick = {
                                            val full = if (paths[i] == "/") "/" + name.trimEnd('/') else paths[i] + "/" + name.trimEnd('/')
                                            if (isDir) setPath(i, full) else { active = i; menuFile = full }
                                        },
                                        onLongClick = {
                                            val full = if (paths[i] == "/") "/" + name.trimEnd('/') else paths[i] + "/" + name.trimEnd('/')
                                            active = i; if (!isDir) menuFile = full
                                        },
                                    ).padding(vertical = 6.dp, horizontal = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardBg), modifier = Modifier.fillMaxWidth().height(110.dp)) {
            Text(out, color = Green, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.verticalScroll(rememberScrollState()).padding(10.dp))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceAround) {
            TextButton(onClick = { newName = "文件" }) { Text("新建", color = White) }
            TextButton(onClick = { sortAsc = !sortAsc }) { Text("排序", color = White) }
            TextButton(onClick = { showSearch = true }) { Text("搜索", color = White) }
            TextButton(onClick = { refreshAll() }) { Text("刷新", color = White) }
        }
        Spacer(Modifier.height(bottomInnerPadding + 8.dp))
    }
}
