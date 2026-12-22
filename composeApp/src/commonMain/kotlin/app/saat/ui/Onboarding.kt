package app.saat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.saat.core.PermissionItem

/** İlk açılışta: kısa tanıtım + alarmın güvenilir çalması için gereken izinler. */
@Composable
fun Onboarding(onDone: () -> Unit) {
    val c = LocalSaat.current
    Column(
        Modifier.fillMaxSize().background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(32.dp))
            Icon(Glyph.Alarm, c.accent, size = 48.dp)
            Spacer(Modifier.height(20.dp))
            Txt("Saat'e hoş geldin", Type.title, c.text)
            Spacer(Modifier.height(12.dp))
            Txt(
                "Açık kaynak, reklamsız ve tamamen çevrim dışı. İnternet izni bile yok.",
                Type.body, c.muted,
            )
            val items = rememberPermissions()
            if (items.isNotEmpty()) {
                Spacer(Modifier.height(32.dp))
                Txt("Alarmın her koşulda çalması için", Type.body.copy(fontSize = 19.sp), c.text)
                Spacer(Modifier.height(12.dp))
                PermissionList(items)
            }
        }
        PillButton("Başla", filled = true, onClick = onDone, modifier = Modifier.fillMaxWidth())
    }
}

/** Ekrana her dönüldüğünde (ör. sistem ayarlarından) güncel izin durumunu okur. */
@Composable
fun rememberPermissions(): List<PermissionItem> {
    val platform = LocalPlatform.current
    val tick by platform.refreshTick.collectAsState()
    return remember(tick) { platform.permissions() }
}

@Composable
fun PermissionList(items: List<PermissionItem>) {
    val c = LocalSaat.current
    val platform = LocalPlatform.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Txt(item.title, Type.body, c.text)
                    Txt(item.description, Type.small, c.muted)
                }
                if (item.granted == true) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(c.surfaceHigh), contentAlignment = Alignment.Center) {
                        Icon(Glyph.Check, c.accent, size = 22.dp)
                    }
                } else {
                    PillButton(
                        if (item.granted == null) "Aç" else "İzin ver", filled = item.granted == false,
                        onClick = { platform.requestPermission(item.id) },
                    )
                }
            }
        }
    }
}
