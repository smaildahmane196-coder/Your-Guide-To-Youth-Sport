package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.Facility
import com.example.data.FacilityCategory
import com.example.data.LocalizedStrings
import com.example.ui.components.FacilityCard
import com.example.ui.theme.BecharBorder
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharGreenDark
import com.example.ui.theme.BecharMintSoft
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite

@Composable
fun FacilitiesScreen(
    isArabic: Boolean,
    strings: LocalizedStrings,
    searchQuery: String,
    selectedCategory: FacilityCategory,
    quickTagFilter: String?,
    facilities: List<Facility>,
    favoriteIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (FacilityCategory) -> Unit,
    onClearFilters: () -> Unit,
    onFacilityClick: (Facility) -> Unit,
    onToggleFavorite: (String) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val chunked = remember(facilities) { facilities.chunked(2) }

    LazyColumn(
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.allFacilities,
                        style = MaterialTheme.typography.headlineMedium,
                        color = BecharDeepTeal
                    )
                    Text(
                        text = strings.facilitiesSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = BecharMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BecharMintSoft
                ) {
                    Text(
                        text = "${facilities.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BecharGreenDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = BecharGreen)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.clearFilter)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BecharWhite,
                    unfocusedContainerColor = BecharWhite,
                    focusedBorderColor = BecharGreen,
                    unfocusedBorderColor = BecharBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("facilities_search_input")
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FacilityCategory.entries) { category ->
                    val selected = category == selectedCategory && quickTagFilter == null
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(category) },
                        label = {
                            Text(
                                text = category.label(isArabic),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BecharGreen,
                            selectedLabelColor = BecharWhite,
                            containerColor = BecharWhite,
                            labelColor = BecharDeepTeal
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_chip_${category.id}")
                    )
                }
            }
        }

        if (quickTagFilter != null) {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BecharMintSoft,
                        onClick = onClearFilters,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = quickTagFilter,
                                style = MaterialTheme.typography.labelLarge,
                                color = BecharDeepTeal
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.clearFilter,
                                tint = BecharDeepTeal,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (facilities.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BecharWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.noResults,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BecharMuted
                        )
                        Button(
                            onClick = onClearFilters,
                            colors = ButtonDefaults.buttonColors(containerColor = BecharGreen),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.clearFilter, color = BecharWhite)
                        }
                    }
                }
            }
        } else {
            items(chunked.size) { rowIndex ->
                val pair = chunked[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { facility ->
                        FacilityCard(
                            facility = facility,
                            isArabic = isArabic,
                            strings = strings,
                            isFavorite = favoriteIds.contains(facility.id),
                            onToggleFavorite = { onToggleFavorite(facility.id) },
                            onClick = { onFacilityClick(facility) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
