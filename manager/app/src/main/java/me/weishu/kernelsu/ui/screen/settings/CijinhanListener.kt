package me.weishu.kernelsu.ui.screen.settings

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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

private fun deployListener(context: Context, enable: Boolean, hide: Boolean) {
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
    Shell.cmd(
        "mkdir -p /data/adb/cijinhan /data/adb/service.d",
        "cp ${dir.absolutePath}/*.sh /data/adb/cijinhan/; chmod 755 /data/adb/cijinhan/*.sh",
        hideCmd,
        startCmd,
    ).exec()
}

@Composable
fun CijinhanListenerSection() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("cijinhan_listener", Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }
    var hide by remember { mutableStateOf(prefs.getBoolean("hide", false)) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    fun apply() {
        prefs.edit().putBoolean("enabled", enabled).putBoolean("hide", hide).apply()
        scope.launch {
            status = "部署中…"
            withContext(Dispatchers.IO) { runCatching { deployListener(context, enabled, hide) } }
            status = if (enabled) "监听已部署到 /data/adb/cijinhan" else "监听已停止"
        }
    }
    val white = Color(0xFFF5F5F5)
    val gray = Color(0xFFCCCCCC)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(20.dp)),
    ) {
        Image(
            painterResource(R.drawable.cijinhan_bg), null,
            Modifier.matchParentSize(), contentScale = ContentScale.Crop,
        )
        Column(
            Modifier.fillMaxWidth().background(Color(0x3B111111))
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text("慈浸寒监听", color = white, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("监听开关", color = white)
                    Text("音量键触发卸载并装回自己", color = gray, fontSize = 12.sp)
                }
                Switch(checked = enabled, onCheckedChange = { enabled = it; apply() })
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("隐藏模式（危险）", color = white)
                    Text("默认关；开启才执行改 su 入口/关 ADB", color = gray, fontSize = 12.sp)
                }
                Switch(checked = hide, onCheckedChange = { hide = it; apply() })
            }
            if (status.isNotEmpty()) Text(status, color = gray, fontSize = 12.sp)
        }
    }
}
