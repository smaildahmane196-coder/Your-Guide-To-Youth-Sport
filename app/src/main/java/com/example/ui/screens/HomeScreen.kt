package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppDestination
import com.example.data.BecharGuideData
import com.example.data.Facility
import com.example.data.FacilityCategory
import com.example.data.LocalizedStrings
import com.example.ui.AiUiState
import com.example.ui.components.AiAssistantCard
import com.example.ui.components.FacilityCard
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharLine
import com.example.ui.theme.BecharMintPill
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite

@Composable
fun HomeScreen(
    isArabic: Boolean,
    strings: LocalizedStrings,
    searchQuery: String,
    selectedCategory: FacilityCategory,
    filteredFacilities: List<Facility>,
    favoriteIds: Set<String>,
    aiQuestionInput: String,
    aiState: AiUiState,
    isListening: Boolean,
    isSpeaking: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (FacilityCategory) -> Unit,
    onQuickFilter: (FacilityCategory, String?) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onFacilityClick: (Facility) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAiInputChange: (String) -> Unit,
    onAiSend: (String?) -> Unit,
    onOpenAiChat: () -> Unit,
    onAiRetry: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onMicPermissionDenied: () -> Unit,
    onReadAloud: (String) -> Unit,
    onStopAudio: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val isDefaultShowcase = searchQuery.isBlank() && selectedCategory == FacilityCategory.ALL

    val kenadsaYouthFacility = remember {
        BecharGuideData.facilities.firstOrNull { it.id == "fac_04" } ?: BecharGuideData.facilities.first()
    }
    val becharSportFacility = remember {
        BecharGuideData.facilities.firstOrNull { it.id == "fac_03" } ?: BecharGuideData.facilities.first()
    }

    val filteredExtraFacilities = remember(filteredFacilities, isDefaultShowcase) {
        if (isDefaultShowcase) {
            filteredFacilities.filter { it.isPopular && it.id != kenadsaYouthFacility.id && it.id != becharSportFacility.id }
        } else {
            filteredFacilities.take(10)
        }
    }
    val chunkedExtra = remember(filteredExtraFacilities) { filteredExtraFacilities.chunked(2) }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = 4.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(BecharWhite)
    ) {
        // 1. Enlarged exact original hero banner (young man holding football + Your Guide To Youth & Sport in Bechar)
        item {
            Image(
                painter = painterResource(id = R.drawable.img_hero_exact_tall_1798020237535),
                contentDescription = strings.heroTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
            )
        }

        // 2. Separated Rounded Search Bar
        item {
            HomeSearchBar(
                isArabic = isArabic,
                strings = strings,
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                onSearchQueryChange = onSearchQueryChange,
                onCategoryChange = onCategoryChange,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        // 3. 5 Exact Photo-Topped Quick Category Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                PhotoQuickTile(
                    imageRes = R.drawable.img_quick_sport,
                    label = strings.sports,
                    testTag = "quick_sports",
                    onClick = { onQuickFilter(FacilityCategory.SPORT, null) },
                    modifier = Modifier.weight(1f)
                )
                PhotoQuickTile(
                    imageRes = R.drawable.img_quick_training,
                    label = strings.training,
                    testTag = "quick_training",
                    onClick = { onQuickFilter(FacilityCategory.ALL, "training") },
                    modifier = Modifier.weight(1f)
                )
                PhotoQuickTile(
                    imageRes = R.drawable.img_quick_pool,
                    label = strings.stays,
                    testTag = "quick_stays",
                    onClick = { onQuickFilter(FacilityCategory.TOURISM, null) },
                    modifier = Modifier.weight(1f)
                )
                PhotoQuickTile(
                    imageRes = R.drawable.img_quick_courses,
                    label = strings.coursesNav,
                    testTag = "quick_courses",
                    onClick = { onNavigate(AppDestination.COURSES) },
                    modifier = Modifier.weight(1f)
                )
                PhotoQuickTile(
                    imageRes = R.drawable.img_quick_more,
                    label = strings.more,
                    testTag = "quick_more",
                    onClick = { onNavigate(AppDestination.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Section Header: ★ أبرز المرافق   [gallery] 28 مرافق
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = BecharGreen,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = strings.popular,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
                        ),
                        color = BecharDeepTeal
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BecharMintPill,
                    onClick = { onNavigate(AppDestination.FACILITIES) },
                    modifier = Modifier.testTag("home_all_count_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = BecharGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${BecharGuideData.facilities.size} ${strings.facilitiesWord}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = BecharDeepTeal,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 5. Exact 2 Featured Cards side-by-side matching screenshot
        if (isDefaultShowcase) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Right card in RTL: دار الشباب القنادسة
                    FacilityCard(
                        facility = kenadsaYouthFacility,
                        isArabic = isArabic,
                        strings = strings,
                        isFavorite = favoriteIds.contains(kenadsaYouthFacility.id),
                        onToggleFavorite = { onToggleFavorite(kenadsaYouthFacility.id) },
                        onClick = { onFacilityClick(kenadsaYouthFacility) },
                        showcaseTitleOverride = if (isArabic) "دار الشباب القنادسة" else "Kenadsa Youth House",
                        showcaseSubtitleOverride = if (isArabic) "أنشطة شبابية وثقافية" else "Youth & cultural activities",
                        showcaseExactPhotoRes = R.drawable.img_card_kenadsa,
                        modifier = Modifier.weight(1f)
                    )
                    // Left card in RTL: المركز الرياضي ب بشار
                    FacilityCard(
                        facility = becharSportFacility,
                        isArabic = isArabic,
                        strings = strings,
                        isFavorite = favoriteIds.contains(becharSportFacility.id),
                        onToggleFavorite = { onToggleFavorite(becharSportFacility.id) },
                        onClick = { onFacilityClick(becharSportFacility) },
                        showcaseTitleOverride = if (isArabic) "المركز الرياضي ب بشار" else "Bechar Sports Center",
                        showcaseSubtitleOverride = if (isArabic) "قاعة متعددة الرياضات" else "Multi-sport hall",
                        showcaseExactPhotoRes = R.drawable.img_card_bechar_sport,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Exact AI Smart Assistant Banner Card (featured right on the fold matching screenshot!)
        item {
            AiAssistantCard(
                isArabic = isArabic,
                strings = strings,
                questionInput = aiQuestionInput,
                aiState = aiState,
                isListening = isListening,
                isSpeaking = isSpeaking,
                onInputChange = onAiInputChange,
                onSend = onAiSend,
                onOpenChat = onOpenAiChat,
                onRetry = onAiRetry,
                onStartListening = onStartListening,
                onStopListening = onStopListening,
                onMicPermissionDenied = onMicPermissionDenied,
                onReadAloud = onReadAloud,
                onStopAudio = onStopAudio,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Additional popular/filtered facilities smoothly accessible below
        items(chunkedExtra.size) { rowIndex ->
            FacilityPairRow(
                pair = chunkedExtra[rowIndex],
                isArabic = isArabic,
                strings = strings,
                favoriteIds = favoriteIds,
                onFacilityClick = onFacilityClick,
                onToggleFavorite = onToggleFavorite
            )
        }

        // Footer
        item {
            Text(
                text = strings.footerCopy,
                style = MaterialTheme.typography.bodySmall,
                color = BecharMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun FacilityPairRow(
    pair: List<Facility>,
    isArabic: Boolean,
    strings: LocalizedStrings,
    favoriteIds: Set<String>,
    onFacilityClick: (Facility) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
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

@Composable
private fun HomeSearchBar(
    isArabic: Boolean,
    strings: LocalizedStrings,
    searchQuery: String,
    selectedCategory: FacilityCategory,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (FacilityCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = BecharWhite,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, BecharLine),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = strings.searchPlaceholder,
                tint = BecharGreen,
                modifier = Modifier.size(25.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = strings.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = BecharMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = BecharDeepTeal,
                        fontSize = 15.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            VerticalDivider(
                thickness = 1.dp,
                color = BecharLine,
                modifier = Modifier.height(28.dp)
            )
            Box {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { expanded = true }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (selectedCategory == FacilityCategory.ALL) strings.allCategories else selectedCategory.label(isArabic),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        ),
                        color = BecharGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = strings.categoryLabel,
                        tint = BecharGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = BecharWhite
                ) {
                    FacilityCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (cat == FacilityCategory.ALL) strings.allCategories else cat.label(isArabic),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (cat == selectedCategory) BecharGreen else BecharDeepTeal
                                )
                            },
                            onClick = {
                                onCategoryChange(cat)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoQuickTile(
    imageRes: Int,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BecharWhite),
        border = BorderStroke(1.dp, BecharLine.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick,
        modifier = modifier
            .height(96.dp)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BecharWhite)
                    .padding(vertical = 6.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    ),
                    color = BecharDeepTeal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
