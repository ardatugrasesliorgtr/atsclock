package org.ats.clock.core

/** Küçük metin dosyalarını okuyup yazan platform katmanı. */
interface FileStore {
    fun read(name: String): String?
    fun write(name: String, text: String)
    fun readBytes(name: String): ByteArray?
    fun writeBytes(name: String, bytes: ByteArray)
    fun delete(name: String)
}

/**
 * Platformun alarm kurma servisi (Android'de AlarmManager, Linux'ta uygulama içi zamanlayıcı).
 * Her [key] için en fazla bir bekleyen tetikleme olur; aynı key ile yeniden kurmak eskisini değiştirir.
 */
interface AlarmScheduler {
    fun set(key: Int, triggerAtMillis: Long, label: String)
    fun cancel(key: Int)
}

/** Tanıtım ekranında ve ayarlarda gösterilen bir izin/ayar. */
data class PermissionItem(
    val id: String,
    val title: String,
    val description: String,
    /** null: sistem durumu bildirmiyor (ör. üretici otomatik başlatma ayarı). */
    val granted: Boolean?,
)

/** Arayüzün platformdan istediği işler. Linux'ta çoğu boş kalır. */
interface PlatformActions {
    /** İzin durumları; kullanıcı ayarlardan dönünce [refreshTick] artar, liste yeniden okunur. */
    fun permissions(): List<PermissionItem> = emptyList()
    fun requestPermission(id: String) {}
    val refreshTick: kotlinx.coroutines.flow.StateFlow<Int>

    /** Galeriden resim seçtirir; seçilen resmin baytlarını döndürür. */
    fun pickImage(onResult: (ByteArray?) -> Unit)

    val canPickRingtone: Boolean get() = false
    /** Ana ekran widget'ları var mı (yalnızca Android). */
    val hasWidgets: Boolean get() = false
    /** Uygulamacıkta ibreler gizlenip boyanabiliyor mu (Android 12+). */
    val widgetHandsCustomizable: Boolean get() = false
    /** Bağlantıyı tarayıcıda ya da e-posta uygulamasında aç ("mailto:" destekli). Uygulamanın kendisi internete çıkmaz. */
    fun openUrl(url: String) {}
    /** Telefonun kendi tarih ve saat ayarları ekranı. */
    val canOpenDateSettings: Boolean get() = false
    fun openDateSettings() {}
    /** Zil sesi seçtirir. Sonuç: (uri, ad); uri null ise "varsayılan" seçilmiştir. Vazgeçilirse çağrılmaz. */
    fun pickRingtone(current: String?, onResult: (uri: String?, name: String?) -> Unit) {}
}
