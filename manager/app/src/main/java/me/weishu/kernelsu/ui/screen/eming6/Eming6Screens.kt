package me.weishu.kernelsu.ui.screen.eming6

import android.content.Context
import android.os.Build
import android.os.StatFs
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.selection.SelectionContainer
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

private suspend fun runRoot(cmd: String): String = runRootWithCode(cmd).first

private suspend fun runRootWithCode(cmd: String): Pair<String, Int> = withContext(Dispatchers.IO) {
    try {
        val r = Shell.cmd(cmd).exec()
        (r.out + r.err).joinToString("\n") to r.code
    } catch (e: Exception) {
        "执行失败: ${e.message}" to -1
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

/** 终端页：MT 管理器式双栏文件列表（白底），汉堡菜单可切超级用户。 */
@Composable
fun Eming6TerminalPage(bottomInnerPadding: Dp, superUserContent: @Composable () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    if (tab == 0) {
        Eming6Terminal(bottomInnerPadding, onOpenSuperUser = { tab = 1 })
    } else {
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
                Box(Modifier.fillMaxSize()) { superUserContent() }
            }
        }
    }
}

private data class MtEntry(val name: String, val isDir: Boolean, val size: Long, val mtime: Long)

private fun mtSize(size: Long): String = when {
    size < 1024 -> "${size}B"
    size < 1024 * 1024 -> String.format(Locale.US, "%.1fK", size / 1024.0)
    size < 1024L * 1024 * 1024 -> String.format(Locale.US, "%.2fM", size / 1048576.0)
    else -> String.format(Locale.US, "%.2fG", size / 1073741824.0)
}

private fun mtDate(mtimeSec: Long): String =
    if (mtimeSec <= 0) "" else SimpleDateFormat("yy-MM-dd HH:mm", Locale.US).format(Date(mtimeSec * 1000))

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Eming6Terminal(bottomInnerPadding: Dp, onOpenSuperUser: () -> Unit) {
    var roots by remember { mutableStateOf(listOf("/sdcard", "/data/adb")) }
    var paths by remember { mutableStateOf(listOf("/sdcard", "/data/adb")) }
    var active by remember { mutableStateOf(0) }
    var entries by remember { mutableStateOf(listOf<List<MtEntry>>(emptyList(), emptyList())) }
    var backStacks by remember { mutableStateOf(listOf<List<String>>(emptyList(), emptyList())) }
    var fwdStacks by remember { mutableStateOf(listOf<List<String>>(emptyList(), emptyList())) }
    var menuFile by remember { mutableStateOf<String?>(null) }
    var showLog by remember { mutableStateOf(false) }
    var logTitle by remember { mutableStateOf("") }
    var logText by remember { mutableStateOf("") }
    var logInput by remember { mutableStateOf("") }
    var logRunning by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    var showNewFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var showMainMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun quoted(p: String) = "'" + p.replace("'", "'\\''") + "'"
    fun refreshPane(i: Int) {
        val path = paths[i]
        scope.launch {
            val cmd = "for f in " + quoted(path) + "/* " + quoted(path) + "/.[!.]*; do " +
                "[ -e \"\$f\" ] || continue; if [ -d \"\$f\" ]; then t=d; else t=f; fi; " +
                "stat -c \"\$t|%s|%Y|%n\" \"\$f\" 2>/dev/null; done"
            val r = runRoot(cmd)
            val list = r.lines().mapNotNull { line ->
                val parts = line.split("|", limit = 4)
                if (parts.size < 4) return@mapNotNull null
                val name = parts[3].substringAfterLast('/')
                if (name.isBlank() || name == "." || name == "..") return@mapNotNull null
                MtEntry(name, parts[0] == "d", parts[1].toLongOrNull() ?: 0L, parts[2].toLongOrNull() ?: 0L)
            }.sortedWith(compareByDescending<MtEntry> { it.isDir }.thenBy { it.name.lowercase() })
            entries = entries.toMutableList().also { it[i] = list }
        }
    }
    fun refreshAll() { refreshPane(0); refreshPane(1) }
    fun navigate(i: Int, p: String) {
        if (p == paths[i]) { active = i; return }
        backStacks = backStacks.toMutableList().also { it[i] = it[i] + paths[i] }
        fwdStacks = fwdStacks.toMutableList().also { it[i] = emptyList() }
        paths = paths.toMutableList().also { it[i] = p }
        active = i
    }
    fun goBack() {
        val i = active; val stack = backStacks[i]; if (stack.isEmpty()) return
        fwdStacks = fwdStacks.toMutableList().also { it[i] = it[i] + paths[i] }
        backStacks = backStacks.toMutableList().also { it[i] = stack.dropLast(1) }
        paths = paths.toMutableList().also { it[i] = stack.last() }
    }
    fun goForward() {
        val i = active; val stack = fwdStacks[i]; if (stack.isEmpty()) return
        backStacks = backStacks.toMutableList().also { it[i] = it[i] + paths[i] }
        fwdStacks = fwdStacks.toMutableList().also { it[i] = stack.dropLast(1) }
        paths = paths.toMutableList().also { it[i] = stack.last() }
    }
    fun goParent() {
        val i = active
        if (paths[i] == roots[i]) return
        val parent = paths[i].substringBeforeLast('/', roots[i])
        navigate(i, if (parent.startsWith(roots[i])) parent else roots[i])
    }
    fun execToLog(cmd: String) {
        if (cmd.isBlank() || logRunning) return
        logRunning = true
        logText += (if (logText.isBlank()) "" else "\n") + "$ " + cmd + "\n运行中…"
        scope.launch {
            val (out, code) = runRootWithCode(cmd)
            logText = logText.removeSuffix("运行中…") +
                (if (out.isBlank()) "(无输出)" else out) + "\n[退出码 " + code + "]"
            logRunning = false
            refreshAll()
        }
    }
    LaunchedEffect(paths) { refreshAll() }

    menuFile?.let { full ->
        AlertDialog(
            onDismissRequest = { menuFile = null },
            title = { Text(full.substringAfterLast('/')) }, text = { Text(full) },
            confirmButton = {
                TextButton(onClick = {
                    menuFile = null
                    logTitle = full.substringAfterLast('/')
                    logText = ""
                    logInput = ""
                    showLog = true
                    val base = if (full.endsWith(".sh")) "sh " + quoted(full) else quoted(full)
                    execToLog(base)
                }) { Text("执行") }
            },
            dismissButton = { TextButton(onClick = { menuFile = null }) { Text("取消") } },
        )
    }
    if (showLog) {
        AlertDialog(
            onDismissRequest = { showLog = false },
            title = { Text("日志 · " + logTitle) },
            text = {
                Column {
                    SelectionContainer {
                        Text(
                            logText.ifBlank { "运行中…" },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 360.dp)
                                .verticalScroll(rememberScrollState()),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = logInput,
                            onValueChange = { logInput = it },
                            singleLine = true,
                            placeholder = { Text("输入命令") },
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val cmd = logInput.trim()
                                logInput = ""
                                execToLog(cmd)
                            },
                            enabled = !logRunning && logInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = RedDark),
                        ) { Text(if (logRunning) "运行中" else "发送") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { clipboard.setText(AnnotatedString(logText)) }) { Text("复制日志") }
            },
            dismissButton = { TextButton(onClick = { showLog = false }) { Text("关闭") } },
        )
    }
    if (showNewFolder) {
        AlertDialog(
            onDismissRequest = { showNewFolder = false },
            title = { Text("新建文件夹") },
            text = { OutlinedTextField(value = newFolderName, onValueChange = { newFolderName = it }, singleLine = true, placeholder = { Text("文件夹名") }, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    val name = newFolderName.trim().replace("/", "").replace("'", "")
                    showNewFolder = false; newFolderName = ""
                    if (name.isNotBlank()) scope.launch {
                        runRoot("mkdir -p " + quoted(paths[active] + "/" + name))
                        refreshPane(active)
                    }
                }) { Text("新建") }
            },
            dismissButton = { TextButton(onClick = { showNewFolder = false }) { Text("取消") } },
        )
    }

    val activeEntries = entries[active]
    val folderCount = activeEntries.count { it.isDir }
    val fileCount = activeEntries.count { !it.isDir }
    val storage = remember {
        runCatching {
            val fs = StatFs("/sdcard")
            val total = fs.totalBytes; val used = total - fs.availableBytes
            String.format(Locale.US, "%.2fG/%.2fG", used / 1073741824.0, total / 1073741824.0)
        }.getOrDefault("")
    }
    val displayPath = (paths[active] + "/").let { if (it.length > 32) "…" + it.takeLast(31) else it }

    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.cijinhan_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color(0x33000000)))
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(36.dp))
        // 顶部深色路径栏
        Row(
            Modifier.fillMaxWidth().background(Color(0xCC212121)).padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                IconButton(onClick = { showMainMenu = true }) {
                    Icon(Icons.Filled.Menu, "菜单", tint = Color.White)
                }
                DropdownMenu(expanded = showMainMenu, onDismissRequest = { showMainMenu = false }) {
                    DropdownMenuItem(text = { Text("超级用户") }, onClick = { showMainMenu = false; onOpenSuperUser() })
                    DropdownMenuItem(text = { Text("刷新") }, onClick = { showMainMenu = false; refreshAll() })
                }
            }
            Column(Modifier.weight(1f)) {
                Text(displayPath, color = Color.White, fontSize = 19.sp, maxLines = 1)
                Text(
                    "文件夹: $folderCount  文件: $fileCount  储存: $storage",
                    color = Color(0xFFCCCCCC), fontSize = 12.sp, maxLines = 1,
                )
            }
            Box {
                IconButton(onClick = { showMoreMenu = true }) {
                    Icon(Icons.Filled.MoreVert, "更多", tint = Color.White)
                }
                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                    DropdownMenuItem(text = { Text("刷新") }, onClick = { showMoreMenu = false; refreshAll() })
                    DropdownMenuItem(text = { Text("回到根目录") }, onClick = { showMoreMenu = false; navigate(active, roots[active]) })
                }
            }
        }
        // 双栏白底文件列表
        Row(Modifier.weight(1f).fillMaxWidth()) {
            for (i in 0..1) {
                if (i == 1) Box(Modifier.width(1.dp).fillMaxSize().background(Color(0xFFDDDDDD)))
                Column(
                    Modifier.weight(1f).fillMaxSize()
                        .background(if (active == i) Color(0xB8FFFFFF) else Color(0x99FFFFFF))
                        .clickable { active = i }
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (paths[i] != roots[i]) {
                        MtRow("..", true, "", onClick = { active = i; goParent() })
                    }
                    for (e in entries[i]) {
                        val full = paths[i] + "/" + e.name
                        MtRow(
                            name = e.name,
                            isDir = e.isDir,
                            sub = mtDate(e.mtime) + if (e.isDir) "" else "  " + mtSize(e.size),
                            onClick = {
                                active = i
                                if (e.isDir) navigate(i, full) else menuFile = full
                            },
                        )
                    }
                }
            }
        }
        // 底部工具栏
        Row(
            Modifier.fillMaxWidth().background(Color(0xB8FFFFFF))
                .padding(bottom = bottomInnerPadding, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { goBack() }, enabled = backStacks[active].isNotEmpty()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "后退", tint = if (backStacks[active].isNotEmpty()) Color(0xFF333333) else Color(0xFFCCCCCC))
            }
            IconButton(onClick = { goForward() }, enabled = fwdStacks[active].isNotEmpty()) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "前进", tint = if (fwdStacks[active].isNotEmpty()) Color(0xFF333333) else Color(0xFFCCCCCC))
            }
            IconButton(onClick = { newFolderName = ""; showNewFolder = true }) {
                Icon(Icons.Filled.Add, "新建文件夹", tint = Color(0xFF333333))
            }
            IconButton(onClick = {
                roots = listOf(roots[1], roots[0])
                paths = listOf(paths[1], paths[0])
                entries = listOf(entries[1], entries[0])
                backStacks = listOf(backStacks[1], backStacks[0])
                fwdStacks = listOf(fwdStacks[1], fwdStacks[0])
            }) {
                Icon(Icons.Filled.SwapHoriz, "交换双栏", tint = Color(0xFF333333))
            }
            IconButton(onClick = { goParent() }) {
                Icon(Icons.Filled.ArrowUpward, "上级目录", tint = Color(0xFF333333))
            }
        }
    }
    }
}

@Composable
private fun MtRow(name: String, isDir: Boolean, sub: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(9.dp))
                .background(if (isDir) Color(0xFF2B2B2B) else Color(0xFF607D8B)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (isDir) Icons.Filled.Folder else Icons.Filled.Description,
                null, tint = Color.White, modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = Color(0xFF222222), fontSize = 15.sp, maxLines = 2)
            if (sub.isNotBlank()) Text(sub, color = Color(0xFF888888), fontSize = 11.sp, maxLines = 1)
        }
    }
}
