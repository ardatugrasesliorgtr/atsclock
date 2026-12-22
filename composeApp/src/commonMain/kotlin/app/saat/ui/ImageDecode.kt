package app.saat.ui

import androidx.compose.ui.graphics.ImageBitmap

/** Resim baytlarını çizilebilir görüntüye çevirir; bozuksa null. */
expect fun decodeImage(bytes: ByteArray): ImageBitmap?
