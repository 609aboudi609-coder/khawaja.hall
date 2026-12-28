package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.BuffetScreen
import com.example.ui.screens.DebtsScreen
import com.example.ui.screens.FloorPlanScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BgRail
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletTournament

enum class KhawajaTab(val label: String, val icon: ImageVector) {
    FLOOR("الصالة", Icons.Outlined.SportsEsports),
    BUFFET("المقصف", Icons.Outlined.LocalCafe),
    DEBTS("الديون", Icons.Outlined.AccountBalanceWallet),
    LEDGER("الصندوق", Icons.Outlined.PointOfSale),
    BOOKINGS("الحجوزات", Icons.Outlined.CalendarMonth),
    TOURNAMENTS("البطولات", Icons.Outlined.EmojiEvents),
    SETTINGS("الإعدادات", Icons.Outlined.Settings),
}

@Composable
fun AlKhawajaApp(
    viewModel: KhawajaViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val nowMs by viewModel.nowMs.collectAsStateWithLifecycle()
    val alerts by viewModel.activeAlerts.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(KhawajaTab.FLOOR) }
    var showMoreHub by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage!!)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = currentTab != KhawajaTab.FLOOR || showMoreHub) {
        if (showMoreHub) showMoreHub = false else currentTab = KhawajaTab.FLOOR
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
    ) {
        val isExpanded = maxWidth >= 680.dp

        Scaffold(
            containerColor = BgObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (isExpanded) 8.dp else 82.dp),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = BgRail,
                            contentColor = TextPrimary,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(90.dp),
                        ) {
                            Spacer(Modifier.height(10.dp))
                            Image(
                                painter = painterResource(R.drawable.ic_khawaja_mark),
                                contentDescription = "شعار صالة الخواجة",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(Modifier.height(14.dp))
                            KhawajaTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        showMoreHub = false
                                        currentTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = SteelBlue,
                                        selectedTextColor = SteelBlue,
                                        indicatorColor = SteelContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                    ),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(BorderSubtle),
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (showMoreHub && !isExpanded) {
                            MoreSectionsHub(
                                uiState = uiState,
                                onOpenTab = { tab ->
                                    showMoreHub = false
                                    currentTab = tab
                                },
                            )
                        } else {
                            when (currentTab) {
                                KhawajaTab.FLOOR -> FloorPlanScreen(
                                    uiState = uiState,
                                    nowMs = nowMs,
                                    alerts = alerts,
                                    viewModel = viewModel,
                                    onNavigateBookings = {
                                        showMoreHub = false
                                        currentTab = KhawajaTab.BOOKINGS
                                    },
                                    onNavigateTournaments = {
                                        showMoreHub = false
                                        currentTab = KhawajaTab.TOURNAMENTS
                                    },
                                )
                                KhawajaTab.BUFFET -> BuffetScreen(uiState = uiState, viewModel = viewModel)
                                KhawajaTab.DEBTS -> DebtsScreen(uiState = uiState, viewModel = viewModel)
                                KhawajaTab.LEDGER -> LedgerScreen(uiState = uiState, viewModel = viewModel)
                                KhawajaTab.BOOKINGS -> BookingsScreen(uiState = uiState, viewModel = viewModel)
                                KhawajaTab.TOURNAMENTS -> TournamentsScreen(uiState = uiState, viewModel = viewModel)
                                KhawajaTab.SETTINGS -> SettingsScreen(uiState = uiState, viewModel = viewModel)
                            }
                        }
                    }
                }

                // Floating Frosted-Glass Bottom Navigation Pill Bar (Compact / Phone)
                if (!isExpanded) {
                    FloatingGlassBottomBar(
                        currentTab = currentTab,
                        showMoreHub = showMoreHub,
                        onSelectTab = { tab ->
                            showMoreHub = false
                            currentTab = tab
                        },
                        onSelectMore = { showMoreHub = true },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomBar(
    currentTab: KhawajaTab,
    showMoreHub: Boolean,
    onSelectTab: (KhawajaTab) -> Unit,
    onSelectMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val compactTabs = listOf(
        KhawajaTab.FLOOR,
        KhawajaTab.BUFFET,
        KhawajaTab.DEBTS,
        KhawajaTab.LEDGER,
    )
    val moreActive = showMoreHub || currentTab in listOf(
        KhawajaTab.BOOKINGS,
        KhawajaTab.TOURNAMENTS,
        KhawajaTab.SETTINGS,
    )

    Surface(
        color = Color(0xE00F131A), // frosted dark glass ~88% opacity
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.11f)),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            compactTabs.forEach { tab ->
                val selected = !showMoreHub && currentTab == tab
                GlassNavItem(
                    label = tab.label,
                    icon = tab.icon,
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                )
            }
            GlassNavItem(
                label = "المزيد",
                icon = Icons.Outlined.GridView,
                selected = moreActive,
                onClick = onSelectMore,
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_more"),
            )
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.12f) else Color.Transparent,
        label = "navPillBg",
    )
    val tintColor by animateColorAsState(
        targetValue = if (selected) Color.White else TextMuted,
        label = "navPillTint",
    )

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(21.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = tintColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(SteelBlue),
                )
            }
        }
    }
}

@Composable
private fun MoreSectionsHub(
    uiState: KhawajaUiState,
    onOpenTab: (KhawajaTab) -> Unit,
) {
    val upcomingCount = uiState.reservations.count { it.status == "UPCOMING" }
    val activeTournaments = uiState.tournaments.count { it.status == "ACTIVE" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("أقسام صالة الخواجة", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text("إدارة الحجوزات، البطولات، الأسعار، الصور، والنسخ الاحتياطي", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

        HubCard(
            title = "الحجوزات الذكية",
            subtitle = "منع التداخل تلقائياً وتتبع العربون • $upcomingCount حجز قادم",
            icon = Icons.Rounded.CalendarMonth,
            accent = AmberWarn,
            onClick = { onOpenTab(KhawajaTab.BOOKINGS) },
        )
        HubCard(
            title = "البطولات والقرعة",
            subtitle = "خروج المغلوب وتحديد الفائز تلقائياً • $activeTournaments بطولة جارية",
            icon = Icons.Rounded.EmojiEvents,
            accent = VioletTournament,
            onClick = { onOpenTab(KhawajaTab.TOURNAMENTS) },
        )
        HubCard(
            title = "الإعدادات والأسعار والصور",
            subtitle = "أسعار الليرة السورية، صور الأجهزة، والتصدير/الاستعادة (JSON)",
            icon = Icons.Rounded.Settings,
            accent = EmeraldReady,
            onClick = { onOpenTab(KhawajaTab.SETTINGS) },
        )
    }
}

@Composable
private fun HubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = SurfaceSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.padding(12.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
