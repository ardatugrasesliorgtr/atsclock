package org.ats.clock.core

actual fun systemRegion(): String = java.util.Locale.getDefault().country.orEmpty()
