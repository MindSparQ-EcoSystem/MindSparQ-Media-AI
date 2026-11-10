package com.prime.media.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prime.media.R
import com.prime.media.library.RouteLibrary
import com.prime.media.local.RouteAlbums
import com.prime.media.local.RouteArtists
import com.prime.media.local.RouteFolders
import com.prime.media.local.RouteGenres
import com.prime.media.local.videos.RouteVideos
import com.prime.media.old.directory.store.Audios
import com.prime.media.playlists.RoutePlaylists
import com.prime.media.settings.RouteSettings
import com.prime.media.soundstudio.RouteSoundStudio
import com.zs.core_ui.AppTheme

/**
 * Data item representing a single navigation destination in the Morphing Capsule Tab Bar.
 */
data class CapsuleNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val subRoutes: List<String> = emptyList()
)

/**
 * Returns the default items for the primary navigation destinations.
 */
@Composable
fun rememberDefaultCapsuleNavItems(): List<CapsuleNavItem> {
    val homeTitle = stringResource(R.string.home)
    val mediaLibraryTitle = stringResource(R.string.audio_and_video)
    val settingsTitle = stringResource(R.string.settings)

    return remember(homeTitle, mediaLibraryTitle, settingsTitle) {
        listOf(
            CapsuleNavItem(
                route = RouteLibrary(),
                title = homeTitle,
                icon = Icons.Outlined.Home,
                selectedIcon = Icons.Filled.Home,
                subRoutes = listOf(
                    RouteFolders(),
                    RoutePlaylists(),
                    RouteAlbums(),
                    RouteArtists(),
                    RouteGenres(),
                    Audios.route
                )
            ),
            CapsuleNavItem(
                route = RouteVideos(),
                title = mediaLibraryTitle,
                icon = Icons.Outlined.PermMedia,
                selectedIcon = Icons.Filled.PermMedia
            ),
            CapsuleNavItem(
                route = RouteSoundStudio(),
                title = "Sound",
                icon = Icons.Outlined.GraphicEq,
                selectedIcon = Icons.Filled.GraphicEq
            ),
            CapsuleNavItem(
                route = RouteSettings(),
                title = settingsTitle,
                icon = Icons.Outlined.Settings,
                selectedIcon = Icons.Filled.Settings
            )
        )
    }
}

/**
 * Floating Morphing Bottom Navigation / Capsule Tab Bar.
 *
 * Implements an expanding capsule / pill design:
 * - Unselected tabs display clean, minimalist icons.
 * - Selected tab morphs into a rounded capsule pill displaying Icon + Label + tactile indicator dot.
 * - Smooth spring-based width expansion and horizontal cross-fade animation.
 * - Cohesive with both Day (Light Mode) and Night (Midnight Violet Dark Mode) design tokens.
 */
@Composable
fun MorphingCapsuleNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    items: List<CapsuleNavItem> = rememberDefaultCapsuleNavItems(),
    capsuleModifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isLight = colors.isLight

    // Container Colors matching UI tokens
    val containerBackground = if (isLight) Color.White.copy(alpha = 0.96f) else Color(0xFF1C1530).copy(alpha = 0.96f)
    val containerBorder = if (isLight) Color(0xFFECE6FB) else Color(0xFF281E45)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = containerBackground,
            border = BorderStroke(1.dp, containerBorder),
            elevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = if (isLight) Color(0x18000000) else Color(0x40000000),
                    spotColor = if (isLight) Color(0x28000000) else Color(0x60000000)
                )
                .clip(CircleShape)
                .then(capsuleModifier)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route || currentRoute in item.subRoutes
                    MorphingCapsuleTabItem(
                        item = item,
                        isSelected = isSelected,
                        onClick = { onNavigate(item.route) },
                        isLight = isLight,
                        accentColor = colors.accent
                    )
                }
            }
        }
    }
}

/**
 * Individual Morphing Tab Item in the Capsule Tab Bar.
 */
@Composable
private fun MorphingCapsuleTabItem(
    item: CapsuleNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    isLight: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    // Dynamic Token Colors
    val activeContentColor = if (isLight) Color(0xFF6A2C91) else Color(0xFFBB86FC)
    val inactiveContentColor = if (isLight) Color(0xFF757085) else Color(0xFFA098BA)
    val pillBackgroundColor = if (isLight) Color(0xFFECE6FB) else Color(0xFF2D214E)
    val indicatorDotColor = if (isLight) Color(0xFFFF6FA5) else Color(0xFFFF79C6)

    val animatedBgColor by animateColorAsState(
        targetValue = if (isSelected) pillBackgroundColor else Color.Transparent,
        animationSpec = tween(durationMillis = 240),
        label = "pill_bg_color"
    )

    val animatedContentColor by animateColorAsState(
        targetValue = if (isSelected) activeContentColor else inactiveContentColor,
        animationSpec = tween(durationMillis = 200),
        label = "pill_content_color"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(animatedBgColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = animatedContentColor),
                role = Role.Tab,
                onClick = onClick
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .padding(
                horizontal = if (isSelected) 14.dp else 10.dp,
                vertical = 8.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.icon,
                contentDescription = item.title,
                tint = animatedContentColor,
                modifier = Modifier.size(22.dp)
            )

            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(animationSpec = tween(220, delayMillis = 60)) + expandHorizontally(
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
                ),
                exit = fadeOut(animationSpec = tween(120)) + shrinkHorizontally(
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = item.title,
                        color = animatedContentColor,
                        style = AppTheme.typography.caption.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    // Tactile indicator dot matching design
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .shadow(1.5.dp, CircleShape)
                            .background(
                                color = if (isLight) Color.White else indicatorDotColor,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
