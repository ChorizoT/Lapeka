package fr.birdywood.lapeka.data

import android.content.Context
import android.content.SharedPreferences
import fr.birdywood.lapeka.utils.AppPreferences

/**
 * Minimal persisted config — just the manifest endpoint URL. Kept as plain
 * SharedPreferences rather than DataStore to avoid an extra dependency for
 * a single string value.
 */
class ManifestConfig(val context: Context) {

    var manifestUrls: Array<String>
        get() = AppPreferences.manifestUrlArr
        set(value) {
            AppPreferences.manifestUrlArr = value
        }

    val primaryManifestUrl: String
        get() = manifestUrls.firstOrNull().orEmpty()

    val hasManifestUrl: Boolean
        get() = manifestUrls.any { it.isNotBlank() }


    fun addUrl(url: String) {
        if (url.isNotBlank() && manifestUrls.contains(url)) return
        manifestUrls = manifestUrls + url
    }

    fun updateUrl(index: Int, newUrl: String) {
        if (index !in manifestUrls.indices) return
        val updated = manifestUrls.copyOf()
        updated[index] = newUrl
        manifestUrls = updated
    }

    fun removeUrl(url: String) {
        manifestUrls = manifestUrls.filter { it != url }.toTypedArray()
    }

    fun removeUrl(id: Int){
        manifestUrls = manifestUrls.filterIndexed { index, _ -> index != id }.toTypedArray()
    }
}
