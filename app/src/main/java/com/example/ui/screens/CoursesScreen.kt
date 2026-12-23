package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BecharGuideData
import com.example.data.LocalizedStrings
import com.example.data.TrainingCourse
import com.example.ui.theme.BecharDeepTeal
import com.example.ui.theme.BecharGreen
import com.example.ui.theme.BecharGreenDark
import com.example.ui.theme.BecharMintSoft
import com.example.ui.theme.BecharMuted
import com.example.ui.theme.BecharWhite

@Composable
fun CoursesScreen(
    isArabic: Boolean,
    strings: LocalizedStrings,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 14.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        text = strings.coursesTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = BecharDeepTeal
                    )
                    Text(
                        text = strings.coursesSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = BecharMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BecharMintSoft
                ) {
                    Text(
                        text = "${BecharGuideData.courses.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BecharGreenDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        items(BecharGuideData.courses, key = { it.id }) { course ->
            CourseCard(
                course = course,
                isArabic = isArabic,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun CourseCard(
    course: TrainingCourse,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BecharWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("course_card_${course.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.15f)
            ) {
                Image(
                    painter = painterResource(id = course.imageRes),
                    contentDescription = course.title(isArabic),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BecharMintSoft
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = BecharGreenDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = course.date(isArabic),
                                style = MaterialTheme.typography.labelMedium,
                                color = BecharGreenDark
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BecharMintSoft.copy(alpha = 0.7f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = BecharDeepTeal,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = course.participantsLabel(isArabic),
                                style = MaterialTheme.typography.labelMedium,
                                color = BecharDeepTeal
                            )
                        }
                    }
                }
                Text(
                    text = course.title(isArabic),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BecharDeepTeal
                )
                Text(
                    text = course.description(isArabic),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BecharMuted
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = BecharGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = course.location(isArabic),
                        style = MaterialTheme.typography.labelLarge,
                        color = BecharGreenDark
                    )
                }
            }
        }
    }
}
