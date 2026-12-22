package org.ats.clock.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

const val KEEP_ANDROID_OPEN_URL = "https://keepandroidopen.org"

/**
 * İlk açılışta bir kez gösterilen bilgilendirme: Google'ın geliştirici kimlik doğrulama zorunluluğu
 * ve açık Android'e destek. "Tamam" kapatır (bir daha gösterilmez), "Ayrıntılar" siteyi açar.
 */
@Composable
fun KeepAndroidOpenDialog(onDismiss: () -> Unit) {
    val c = LocalSaat.current
    val platform = LocalPlatform.current
    Dialog(onDismissRequest = {}, properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Proportional {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val shape = RoundedCornerShape(Radius.card)
                Column(
                    Modifier.widthIn(max = 520.dp).fillMaxWidth().clip(shape).background(c.background).border(1.dp, c.outline, shape)
                        .verticalScroll(rememberScrollState()).padding(24.dp),
                ) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(Radius.medium)).background(c.container),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Glyph.Shield, c.onContainer, size = 28.dp) }
                    Spacer(Modifier.height(16.dp))
                    Txt("Keep Android Open", Type.title.copy(fontSize = 28.sp), c.text, translate = false)
                    Spacer(Modifier.height(12.dp))
                    Txt(
                        "Google, Eylül 2026'dan itibaren aşamalı olarak sertifikalı Android cihazlarda, Play Store dışından kurulanlar dahil tüm uygulamaların geliştiricilerinin kimlik bilgilerini Google'a doğrulatmasını zorunlu kılacağını duyurdu. Bu, istediğin uygulamayı özgürce kurabilme hakkını kısıtlıyor ve bağımsız, açık kaynak geliştiricileri zor durumda bırakıyor.",
                        Type.body.copy(lineHeight = 24.sp), c.text,
                    )
                    Spacer(Modifier.height(12.dp))
                    Txt(
                        "Saat, Google Play'de yayınlandığı için cihazında çalışmaya devam edecek. Yine de cihazın senin; neyi kuracağına sen karar vermelisin. Bu yüzden açık Android'i destekliyoruz.",
                        Type.body.copy(lineHeight = 24.sp), c.muted,
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("Ayrıntılar", filled = false, onClick = { platform.openUrl(KEEP_ANDROID_OPEN_URL) }, modifier = Modifier.weight(1f), glyph = Glyph.Link)
                        PillButton("Tamam", filled = true, onClick = onDismiss, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
