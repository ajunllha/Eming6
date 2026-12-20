package me.weishu.kernelsu.ui.screen.settings

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topjohnwu.superuser.Shell
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun deployListener(context: Context, enable: Boolean, hide: Boolean, prefs: android.content.SharedPreferences? = null) {
    val names = listOf("watch.sh", "xh_guard.sh", "xh_hide.sh", "cijinhan-watch.sh")
    val dir = File(context.cacheDir, "cijinhan").apply { mkdirs() }
    names.forEach { name ->
        context.assets.open("cijinhan/$name").use { input ->
            File(dir, name).outputStream().use { input.copyTo(it) }
        }
    }
    val apk = context.applicationInfo.sourceDir
    val hideCmd = if (hide) "touch /data/adb/cijinhan/hide_enabled" else "rm -f /data/adb/cijinhan/hide_enabled"
    val startCmd = if (enable) {
        "cp '$apk' /data/adb/cijinhan/self.apk; " +
            "printf '#!/system/bin/sh\\nsh /data/adb/cijinhan/cijinhan-watch.sh &\\n' > /data/adb/service.d/cijinhan.sh; " +
            "chmod 755 /data/adb/service.d/cijinhan.sh; " +
            "setsid sh /data/adb/cijinhan/watch.sh >/dev/null 2>&1 < /dev/null &"
    } else {
        "rm -f /data/adb/service.d/cijinhan.sh; pkill -f cijinhan/watch.sh; pkill -f cijinhan/xh_guard.sh; true"
    }
    val key = prefs?.getString("key", "voldown") ?: "voldown"
    val mode = prefs?.getString("mode", "click") ?: "click"
    val count = prefs?.getInt("count", 3) ?: 3
    val longMs = (prefs?.getInt("longSec", 2) ?: 2) * 1000
    val delay = prefs?.getInt("delaySec", 0) ?: 0
    val action = prefs?.getString("action", "reinstall") ?: "reinstall"
    val contact = (prefs?.getString("contact", "") ?: "").replace("'", "")
    val conf = "target=com.cijinhan.yuwvwuw5\nkey=$key\nmode=$mode\ncount=$count\nlong=$longMs\ndelay=$delay\naction=$action\ncontact=$contact\n"
    Shell.cmd(
        "mkdir -p /data/adb/cijinhan /data/adb/service.d",
        "printf '%s' '$conf' > /data/adb/cijinhan/stealth.conf",
        "cp ${dir.absolutePath}/*.sh /data/adb/cijinhan/; chmod 755 /data/adb/cijinhan/*.sh",
        hideCmd,
        startCmd,
    ).exec()
}

@Composable
fun CijinhanListenerSection(onOpen: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("cijinhan_listener", Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }
    val scope = rememberCoroutineScope()
    fun apply() {
        prefs.edit().putBoolean("enabled", enabled).apply()
        scope.launch { withContext(Dispatchers.IO) { runCatching { deployListener(context, enabled, prefs.getBoolean("hide", false), prefs) } } }
    }
    // 与检查更新同卡片样式
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp)).background(Color(0xFF4A1F24))
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(Modifier.fillMaxWidth().clickable { onOpen() }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("慈浸寒监听", color = Color(0xFFF5F5F5), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("音量键触发卸载并装回自己，点进去设置选项", color = Color(0xFFC9A7AB), fontSize = 13.sp)
            }
            Text("›", color = Color(0xFFC9A7AB), fontSize = 24.sp)
            Spacer(Modifier.padding(horizontal = 6.dp))
            Switch(checked = enabled, onCheckedChange = { enabled = it; apply() })
        }
    }
}

@Composable
private fun ChipRow(label: String, options: List<Pair<String, String>>, current: String, onPick: (String) -> Unit) {
    Text(label, color = Color(0xFFF5F5F5), fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        for ((v, t) in options) {
            Box(
                Modifier.clip(RoundedCornerShape(16.dp))
                    .background(if (current == v) Color(0xFF8F1010) else Color(0xFF333333))
                    .clickable { onPick(v) }.padding(horizontal = 14.dp, vertical = 8.dp),
            ) { Text(t, color = Color.White, fontSize = 13.sp) }
        }
    }
}

@Composable
fun CijinhanListenerOptionsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("cijinhan_listener", Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }
    var hide by remember { mutableStateOf(prefs.getBoolean("hide", false)) }
    var key by remember { mutableStateOf(prefs.getString("key", "voldown") ?: "voldown") }
    var mode by remember { mutableStateOf(prefs.getString("mode", "click") ?: "click") }
    var count by remember { mutableStateOf(prefs.getInt("count", 3)) }
    var longSec by remember { mutableStateOf(prefs.getInt("longSec", 2)) }
    var delaySec by remember { mutableStateOf(prefs.getInt("delaySec", 0)) }
    var action by remember { mutableStateOf(prefs.getString("action", "reinstall") ?: "reinstall") }
    var contact by remember { mutableStateOf(prefs.getString("contact", "") ?: "") }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun save() {
        prefs.edit().putBoolean("enabled", enabled).putBoolean("hide", hide)
            .putString("key", key).putString("mode", mode).putInt("count", count)
            .putInt("longSec", longSec).putInt("delaySec", delaySec)
            .putString("action", action).putString("contact", contact).apply()
        scope.launch {
            status = "部署中…"
            withContext(Dispatchers.IO) { runCatching { deployListener(context, enabled, hide, prefs) } }
            status = if (enabled) "已保存并部署" else "已保存，监听关闭"
        }
    }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.cijinhan_bg), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 52.dp, bottom = 32.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("‹", color = Color.White, fontSize = 30.sp, modifier = Modifier.clickable { onBack() }.padding(end = 12.dp))
                Text("监听选项", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0x3B111111)).padding(20.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("监听开关", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("开启后音量键触发", color = Color(0xFFCCCCCC), fontSize = 12.sp)
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Spacer(Modifier.height(14.dp))
                ChipRow("音量键", listOf("volup" to "音量加", "voldown" to "音量减", "both" to "两个都可以"), key) { key = it }
                ChipRow("触发方式", listOf("click" to "连按", "long" to "长按"), mode) { mode = it }
                ChipRow("连按次数", (1..5).map { it.toString() to "${it}次" }, count.toString()) { count = it.toInt() }
                ChipRow("长按时长", listOf(1, 2, 3, 5).map { it.toString() to "${it}秒" }, longSec.toString()) { longSec = it.toInt() }
                ChipRow("触发延迟", listOf(0, 1, 3, 5, 10).map { it.toString() to "${it}秒" }, delaySec.toString()) { delaySec = it.toInt() }
                ChipRow("触发动作", listOf("reinstall" to "卸载装回", "uninstall" to "只卸载", "install" to "只装回"), action) { action = it }
                Spacer(Modifier.height(8.dp))
                Text("通讯录校验（空=不校验）", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = contact, onValueChange = { contact = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("隐藏模式（危险）", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("默认关；开启才执行改 su 入口/关 ADB", color = Color(0xFFCCCCCC), fontSize = 12.sp)
                    }
                    Switch(checked = hide, onCheckedChange = { hide = it })
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { save() }) { Text("保存并部署", color = Color(0xFFFF6B6B), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                if (status.isNotEmpty()) Text(status, color = Color(0xFFCCCCCC), fontSize = 12.sp)
            }
        }
    }
}
