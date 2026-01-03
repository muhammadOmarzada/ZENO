package com.example.zeno.article

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zeno.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    navController: NavController,
    articleId: Int
) {
    // Sample article data - in real app, fetch from repository based on ID
    val article = getArticleById(articleId)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
        ) {
            // Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                Image(
                    painter = painterResource(id = article.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
            }
            
            // Content
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Category Badge
                Surface(
                    color = Color(0xFF673AB7),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = article.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                
                // Title
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Metadata
                Row(
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "By Admin",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = article.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                // Article Content
                Text(
                    text = article.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 28.sp
                    ),
                    color = Color.DarkGray
                )
            }
        }
    }
}

// Helper function to get article by ID
private fun getArticleById(id: Int): ArticleDetail {
    val articles = mapOf(
        0 to ArticleDetail(
            0,
            "Understanding Mental Health in the Modern World",
            "Wellness",
            "Dec 01, 2025",
            R.drawable.ic_placeholder,
            """
            Mental health is an essential aspect of overall well-being that affects how we think, feel, and act. In today's fast-paced world, understanding and maintaining good mental health has become more crucial than ever.
            
            The importance of mental health cannot be overstated. It influences our daily activities, relationships, and ability to cope with stress. Good mental health enables us to realize our full potential, work productively, and make meaningful contributions to our communities.
            
            Common mental health challenges include anxiety, depression, stress, and burnout. These conditions can affect anyone, regardless of age, gender, or background. Recognizing the signs early and seeking help is vital for effective management.
            
            There are several strategies to maintain good mental health:
            
            1. Regular Exercise: Physical activity releases endorphins, which naturally improve mood and reduce stress.
            
            2. Healthy Diet: Nutrition plays a significant role in mental health. A balanced diet supports brain function and emotional well-being.
            
            3. Quality Sleep: Adequate sleep is crucial for mental clarity and emotional stability.
            
            4. Social Connections: Maintaining strong relationships with friends and family provides emotional support.
            
            5. Mindfulness and Meditation: These practices help reduce stress and increase self-awareness.
            
            Remember, seeking professional help is a sign of strength, not weakness. If you're struggling with your mental health, don't hesitate to reach out to a mental health professional.
            """.trimIndent()
        ),
        1 to ArticleDetail(
            1,
            "5 Tips for Better Sleep",
            "Health",
            "Nov 28, 2025",
            R.drawable.sleep,
            """
            Quality sleep is fundamental to both physical and mental health. Here are five evidence-based tips to improve your sleep quality.
            
            1. Maintain a Consistent Sleep Schedule
            Go to bed and wake up at the same time every day, even on weekends. This helps regulate your body's internal clock.
            
            2. Create a Relaxing Bedtime Routine
            Develop calming pre-sleep rituals like reading, taking a warm bath, or practicing gentle stretches.
            
            3. Optimize Your Sleep Environment
            Keep your bedroom cool, dark, and quiet. Invest in comfortable bedding and remove electronic devices.
            
            4. Limit Screen Time Before Bed
            The blue light from devices can interfere with your natural sleep-wake cycle. Try to avoid screens at least an hour before bedtime.
            
            5. Watch Your Diet
            Avoid heavy meals, caffeine, and alcohol close to bedtime. These can disrupt your sleep patterns.
            
            Implementing these tips consistently can significantly improve your sleep quality and overall well-being.
            """.trimIndent()
        ),
        2 to ArticleDetail(
            2,
            "The Power of Mindfulness",
            "Meditation",
            "Nov 25, 2025",
            R.drawable.mind,
            """
            Mindfulness is the practice of being fully present and engaged in the current moment. This ancient practice has gained modern scientific validation for its numerous mental health benefits.
            
            What is Mindfulness?
            Mindfulness involves paying attention to your thoughts, feelings, and sensations without judgment. It's about observing your experiences as they unfold.
            
            Benefits of Mindfulness:
            - Reduces stress and anxiety
            - Improves focus and concentration
            - Enhances emotional regulation
            - Promotes better sleep
            - Increases self-awareness
            
            How to Practice Mindfulness:
            Start with just 5 minutes a day. Find a quiet space, sit comfortably, and focus on your breath. When your mind wanders, gently bring your attention back to your breathing.
            
            You can also practice mindfulness throughout your day by being fully present during routine activities like eating, walking, or washing dishes.
            """.trimIndent()
        ),
        3 to ArticleDetail(
            3,
            "Overcoming Social Anxiety",
            "Psychology",
            "Nov 20, 2025",
            R.drawable.anxiety,
            """
            Social anxiety is more than just shyness. It's an intense fear of social situations that can significantly impact daily life. Understanding and addressing social anxiety is an important step towards improvement.
            
            Understanding Social Anxiety:
            Social anxiety disorder involves persistent fear of social situations where you might be judged or scrutinized by others.
            
            Common Triggers:
            - Public speaking
            - Meeting new people
            - Being the center of attention
            - Making small talk
            
            Coping Strategies:
            1. Challenge negative thoughts
            2. Practice relaxation techniques
            3. Gradual exposure to feared situations
            4. Focus on others rather than yourself
            5. Seek professional help if needed
            
            Remember, overcoming social anxiety is a gradual process. Be patient with yourself and celebrate small victories along the way.
            """.trimIndent()
        ),
        4 to ArticleDetail(
            4,
            "Healthy Eating for a Healthy Mind",
            "Nutrition",
            "Nov 15, 2025",
            R.drawable.eat,
            """
            The connection between nutrition and mental health is increasingly recognized by researchers and health professionals. What we eat can significantly impact our mood, energy levels, and overall mental well-being.
            
            Key Nutrients for Mental Health:
            - Omega-3 fatty acids (found in fish, walnuts)
            - B vitamins (whole grains, leafy greens)
            - Vitamin D (sunlight, fortified foods)
            - Antioxidants (berries, dark chocolate)
            
            Foods to Limit:
            - Processed foods
            - Excessive sugar
            - High caffeine intake
            
            Tips for Better Nutrition:
            1. Eat regular, balanced meals
            2. Stay hydrated
            3. Include plenty of fruits and vegetables
            4. Choose whole grains over refined carbs
            5. Limit alcohol consumption
            
            A balanced diet supports both physical and mental health, providing the nutrients your brain needs to function optimally.
            """.trimIndent()
        ),
        5 to ArticleDetail(
            5,
            "Building Resilience",
            "Self Improvement",
            "Nov 10, 2025",
            R.drawable.building,
            """
            Resilience is the ability to bounce back from adversity and adapt to challenging circumstances. It's not about avoiding stress but rather developing skills to navigate through difficult times.
            
            Components of Resilience:
            - Emotional awareness
            - Problem-solving skills
            - Strong relationships
            - Self-care practices
            - Optimistic outlook
            
            How to Build Resilience:
            1. Develop a support network
            2. Practice self-compassion
            3. Set realistic goals
            4. Take decisive actions
            5. Learn from past experiences
            6. Maintain perspective
            
            Building resilience is a lifelong journey. Each challenge you face is an opportunity to strengthen your resilience muscles. Remember, it's not about never falling down, but about learning to get back up.
            """.trimIndent()
        )
    )
    
    return articles[id] ?: articles[0]!!
}

data class ArticleDetail(
    val id: Int,
    val title: String,
    val category: String,
    val date: String,
    val imageRes: Int,
    val content: String
)
