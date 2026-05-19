package se.tabybasket.app.platform

import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication

private class IosKeyValueStore : KeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}

actual fun platformKeyValueStore(): KeyValueStore = IosKeyValueStore()

actual fun openExternalUrl(url: String) {
    NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it) }
}

actual fun encodeUrlComponent(value: String): String = value
    .replace("%", "%25")
    .replace("\n", "%0A")
    .replace(" ", "%20")
    .replace("&", "%26")
    .replace("?", "%3F")
    .replace("=", "%3D")
