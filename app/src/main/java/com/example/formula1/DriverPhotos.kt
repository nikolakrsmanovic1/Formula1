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

/**
 * Prikazuje sliku vozaca u okruglom okviru. Ako slike nema (ili id jos nije poznat),
 * prikazuje se prazna ikonica korisnika, kao do sada.
 */
fun ImageView.showDriverPhoto(driverId: String?) {
    val photo = if (driverId.isNullOrEmpty()) 0 else driverPhotoRes(context, driverId)
    if (photo != 0) {
        imageTintList = null
        scaleType = ImageView.ScaleType.CENTER_CROP
        val border = resources.getDimensionPixelSize(R.dimen.stroke_width_thick)
        setPadding(border, border, border, border)
        setImageResource(photo)
    } else {
        imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.muted))
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        val padding = resources.getDimensionPixelSize(R.dimen.list_photo_placeholder_padding)
        setPadding(padding, padding, padding, padding)
        setImageResource(R.drawable.ic_user)
    }
}
