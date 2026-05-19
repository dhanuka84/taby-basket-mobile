package se.tabybasket.app.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

object AndroidContextHolder {
    lateinit var applicationContext: Context
}

private class AndroidKeyValueStore(
    context: Context
) : KeyValueStore {
    private val preferences = context.getSharedPreferences("taby_basket_local_store", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }
}

actual fun platformKeyValueStore(): KeyValueStore =
    AndroidKeyValueStore(AndroidContextHolder.applicationContext)

actual fun openExternalUrl(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    AndroidContextHolder.applicationContext.startActivity(intent)
}

actual fun encodeUrlComponent(value: String): String =
    URLEncoder.encode(value, "UTF-8")
