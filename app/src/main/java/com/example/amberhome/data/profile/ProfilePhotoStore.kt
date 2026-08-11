package com.example.amberhome.data.profile

import android.content.Context

class ProfilePhotoStore(context: Context) {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): String? = preferences.getString(KEY_PHOTO_URI, null)

    fun save(uri: String?) {
        preferences.edit()
            .apply {
                if (uri == null) remove(KEY_PHOTO_URI)
                else putString(KEY_PHOTO_URI, uri)
            }
            .apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "profile_ui"
        const val KEY_PHOTO_URI = "photo_uri"
    }
}
