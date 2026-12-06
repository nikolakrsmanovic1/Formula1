package com.example.formula1

import android.content.Context
import android.content.res.ColorStateList
import android.widget.ImageView
import androidx.core.content.ContextCompat

/**
 * Slike vozaca su u res/drawable-nodpi i zovu se driver_<id>.webp, gde je <id> isti id koji
 * vraca API (npr. driver_max_verstappen). Zato sliku trazimo po imenu, bez posebnog spiska.
 * Vraca 0 ako slike za tog vozaca nema.
 */
fun driverPhotoRes(context: Context, driverId: String): Int =
    context.resources.getIdentifier("driver_$driverId", "drawable", context.packageName)

/** Slika tima: res/drawable-nodpi/team_<id>.webp (id kao u API-ju, npr. team_red_bull). */
fun teamLogoRes(context: Context, teamId: String): Int =
    context.resources.getIdentifier("team_$teamId", "drawable", context.packageName)

/** Slika staze: res/drawable-nodpi/track_<id>.webp (id staze kao u API-ju, npr. track_monza). */
fun trackImageRes(context: Context, circuitId: String): Int =
    context.resources.getIdentifier("track_$circuitId", "drawable", context.packageName)

/**
 * Prikazuje sliku u okruglom okviru (vozac ili tim). Ako slike nema, prikazuje se ikonica
 * koju daje pozivalac, kao do sada.
 */
private fun ImageView.showImage(photo: Int, placeholderRes: Int, placeholderColorRes: Int) {
    if (photo != 0) {
        imageTintList = null
        scaleType = ImageView.ScaleType.CENTER_CROP
        val border = resources.getDimensionPixelSize(R.dimen.stroke_width_thick)
        setPadding(border, border, border, border)
        setImageResource(photo)
    } else {
        imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, placeholderColorRes))
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        val padding = resources.getDimensionPixelSize(R.dimen.list_photo_placeholder_padding)
        setPadding(padding, padding, padding, padding)
        setImageResource(placeholderRes)
    }
}

fun ImageView.showDriverPhoto(driverId: String?) {
    val photo = if (driverId.isNullOrEmpty()) 0 else driverPhotoRes(context, driverId)
    showImage(photo, R.drawable.ic_user, R.color.muted)
}

fun ImageView.showTeamLogo(teamId: String?) {
    val logo = if (teamId.isNullOrEmpty()) 0 else teamLogoRes(context, teamId)
    showImage(logo, R.drawable.ic_trophy, R.color.accent_light)
}

/** Slika staze se prikazuje cela (bez isecanja). Ako je nema, prikazuje se ikonica kalendara. */
fun ImageView.showTrackImage(circuitId: String?) {
    val image = if (circuitId.isNullOrEmpty()) 0 else trackImageRes(context, circuitId)
    if (image != 0) {
        imageTintList = null
        scaleType = ImageView.ScaleType.FIT_CENTER
        setPadding(0, 0, 0, 0)
        setImageResource(image)
    } else {
        imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.muted))
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        val padding = resources.getDimensionPixelSize(R.dimen.driver_photo_padding)
        setPadding(padding, padding, padding, padding)
        setImageResource(R.drawable.ic_calendar)
    }
}
