package com.example.zeno.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.zeno.forum.CreatePostScreen
import com.example.zeno.forum.ForumScreen
import com.example.zeno.forum.ForumViewModel
import com.example.zeno.forum.PostDetailScreen
import com.example.zeno.mood.JournalViewModel
import com.example.zeno.mood.MoodViewModel
import com.example.zeno.mood.JournalScreen
import com.example.zeno.mood.LogMoodScreen
import com.example.zeno.mood.AddDiaryScreen
import com.example.zeno.ui.screens.HomeScreen
import com.example.zeno.ui.screens.LoginScreen
import com.example.zeno.ui.screens.ProfileScreen

import com.example.zeno.consultation.ConsultationScreen
import com.example.zeno.message.ChatDetailScreen
import com.example.zeno.message.MessageScreen
import com.example.zeno.ui.screens.PsychologistLoginScreen
import com.example.zeno.ui.screens.PsychologistRegisterScreen
import com.example.zeno.ui.screens.RegisterScreen
import com.example.zeno.ui.screens.PsychologistHomeScreen
import com.example.zeno.ui.screens.PsychologistProfileScreen
import com.example.zeno.ui.message.PsychologistMessageScreen
import com.example.zeno.ui.message.PsychologistChatDetailScreen

// Screen routes
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object PsychologistLogin : Screen("psychologist_login")
    object PsychologistRegister : Screen("psychologist_register")
    object Register : Screen("register")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Journal : Screen("journal")
    object LogMood : Screen("log_mood")
    object AddDiary : Screen("add_diary")
    object Forum : Screen("forum")
    object CreatePost : Screen("create_post")
    object PostDetail : Screen("post_detail/{postId}") {
        fun createRoute(postId: String) = "post_detail/$postId"
    }
    object Message : Screen("message")
    object ChatDetail : Screen("chat_detail/{psychologistId}/{psychologistName}") {
        fun createRoute(psychologistId: String, psychologistName: String) = "chat_detail/$psychologistId/$psychologistName"
    }
    object Consultation : Screen("consultation")
    object PsychologistHome : Screen("psychologist_home")
    object PsychologistProfile : Screen("psychologist_profile")
    object PsychologistMessage : Screen("psychologist_message")
    object PsychologistChatDetail : Screen("psychologist_chat_detail/{userId}/{userName}") {
        fun createRoute(userId: String, userName: String) = "psychologist_chat_detail/$userId/$userName"
    }
    object Article : Screen("article")
    object ArticleDetail : Screen("article_detail/{articleId}") {
        fun createRoute(articleId: Int) = "article_detail/$articleId"
    }
}

@Composable
fun ZenoNavigation() {
    val navController = rememberNavController()
    val moodViewModel: MoodViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val forumViewModel: ForumViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                },
                onPsychologistLoginClick = {
                    navController.navigate(Screen.PsychologistLogin.route)
                },
                onLoginSuccess = {
                    moodViewModel.loadMoods() // Load moods after successful login
                    journalViewModel.loadJournalEntries() // Load journal entries after successful login
                    forumViewModel.loadPosts() // Load forum posts
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.PsychologistLogin.route) {
            PsychologistLoginScreen(
                onLoginSuccess = {
                    // Load data if needed, or just navigate
                    // For now, load forum posts and maybe clear others?
                    forumViewModel.loadPosts()
                    
                    navController.navigate(Screen.PsychologistHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.PsychologistRegister.route)
                },
                onBackToUserLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.PsychologistHome.route) {
            PsychologistHomeScreen(
                navController = navController,
                onMessageClick = { navController.navigate(Screen.PsychologistMessage.route) },
                onProfileClick = { navController.navigate(Screen.PsychologistProfile.route) },
                onArticleClick = {
                    navController.navigate(Screen.Article.route)
                },
                onArticleItemClick = { articleId ->
                    navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                }
            )
        }
        
        composable(Screen.PsychologistMessage.route) {
            PsychologistMessageScreen(navController = navController)
        }

        composable(
            route = Screen.PsychologistChatDetail.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: return@composable
            val userName = backStackEntry.arguments?.getString("userName") ?: return@composable
            PsychologistChatDetailScreen(
                navController = navController,
                userId = userId,
                userName = userName
            )
        }

        composable(Screen.PsychologistProfile.route) {
            PsychologistProfileScreen(
                navController = navController,
                onLogoutClick = {
                     navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.PsychologistHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.PsychologistRegister.route) {
            PsychologistRegisterScreen(
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                viewModel = moodViewModel,
                onConsultationClick = {
                    navController.navigate(Screen.Consultation.route)
                },
                onJournalClick = {
                    navController.navigate(Screen.Journal.route)
                },
                onForumClick = {
                    navController.navigate(Screen.Forum.route)
                },
                onArticleClick = {
                    navController.navigate(Screen.Article.route)
                },
                onArticleItemClick = { articleId ->
                    navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                onLogoutClick = {
                    moodViewModel.clearMoods() // Clear moods on logout
                    journalViewModel.clearJournalEntries() // Clear journal entries on logout
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Journal.route) {
            JournalScreen(
                navController = navController,
                viewModel = moodViewModel,
                journalViewModel = journalViewModel
            )
        }

        composable(Screen.LogMood.route) {
            LogMoodScreen(
                navController = navController,
                viewModel = moodViewModel
            )
        }

        composable(Screen.AddDiary.route) {
            AddDiaryScreen(
                navController = navController,
                onSave = { title, content ->
                    journalViewModel.addJournalEntry(title, content)
                }
            )
        }

        composable(Screen.Forum.route) {
            ForumScreen(
                navController = navController,
                forumViewModel = forumViewModel
            )
        }

        composable(Screen.CreatePost.route) {
            CreatePostScreen(
                navController = navController,
                onPost = { content, hashtags ->
                    forumViewModel.addPost(content, hashtags)
                }
            )
        }

        composable(
            route = Screen.PostDetail.route,
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId") ?: return@composable
            PostDetailScreen(
                navController = navController,
                postId = postId,
                forumViewModel = forumViewModel
            )

        }

        composable(Screen.Message.route) {
            MessageScreen(navController = navController)
        }

        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(
                navArgument("psychologistId") { type = NavType.StringType },
                navArgument("psychologistName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val psychologistId = backStackEntry.arguments?.getString("psychologistId") ?: return@composable
            val psychologistName = backStackEntry.arguments?.getString("psychologistName") ?: return@composable
            ChatDetailScreen(
                navController = navController,
                psychologistId = psychologistId,
                psychologistName = psychologistName
            )
        }

        composable(Screen.Consultation.route) {
            ConsultationScreen(navController = navController)
        }

        composable(Screen.Article.route) {
            com.example.zeno.article.ArticleScreen(navController = navController)
        }

        composable(
            route = Screen.ArticleDetail.route,
            arguments = listOf(navArgument("articleId") { type = NavType.IntType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getInt("articleId") ?: 0
            com.example.zeno.article.ArticleDetailScreen(
                navController = navController,
                articleId = articleId
            )
        }
    }
}