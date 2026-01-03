package com.example.zeno.mood

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zeno.R

@Composable
fun LogMoodScreen(
    navController: NavController,
    viewModel: MoodViewModel
) {
    var selectedMood by remember { mutableStateOf(1) }
    val moodIcons = listOf(
        R.drawable.mood_1,
        R.drawable.mood_2,
        R.drawable.mood_3,
        R.drawable.mood_4,
        R.drawable.mood_5,
        R.drawable.mood_6
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "How are you feeling today?",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            moodIcons.forEachIndexed { index, iconRes ->
                val moodValue = index + 1
                val isSelected = selectedMood == moodValue
                val size = if (isSelected) 60.dp else 45.dp
                val alpha = if (isSelected) 1f else 0.5f

                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = "Mood $moodValue",
                    modifier = Modifier
                        .size(size)
                        .clickable { selectedMood = moodValue },
                    alpha = alpha
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                viewModel.setMood(selectedMood)
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C52FF))
        ) {
            Text("Save Mood", fontSize = 16.sp)
        }
    }
}
