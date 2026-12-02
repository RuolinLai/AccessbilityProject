package com.emma_zara.accessbilityproject.ui.screens.closet

import com.emma_zara.accessbilityproject.ui.theme.GlassEdge
import com.emma_zara.accessbilityproject.ui.theme.LocalGlass
import com.emma_zara.accessbilityproject.ui.components.LocalBottomBarSpace
import androidx.compose.material3.FloatingActionButtonDefaults
import com.emma_zara.accessbilityproject.ui.components.panelBorder
import com.emma_zara.accessbilityproject.ui.components.ItemTags
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.emma_zara.accessbilityproject.R
import com.emma_zara.accessbilityproject.closet.Category
import com.emma_zara.accessbilityproject.closet.ClosetRepository
import com.emma_zara.accessbilityproject.closet.ClothingItem
import com.emma_zara.accessbilityproject.closet.summary
import com.emma_zara.accessbilityproject.color.ColorNames
import com.emma_zara.accessbilityproject.color.toHsv
import com.emma_zara.accessbilityproject.ui.components.AText
import com.emma_zara.accessbilityproject.ui.components.ScreenTitle
import com.emma_zara.accessbilityproject.ui.components.SectionCard
import com.emma_zara.accessbilityproject.ui.components.SwingingHanger
import com.emma_zara.accessbilityproject.ui.components.popIn
import com.emma_zara.accessbilityproject.ui.components.tourTarget
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import com.emma_zara.accessbilityproject.color.RgbColor
import com.emma_zara.accessbilityproject.ui.theme.LocalMotion
import com.emma_zara.accessbilityproject.ui.components.toComposeColor
import com.emma_zara.accessbilityproject.ui.theme.LocalHighContrast
enum class SortOrder(val label: String) {
    NEWEST("Newest"),
    COLOR("Color"),
    NAME("Name")
}

val ClosetColorGroups = listOf(
    "Red",
    "Orange",
    "Yellow",
    "Green",
    "Blue",
    "Purple",
    "Pink",
    "Brown",
    "Black",
    "Gray",
    "White",
)

fun colorGroup(color: RgbColor): String {
    val name = ColorNames.nearest(color).name
    return when {
        name in listOf("Black", "Charcoal", "Dark Gray") -> "Black"
        name in listOf("Gray", "Light Gray", "Slate", "Slate Gray") -> "Gray"
        name in listOf("White", "Ivory", "Cream") -> "White"
        name in listOf("Brown", "Chocolate", "Mocha", "Taupe", "Tan", "Beige", "Camel", "Khaki", "Stone") -> "Brown"
        name in listOf("Red", "Dark Red", "Crimson", "Maroon", "Burgundy", "Rosewood") -> "Red"
        name in listOf("Orange", "Rust", "Coral") -> "Orange"
        name in listOf("Yellow", "Light Yellow", "Gold", "Mustard") -> "Yellow"
        name in listOf("Green", "Dark Green", "Hunter Green", "Lime", "Mint", "Moss", "Sage", "Olive", "Olive Green") -> "Green"
        name in listOf("Blue", "Dark Blue", "Royal Blue", "Navy", "Denim", "Sky Blue", "Light Blue", "Powder Blue", "Steel Blue", "Indigo", "Cyan", "Turquoise", "Teal") -> "Blue"
        name in listOf("Purple", "Violet", "Plum", "Eggplant", "Dusty Purple", "Lavender", "Mauve") -> "Purple"
        name in listOf("Pink", "Light Pink", "Hot Pink", "Magenta", "Salmon", "Peach", "Dusty Rose", "Blush") -> "Pink"
        else -> {
            val hsv = color.toHsv()
            when {
                hsv.v < 0.2f -> "Black"
                hsv.s < 0.15f -> if (hsv.v > 0.8f) "White" else "Gray"
                hsv.h in 345f..360f || hsv.h in 0f..15f -> "Red"
                hsv.h in 15f..45f -> if (hsv.s < 0.4f) "Brown" else "Orange"
                hsv.h in 45f..70f -> if (hsv.s < 0.4f) "Brown" else "Yellow"
                hsv.h in 70f..165f -> "Green"
                hsv.h in 165f..260f -> "Blue"
                hsv.h in 260f..315f -> "Purple"
                hsv.h in 315f..345f -> "Pink"
                else -> "Brown"
            }
        }
    }
}

fun ClothingItem.matchesColor(colorName: String?): Boolean {
    if (colorName == null) return true
    if (colorGroup(color) == colorName) return true
    return extraColors.any { colorGroup(it) == colorName }
}

/** Names for the parts of this screen that the welcome tour lights up. */
const val TOUR_CLOSET_ADD = "closet.add"
const val TOUR_CLOSET_TOOLS = "closet.tools"
const val TOUR_CLOSET_ITEM = "closet.item"

@Composable
fun ClosetListScreen(
    repo: ClosetRepository,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onOutfits: () -> Unit,
    onShop: () -> Unit,
    onWishList: () -> Unit,
) {
    val items = repo.items
    // null = show all, otherwise a built-in category's name or "own:" + the user's own type
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var colorFilter by rememberSaveable { mutableStateOf<String?>(null) }
    // Add sort state
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.COLOR)}
    fun ClothingItem.filterKey() = typeName?.let { "own:$it" } ?: category.name
    // Filter items first
    val filtered = items.filter { item ->
        val matchesCategory = filter == null || item.filterKey() == filter
        val matchesColor = colorFilter == null || item.matchesColor(colorFilter)
        matchesCategory && matchesColor
    }

    // Sort items based on the selected sortOrder
    // Newest first
    val shown = when (sortOrder) {
        SortOrder.NEWEST -> filtered.sortedByDescending { it.addedAt }
        SortOrder.COLOR -> filtered.sortedWith(
            compareBy<ClothingItem> {it.color.toHsv().h}
                .thenBy {it.color.toHsv().s}
                .thenBy { it.color.toHsv().v}
        )
        SortOrder.NAME -> filtered.sortedBy {it.name.lowercase()}
    }
//    val shown = items.filter { filter == null || it.filterKey() == filter }.sortedByDescending { it.addedAt }
    val filterLabel = filter?.let { f -> Category.entries.firstOrNull { it.name == f }?.label ?: f.removePrefix("own:") }
    val filterDesc = buildString {
        if (colorFilter != null) append(colorFilter!!.lowercase())
        if (filterLabel != null) {
            if (isNotEmpty()) append(" ")
            append(filterLabel.lowercase())
        }
    }
    val motion = LocalMotion.current
    val bottomSpace = LocalBottomBarSpace.current
    val glass = LocalGlass.current

    val grid = rememberLazyStaggeredGridState()
    Box(Modifier.fillMaxSize()) {
        // Like a Pinterest board: each card sits right under the one above it in its column,
        // so cards of different heights don't leave gaps
        LazyVerticalStaggeredGrid(
            state = grid,
            columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp + bottomSpace),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp,
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                ScreenTitle("My closet", if (items.size == 1) "1 item" else "${items.size} items")
            }

            if (repo.hasSamples) {
                item(span = StaggeredGridItemSpan.FullLine) { SamplesBanner(onRemove = repo::removeSamples) }
            }

            if (repo.wishList.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    OutlinedButton(onClick = onWishList, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        AText("Wish list (${repo.wishList.size})")
                    }
                }
            }

            if (items.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Row(Modifier.tourTarget(TOUR_CLOSET_TOOLS, grid), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilledTonalButton(onClick = onOutfits, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                            AText("Outfit ideas", textAlign = TextAlign.Center)
                        }
                        FilledTonalButton(onClick = onShop, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                            AText("Shopping check", textAlign = TextAlign.Center)
                        }
                    }
                }
                // Add Sort By Row
                item(span = StaggeredGridItemSpan.FullLine) {
                    ChipRow("Sort by") {
                        SortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = sortOrder == order,
                                onClick = { sortOrder = order },
                                label = { AText(order.label) },
                            )
                        }
                    }
                }
                // Color Filter Row
                item(span = StaggeredGridItemSpan.FullLine) {
                    ChipRow("Color") {
                        FilterChip(
                            selected = colorFilter == null,
                            onClick = { colorFilter = null },
                            label = { AText("All colors") },
                        )
                        ClosetColorGroups.forEach { colorName ->
                            val count = items.count { it.matchesColor(colorName) }
                            FilterChip(
                                selected = colorFilter == colorName,
                                onClick = { colorFilter = if (colorFilter == colorName) null else colorName },
                                label = { AText("$colorName ($count)") },
                            )
                        }
                    }
                }
                // Category Filter Row
                item(span = StaggeredGridItemSpan.FullLine) {
                    ChipRow("Show") {
                        FilterChip(
                            selected = filter == null,
                            onClick = { filter = null },
                            label = { AText("All") },
                        )
                        Category.entries.forEach { c ->
                            val count = items.count { it.filterKey() == c.name }
                            FilterChip(
                                selected = filter == c.name,
                                onClick = { filter = c.name },
                                label = { AText("${c.label} ($count)") },
                            )
                        }
                        repo.customTypes.forEach { t ->
                            val key = "own:${t.name}"
                            FilterChip(
                                selected = filter == key,
                                onClick = { filter = key },
                                label = { AText("${t.name} (${items.count { it.filterKey() == key }})") },
                            )
                        }
                    }
                }
            }

            when {
                items.isEmpty() -> item(span = StaggeredGridItemSpan.FullLine) { EmptyCloset(onAdd, Modifier.tourTarget(TOUR_CLOSET_ADD, grid)) }
                shown.isEmpty() -> item(span = StaggeredGridItemSpan.FullLine) {
                    SectionCard {
                        AText("No ${if (filterDesc.isNotEmpty()) filterDesc else "matching"} items found.", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                else -> itemsIndexed(shown, key = { _, it -> it.id }) { index, item ->
                    // Cards pop in one by one, and glide to their new place when you change the filter
                    val move = if (motion) Modifier.animateItem() else Modifier
                    val tour = if (index == 0) Modifier.tourTarget(TOUR_CLOSET_ITEM, grid) else Modifier
                    ItemCard(repo, item, move.popIn(index).then(tour)) { onOpen(item.id) }
                }
            }
        }

        if (items.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { AText("Add clothes") },
                // In the glass theme: no shadow (it shows through the glass as a box) and a bright edge instead
                elevation = if (glass) FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp) else FloatingActionButtonDefaults.elevation(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .padding(bottom = bottomSpace)
                    .tourTarget(TOUR_CLOSET_ADD)
                    .then(if (glass) Modifier.border(1.dp, GlassEdge, RoundedCornerShape(16.dp)) else Modifier),
            )
        }
    }
}

/** Says the sample clothes are just for trying the app, with a button to remove them all. */
@Composable
private fun SamplesBanner(onRemove: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = if (LocalHighContrast.current) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            AText(
                "Some sample clothes are here so you can try out matching and outfit ideas. " +
                    "Add your own any time, and remove the samples when you're ready.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            TextButton(onClick = { confirm = true }, modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)) {
                AText("Remove samples")
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { AText("Remove the sample clothes?") },
            text = { AText("Only the samples are removed. Clothes you added yourself stay.") },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onRemove()
                }) { AText("Remove") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { AText("Cancel") } },
        )
    }
}

/** A label and a row of chips you can scroll sideways. */
@Composable
private fun ChipRow(label: String, chips: @Composable () -> Unit) {
    Column {
        AText(label, style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) { chips() }
    }
}

@Composable
private fun EmptyCloset(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        SwingingHanger(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp))
        AText(
            "Your closet is empty",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        AText(
            "Take photos of your clothes, shoes, bags and jewellery. " +
                "The app finds each item's color and shows you what goes well together.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            AText("Add your first item")
        }
    }
}

@Composable
private fun ItemCard(repo: ClosetRepository, item: ClothingItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colorName = ColorNames.nearest(item.color).name
    val highContrast = LocalHighContrast.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = panelBorder(),
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "${item.name}. ${item.summary()}"
        },
    ) {
        Column {
            PhotoThumbnail(
                repo.photoFor(item),
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            )
            Column(Modifier.padding(12.dp)) {
                AText(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                ItemTags(item, small = true, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
