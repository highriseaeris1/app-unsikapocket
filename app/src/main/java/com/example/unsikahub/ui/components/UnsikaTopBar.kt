package com.example.unsikahub.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.unsikahub.R
import com.example.unsikahub.model.PortalItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnsikaTopBar(
    currentPortal: PortalItem?,
    pageTitle: String?,
    isDesktopMode: Boolean,
    onMenuClick: () -> Unit,
    onHomeClick: () -> Unit,
    onReloadClick: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleHideTopBar: () -> Unit,
    onOpenRedactionSettings: () -> Unit,
    onCopyUrlClick: () -> Unit,
    onShareUrlClick: () -> Unit,
    onOpenInBrowserClick: () -> Unit,
    onClearCacheClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenuDropdown by remember { mutableStateOf(false) }

    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        ),
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_menu),
                    contentDescription = "Buka Menu Sidebar",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Column {
                Text(
                    text = currentPortal?.title ?: stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (currentPortal != null) {
                    Text(
                        text = if (!pageTitle.isNullOrBlank() && pageTitle != currentPortal.title) pageTitle else currentPortal.url.removePrefix("https://"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Portal Terpadu Mahasiswa & Dosen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        },
        actions = {
            if (currentPortal != null) {
                // Home shortcut
                IconButton(onClick = onHomeClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_home),
                        contentDescription = "Kembali ke Beranda",
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Reload button
                IconButton(onClick = onReloadClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = stringResource(id = R.string.action_reload),
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Desktop mode toggle
                IconButton(onClick = onToggleDesktopMode) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_desktop),
                        contentDescription = stringResource(id = R.string.action_desktop_mode),
                        tint = if (isDesktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // More overflow menu
                Box {
                    IconButton(onClick = { showMenuDropdown = !showMenuDropdown }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_share),
                            contentDescription = "Opsi Lainnya",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenuDropdown,
                        onDismissRequest = { showMenuDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_hide_top_bar)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_desktop),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onToggleHideTopBar()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_redaction_settings)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_shield),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onOpenRedactionSettings()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_copy_link)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_content_copy),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onCopyUrlClick()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_share)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_share),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onShareUrlClick()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_open_browser)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_open_in_browser),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onOpenInBrowserClick()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.action_clear_cache)) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_delete),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showMenuDropdown = false
                                onClearCacheClick()
                            }
                        )
                    }
                }
            } else {
                // On Home screen: Redaction button + Reload button
                IconButton(onClick = onOpenRedactionSettings) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield),
                        contentDescription = "Redaksi Data",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = onReloadClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = "Segarkan",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    )
}
