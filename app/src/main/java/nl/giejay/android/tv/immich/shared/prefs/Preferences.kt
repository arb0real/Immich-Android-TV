package nl.giejay.android.tv.immich.shared.prefs;

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.NavController
import androidx.preference.ListPreference
import androidx.preference.Preference
import com.github.alexzhirkevich.customqrgenerator.QrData
import com.github.alexzhirkevich.customqrgenerator.vector.QrCodeDrawable
import nl.giejay.android.tv.immich.ImmichApplication
import nl.giejay.android.tv.immich.R
import nl.giejay.android.tv.immich.album.AlbumFragmentDirections
import nl.giejay.android.tv.immich.album.SelectionType
import nl.giejay.android.tv.immich.screensaver.OverlayFont
import nl.giejay.android.tv.immich.screensaver.OverlayTextColor
import nl.giejay.android.tv.immich.screensaver.OverlayTextShadow
import nl.giejay.android.tv.immich.screensaver.ScreenSaverType
import nl.giejay.android.tv.immich.security.ApiKeyCipher

// general
data object DISABLE_SSL_VERIFICATION : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.disable_ssl),
    ImmichApplication.appContext!!.getString(R.string.disable_ssl_text)) {
    override fun key() = "disableSSLVerification"
}

data object API_KEY : StringPref("",
    ImmichApplication.appContext!!.getString(R.string.api_key_text),
    ImmichApplication.appContext!!.getString(R.string.api_key_text)) {
    override fun key() = "apiKey"

    // Encrypted at rest via ApiKeyCipher; fromPrefValue also needs the override since
    // PreferenceManager's eager subscription reads raw values through it, bypassing getValue().
    // Legacy-plaintext migration happens once in PreferenceManager.init(), not here - this stays
    // a pure decrypt so it's safe to call from a reactive callback.
    override fun getValue(sharedPreferences: SharedPreferences): String =
        fromPrefValue(sharedPreferences.getString(key(), defaultValue) ?: defaultValue)

    override fun fromPrefValue(prefValue: String): String = ApiKeyCipher.decryptOrAdoptLegacy(prefValue)

    override fun save(sharedPreferences: SharedPreferences, value: String) {
        super.save(sharedPreferences, toPrefValue(value))
    }

    override fun toPrefValue(value: String): String = ApiKeyCipher.encrypt(value)
}

data object HOST_NAME : StringPref("",
    ImmichApplication.appContext!!.getString(R.string.server_url_text),
    ImmichApplication.appContext!!.getString(R.string.server_url_text)) {
    override fun key() = "hostName"

    override fun save(sharedPreferences: SharedPreferences, value: String) {
        super.save(sharedPreferences, value.replace(Regex("/$"), ""))
    }
}

// screensaver
private val SCREENSAVER_SETTINGS = "android.settings.DREAM_SETTINGS"

data object SCREENSAVER_SET : ActionPref(null, ImmichApplication.appContext!!.getString(R.string.screensaver_set),
    ImmichApplication.appContext!!.getString(R.string.screensaver_set),
    { context, navController ->
        if (PreferenceManager.get(SCREENSAVER_TYPE) == ScreenSaverType.ALBUMS && PreferenceManager.get(SCREENSAVER_ALBUMS).isEmpty()) {
            Toast.makeText(
                context,
                context.getString(R.string.screensaver_set_select_albums_first),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            startScreenSaverIntent(context)
        }
        true
    })

data object SCREENSAVER_START_NOW : ActionPref("screensaver_start_now", ImmichApplication.appContext!!.getString(R.string.screensaver_start_now),
    ImmichApplication.appContext!!.getString(R.string.screensaver_start_now_desc),
    { context, navController ->
        if (PreferenceManager.get(SCREENSAVER_TYPE) == ScreenSaverType.ALBUMS && PreferenceManager.get(SCREENSAVER_ALBUMS).isEmpty()) {
            Toast.makeText(
                context,
                context.getString(R.string.screensaver_set_select_albums_first),
                Toast.LENGTH_SHORT
            ).show()
        } else {
            navController.navigate(R.id.action_global_screensaver_preview)
        }
        true
    })

private fun startScreenSaverIntent(context: Context) {
    // Check if the daydream intent is available - some devices (e.g. NVidia Shield) do not support it
    var intent = Intent(SCREENSAVER_SETTINGS);
    if (!intentAvailable(intent, context)) {
        // Try opening the daydream settings activity directly: https://gist.github.com/reines/bc798a2cb539f51877bb279125092104
        intent = Intent(Intent.ACTION_MAIN).setClassName(
            "com.android.tv.settings",
            "com.android.tv.settings.device.display.daydream.DaydreamActivity"
        );
        if (!intentAvailable(intent, context) || Build.MANUFACTURER == "Google") {
            val layoutInflater =
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val inflate: View = layoutInflater.inflate(R.layout.screensaver_adb, null)
            val dialog = AlertDialog.Builder(context)
                .setTitle(R.string.screensaver_not_possible_title)
                .create()
            dialog.setView(inflate)
            dialog.setButton(AlertDialog.BUTTON_NEGATIVE, ImmichApplication.appContext!!.getString(R.string.close)) { d, _ ->
                d.dismiss()
            }
            return dialog.show()
        }
        context.startActivity(intent);
    }

}

private fun intentAvailable(intent: Intent, context: Context): Boolean {
    val manager = context.packageManager;
    val infos = manager.queryIntentActivities(intent, 0);
    return infos.isNotEmpty()
}

data object SCREENSAVER_INTERVAL : IntListPref(3,
    ImmichApplication.appContext!!.getString(R.string.interval),
    ImmichApplication.appContext!!.getString(R.string.screensaver_interval_desc),
    R.array.interval_titles,
    R.array.interval_values)

data object SCREENSAVER_SHOW_DESCRIPTION : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_description),
    ImmichApplication.appContext!!.getString(R.string.show_description_screensaver))

data object SCREENSAVER_SHOW_ALBUM_NAME : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_album_name),
    ImmichApplication.appContext!!.getString(R.string.show_album_name_desc))

data object SCREENSAVER_SHOW_DATE : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_date),
    ImmichApplication.appContext!!.getString(R.string.show_date_screensaver))

data object SCREENSAVER_SHOW_DATE_TOP_LEFT : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.show_date_top_left),
    ImmichApplication.appContext!!.getString(R.string.show_date_top_left_screensaver_desc))

data object SCREENSAVER_SHOW_CLOCK : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_clock),
    ImmichApplication.appContext!!.getString(R.string.show_clock_screensaver))

data object SCREENSAVER_ANIMATE_ASSET_SLIDE : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.slide_new_asset_in),
    ImmichApplication.appContext!!.getString(R.string.slide_new_asset_in_desc))

data object SCREENSAVER_ALBUMS : StringSetPref(mutableSetOf(),
    ImmichApplication.appContext!!.getString(R.string.set_albums_screensaver),
    ImmichApplication.appContext!!.getString(R.string.set_albums_screensaver_desc)) {
    override fun onClick(context: Context, controller: NavController): Boolean {
        controller.navigate(
            AlbumFragmentDirections.actionGlobalAlbumFragment(
                true,
                SelectionType.SET_SCREENSAVER.toString(),
                "screensaver"
            )
        )
        return true
    }
}

data object SCREENSAVER_METADATA_CUSTOMIZER : ActionPref(null, ImmichApplication.appContext!!.getString(R.string.customize_metadata),
    ImmichApplication.appContext!!.getString(R.string.configure_metadata_screensaver),
    { _, navController ->
        navController.navigate(
            AlbumFragmentDirections.actionGlobalToSettingsDialog("meta_data_customizer", screen = MetaDataScreen.SCREENSAVER, fullscreen = true)
        )
        true
    })

data object SCREENSAVER_INCLUDE_VIDEOS : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.include_videos),
    ImmichApplication.appContext!!.getString(R.string.include_videos_screensaver))

data object SCREENSAVER_PLAY_SOUND : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.play_sound),
    ImmichApplication.appContext!!.getString(R.string.play_sound_screensaver))

data object SCREENSAVER_TYPE : EnumByTitlePref<ScreenSaverType>(ScreenSaverType.RECENT,
    ImmichApplication.appContext!!.getString(R.string.screensaver_type),
    ImmichApplication.appContext!!.getString(R.string.screensaver_type_desc)) {

    override fun fromPrefValue(prefValue: String): ScreenSaverType {
        return ScreenSaverType.valueOf(prefValue)
    }

    override fun getEnumEntries(): Array<ScreenSaverType> {
        return ScreenSaverType.entries.toTypedArray()
    }
}

// slider/viewer
data object SLIDER_ANIMATION_SPEED : IntListPref(0,
    ImmichApplication.appContext!!.getString(R.string.slide_animation_speed_ms),
    ImmichApplication.appContext!!.getString(R.string.slide_animation_speed_desc),
    R.array.animation_speed_ms,
    R.array.animation_speed_ms)

data object SLIDER_SHOW_DESCRIPTION : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_description_slideshow),
    ImmichApplication.appContext!!.getString(R.string.show_description_slideshow_desc))

data object SLIDER_SHOW_MEDIA_COUNT : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_media_count_slideshow),
    ImmichApplication.appContext!!.getString(R.string.show_media_count_slideshow_desc))

data object SLIDER_SHOW_DATE : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.show_date_slideshow),
    ImmichApplication.appContext!!.getString(R.string.show_date_slideshow_desc))

data object SLIDER_SHOW_DATE_TOP_LEFT : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_date_top_left),
    ImmichApplication.appContext!!.getString(R.string.show_date_top_left_viewer_desc))

data object SLIDER_SHOW_CITY : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.show_city),
    ImmichApplication.appContext!!.getString(R.string.show_city_desc))

data object SLIDER_ONLY_USE_THUMBNAILS : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.use_hd_thumbnails),
    ImmichApplication.appContext!!.getString(R.string.use_hd_thumbnails_text))

data object SLIDER_ZOOM_SCROLL_PANORAMAS : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.zoom_scroll_panoramas),
    ImmichApplication.appContext!!.getString(R.string.zoom_scroll_panoramas_desc))

data object SLIDER_ZOOM_EFFECT : IntSeekbarPref(50,
    ImmichApplication.appContext!!.getString(R.string.zoom_effect_percent),
    ImmichApplication.appContext!!.getString(R.string.zoom_effect_percent_desc))

data object SLIDER_FORCE_ORIGINAL_VIDEO : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.force_original_video),
    ImmichApplication.appContext!!.getString(R.string.force_original_video_desc))

data object SLIDER_LOAD_EDITED_PHOTO : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.load_edited_photo),
    ImmichApplication.appContext!!.getString(R.string.load_edited_photo_desc))

// other
data object ALBUMS_SORTING : EnumByTitlePref<AlbumsOrder>(AlbumsOrder.LAST_UPDATED,
    ImmichApplication.appContext!!.getString(R.string.albums),
    ImmichApplication.appContext!!.getString(R.string.albums_sorting_text)) {

    override fun fromPrefValue(prefValue: String): AlbumsOrder {
        return AlbumsOrder.valueOfSafe(prefValue, defaultValue)
    }

    override fun getEnumEntries(): Array<AlbumsOrder> {
        return AlbumsOrder.entries.toTypedArray();
    }
}

// other
data object DEBUG_MODE : BooleanPref(false,
    ImmichApplication.appContext!!.getString(R.string.enable_debug_mode),
    ImmichApplication.appContext!!.getString(R.string.enable_debug_mode_desc))

// seasonal/random/recents
data object SIMILAR_ASSETS_YEARS_BACK : IntListPref(10,
    ImmichApplication.appContext!!.getString(R.string.seasonal_photos_years_back),
    ImmichApplication.appContext!!.getString(R.string.seasonal_photos_years_back_desc),
    R.array.similar_assets_years_back,
    R.array.similar_assets_years_back)

data object SIMILAR_ASSETS_PERIOD_DAYS : IntListPref(30,
    ImmichApplication.appContext!!.getString(R.string.seasonal_photos_period_days),
    ImmichApplication.appContext!!.getString(R.string.seasonal_photos_period_days),
    R.array.similar_assets_period_days,
    R.array.similar_assets_period_days)

data object RECENT_ASSETS_MONTHS_BACK : IntListPref(5,
    ImmichApplication.appContext!!.getString(R.string.recent_photos_months_back),
    ImmichApplication.appContext!!.getString(R.string.recent_photos_months_back),
    R.array.recent_assets_months_back,
    R.array.recent_assets_months_back)

data object EXCLUDE_ASSETS_IN_ALBUM : StringSetPref(emptySet(),
    ImmichApplication.appContext!!.getString(R.string.excluded_albums),
    ImmichApplication.appContext!!.getString(R.string.excluded_albums_desc)) {
    override fun onClick(context: Context, controller: NavController): Boolean {
        controller.navigate(
            AlbumFragmentDirections.actionGlobalAlbumFragment(
                true,
                SelectionType.EXCLUDED_ALBUMS.toString(),
                "screensaver"
            )
        )
        return true
    }
}


data object SCREENSAVER_FONT : EnumByTitlePref<OverlayFont>(OverlayFont.LIGHT,
    ImmichApplication.appContext!!.getString(R.string.overlay_font),
    ImmichApplication.appContext!!.getString(R.string.overlay_font_desc)) {
    override fun fromPrefValue(prefValue: String) = OverlayFont.entries.firstOrNull { it.name == prefValue } ?: defaultValue
    override fun getEnumEntries() = OverlayFont.entries.toTypedArray()
}

data object SCREENSAVER_TEXT_SIZE : IntListPref(100,
    ImmichApplication.appContext!!.getString(R.string.overlay_text_size),
    ImmichApplication.appContext!!.getString(R.string.overlay_text_size_desc),
    R.array.text_size_titles,
    R.array.text_size_values)

data object SCREENSAVER_TEXT_COLOR : EnumByTitlePref<OverlayTextColor>(OverlayTextColor.WHITE,
    ImmichApplication.appContext!!.getString(R.string.overlay_text_color),
    ImmichApplication.appContext!!.getString(R.string.overlay_text_color_desc)) {
    override fun fromPrefValue(prefValue: String) = OverlayTextColor.entries.firstOrNull { it.name == prefValue } ?: defaultValue
    override fun getEnumEntries() = OverlayTextColor.entries.toTypedArray()
}

data object SCREENSAVER_TEXT_OPACITY : IntListPref(100,
    ImmichApplication.appContext!!.getString(R.string.overlay_text_opacity),
    ImmichApplication.appContext!!.getString(R.string.overlay_text_opacity_desc),
    R.array.text_opacity_titles,
    R.array.text_opacity_values)

data object SCREENSAVER_TEXT_SHADOW : EnumByTitlePref<OverlayTextShadow>(OverlayTextShadow.SOFT,
    ImmichApplication.appContext!!.getString(R.string.overlay_text_shadow),
    ImmichApplication.appContext!!.getString(R.string.overlay_text_shadow_desc)) {
    override fun fromPrefValue(prefValue: String) = OverlayTextShadow.entries.firstOrNull { it.name == prefValue } ?: defaultValue
    override fun getEnumEntries() = OverlayTextShadow.entries.toTypedArray()
}

data object SCREENSAVER_INFO_BACKDROP : BooleanPref(true,
    ImmichApplication.appContext!!.getString(R.string.overlay_backdrop),
    ImmichApplication.appContext!!.getString(R.string.overlay_backdrop_desc))


data object SERVER : ActionPref(null, ImmichApplication.appContext!!.getString(R.string.server),
    ImmichApplication.appContext!!.getString(R.string.server_desc),
    { _, navController ->
        navController.navigate(R.id.action_global_signInFragment)
        true
    })

// the app's only settings screen
data object ScreensaverPrefScreen : PrefScreen(ImmichApplication.appContext!!.getString(R.string.screensaver_settings), "screensaver",
    listOf(
        PrefCategory("", listOf(
            SCREENSAVER_START_NOW,
            SCREENSAVER_SET)),
        PrefCategory(ImmichApplication.appContext!!.getString(R.string.category_photos), listOf(
            SCREENSAVER_TYPE,
            SCREENSAVER_ALBUMS,
            EXCLUDE_ASSETS_IN_ALBUM,
            RECENT_ASSETS_MONTHS_BACK,
            SIMILAR_ASSETS_YEARS_BACK,
            SIMILAR_ASSETS_PERIOD_DAYS,
            SLIDER_ONLY_USE_THUMBNAILS,
            SLIDER_LOAD_EDITED_PHOTO)),
        PrefCategory(ImmichApplication.appContext!!.getString(R.string.slideshow), listOf(
            SCREENSAVER_INTERVAL,
            SCREENSAVER_ANIMATE_ASSET_SLIDE,
            SLIDER_ANIMATION_SPEED,
            SLIDER_ZOOM_SCROLL_PANORAMAS,
            SLIDER_ZOOM_EFFECT)),
        PrefCategory(ImmichApplication.appContext!!.getString(R.string.category_videos), listOf(
            SCREENSAVER_INCLUDE_VIDEOS,
            SCREENSAVER_PLAY_SOUND,
            SLIDER_FORCE_ORIGINAL_VIDEO)),
        PrefCategory(ImmichApplication.appContext!!.getString(R.string.category_info), listOf(
            SCREENSAVER_SHOW_DATE_TOP_LEFT,
            SCREENSAVER_METADATA_CUSTOMIZER,
            SCREENSAVER_FONT,
            SCREENSAVER_TEXT_SIZE,
            SCREENSAVER_TEXT_COLOR,
            SCREENSAVER_TEXT_OPACITY,
            SCREENSAVER_TEXT_SHADOW,
            SCREENSAVER_INFO_BACKDROP)),
        PrefCategory(ImmichApplication.appContext!!.getString(R.string.server), listOf(
            SERVER,
            DISABLE_SSL_VERIFICATION,
            DEBUG_MODE))
    )
)
