package com.example.zeno.forum

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class ForumViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    val currentUserId: String? get() = auth.currentUser?.uid

    private val _forumPosts = mutableStateListOf<ForumPost>()
    val forumPosts: List<ForumPost>
        get() = _forumPosts

    // State for comments of the currently selected post
    private val _currentComments = mutableStateListOf<Comment>()
    val currentComments: List<Comment>
        get() = _currentComments

    private var commentsListener: ListenerRegistration? = null

    fun loadPosts() {
        Log.d("ForumViewModel", "Loading posts...")
        firestore.collection("forum_posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("ForumViewModel", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val newPosts = mutableListOf<ForumPost>()
                    
                    for (doc in snapshots) {
                        try {
                            val id = doc.id
                            val username = doc.getString("username") ?: "Anonymous"
                            val content = doc.getString("content") ?: ""
                            val hashtags = doc.get("hashtags") as? List<String> ?: emptyList()
                            val replies = doc.getLong("replies")?.toInt() ?: 0
                            val likes = doc.getLong("likes")?.toInt() ?: 0
                            val userId = doc.getString("userId") ?: ""
                            
                            val post = ForumPost(
                                id = id,
                                userId = userId,
                                username = username,
                                content = content,
                                hashtags = hashtags,
                                replies = replies,
                                likes = likes,
                                isLiked = false,
                                comments = mutableListOf()
                            )
                            newPosts.add(post)
                            checkIfLiked(post)

                        } catch (e: Exception) {
                            Log.e("ForumViewModel", "Error parsing post", e)
                        }
                    }
                    
                    _forumPosts.clear()
                    _forumPosts.addAll(newPosts)
                }
            }
    }
    
    // Load comments for a specific post in real-time
    fun loadComments(postId: String) {
        // Remove previous listener if exists
        commentsListener?.remove()
        _currentComments.clear()

        commentsListener = firestore.collection("forum_posts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("ForumViewModel", "Comments listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    _currentComments.clear()
                    for (doc in snapshots) {
                        try {
                            val comment = Comment(
                                id = doc.id,
                                userId = doc.getString("userId") ?: "",
                                username = doc.getString("username") ?: "Anonymous",
                                content = doc.getString("content") ?: "",
                                timestamp = doc.getLong("timestamp") ?: 0L
                            )
                            _currentComments.add(comment)
                        } catch (e: Exception) {
                            Log.e("ForumViewModel", "Error parsing comment", e)
                        }
                    }
                }
            }
    }

    private fun checkIfLiked(post: ForumPost) {
        val userId = auth.currentUser?.uid ?: return
        
        firestore.collection("forum_posts").document(post.id)
            .collection("likes").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val index = _forumPosts.indexOfFirst { it.id == post.id }
                    if (index != -1) {
                        _forumPosts[index] = _forumPosts[index].copy(isLiked = true)
                    }
                }
            }
    }

    fun addPost(content: String, hashtags: List<String>) {
        val user = auth.currentUser ?: return

        val timestamp = System.currentTimeMillis()
        val postMap = hashMapOf(
            "userId" to user.uid,
            "username" to "Anonymous",
            "content" to content,
            "hashtags" to hashtags,
            "timestamp" to timestamp,
            "likes" to 0,
            "replies" to 0
        )

        firestore.collection("forum_posts").add(postMap)
    }

    fun updatePost(postId: String, newContent: String) {
        firestore.collection("forum_posts").document(postId)
            .update("content", newContent)
    }

    fun deletePost(postId: String) {
        firestore.collection("forum_posts").document(postId).delete()
    }

    fun toggleLike(postId: String) {
        val userId = auth.currentUser?.uid ?: return
        val index = _forumPosts.indexOfFirst { it.id == postId }
        if (index == -1) return
        
        val post = _forumPosts[index]
        val isCurrentlyLiked = post.isLiked
        
        val newIsLiked = !isCurrentlyLiked
        val newLikesCount = if (newIsLiked) post.likes + 1 else maxOf(0, post.likes - 1)
        _forumPosts[index] = post.copy(isLiked = newIsLiked, likes = newLikesCount)

        val postRef = firestore.collection("forum_posts").document(postId)
        val likeRef = postRef.collection("likes").document(userId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val currentLikes = snapshot.getLong("likes") ?: 0
            
            if (newIsLiked) {
                transaction.set(likeRef, hashMapOf("timestamp" to System.currentTimeMillis()))
                transaction.update(postRef, "likes", currentLikes + 1)
            } else {
                transaction.delete(likeRef)
                transaction.update(postRef, "likes", if (currentLikes > 0) currentLikes - 1 else 0)
            }
        }.addOnFailureListener {
             _forumPosts[index] = post
        }
    }

    fun addComment(postId: String, content: String) {
        val user = auth.currentUser ?: return
        
        val commentMap = hashMapOf(
            "userId" to user.uid,
            "username" to "Anonymous", 
            "content" to content,
            "timestamp" to System.currentTimeMillis()
        )

        firestore.collection("forum_posts").document(postId)
            .collection("comments")
            .add(commentMap)
            .addOnSuccessListener {
                 firestore.collection("forum_posts").document(postId)
                     .update("replies", FieldValue.increment(1))
            }
    }

    fun updateComment(postId: String, commentId: String, newContent: String) {
        firestore.collection("forum_posts").document(postId)
            .collection("comments").document(commentId)
            .update("content", newContent)
    }

    fun deleteComment(postId: String, commentId: String) {
        firestore.collection("forum_posts").document(postId)
            .collection("comments").document(commentId)
            .delete()
            .addOnSuccessListener {
                // Decrement reply count
                firestore.collection("forum_posts").document(postId)
                    .update("replies", FieldValue.increment(-1))
            }
    }

    fun getPostById(id: String): ForumPost? {
        return _forumPosts.find { it.id == id }
    }
}

data class ForumPost(
    val id: String,
    val userId: String,
    val username: String,
    val content: String,
    val hashtags: List<String>,
    val replies: Int,
    val likes: Int,
    val isLiked: Boolean = false,
    val comments: MutableList<Comment>
)

data class Comment(
    val id: String,
    val userId: String,
    val username: String,
    val content: String,
    val timestamp: Long
)
