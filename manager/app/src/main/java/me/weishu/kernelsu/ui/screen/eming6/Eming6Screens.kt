package me.weishu.kernelsu.ui.screen.eming6

import android.content.Context
import android.os.Build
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
private val CardBg = Color(0xFF111111)
private val CardBg2 = Color(0xFF1A0D0D)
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
        Text("惡名", color = White, fontSize = size.sp, fontWeight = FontWeight.Bold)
        Text("6", color = Red, fontSize = (size + 6).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Avatar(size: Dp = 84.dp) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(Color(0xFF1C1C1C))
            .border(2.dp, Red, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("惡", color = White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Box(
            Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(8.dp)
                .clip(CircleShape).background(Red)
        )
    }
}

/** 卡密验证页：仅 UI / 本地演示，可跳过，不锁死管理器。 */
@Composable
fun Eming6CardKeyGate(onPass: () -> Unit) {
    val context = LocalContext.current
    var key by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(Bg).padding(24.dp), contentAlignment = Alignment.Center) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF331111), RoundedCornerShape(24.dp)),
        ) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Avatar()
                Spacer(Modifier.height(16.dp))
                BrandTitle()
                Text("CARD KEY VERIFICATION", color = Gray, fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    placeholder = { Text("EM6-8888", color = Gray) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White, unfocusedTextColor = White,
                        focusedBorderColor = Red, unfocusedBorderColor = Color(0xFF333333),
                        focusedContainerColor = Color(0xFF0A0A0A),
                        unfocusedContainerColor = Color(0xFF0A0A0A),
                    ),
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (key.isBlank()) {
                            status = "请输入卡密，或点跳过"
                        } else {
                            status = "✓ 验证通过（本地演示）"
                            context.getSharedPreferences("eming6", Context.MODE_PRIVATE)
                                .edit().putBoolean("gate_passed", true).apply()
                            scope.launch { delay(500); onPass() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                ) { Text("验  证", color = White, fontSize = 16.sp) }
                if (status.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(status, color = if (status.startsWith("✓")) Red else Gray, fontSize = 13.sp)
                }
                TextButton(onClick = onPass) { Text("跳过", color = Gray) }
                Text("v6 · SECURE · AMOLED", color = Color(0xFF555555), fontSize = 10.sp)
            }
        }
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
    Column(
        Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 56.dp, bottom = bottomInnerPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(44.dp)
            Column(Modifier.padding(start = 12.dp)) {
                Row {
                    Text("sb", color = White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(".", color = Red, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text("ROOT MANAGER · 惡名6", color = Gray, fontSize = 10.sp, letterSpacing = 2.sp)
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
                InfoRow("包名", "com.eming6.c5uya83k")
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
    Column(Modifier.fillMaxSize().background(Bg)) {
        Spacer(Modifier.height(48.dp))
        Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("终端", "超级用户").forEachIndexed { i, label ->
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

@Composable
private fun Eming6Terminal(bottomInnerPadding: Dp) {
    var input by remember { mutableStateOf("") }
    var out by remember {
        mutableStateOf("root@sb:~# uname -r\n${System.getProperty("os.version")}\nroot@sb:~# ")
    }
    val scope = rememberCoroutineScope()
    fun exec(cmd: String) {
        if (cmd.isBlank()) return
        out += "$cmd\n"
        scope.launch {
            val r = runRoot(cmd)
            out += "$r\nroot@sb:~# "
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(14.dp))
        Text(
            out, color = Green, fontSize = 13.sp, fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("软重启" to "setprop ctl.restart zygote", "重启" to "svc power reboot", "SELinux 状态" to "getenforce")
                .forEach { (label, cmd) ->
                    Box(
                        Modifier.clip(RoundedCornerShape(16.dp)).background(CardBg)
                            .border(1.dp, Color(0xFF332222), RoundedCornerShape(16.dp))
                            .clickable { exec(cmd) }.padding(horizontal = 12.dp, vertical = 7.dp),
                    ) { Text(label, color = White, fontSize = 12.sp) }
                }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.padding(bottom = bottomInnerPadding + 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it }, singleLine = true,
                placeholder = { Text("# 输入命令…", color = Gray) },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White, unfocusedTextColor = White,
                    focusedBorderColor = Red, unfocusedBorderColor = Color(0xFF333333),
                    focusedContainerColor = CardBg, unfocusedContainerColor = CardBg,
                ),
            )
            Spacer(Modifier.size(10.dp))
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(Red)
                    .clickable { exec(input); input = "" },
                contentAlignment = Alignment.Center,
            ) { Text("➤", color = White, fontSize = 18.sp) }
        }
    }
}
