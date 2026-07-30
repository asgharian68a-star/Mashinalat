package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.UserRole
import com.example.ui.theme.IndustrialOrange

enum class ScreenTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("Home", Icons.Default.Home, Icons.Outlined.Home),
    MAP("Live Map", Icons.Default.Map, Icons.Outlined.Map),
    RENTAL("Rental", Icons.Default.Agriculture, Icons.Outlined.Agriculture),
    BUY_SELL("Buy & Sell", Icons.Default.ShoppingCart, Icons.Outlined.ShoppingCart),
    MATERIALS("Materials", Icons.Default.Category, Icons.Outlined.Category),
    MAINTENANCE("Maintenance", Icons.Default.Build, Icons.Outlined.Build),
    PARTS("Parts", Icons.Default.Settings, Icons.Outlined.Settings),
    WORKFORCE("Workforce", Icons.Default.Engineering, Icons.Outlined.Engineering),
    PROJECTS("Projects", Icons.Default.Architecture, Icons.Outlined.Architecture),
    TENDERS_AUCTIONS("Tenders", Icons.Default.Gavel, Icons.Outlined.Gavel),
    COMMUNICATIONS("Messages", Icons.Default.Forum, Icons.Outlined.Forum),
    AI_HUB("AI Assistant", Icons.Default.AutoAwesome, Icons.Outlined.AutoAwesome),
    ADMIN_PANEL("Admin Panel", Icons.Default.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    USER_PANEL("My Panel", Icons.Default.Dashboard, Icons.Outlined.Dashboard),
    PROFILE("Profile", Icons.Default.Person, Icons.Outlined.Person)
}

@Composable
fun AppBottomNav(
    currentTab: ScreenTab,
    currentRole: UserRole,
    onTabSelected: (ScreenTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_bottom_nav"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        ScreenTab.entries.forEach { tab ->
            val isSelected = currentTab == tab
            val tabTitle = if (tab == ScreenTab.USER_PANEL) {
                when (currentRole) {
                    UserRole.CUSTOMER -> "My Bookings"
                    UserRole.MACHINE_OWNER -> "Fleet Panel"
                    UserRole.CONTRACTOR -> "Projects"
                    UserRole.COMPANY -> "Company"
                    UserRole.WORKER -> "Workforce"
                    UserRole.OPERATOR -> "Operator"
                    UserRole.MECHANIC -> "Mechanic"
                    UserRole.PARTS_SELLER, UserRole.SPARE_PARTS_SELLER -> "Parts Store"
                    UserRole.WORKSHOP -> "Workshop"
                    UserRole.TRANSPORT_COMPANY -> "Haulage"
                    UserRole.ADMINISTRATOR -> "Admin Panel"
                }
            } else {
                tab.title
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tabTitle
                    )
                },
                label = {
                    Text(text = tabTitle, style = MaterialTheme.typography.labelSmall)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = IndustrialOrange,
                    selectedTextColor = IndustrialOrange,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
