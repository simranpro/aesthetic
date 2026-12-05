package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.KeyboardTheme
import com.example.model.SpecialKeyType
import com.example.model.ThemeCategory
import com.example.ui.components.CompactThemeCard
import com.example.ui.components.CreateYourOwnBannerCard
import com.example.ui.components.FeaturedThemeCard
import com.example.ui.components.LiveKeyboardPreview
import com.example.viewmodel.AestheticKeysUiState

@Composable
fun HomeMarketplaceScreen(
    uiState: AestheticKeysUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ThemeCategory?) -> Unit,
    onApplyTheme: (KeyboardTheme) -> Unit,
    onCustomizeTheme: (KeyboardTheme) -> Unit,
    onToggleFavorite: (KeyboardTheme) -> Unit,
    onCreateNewTheme: () -> Unit,
    onOpenSoundStudio: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onKeyFeedback: (SpecialKeyType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFiltering = uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_marketplace_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Editorial Marketplace Header
        item(key = "header") {
            MarketplaceHeader(
                darkModeEnabled = uiState.darkModeEnabled,
                onToggleDarkMode = onToggleDarkMode,
                onOpenSoundStudio = onOpenSoundStudio,
                onCustomizeActive = { onCustomizeTheme(uiState.activeTheme) },
            )
        }

        // Current Active Keyboard Live Preview Hero
        item(key = "active_keyboard_hero") {
            ActiveKeyboardHeroCard(
                activeTheme = uiState.activeTheme,
                soundProfileLabel = uiState.soundConfig.activeProfileEnum.displayName,
                onCustomize = { onCustomizeTheme(uiState.activeTheme) },
                onOpenSounds = onOpenSoundStudio,
                onKeyFeedback = onKeyFeedback,
            )
        }

        // Search Bar
        item(key = "search_bar") {
            ThemeSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // Category Filter Ribbon (All 18 categories)
        item(key = "category_filters") {
            CategoryFilterStrip(
                selectedCategory = uiState.selectedCategory,
                onSelectCategory = onSelectCategory,
            )
        }

        if (isFiltering) {
            item(key = "filtered_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(uiState.selectedCategory?.displayName ?: "Search Results")
                            append(" (${uiState.filteredThemes.size})")
                        },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    TextButton(
                        onClick = {
                            onSearchChange("")
                            onSelectCategory(null)
                        },
                    ) {
                        Text("Clear")
                    }
                }
            }

            if (uiState.filteredThemes.isEmpty()) {
                item(key = "empty_search") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = "No matching themes yet",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Try another aesthetic keyword or craft this exact vibe in Theme Studio.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                val pairs = uiState.filteredThemes.chunked(2)
                items(pairs, key = { pair -> "grid_${pair.first().id}" }) { rowThemes ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowThemes.forEach { theme ->
                            CompactThemeCard(
                                theme = theme,
                                isActive = theme.id == uiState.activeTheme.id,
                                onApply = { onApplyTheme(theme) },
                                onCustomize = { onCustomizeTheme(theme) },
                                onToggleFavorite = { onToggleFavorite(theme) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowThemes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            // Featured Drops Carousel
            if (uiState.featuredThemes.isNotEmpty()) {
                item(key = "featured_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeaderRow(
                            title = "Featured Drops",
                            subtitle = "Curated editorial artwork & signature textures",
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(uiState.featuredThemes, key = { "feat_${it.id}" }) { theme ->
                                FeaturedThemeCard(
                                    theme = theme,
                                    isActive = theme.id == uiState.activeTheme.id,
                                    onApply = { onApplyTheme(theme) },
                                    onCustomize = { onCustomizeTheme(theme) },
                                    onToggleFavorite = { onToggleFavorite(theme) },
                                )
                            }
                        }
                    }
                }
            }

            // Create Your Own Theme Studio Card
            item(key = "create_banner") {
                CreateYourOwnBannerCard(
                    onClick = onCreateNewTheme,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            // Trending Now
            if (uiState.trendingThemes.isNotEmpty()) {
                item(key = "trending_section") {
                    HorizontalThemeShelf(
                        title = "Trending Now",
                        subtitle = "Most loved palettes this week",
                        themes = uiState.trendingThemes,
                        activeThemeId = uiState.activeTheme.id,
                        onApplyTheme = onApplyTheme,
                        onCustomizeTheme = onCustomizeTheme,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }

            // Favorite Themes Shelf
            if (uiState.favoriteThemes.isNotEmpty()) {
                item(key = "favorites_section") {
                    HorizontalThemeShelf(
                        title = "Favorite Themes",
                        subtitle = "Your saved aesthetic picks",
                        themes = uiState.favoriteThemes,
                        activeThemeId = uiState.activeTheme.id,
                        onApplyTheme = onApplyTheme,
                        onCustomizeTheme = onCustomizeTheme,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }

            // Recently Added
            if (uiState.recentlyAddedThemes.isNotEmpty()) {
                item(key = "recent_section") {
                    HorizontalThemeShelf(
                        title = "Recently Added",
                        subtitle = "Freshly crafted & saved themes",
                        themes = uiState.recentlyAddedThemes,
                        activeThemeId = uiState.activeTheme.id,
                        onApplyTheme = onApplyTheme,
                        onCustomizeTheme = onCustomizeTheme,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }

            // Community Themes Spotlight (future sharing ready)
            if (uiState.communityThemes.isNotEmpty()) {
                item(key = "community_section") {
                    HorizontalThemeShelf(
                        title = "Community Themes",
                        subtitle = "Creator-made styles ready to remix or export",
                        themes = uiState.communityThemes,
                        activeThemeId = uiState.activeTheme.id,
                        onApplyTheme = onApplyTheme,
                        onCustomizeTheme = onCustomizeTheme,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketplaceHeader(
    darkModeEnabled: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenSoundStudio: () -> Unit,
    onCustomizeActive: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Aesthetic Keys",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Your Style. Your Keys. Your Vibe.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeaderIconPill(
                icon = Icons.Outlined.GraphicEq,
                contentDescription = "Open Sound Studio",
                onClick = onOpenSoundStudio,
                tag = "quick_sound_studio_button",
            )
            HeaderIconPill(
                icon = Icons.Outlined.Tune,
                contentDescription = "Quick customize active theme",
                onClick = onCustomizeActive,
                tag = "quick_customize_button",
            )
            HeaderIconPill(
                icon = if (darkModeEnabled) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = "Toggle light or dark mode",
                onClick = onToggleDarkMode,
                tag = "toggle_dark_mode_button",
            )
        }
    }
}

@Composable
private fun HeaderIconPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier
            .size(44.dp)
            .testTag(tag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ActiveKeyboardHeroCard(
    activeTheme: KeyboardTheme,
    soundProfileLabel: String,
    onCustomize: () -> Unit,
    onOpenSounds: () -> Unit,
    onKeyFeedback: (SpecialKeyType) -> Unit,
) {
    val cardHalo = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardHalo)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTIVE KEYBOARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = activeTheme.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onOpenSounds,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = soundProfileLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        )
                    }
                    Surface(
                        onClick = onCustomize,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("hero_customize_button"),
                    ) {
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            LiveKeyboardPreview(
                theme = activeTheme,
                showTypingBar = true,
                compactMode = true,
                onKeyFeedback = onKeyFeedback,
                onToolbarCustomizeClick = onCustomize,
                onToolbarSoundClick = onOpenSounds,
            )
        }
    }
}

@Composable
private fun ThemeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "Search coquette, neon, lavender, creators…",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search themes",
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(22.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_search_input"),
    )
}

@Composable
private fun CategoryFilterStrip(
    selectedCategory: ThemeCategory?,
    onSelectCategory: (ThemeCategory?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("category_filter_strip"),
    ) {
        item(key = "cat_all") {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text("All Vibes") },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }
        items(ThemeCategory.entries, key = { it.name }) { category ->
            val selected = selectedCategory == category
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(if (selected) null else category) },
                label = { Text(category.displayName) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    subtitle: String,
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HorizontalThemeShelf(
    title: String,
    subtitle: String,
    themes: List<KeyboardTheme>,
    activeThemeId: String,
    onApplyTheme: (KeyboardTheme) -> Unit,
    onCustomizeTheme: (KeyboardTheme) -> Unit,
    onToggleFavorite: (KeyboardTheme) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeaderRow(title = title, subtitle = subtitle)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(themes, key = { "${title}_${it.id}" }) { theme ->
                CompactThemeCard(
                    theme = theme,
                    isActive = theme.id == activeThemeId,
                    onApply = { onApplyTheme(theme) },
                    onCustomize = { onCustomizeTheme(theme) },
                    onToggleFavorite = { onToggleFavorite(theme) },
                    modifier = Modifier.width(196.dp),
                )
            }
        }
    }
}
