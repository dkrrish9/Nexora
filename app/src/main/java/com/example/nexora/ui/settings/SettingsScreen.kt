package com.example.nexora.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.core.sync.SyncViewModel
import com.example.nexora.core.sync.SyncState
import com.example.nexora.core.theme.LocalReduceAnimations
import com.example.nexora.core.theme.LocalSpacing
import com.example.nexora.core.theme.ThemeMode
import com.example.nexora.core.theme.ThemeViewModel
import com.example.nexora.features.dashboard.domain.model.NotificationPreferences
import com.example.nexora.features.dashboard.domain.model.PrivacySettings
import com.example.nexora.ui.components.DeleteConfirmationDialog
import com.example.nexora.ui.components.NexoraBackground
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToDeveloperDashboard: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel(),
    profileViewModel: com.example.nexora.features.dashboard.presentation.profile.ProfileViewModel = hiltViewModel()
) {
    val isDeveloper by viewModel.isDeveloper.collectAsState()
    val subScreen by viewModel.currentSubScreen.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val reduceAnimations = LocalReduceAnimations.current
    val language by themeViewModel.language.collectAsState()
    val context = LocalContext.current

    androidx.activity.compose.BackHandler(enabled = true) {
        if (subScreen != null) {
            viewModel.navigateToSubScreen(null)
        } else {
            onNavigateBack()
        }
    }

    // Dialog flags
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }

    // Navigation and screen wrapping
    val title = when (subScreen) {
        null -> "Settings"
        SettingsSubScreen.Appearance -> "Appearance"
        SettingsSubScreen.Language -> "Language"
        SettingsSubScreen.Downloads -> "Downloads"
        SettingsSubScreen.Privacy -> "Privacy"
        SettingsSubScreen.Notifications -> "Notifications"
        SettingsSubScreen.Account -> "Account"
        SettingsSubScreen.Storage -> "Storage"
        SettingsSubScreen.Accessibility -> "Accessibility"
        SettingsSubScreen.About -> "About Nexora"
        SettingsSubScreen.SyncDashboard -> "Offline Sync"
        SettingsSubScreen.Widgets -> "Widgets"
        SettingsSubScreen.DeveloperDashboard -> "Developer Dashboard"
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(title.localized(), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (subScreen != null) {
                            viewModel.navigateToSubScreen(null)
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back".localized())
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        // Animated transition for sub-screens
        val transitionDuration = if (reduceAnimations) 0 else 300
        
        AnimatedContent(
            targetState = subScreen,
            transitionSpec = {
                if (targetState == null) {
                    slideInHorizontally(animationSpec = tween(transitionDuration)) { -it } + fadeIn(animationSpec = tween(transitionDuration)) togetherWith
                            slideOutHorizontally(animationSpec = tween(transitionDuration)) { it } + fadeOut(animationSpec = tween(transitionDuration))
                } else {
                    slideInHorizontally(animationSpec = tween(transitionDuration)) { it } + fadeIn(animationSpec = tween(transitionDuration)) togetherWith
                            slideOutHorizontally(animationSpec = tween(transitionDuration)) { -it } + fadeOut(animationSpec = tween(transitionDuration))
                }
            },
            label = "SettingsScreenTransition"
        ) { activeScreen ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (activeScreen) {
                    null -> SettingsHomeScreen(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onNavigate = { 
                            if (it == SettingsSubScreen.DeveloperDashboard) {
                                onNavigateToDeveloperDashboard()
                            } else {
                                viewModel.navigateToSubScreen(it)
                            }
                        },
                        language = language,
                        isDeveloper = isDeveloper
                    )
                    SettingsSubScreen.DeveloperDashboard -> {} // Handled in interceptor
                    SettingsSubScreen.Appearance -> AppearanceScreen(themeViewModel = themeViewModel, language = language)
                    SettingsSubScreen.Language -> LanguageScreen(themeViewModel = themeViewModel, language = language)
                    SettingsSubScreen.Downloads -> DownloadsScreen(viewModel = viewModel, language = language)
                    SettingsSubScreen.Privacy -> PrivacyScreen(viewModel = viewModel, language = language)
                    SettingsSubScreen.Notifications -> NotificationsScreen(viewModel = viewModel, language = language)
                    SettingsSubScreen.Account -> AccountScreen(
                        viewModel = viewModel,
                        onExportData = { profileViewModel.exportData(context) },
                        onLogout = { showLogoutConfirm = true },
                        onDeleteAccount = { showDeleteAccountConfirm = true },
                        language = language
                    )
                    SettingsSubScreen.Storage -> StorageScreen(viewModel = viewModel, language = language)
                    SettingsSubScreen.Accessibility -> AccessibilityScreen(viewModel = viewModel, language = language)
                    SettingsSubScreen.About -> AboutScreen(language = language, viewModel = viewModel)
                    SettingsSubScreen.SyncDashboard -> SyncDashboardScreen(language = language)
                    SettingsSubScreen.Widgets -> WidgetsSettingsScreen(viewModel = viewModel, language = language)
                }
            }
        }
    }

    if (showLogoutConfirm) {
        DeleteConfirmationDialog(
            title = "Sign Out".localized(language),
            message = "Are you sure you want to sign out of Nexora?".localized(language),
            onConfirm = {
                showLogoutConfirm = false
                viewModel.logout()
                onNavigateBack()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }

    if (showDeleteAccountConfirm) {
        DeleteConfirmationDialog(
            title = "Delete Account".localized(language),
            message = "Are you sure you want to delete your account? This action is permanent and cannot be undone.".localized(language),
            onConfirm = {
                showDeleteAccountConfirm = false
                viewModel.logout()
                onNavigateBack()
            },
            onDismiss = { showDeleteAccountConfirm = false }
        )
    }
}

data class SettingsCategoryItem(
    val screen: SettingsSubScreen,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val keywords: List<String>
)

// ═══════════════════════════════════════════════════════════════
//  SETTINGS HOME SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun SettingsHomeScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onNavigate: (SettingsSubScreen) -> Unit,
    language: String,
    isDeveloper: Boolean
) {
    val spacing = LocalSpacing.current
    val focusManager = LocalFocusManager.current

    // Build the list of settings categories
    val categories = remember(isDeveloper) {
        val list = mutableListOf(
            SettingsCategoryItem(
                screen = SettingsSubScreen.Appearance,
                icon = Icons.Outlined.Palette,
                title = "Appearance",
                subtitle = "Customize themes and colors",
                keywords = listOf("dark mode", "light mode", "theme", "colors", "material you", "font size", "display density")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Language,
                icon = Icons.Outlined.Translate,
                title = "Language",
                subtitle = "Choose your language",
                keywords = listOf("language", "hindi", "english", "translate")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Downloads,
                icon = Icons.Outlined.Download,
                title = "Downloads",
                subtitle = "Manage downloads",
                keywords = listOf("downloads", "pdfs", "certificates", "syllabus", "offline files")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Privacy,
                icon = Icons.Outlined.Lock,
                title = "Privacy",
                subtitle = "Control your profile visibility",
                keywords = listOf("privacy", "visibility", "hide phone", "hide email", "profile settings")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Notifications,
                icon = Icons.Outlined.Notifications,
                title = "Notifications",
                subtitle = "Notification settings",
                keywords = listOf("notifications", "alerts", "alarms", "assignments", "exams")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Account,
                icon = Icons.Outlined.Person,
                title = "Account",
                subtitle = "Manage accounts and security",
                keywords = listOf("account", "sign out", "logout", "delete account", "device info")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Storage,
                icon = Icons.Outlined.Storage,
                title = "Storage",
                subtitle = "Database and cache sizes",
                keywords = listOf("storage", "cache", "clear cache", "database size", "optimize")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Accessibility,
                icon = Icons.Outlined.Accessibility,
                title = "Accessibility",
                subtitle = "Accessibility controls",
                keywords = listOf("accessibility", "high contrast", "reduce animations", "touch targets", "larger text")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.About,
                icon = Icons.Outlined.Info,
                title = "About Nexora",
                subtitle = "App info and licenses",
                keywords = listOf("about", "version", "licenses", "feedback", "iiit lucknow")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.SyncDashboard,
                icon = Icons.Outlined.Sync,
                title = "Offline Sync",
                subtitle = "Intelligent sync and offline status",
                keywords = listOf("sync", "offline", "connection", "pending", "upload", "workmanager", "save")
            ),
            SettingsCategoryItem(
                screen = SettingsSubScreen.Widgets,
                icon = Icons.Outlined.Widgets,
                title = "Widgets",
                subtitle = "Home screen widget preferences",
                keywords = listOf("widget", "home screen", "classes", "attendance", "mess", "assignment", "refresh")
            )
        )
        
        if (isDeveloper) {
            val devCategory = SettingsCategoryItem(
                screen = SettingsSubScreen.DeveloperDashboard,
                icon = Icons.Outlined.Code,
                title = "Developer Dashboard",
                subtitle = "Manage bugs, reviews, and roles",
                keywords = listOf("developer", "assign roles", "roles", "admin", "bugs", "reviews")
            )
            list.add(devCategory)
        }
        
        list
    }

    // Filter categories based on search query
    val filteredCategories = remember(searchQuery, categories) {
        if (searchQuery.isBlank()) {
            categories
        } else {
            categories.filter { category ->
                category.title.contains(searchQuery, ignoreCase = true) ||
                        category.subtitle.contains(searchQuery, ignoreCase = true) ||
                        category.keywords.any { it.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.medium)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = spacing.small),
            placeholder = { Text("Search Settings...".localized()) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear".localized())
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
        )

        Spacer(modifier = Modifier.height(spacing.small))

        if (filteredCategories.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No matching settings found".localized(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                val appearanceLang = filteredCategories.filter { it.screen == SettingsSubScreen.Appearance || it.screen == SettingsSubScreen.Language || it.screen == SettingsSubScreen.Widgets }
                val privacyNotif = filteredCategories.filter { it.screen == SettingsSubScreen.Privacy || it.screen == SettingsSubScreen.Notifications }
                val dataStorage = filteredCategories.filter { it.screen == SettingsSubScreen.Downloads || it.screen == SettingsSubScreen.Storage || it.screen == SettingsSubScreen.SyncDashboard }
                val systemHelp = filteredCategories.filter { it.screen == SettingsSubScreen.Accessibility || it.screen == SettingsSubScreen.Account || it.screen == SettingsSubScreen.About }
                val developerGroup = filteredCategories.filter { it.screen == SettingsSubScreen.DeveloperDashboard }

                if (appearanceLang.isNotEmpty()) {
                    item {
                        SettingsGroupCard(title = "Appearance & Language".localized()) {
                            appearanceLang.forEach { item ->
                                SettingsRow(item = item, onClick = { onNavigate(item.screen) })
                            }
                        }
                    }
                }

                if (privacyNotif.isNotEmpty()) {
                    item {
                        SettingsGroupCard(title = "Privacy & Safety".localized()) {
                            privacyNotif.forEach { item ->
                                SettingsRow(item = item, onClick = { onNavigate(item.screen) })
                            }
                        }
                    }
                }

                if (dataStorage.isNotEmpty()) {
                    item {
                        SettingsGroupCard(title = "Data, Storage & Sync".localized()) {
                            dataStorage.forEach { item ->
                                SettingsRow(item = item, onClick = { onNavigate(item.screen) })
                            }
                        }
                    }
                }

                if (systemHelp.isNotEmpty()) {
                    item {
                        SettingsGroupCard(title = "System & Support".localized()) {
                            systemHelp.forEach { item ->
                                SettingsRow(item = item, onClick = { onNavigate(item.screen) })
                            }
                        }
                    }
                }

                if (developerGroup.isNotEmpty()) {
                    item {
                        SettingsGroupCard(title = "Developer".localized()) {
                            developerGroup.forEach { item ->
                                SettingsRow(item = item, onClick = { onNavigate(item.screen) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = LocalSpacing.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp, bottom = 4.dp, top = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(vertical = spacing.small),
                content = content
            )
        }
    }
}

@Composable
fun SettingsRow(
    item: SettingsCategoryItem,
    onClick: () -> Unit
) {
    val improveTouchTargets = com.example.nexora.core.theme.LocalImproveTouchTargets.current
    val verticalPadding = if (improveTouchTargets) 24.dp else 12.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title.localized(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = item.subtitle.localized(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  1. APPEARANCE SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun AppearanceScreen(themeViewModel: ThemeViewModel, language: String) {
    val spacing = LocalSpacing.current
    val currentTheme by themeViewModel.themeMode.collectAsState()
    val dynamicColor by themeViewModel.dynamicColorEnabled.collectAsState()
    val fontSize by themeViewModel.fontSize.collectAsState()
    val displayDensity by themeViewModel.displayDensity.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large) // Add bottom padding for better scroll feel
    ) {
        SettingsGroupCard(title = "Theme".localized()) {
            ThemeRadioRow("System Default".localized(), currentTheme == ThemeMode.SYSTEM) { themeViewModel.setThemeMode(ThemeMode.SYSTEM) }
            ThemeRadioRow("Light".localized(), currentTheme == ThemeMode.LIGHT) { themeViewModel.setThemeMode(ThemeMode.LIGHT) }
            ThemeRadioRow("Dark".localized(), currentTheme == ThemeMode.DARK) { themeViewModel.setThemeMode(ThemeMode.DARK) }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "Material You".localized()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dynamic Color".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Use wallpaper colors (Android 12+)".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dynamicColor, onCheckedChange = { themeViewModel.setDynamicColorEnabled(it) })
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "Text Size & Layout".localized()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Font Size".localized(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val fontOptions = listOf("SMALL" to "Small", "MEDIUM" to "Medium", "LARGE" to "Large", "EXTRA_LARGE" to "Extra Large")
                    fontOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = fontSize == key,
                            onClick = { themeViewModel.setFontSize(key) },
                            label = { Text(label.localized(), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Display Density".localized(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val densityOptions = listOf("COMPACT" to "Compact", "COMFORTABLE" to "Comfortable", "LARGE" to "Large")
                    densityOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = displayDensity == key,
                            onClick = { themeViewModel.setDisplayDensity(key) },
                            label = { Text(label.localized(), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  2. LANGUAGE SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun LanguageScreen(themeViewModel: ThemeViewModel, language: String) {
    val spacing = LocalSpacing.current
    val currentLang by themeViewModel.language.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "App Language".localized()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { themeViewModel.setLanguage("en") }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("English", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("System Default / English".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(selected = currentLang == "en", onClick = { themeViewModel.setLanguage("en") })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { themeViewModel.setLanguage("hi") }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("हिन्दी", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Hindi Translation".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(selected = currentLang == "hi", onClick = { themeViewModel.setLanguage("hi") })
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  3. DOWNLOADS MANAGER SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun DownloadsScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    val downloads by viewModel.downloads.collectAsState()
    val searchQuery by viewModel.downloadSearchQuery.collectAsState()
    val sortOption by viewModel.downloadSortOption.collectAsState()

    val totalSize = downloads.filter { it.existsOnDisk }.sumOf { it.fileSize }
    val sizeText = formatFileSize(totalSize)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.medium)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Storage Used".localized(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(sizeText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Button(
                    onClick = { viewModel.deleteAllDownloads() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete All".localized(), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.small))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setDownloadSearchQuery(it) },
                placeholder = { Text("Search downloads...".localized(), fontSize = 13.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }, shape = RoundedCornerShape(12.dp)) {
                    Text(sortOption.localized(), fontSize = 12.sp)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Newest", "Oldest", "Largest", "Module").forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt.localized()) },
                            onClick = {
                                viewModel.setDownloadSortOption(opt)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.small))

        if (downloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No downloaded files found".localized(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(downloads) { item ->
                    DownloadItemCard(
                        item = item,
                        language = language,
                        onOpen = {
                            if (item.existsOnDisk && item.localFilePath != null) {
                                openFile(context, item.localFilePath, language)
                            } else {
                                Toast.makeText(context, "File does not exist on device storage".localized(language), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onShare = {
                            if (item.existsOnDisk && item.localFilePath != null) {
                                shareFile(context, item.localFilePath, language)
                            } else {
                                Toast.makeText(context, "File is missing on device storage".localized(language), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDelete = { viewModel.deleteDownload(item.resourceId) }
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadItemCard(
    item: DownloadedFileItem,
    language: String,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.fileName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.sourceModule.localized()} \u2022 ${formatFileSize(item.fileSize)} \u2022 ${formatTimestamp(item.downloadDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!item.existsOnDisk) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("File Missing".localized(), color = MaterialTheme.colorScheme.error, fontSize = 10.sp) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.existsOnDisk) {
                    TextButton(onClick = onOpen) {
                        Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open".localized(), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share".localized(), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete".localized(), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

fun openFile(context: Context, localPath: String, language: String) {
    try {
        val file = File(localPath)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val ext = file.extension.lowercase()
        val mime = when (ext) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg", "png" -> "image/*"
            "mp4" -> "video/*"
            "csv" -> "text/csv"
            else -> "*/*"
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No app found to open this file".localized(language), Toast.LENGTH_SHORT).show()
    }
}

fun shareFile(context: Context, localPath: String, language: String) {
    try {
        val file = File(localPath)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share file...".localized(language)))
    } catch (e: Exception) {
        Toast.makeText(context, "Sharing failed".localized(language), Toast.LENGTH_SHORT).show()
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
    return String.format(Locale.US, "%.1f %s", bytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
}

fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "N/A"
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

// ═══════════════════════════════════════════════════════════════
//  4. PRIVACY SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun PrivacyScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val privacy by viewModel.privacySettings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Information Visibility Scope".localized()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Choose who can view your details:".localized(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                
                Text("Profile Details Scope".localized(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val publicStr = "Public".localized()
                val privateStr = "Private".localized()
                ScopeSelector(
                    value = if (privacy.isPublicProfile) publicStr else privateStr, 
                    options = listOf(publicStr, privateStr)
                ) { newScope ->
                    val isPublic = newScope == publicStr || newScope == "Public"
                    viewModel.updatePrivacySettings(privacy.copy(isPublicProfile = isPublic))
                }
            }
        }
        
        if (privacy.isPublicProfile) {
            Spacer(modifier = Modifier.height(spacing.medium))

            SettingsGroupCard(title = "Profile Section Visibility".localized()) {
                PrivacyToggle("Show Email".localized(), privacy.showEmail) { viewModel.updatePrivacySettings(privacy.copy(showEmail = it)) }
                PrivacyToggle("Show Phone Number".localized(), privacy.showPhoneNumber) { viewModel.updatePrivacySettings(privacy.copy(showPhoneNumber = it)) }
                PrivacyToggle("Show Skills".localized(), privacy.showSkills) { viewModel.updatePrivacySettings(privacy.copy(showSkills = it)) }
                PrivacyToggle("Show Achievements".localized(), privacy.showAchievements) { viewModel.updatePrivacySettings(privacy.copy(showAchievements = it)) }
                PrivacyToggle("Show Linked Accounts".localized(), privacy.showLinkedAccounts) { viewModel.updatePrivacySettings(privacy.copy(showLinkedAccounts = it)) }
                PrivacyToggle("Show Community Profile".localized(), privacy.showCommunityProfile) { viewModel.updatePrivacySettings(privacy.copy(showCommunityProfile = it)) }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  5. NOTIFICATIONS SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun NotificationsScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val notif by viewModel.notificationPreferences.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Notification Subscriptions".localized()) {
            NotificationToggle("Assignments Alerts".localized(), notif.assignments) { viewModel.updateNotificationPreferences(notif.copy(assignments = it)) }
            NotificationToggle("Exams Notifications".localized(), notif.exams) { viewModel.updateNotificationPreferences(notif.copy(exams = it)) }
            NotificationToggle("Events & Activities".localized(), notif.events) { viewModel.updateNotificationPreferences(notif.copy(events = it)) }
            NotificationToggle("Calendar Invites".localized(), notif.events) { viewModel.updateNotificationPreferences(notif.copy(events = it)) }
            NotificationToggle("Community Discussions".localized(), notif.community) { viewModel.updateNotificationPreferences(notif.copy(community = it)) }
            NotificationToggle("Marketplace Transactions".localized(), notif.marketplace) { viewModel.updateNotificationPreferences(notif.copy(marketplace = it)) }
            NotificationToggle("Club Announcements".localized(), notif.clubs) { viewModel.updateNotificationPreferences(notif.copy(clubs = it)) }
            NotificationToggle("Mess Timings & Menu".localized(), notif.generalAnnouncements) { viewModel.updateNotificationPreferences(notif.copy(generalAnnouncements = it)) }
            NotificationToggle("Placement Updates".localized(), notif.placement) { viewModel.updateNotificationPreferences(notif.copy(placement = it)) }
            NotificationToggle("Emergency Notifications".localized(), notif.generalAnnouncements) { viewModel.updateNotificationPreferences(notif.copy(generalAnnouncements = it)) }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  6. ACCOUNT SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun AccountScreen(
    viewModel: SettingsViewModel,
    onExportData: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    language: String
) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Account Information".localized()) {
            AccountInfoRow("Institute Email".localized(), viewModel.currentUserEmail)
            AccountInfoRow("Account Created".localized(), formatTimestamp(viewModel.accountCreatedDate))
            AccountInfoRow("Last Login".localized(), formatTimestamp(viewModel.lastLoginDate))
            AccountInfoRow("Current Device".localized(), viewModel.currentDeviceName)
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "Security & Actions".localized()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onExportData()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Text("Export My Data".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLogout)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(16.dp))
                Text("Sign Out".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDeleteAccount)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(16.dp))
                Text("Delete Account".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  7. STORAGE SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun StorageScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val stats by viewModel.storageStats.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.calculateStorageStats()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Diagnostics".localized()) {
            StorageStatRow("Downloaded Resources Size".localized(), formatFileSize(stats.downloadsSize))
            StorageStatRow("Image Cache Size".localized(), formatFileSize(stats.cacheSize))
            StorageStatRow("Temporary Cache Size".localized(), formatFileSize(stats.tempFilesSize))
            StorageStatRow("Local Database Size".localized(), formatFileSize(stats.databaseSize))
            StorageStatRow("Cloud Synchronization".localized(), stats.cloudSyncStatus.localized())
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "Maintenance Actions".localized()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.clearAppCache()
                        Toast.makeText(context, "Cache Cleared".localized(language), Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Clear Cache".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Removes local image/metadata cache".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.removeTemporaryFiles()
                        Toast.makeText(context, "Temporary Files Cleaned".localized(language), Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Remove Temporary Files".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Deletes temporary session assets".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.optimizeAppStorage()
                        Toast.makeText(context, "Storage Optimized Successfully".localized(language), Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Optimize Storage".localized(), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Vacuum-compact SQLite databases".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  8. ACCESSIBILITY SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun AccessibilityScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val themeViewModel: ThemeViewModel = hiltViewModel()

    val highContrast by themeViewModel.highContrast.collectAsState()
    val reduceAnimations by themeViewModel.reduceAnimations.collectAsState()

    val improveTouchTargets by themeViewModel.improveTouchTargets.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Accessibility Options".localized()) {
            AccessibilityToggle("High Contrast".localized(), "Enhances text legibility".localized(), highContrast) { viewModel.updateHighContrast(it) }
            AccessibilityToggle("Reduce Animations".localized(), "Disables system motion paths".localized(), reduceAnimations) { viewModel.updateReduceAnimations(it) }

            AccessibilityToggle("Improve Touch Targets".localized(), "Pads hit targets on settings buttons".localized(), improveTouchTargets) { viewModel.updateImproveTouchTargets(it) }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  9. ABOUT NEXORA SCREEN
// ═══════════════════════════════════════════════════════════════
@Composable
fun AboutScreen(language: String, viewModel: SettingsViewModel) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    
    var showBugDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nexora", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Text("Version 2.4.1 (Build 4082)".localized(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Designed & developed by IIIT Lucknow Students".localized(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "App Information".localized()) {
            AboutTextRow("Report Bug".localized()) { showBugDialog = true }
            AboutTextRow("Send Feedback".localized()) { openWebLink(context, "mailto:nexora-support@iiitl.ac.in", language) }
            AboutTextRow("Rate App".localized()) { showReviewDialog = true }
            AboutTextRow("Visit IIIT Lucknow Website".localized()) { openWebLink(context, "https://iiitl.ac.in", language) }
        }
    }
    
    if (showBugDialog) {
        var bugText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBugDialog = false },
            title = { Text("Report a Bug") },
            text = {
                OutlinedTextField(
                    value = bugText,
                    onValueChange = { bugText = it },
                    label = { Text("Describe the issue") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (bugText.isNotBlank()) {
                        viewModel.submitBugReport(bugText)
                        Toast.makeText(context, "Bug reported. Thank you!", Toast.LENGTH_SHORT).show()
                        showBugDialog = false
                    }
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showBugDialog = false }) { Text("Cancel") }
            }
        )
    }
    
    if (showReviewDialog) {
        var reviewText by remember { mutableStateOf("") }
        var rating by remember { mutableStateOf(5) }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Rate Nexora") },
            text = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        for (i in 1..5) {
                            Icon(
                                imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.Star,
                                contentDescription = null,
                                tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { rating = i }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Leave a review (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.submitAppReview(rating, reviewText)
                    Toast.makeText(context, "Thank you for your feedback!", Toast.LENGTH_SHORT).show()
                    showReviewDialog = false
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") }
            }
        )
    }
}

fun openWebLink(context: Context, url: String, language: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to open link".localized(language), Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun PrivacyToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ScopeSelector(value: String, options: List<String>, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { opt ->
            FilterChip(
                selected = value == opt,
                onClick = { onSelect(opt) },
                label = { Text(opt, fontSize = 11.sp) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun NotificationToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AccountInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun StorageStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun AccessibilityToggle(label: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val improveTouchTargets = com.example.nexora.core.theme.LocalImproveTouchTargets.current
    val verticalPadding = if (improveTouchTargets) 24.dp else 12.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AboutTextRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
    }
}

@Composable
fun ThemeRadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
fun SyncDashboardScreen(language: String) {
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    val syncViewModel: SyncViewModel = hiltViewModel()

    val isOnline by syncViewModel.isOnline.collectAsState()
    val syncState by syncViewModel.syncState.collectAsState()
    val lastSyncTime by syncViewModel.lastSyncTime.collectAsState()
    val pendingCount by syncViewModel.pendingCount.collectAsState()
    val pendingActions by syncViewModel.pendingActions.collectAsState()

    val lastSyncText = remember(lastSyncTime) {
        if (lastSyncTime <= 0L) {
            "Never".localized(language)
        } else {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm:ss", java.util.Locale.getDefault())
            sdf.format(java.util.Date(lastSyncTime))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
            .padding(bottom = spacing.large)
    ) {
        SettingsGroupCard(title = "Connection Status".localized()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = if (isOnline) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (isOnline) "Connected".localized() else "Offline Mode".localized(),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isOnline) "Real-time updates active".localized() else "Pending synchronization".localized(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        SettingsGroupCard(title = "Intelligent Sync Stats".localized()) {
            StorageStatRow("Pending Sync Actions".localized(), "$pendingCount")
            StorageStatRow("Last Successful Sync".localized(), lastSyncText)
            StorageStatRow("Current Sync State".localized(), syncState.name.localized())
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        Button(
            onClick = {
                if (isOnline) {
                    syncViewModel.triggerSync(context)
                    Toast.makeText(context, "Sync enqueued".localized(language), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "No connection. Can't sync.".localized(language), Toast.LENGTH_SHORT).show()
                }
            },
            enabled = isOnline && (syncState == SyncState.IDLE || syncState == SyncState.FAILED),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sync Now".localized())
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        if (pendingActions.isNotEmpty()) {
            Text(
                text = "Pending Actions Queue".localized(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = spacing.small)
            )

            SettingsGroupCard(title = "Queue Detail".localized()) {
                pendingActions.forEachIndexed { index, action ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(action.actionType, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Created: ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(action.createdAt))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (index < pendingActions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.large))
        }
    }
}

@Composable
fun WidgetsSettingsScreen(viewModel: SettingsViewModel, language: String) {
    val spacing = LocalSpacing.current
    val autoRefresh by viewModel.widgetAutoRefresh.collectAsState()
    val refreshFrequency by viewModel.widgetRefreshFrequency.collectAsState()
    val appearance by viewModel.widgetAppearance.collectAsState()
    val dynamicColors by viewModel.widgetDynamicColors.collectAsState()
    val transparentBg by viewModel.widgetTransparentBg.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.medium)
    ) {
        Spacer(modifier = Modifier.height(spacing.small))

        Text(
            text = "Configure how your home screen widgets look and behave.".localized(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = spacing.medium)
        )

        // --- Refresh Section ---
        Text(
            text = "Refresh".localized(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = spacing.small)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Automatic Refresh".localized(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Update widgets periodically in the background".localized(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoRefresh,
                        onCheckedChange = { viewModel.setWidgetAutoRefresh(it) }
                    )
                }

                if (autoRefresh) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Refresh Interval".localized(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15, 30, 60, 120).forEach { minutes ->
                            val label = if (minutes < 60) "${minutes}m" else "${minutes / 60}h"
                            FilterChip(
                                selected = refreshFrequency == minutes,
                                onClick = { viewModel.setWidgetRefreshFrequency(minutes) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        // --- Appearance Section ---
        Text(
            text = "Appearance".localized(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = spacing.small)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Widget Theme".localized(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (value, label) ->
                        FilterChip(
                            selected = appearance == value,
                            onClick = { viewModel.setWidgetAppearance(value) },
                            label = { Text(label.localized()) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dynamic Colors".localized(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Match widgets to your wallpaper colors (Android 12+)".localized(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dynamicColors,
                        onCheckedChange = { viewModel.setWidgetDynamicColors(it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Transparent Background".localized(),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Use a semi-transparent widget background".localized(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = transparentBg,
                        onCheckedChange = { viewModel.setWidgetTransparentBg(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        // --- Manual Refresh Button ---
        Button(
            onClick = {
                com.example.nexora.core.widget.updateAllWidgets(context)
                Toast.makeText(context, "Widgets refreshed", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh All Widgets Now".localized())
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        // --- Available Widgets Info ---
        Text(
            text = "Available Widgets".localized(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = spacing.small)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                listOf(
                    "Today's Classes" to "Shows your scheduled classes for today with time, faculty, and room details.",
                    "Attendance Overview" to "Displays your overall or subject-specific attendance with target tracking.",
                    "Mess Menu" to "Shows the mess menu for the current day, highlighting the active meal.",
                    "Next Assignment" to "Displays your nearest pending assignment with due date and priority."
                ).forEachIndexed { index, (title, description) ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = title.localized(),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = description.localized(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < 3) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.medium))

        Text(
            text = "Long-press on your home screen and select Widgets to add Nexora widgets.".localized(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = spacing.large)
        )
    }
}
