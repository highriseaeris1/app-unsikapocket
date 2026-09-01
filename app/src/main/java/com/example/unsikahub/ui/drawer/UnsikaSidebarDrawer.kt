package com.example.unsikahub.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unsikahub.R
import com.example.unsikahub.model.PortalItem

@Composable
fun UnsikaSidebarDrawer(
    currentPortal: PortalItem?,
    isDesktopMode: Boolean,
    isTopBarVisible: Boolean,
    onSelectHome: () -> Unit,
    onSelectPortal: (PortalItem) -> Unit,
    onReload: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleTopBarVisible: () -> Unit,
    onOpenRedactionSettings: () -> Unit,
    onClearCache: () -> Unit,
    onShare: () -> Unit,
    onOpenExternal: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        modifier = modifier
            .width(320.dp)
            .fillMaxHeight(),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            // Drawer Header with Unsika University Branding
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_unsika_logo),
                                    contentDescription = "Logo Unsika",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Universitas Singaperbangsa Karawang",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Beranda (Home)
            NavigationDrawerItem(
                label = { Text(stringResource(id = R.string.home_title), fontWeight = FontWeight.Medium) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_home),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                },
                selected = currentPortal == null,
                onClick = onSelectHome,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Section 1: Portal Akademik UNSIKA
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.portal_unsika_section),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            PortalItem.UNSIKA_PORTALS.forEach { portal ->
                val isSelected = currentPortal?.id == portal.id
                val accentColor = Color(portal.accentColorHex)

                NavigationDrawerItem(
                    label = {
                        Column {
                            Text(portal.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                            Text(
                                portal.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    },
                    icon = {
                        Icon(
                            painter = painterResource(id = portal.iconRes),
                            contentDescription = portal.title,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    selected = isSelected,
                    onClick = { onSelectPortal(portal) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Section 2: Google Workspace & Tools (Including Gmail)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(id = R.string.google_workspace_section),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            PortalItem.GOOGLE_PORTALS.forEach { portal ->
                val isSelected = currentPortal?.id == portal.id
                val accentColor = Color(portal.accentColorHex)

                NavigationDrawerItem(
                    label = {
                        Column {
                            Text(portal.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                            Text(
                                portal.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    },
                    icon = {
                        Icon(
                            painter = painterResource(id = portal.iconRes),
                            contentDescription = portal.title,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    selected = isSelected,
                    onClick = { onSelectPortal(portal) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Section 3: Web Controls & Utilities (Always accessible)
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(id = R.string.web_controls_section),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            // Redaction Settings Item
            NavigationDrawerItem(
                label = { Text("Redaksi Data Sensitif", fontWeight = FontWeight.Medium) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onOpenRedactionSettings,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Reload action
            NavigationDrawerItem(
                label = { Text(stringResource(id = R.string.action_reload)) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onReload,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Desktop Mode toggle item
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleDesktopMode() },
                color = if (isDesktopMode) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_desktop),
                            contentDescription = null,
                            tint = if (isDesktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = stringResource(id = R.string.action_desktop_mode),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isDesktopMode) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Switch(
                        checked = isDesktopMode,
                        onCheckedChange = { onToggleDesktopMode() },
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Top Bar visibility toggle item
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleTopBarVisible() },
                color = if (!isTopBarVisible) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f) else Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_menu),
                            contentDescription = null,
                            tint = if (!isTopBarVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "Tampilkan Top Bar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Switch(
                        checked = isTopBarVisible,
                        onCheckedChange = { onToggleTopBarVisible() },
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Clear cache action
            NavigationDrawerItem(
                label = { Text(stringResource(id = R.string.action_clear_cache)) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onClearCache,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Share action
            NavigationDrawerItem(
                label = { Text(stringResource(id = R.string.action_share)) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onShare,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Open external
            NavigationDrawerItem(
                label = { Text(stringResource(id = R.string.action_open_browser)) },
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_open_in_browser),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                selected = false,
                onClick = onOpenExternal,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
