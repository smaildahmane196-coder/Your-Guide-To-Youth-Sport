package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.ui.theme.BecharBorder
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharLine
import com.example.ui.theme.BecharMintNav
import com.example.ui.theme.BecharWhite

private data class NavItemData(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun BecharTopBar(
    language: AppLanguage,
    strings: LocalizedStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BecharWhite,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_youth_space_logo),
                contentDescription = strings.appTitle,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(52.dp)
                    .width(126.dp)
            )
            LanguageTogglePill(
                language = language,
                onLanguageChange = onLanguageChange
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(28.dp))
                .background(BecharWhite)
                .border(1.dp, BecharBorder, RoundedCornerShape(28.dp))
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LangSegment(
                label = "EN",
                selected = language == AppLanguage.EN,
                testTag = "lang_en_button",
                onClick = { onLanguageChange(AppLanguage.EN) }
            )
            LangSegment(
                label = "AR",
                selected = language == AppLanguage.AR,
                testTag = "lang_ar_button",
                onClick = { onLanguageChange(AppLanguage.AR) }
            )
        }
    }
}

@Composable
private fun LangSegment(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (selected) BecharGreen else Color.Transparent, label = "langBg")
    val fg by animateColorAsState(if (selected) BecharWhite else BecharDeepTeal, label = "langFg")
    Box(
        modifier = Modifier
            .testTag(testTag)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun FloatingBottomNav(
    current: AppDestination,
    strings: LocalizedStrings,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItemData(AppDestination.HOME, strings.homeNav, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
        NavItemData(AppDestination.FACILITIES, strings.facilitiesNav, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_facilities"),
        NavItemData(AppDestination.COURSES, strings.coursesNav, Icons.Rounded.School, Icons.Outlined.School, "nav_courses"),
        NavItemData(AppDestination.BOOKINGS, strings.bookingsNav, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_bookings"),
        NavItemData(AppDestination.PROFILE, strings.profileNav, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
    )

    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = BecharWhite,
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ambientColor = BecharDeepTeal.copy(alpha = 0.14f),
                spotColor = BecharDeepTeal.copy(alpha = 0.14f)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.75.dp, color = BecharLine.copy(alpha = 0.8f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = current == item.destination
                    val bg by animateColorAsState(if (selected) BecharGreen else Color.Transparent, label = "navBg")
                    val fg by animateColorAsState(if (selected) BecharWhite else BecharDeepTeal, label = "navFg")
                    Column(
                        modifier = Modifier
                            .weight(if (selected) 1.38f else 1f)
                            .height(64.dp)
                            .testTag(item.testTag)
                            .clip(RoundedCornerShape(32.dp))
                            .background(bg)
                            .clickable { onSelect(item.destination) }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = fg,
                            modifier = Modifier.size(25.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BecharNavigationRail(
    current: AppDestination,
    strings: LocalizedStrings,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavItemData(AppDestination.HOME, strings.homeNav, Icons.Rounded.Home, Icons.Outlined.Home, "rail_home"),
        NavItemData(AppDestination.FACILITIES, strings.facilitiesNav, Icons.Rounded.Explore, Icons.Outlined.Explore, "rail_facilities"),
        NavItemData(AppDestination.COURSES, strings.coursesNav, Icons.Rounded.School, Icons.Outlined.School, "rail_courses"),
        NavItemData(AppDestination.BOOKINGS, strings.bookingsNav, Icons.Rounded.GridView, Icons.Outlined.GridView, "rail_bookings"),
        NavItemData(AppDestination.PROFILE, strings.profileNav, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "rail_profile")
    )

    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = BecharMintNav
    ) {
        Spacer(Modifier.height(12.dp))
        items.forEach { item ->
            val selected = current == item.destination
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(item.destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = BecharWhite,
                    selectedTextColor = BecharDeepTeal,
                    indicatorColor = BecharGreen,
                    unselectedIconColor = BecharDeepTeal,
                    unselectedTextColor = BecharDeepTeal
                ),
                modifier = Modifier
                    .width(76.dp)
                    .testTag(item.testTag)
            )
        }
    }
}
