package app.saat.core

actual fun systemRegion(): String = java.util.Locale.getDefault().country.orEmpty()
