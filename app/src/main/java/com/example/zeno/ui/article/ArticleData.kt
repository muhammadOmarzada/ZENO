package com.example.zeno.article

import com.example.zeno.R

data class Article(
    val id: Int,
    val title: String,
    val category: String,
    val date: String,
    val imageRes: Int
)

val articlesList = listOf(
    Article(1, "5 Tips for Better Sleep", "Health", "Nov 28, 2025", R.drawable.sleep),
    Article(2, "The Power of Mindfulness", "Meditation", "Nov 25, 2025", R.drawable.mind),
    Article(3, "Overcoming Social Anxiety", "Psychology", "Nov 20, 2025", R.drawable.anxiety),
    Article(4, "Healthy Eating for a Healthy Mind", "Nutrition", "Nov 15, 2025", R.drawable.eat),
    Article(5, "Building Resilience", "Self Improvement", "Nov 10, 2025", R.drawable.building)
)

val featuredArticle = Article(
    0,
    "Understanding Mental Health in the Modern World",
    "Wellness",
    "Dec 01, 2025",
    R.drawable.ic_placeholder
)
