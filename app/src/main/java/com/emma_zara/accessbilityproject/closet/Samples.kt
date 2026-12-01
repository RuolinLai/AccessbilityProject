package com.emma_zara.accessbilityproject.closet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.emma_zara.accessbilityproject.color.RgbColor

/**
 * Sample clothes that come with the app, so a new user has something to try outfits and matching with
 * (and the welcome tour has something to show). The photos are in assets/samples (from Unsplash, see
 * CREDITS.txt there). They're marked as samples and can all be removed with one button.
 */
object Samples {
    private class Sample(
        val file: String,
        val name: String,
        val category: Category,
        val color: Int,
        val occasions: Set<Occasion> = emptySet(),
        val warmth: Warmth? = null,
    )

    private val all = listOf(
        Sample("white_tshirt.jpg", "White T-shirt", Category.SHIRTS, 0xF4F4F2, warmth = Warmth.LIGHT),
        Sample("brown_sweater.jpg", "Mocha Sweater", Category.SHIRTS, 0x7B4434, warmth = Warmth.WARM),
        Sample("jeans.jpg", "Blue Jeans", Category.PANTS, 0x2F4A70, occasions = setOf(Occasion.SCHOOL)),
        Sample("green_dress.jpg", "Green Dress", Category.DRESSES, 0x17603F, occasions = setOf(Occasion.FORMAL)),
        Sample("brown_shoes.jpg", "Brown Shoes", Category.SHOES, 0x6E3B24, occasions = setOf(Occasion.SCHOOL, Occasion.FORMAL)),
        Sample("brown_bag.jpg", "Brown Bag", Category.BAGS, 0xB4682E),
    )

    /** The photo used to show how adding clothes works (it isn't in the closet). */
    private const val DEMO_PHOTO = "striped_shirt.jpg"

    /** Puts every sample into the closet. */
    fun addTo(repo: ClosetRepository, context: Context) {
        all.forEach { s ->
            val photo = load(context, s.file) ?: return@forEach
            val c = RgbColor((s.color shr 16) and 0xFF, (s.color shr 8) and 0xFF, s.color and 0xFF)
            repo.add(s.name, s.category, c, Pattern.SOLID, photo, occasions = s.occasions, warmth = s.warmth, sample = true)
        }
    }

    /** The sample photo for trying out "Add clothes". Call off the main thread. */
    fun demoPhoto(context: Context): Bitmap? = load(context, DEMO_PHOTO)

    private fun load(context: Context, file: String): Bitmap? = try {
        context.assets.open("samples/$file").use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        Log.e("Samples", "Couldn't open sample $file", e)
        null
    }
}
