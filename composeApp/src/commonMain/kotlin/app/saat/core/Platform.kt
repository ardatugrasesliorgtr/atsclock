package app.saat.core

/** Küçük metin dosyalarını okuyup yazan platform katmanı. */
interface FileStore {
    fun read(name: String): String?
    fun write(name: String, text: String)
}

/**
 * Platformun alarm kurma servisi (Android'de AlarmManager, Linux'ta uygulama içi zamanlayıcı).
 * Her [key] için en fazla bir bekleyen tetikleme olur; aynı key ile yeniden kurmak eskisini değiştirir.
 */
interface AlarmScheduler {
    fun set(key: Int, triggerAtMillis: Long, label: String)
    fun cancel(key: Int)
}
