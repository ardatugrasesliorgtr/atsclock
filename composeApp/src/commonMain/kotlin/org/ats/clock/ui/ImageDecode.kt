package org.ats.clock.ui

import androidx.compose.ui.graphics.ImageBitmap

/** Resim baytlarını çizilebilir görüntüye çevirir; bozuksa null. */
expect fun decodeImage(bytes: ByteArray): ImageBitmap?
