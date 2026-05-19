package se.tabybasket.app.platform

interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

expect fun platformKeyValueStore(): KeyValueStore
expect fun openExternalUrl(url: String)
expect fun encodeUrlComponent(value: String): String
