package com.example.zeno.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.zeno.mood.MoodEntry
import com.example.zeno.mood.MoodViewModel
import com.example.zeno.R
import com.example.zeno.ui.components.BottomNavigationBar


@Composable
fun HomeScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: MoodViewModel,
    onConsultationClick: () -> Unit,
    onJournalClick: () -> Unit,
    onForumClick: () -> Unit,
    onArticleClick: () -> Unit,
    onArticleItemClick: (Int) -> Unit,

    onDeleteMood: (MoodEntry) -> Unit = {}
) {

    val selectedMood by viewModel.todayMood
    val moodList = viewModel.moodList

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER IMAGE
            item {
                Image(
                    painter = painterResource(id = R.drawable.header_ilustrasi),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }

            // MOOD TRACKER (CURRENT) - REMOVED
            // item {
            //    MoodTrackerSection(
            //        selectedMood = selectedMood,
            //        onMoodSelected = { moodNumber ->
            //            viewModel.setMood(moodNumber)
            //        }
            //    )
            // }

            // MOOD HISTORY (NEW)
            if (moodList.isNotEmpty()) {
                item {
                    MoodHistorySection(moodList = moodList)
                }
            }


            // BANNER
            item { BannerSection() }

            // MENU
            item {
                MenuSection(
                    onConsultationClick = onConsultationClick,
                    onJournalClick = onJournalClick,
                    onForumClick = onForumClick,
                    onArticleClick = onArticleClick
                )
            }

            // ARTICLE TITLE
            item {
                Text(
                    text = "Article",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // ARTICLE LIST
            // Display all articles (5 items)
            items(com.example.zeno.article.articlesList) { article ->
                com.example.zeno.ui.components.ArticlePreviewItem(article = article) {
                    onArticleItemClick(article.id)
                }
            }
        }
    }
}


// -------------------------------------------------------------
// 2. MOOD TRACKER
// -------------------------------------------------------------
@Composable
fun MoodTrackerSection(
    selectedMood: Int,
    onMoodSelected: (Int) -> Unit
) {

    val icons = listOf(
        R.drawable.mood_1,
        R.drawable.mood_2,
        R.drawable.mood_3,
        R.drawable.mood_4,
        R.drawable.mood_5,
        R.drawable.mood_6
    )

    Column {
        Text(
            text = "How are you feeling?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            icons.forEachIndexed { index, moodRes ->
                val moodValue = index + 1
                val size = if (moodValue == selectedMood) 55.dp else 45.dp
                val alpha = if (moodValue == selectedMood) 1f else 0.5f

                Image(
                    painter = painterResource(id = moodRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(size)
                        .clickable {
                            onMoodSelected(moodValue)
                        },
                    alpha = alpha
                )
            }
        }
    }
}

// -------------------------------------------------------------
// 2b. MOOD HISTORY SECTION
// -------------------------------------------------------------
@Composable
fun MoodHistorySection(moodList: List<MoodEntry>) {
    Column {
        Text(
            text = "Mood History",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(moodList) { entry ->
                MoodHistoryItem(entry)
            }
        }
    }
}

@Composable
fun MoodHistoryItem(entry: MoodEntry) {
    val iconRes = when (entry.mood) {
        1 -> R.drawable.mood_1
        2 -> R.drawable.mood_2
        3 -> R.drawable.mood_3
        4 -> R.drawable.mood_4
        5 -> R.drawable.mood_5
        6 -> R.drawable.mood_6
        else -> R.drawable.mood_1
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(60.dp)
            .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.day, // "Today" or Day name
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            maxLines = 1
        )
    }
}


// -------------------------------------------------------------
// 3. BANNER
// -------------------------------------------------------------
@Composable
fun BannerSection() {
    Image(
        painter = painterResource(id = R.drawable.banner_day),
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

// -------------------------------------------------------------
// 4. MENU SECTION
// -------------------------------------------------------------
@Composable
fun MenuSection(
    onConsultationClick: () -> Unit,
    onJournalClick: () -> Unit,
    onForumClick: () -> Unit,
    onArticleClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MenuItem(Icons.Rounded.EditNote, "Journal", onClick = onJournalClick)
        MenuItem(Icons.Rounded.Forum, "Forum", onClick = onForumClick)
        MenuItem(Icons.AutoMirrored.Filled.Article, "Article", onClick = onArticleClick)
        MenuItem(Icons.Default.MedicalServices, "Konsultasi", onClick = onConsultationClick)
    }
}

@Composable
fun MenuItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3E5F5))
            ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = Color(0xFF8C52FF)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text)
    }
}

// -------------------------------------------------------------
// 5. ARTICLE LIST + ITEM
// -------------------------------------------------------------

