package com.emma_zara.accessbilityproject

import com.emma_zara.accessbilityproject.ui.theme.LocalDarkTheme
import com.emma_zara.accessbilityproject.ui.theme.LocalHighContrast
import androidx.compose.foundation.BorderStroke
import com.emma_zara.accessbilityproject.ui.components.LocalBottomBarSpace
import androidx.compose.runtime.CompositionLocalProvider
import com.emma_zara.accessbilityproject.ui.theme.LocalGlass
import com.emma_zara.accessbilityproject.ui.components.panelBorder
import com.emma_zara.accessbilityproject.ui.components.AppBackground
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.emma_zara.accessbilityproject.closet.BackgroundRemover
import com.emma_zara.accessbilityproject.closet.ClosetRepository
import com.emma_zara.accessbilityproject.closet.SharedItem
import com.emma_zara.accessbilityproject.color.RgbColor
import com.emma_zara.accessbilityproject.settings.AppSettings
import com.emma_zara.accessbilityproject.settings.AppTheme
import com.emma_zara.accessbilityproject.settings.SettingsStore
import com.emma_zara.accessbilityproject.ui.components.AText
import com.emma_zara.accessbilityproject.ui.screens.IdentifyScreen
import com.emma_zara.accessbilityproject.ui.screens.PickedPhoto
import com.emma_zara.accessbilityproject.ui.screens.RecommendScreen
import com.emma_zara.accessbilityproject.weather.WeatherRepository
import com.emma_zara.accessbilityproject.ui.screens.SettingsScreen
import com.emma_zara.accessbilityproject.ui.screens.WheelScreen
import com.emma_zara.accessbilityproject.ui.screens.closet.ClosetTab
import com.emma_zara.accessbilityproject.ui.theme.AccessbilityProjectTheme
import com.emma_zara.accessbilityproject.ui.theme.LocalMotion
import com.emma_zara.accessbilityproject.ui.components.LocalTourTargets
import com.emma_zara.accessbilityproject.ui.components.TourOverlay
import com.emma_zara.accessbilityproject.ui.components.TourStep
import com.emma_zara.accessbilityproject.ui.components.TourTargets
import com.emma_zara.accessbilityproject.ui.components.tourTarget
import com.emma_zara.accessbilityproject.ui.screens.TOUR_IDENTIFY_CAMERA
import com.emma_zara.accessbilityproject.ui.screens.TOUR_IDENTIFY_RESULT
import com.emma_zara.accessbilityproject.ui.screens.TOUR_IDENTIFY_MATCHING
import com.emma_zara.accessbilityproject.ui.screens.TOUR_OUTFITS_WEATHER
import com.emma_zara.accessbilityproject.ui.screens.TOUR_OUTFITS_OCCASION
import com.emma_zara.accessbilityproject.ui.screens.TOUR_OUTFITS_IDEAS
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_CLOSET_ADD
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_CLOSET_TOOLS
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_CLOSET_ITEM
import com.emma_zara.accessbilityproject.ui.screens.closet.ClosetPage
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_PHOTO
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_COLOR
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_CATEGORY
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_PATTERN
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_WHEN
import com.emma_zara.accessbilityproject.ui.screens.closet.TOUR_ADD_SAVE
import androidx.compose.ui.semantics.clearAndSetSemantics

class MainActivity : ComponentActivity() {
    /** A product link or picture shared from another app, waiting to be opened in the shopping check. */
    private var shared by mutableStateOf<SharedItem?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsStore = SettingsStore(this)
        // Only on the first start: after the screen rotates it was already handled
        if (savedInstanceState == null) shared = SharedItem.from(intent)

        setContent {
            var settings by remember { mutableStateOf(settingsStore.load()) }

            // Make the status bar icons dark on the light theme and light on dark themes
            LaunchedEffect(settings.theme) {
                val style = if (settings.theme == AppTheme.LIGHT || settings.theme == AppTheme.GLASS) {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            AccessbilityProjectTheme(settings) {
                App(
                    settings = settings,
                    onSettingsChange = {
                        settings = it
                        settingsStore.save(it)
                    },
                    shared = shared,
                    onSharedHandled = { shared = null },
                )
            }
        }
    }

    // The app is already open and something new is shared to it
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        SharedItem.from(intent)?.let { shared = it }
    }
}

/**
 * The welcome tour shown on the first start. It walks through the Identify page, then goes into
 * the Closet and Outfits tabs to show how they're used, then points out the last two tabs.
 * Some words change with what's in the closet: the sample clothes may have been removed, or the
 * closet may be empty.
 */
private fun tourSteps(hasSamples: Boolean, closetEmpty: Boolean) = listOf(
    TourStep(
        "Welcome to Color Closet!",
        "Here's a quick look at how to use the app. Tap Next to go on, or Skip to start right away. " +
            "You can watch this again any time from Settings.",
        page = Tab.IDENTIFY,
        celebrate = true,
    ),

    // Identify
    TourStep(
        "Find a color",
        "Tap \"Turn on camera\" and point the circle in the middle at something. The name changes as you move. " +
            "Tap the pause button to freeze it on one color. Or tap \"Choose a photo\" and tap any spot on your photo. " +
            "Nothing is saved or sent anywhere.",
        target = TOUR_IDENTIFY_CAMERA, page = Tab.IDENTIFY,
    ),
    TourStep(
        "The color's name",
        "This card shows the color's name and simple words for it, like how light or dark and how warm it is. " +
            "Tap \"Read aloud\" to hear it. The phone buzzes softly each time the name changes.",
        target = TOUR_IDENTIFY_RESULT, page = Tab.IDENTIFY,
    ),
    TourStep(
        "Colors that go with it",
        "These colors look good next to it. Tap one to look at that color instead. " +
            "Further down, you can see what the color is made of.",
        target = TOUR_IDENTIFY_MATCHING, page = Tab.IDENTIFY,
    ),

    // Closet: look around, then add a piece using the sample photo
    TourStep(
        "Closet",
        when {
            hasSamples -> "Your clothes, saved on your phone. We put in a few sample clothes so you can try " +
                "things out. You can remove them any time."
            closetEmpty -> "Your clothes get saved here, on your phone. It's empty right now, so let's see how to add some."
            else -> "Your clothes, saved on your phone. Let's take a look inside."
        },
        target = tourTabKey(Tab.CLOSET), corner = 24.dp, page = ClosetAt(ClosetPage.List),
    ),
    TourStep(
        "Each piece",
        "Tap any piece to see its colors, which of your other clothes match it, and outfit ideas built around it. " +
            "\"Edit details\" changes its type, pattern or when to wear it.",
        missingText = "After you add clothes, tap any piece to see its colors, which of your other clothes match it, " +
            "and outfit ideas built around it.",
        target = TOUR_CLOSET_ITEM, page = ClosetAt(ClosetPage.List),
    ),
    TourStep(
        "Before you buy something",
        "\"Shopping check\": take a photo of something in a store, or paste a link from a shopping website. " +
            "It shows which of your clothes it goes with. Not sure yet? Save it to your wish list. " +
            "\"Outfit ideas\" puts your clothes together for you.",
        missingText = "Once you've added some clothes, two buttons show up here. \"Shopping check\": take a photo of " +
            "something in a store, or paste a link from a shopping website, to see which of your clothes it goes " +
            "with, or save it to your wish list. \"Outfit ideas\" puts your clothes together for you.",
        target = TOUR_CLOSET_TOOLS, page = ClosetAt(ClosetPage.List),
    ),
    TourStep(
        "Add your clothes",
        "Tap here to add a piece. Let's try it now with a sample photo of a striped top.",
        target = TOUR_CLOSET_ADD, corner = 16.dp, page = ClosetAt(ClosetPage.List),
    ),
    TourStep(
        "1. The photo",
        "Normally you'd take a photo or choose one from your gallery. Lay the piece flat or hang it up, " +
            "on a plain background. The app finds the piece in the photo by itself. " +
            "You can tap any spot on it to read the color right there.",
        missingText = "Normally you'd take a photo or choose one from your gallery. The app finds the piece in the " +
            "photo, then shows its color, type and pattern for you to check.",
        target = TOUR_ADD_PHOTO, page = ClosetAt(ClosetPage.Add(sample = true)), waitMillis = 15_000,
    ),
    TourStep(
        "2. Its colors",
        "Here's the main color, with its name. Other colors on the piece, like the stripes, are listed too: " +
            "keep the ones that are really part of it, and turn off any that are just the background.",
        target = TOUR_ADD_COLOR, page = ClosetAt(ClosetPage.Add(sample = true)),
    ),
    TourStep(
        "3. What it is",
        "The app guesses what kind of piece it is, like a shirt or shoes. If it's wrong, tap the right one. " +
            "You can make your own types too, like Jacket.",
        target = TOUR_ADD_CATEGORY, page = ClosetAt(ClosetPage.Add(sample = true)),
    ),
    TourStep(
        "4. The pattern",
        "It also checks for a pattern, like these stripes. Busy patterns look best with plain pieces, " +
            "so outfit ideas use this. Change it if it's wrong.",
        target = TOUR_ADD_PATTERN, page = ClosetAt(ClosetPage.Add(sample = true)),
    ),
    TourStep(
        "5. When to wear it",
        "Optional: choose where you'd wear it (like School or Formal) and if it's for hot or cold days. " +
            "The Outfits tab uses this to pick the right clothes.",
        target = TOUR_ADD_WHEN, page = ClosetAt(ClosetPage.Add(sample = true)),
    ),
    TourStep(
        "6. Save it",
        "Tap \"Save to closet\" and it's added. We won't save this one now. After the tour, tap " +
            "\"Try it with a sample photo\" on this page to do it yourself.",
        target = TOUR_ADD_SAVE, page = ClosetAt(ClosetPage.Add(sample = true)),
    ),

    // Outfits
    TourStep(
        "Outfits",
        when {
            hasSamples -> "Outfit ideas for today, made from the clothes in your closet (right now, the samples)."
            else -> "Outfit ideas for today, made from the clothes in your closet."
        },
        target = tourTabKey(Tab.OUTFITS), corner = 24.dp, page = Tab.OUTFITS,
    ),
    TourStep(
        "Today's weather",
        "Choose your city, or use your location, to get today's weather. Outfits are picked to suit it, " +
            "like warmer layers on cold days. Turn the switch off to see outfits for any weather.",
        target = TOUR_OUTFITS_WEATHER, page = Tab.OUTFITS,
    ),
    TourStep(
        "Where are you going?",
        "Pick a place, like School, Formal or Sport, and the ideas change to fit it. " +
            "Choose Anywhere to see everything.",
        target = TOUR_OUTFITS_OCCASION, page = Tab.OUTFITS,
    ),
    TourStep(
        "Your outfit ideas",
        if (closetEmpty) {
            "Your closet is empty right now. Once you add clothes, outfit ideas show up here: each one is a full " +
                "outfit with colors that go together, and \"Why it works\" explains it in words."
        } else {
            "Each card is a full outfit from your closet with colors that go together, and \"Why it works\" " +
                "explains it in words. Tap \"Categories\" above to choose which kinds of clothes to use."
        },
        missingText = "Once your closet has clothes, outfit ideas show up here, each with \"Why it works\".",
        target = TOUR_OUTFITS_IDEAS, page = Tab.OUTFITS,
    ),

    // The last two tabs
    TourStep(
        "Color wheel",
        "Fine-tune a color by tapping the wheel or moving the sliders, and see which colors match it. " +
            "It starts with the last color you looked at.",
        target = tourTabKey(Tab.WHEEL), corner = 24.dp, page = Tab.WHEEL,
    ),
    TourStep(
        "Settings",
        "Make text bigger or bolder, change the theme (like dark or high contrast), set your type of color vision, " +
            "and turn vibration or motion off. You can watch this tour again from here.",
        target = tourTabKey(Tab.SETTINGS), corner = 24.dp, page = Tab.SETTINGS,
    ),
)

private fun tourTabKey(tab: Tab) = "tab.${tab.name}"

/** A tour step that happens on a certain page inside the Closet tab. */
private data class ClosetAt(val page: ClosetPage)

/** The tabs at the bottom of the screen. Add new features (like the Closet) here later. */
enum class Tab(val label: String, @param:DrawableRes val icon: Int) {
    IDENTIFY("Identify", R.drawable.ic_camera),
    CLOSET("Closet", R.drawable.ic_closet),
    OUTFITS("Outfits", R.drawable.ic_outfit),
    WHEEL("Color wheel", R.drawable.ic_palette),
    SETTINGS("Settings", R.drawable.ic_settings),
}

@Composable
fun App(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    shared: SharedItem? = null,
    onSharedHandled: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableStateOf(Tab.IDENTIFY) }
    // Something shared from another app goes to the shopping check in the Closet tab
    LaunchedEffect(shared) { if (shared != null) tab = Tab.CLOSET }
    // The color currently being looked at, shared between the Identify and Color wheel tabs
    var color by remember { mutableStateOf(RgbColor(0x1E, 0x3A, 0x8A)) }
    // The camera starts off and only runs after the user turns it on (kept when switching tabs)
    var cameraOn by rememberSaveable { mutableStateOf(false) }
    // A photo chosen from the gallery on the Identify tab (kept when switching tabs)
    var identifyPhoto by remember { mutableStateOf<PickedPhoto?>(null) }
    // The digital closet, saved on the phone
    val context = LocalContext.current
    val closet = remember { ClosetRepository(context.applicationContext) }
    // Start downloading the "background remover" right away, so it's ready by the time it's needed
    LaunchedEffect(Unit) { BackgroundRemover.prepare(context) }
    // Today's weather for outfit recommendations
    val weather = remember { WeatherRepository(context.applicationContext) }
    val motion = LocalMotion.current
    // The welcome tour: shown once on the first start, and again when asked for in Settings
    var tourOn by rememberSaveable { mutableStateOf(!settings.tourSeen) }
    // The page the tour wants the Closet tab to show (null when the tour isn't in the Closet)
    var closetTourPage by remember { mutableStateOf<ClosetPage?>(null) }
    val tourSteps = remember(closet.hasSamples, closet.items.isEmpty()) {
        tourSteps(hasSamples = closet.hasSamples, closetEmpty = closet.items.isEmpty())
    }
    val tourTargets = remember { TourTargets() }
    fun finishTour() {
        tourOn = false
        closetTourPage = null
        tab = Tab.IDENTIFY
        if (!settings.tourSeen) onSettingsChange(settings.copy(tourSeen = true))
    }

    val glass = LocalGlass.current
    // In the glass theme the chosen tab is a bright glass bubble inside the glass bar
    val itemColors = if (glass) {
        NavigationBarItemDefaults.colors(
            indicatorColor = Color(0x2E2E3248),   // a soft slate bubble behind the chosen tab
            selectedIconColor = MaterialTheme.colorScheme.onSurface,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        NavigationBarItemDefaults.colors()
    }
    val tabItems: @Composable RowScope.() -> Unit = {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        colors = itemColors,
                        modifier = Modifier.tourTarget(tourTabKey(t)),
                        icon = {
                            // The chosen tab's icon does a little bounce
                            val scale by animateFloatAsState(
                                if (tab == t) 1.2f else 1f,
                                animationSpec = if (motion) spring(dampingRatio = 0.4f, stiffness = 500f) else snap(),
                                label = "tabIcon",
                            )
                            Icon(
                                painterResource(t.icon),
                                contentDescription = null,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                },
                            )
                        },
                        label = { AText(t.label, maxLines = 1) },
                    )
                }
    }

    CompositionLocalProvider(LocalTourTargets provides tourTargets) {
    AppBackground {
    Scaffold(
        // While the tour is showing, screen readers only see the tour, not the app behind it
        modifier = Modifier.fillMaxSize().then(if (tourOn) Modifier.clearAndSetSemantics {} else Modifier),
        containerColor = Color.Transparent,   // the background is drawn by AppBackground
        // With a see-through container, text needs to be told its color (or it would be black on every theme)
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            // A long rounded bar floating above the bottom of the screen, in every theme.
            // Only the glass theme's bar is see-through; the others are solid in the theme's color.
            val highContrast = LocalHighContrast.current
            val dark = LocalDarkTheme.current
            Box(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    // Glass: mostly white so the tab names stay easy to read over the page scrolling behind it
                    color = if (glass) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.surfaceContainer,
                    // A soft shadow lifts the solid bar off the page. Not for glass (a shadow shows through
                    // see-through glass as a gray box), dark (it can't be seen) or high contrast (it has a border).
                    shadowElevation = if (glass || dark || highContrast) 0.dp else 6.dp,
                    border = panelBorder() ?: if (dark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(76.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = tabItems,
                    )
                }
            }
        },
    ) { innerPadding ->
        // Pages go on under the floating tab bar (the space beside and below it shows the page),
        // and each page leaves room at its end so nothing stays hidden behind the bar
        val bottomSpace = innerPadding.calculateBottomPadding()
        val pagePadding = Modifier.padding(top = innerPadding.calculateTopPadding())
        CompositionLocalProvider(LocalBottomBarSpace provides bottomSpace) {
        // Screens fade and rise in when you switch tabs
        AnimatedContent(
            targetState = tab,
            modifier = pagePadding,
            transitionSpec = {
                if (motion) {
                    (fadeIn(tween(250, delayMillis = 60)) + slideInVertically(tween(300)) { it / 20 }) togetherWith
                        fadeOut(tween(120))
                } else {
                    EnterTransition.None togetherWith ExitTransition.None
                }
            },
            label = "tabs",
        ) { shown ->
            when (shown) {
                Tab.IDENTIFY -> IdentifyScreen(
                    color = color,
                    onColorChange = { color = it },
                    onOpenInWheel = { tab = Tab.WHEEL },
                    cameraOn = cameraOn,
                    onCameraOnChange = { cameraOn = it },
                    photo = identifyPhoto,
                    onPhotoChange = { identifyPhoto = it },
                )
                Tab.CLOSET -> ClosetTab(closet, incoming = shared, onIncomingHandled = onSharedHandled, tourPage = closetTourPage)
                Tab.OUTFITS -> RecommendScreen(closet, weather, onGoToCloset = { tab = Tab.CLOSET })
                Tab.WHEEL -> WheelScreen(color = color, onColorChange = { color = it })
                Tab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onChange = onSettingsChange,
                    onShowTour = {
                        tab = Tab.IDENTIFY
                        tourOn = true
                    },
                )
            }
        }
        }
    }
    if (tourOn) TourOverlay(
        tourSteps,
        tourTargets,
        voice = settings.tourVoice,
        onVoiceChange = { onSettingsChange(settings.copy(tourVoice = it)) },
        onPage = { page ->
            when (page) {
                is Tab -> {
                    tab = page
                    closetTourPage = null
                }
                is ClosetAt -> {
                    tab = Tab.CLOSET
                    closetTourPage = page.page
                }
            }
        },
        onFinish = ::finishTour,
    )
    }
    }
}
