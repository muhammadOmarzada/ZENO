package com.example.zeno.mood

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

class JournalViewModel : ViewModel() {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // My Journal entries
    private val _journalEntries = mutableStateListOf<JournalEntry>()
    val journalEntries: List<JournalEntry> = _journalEntries

    fun addJournalEntry(title: String, content: String) {
        val userId = auth.currentUser?.uid ?: return
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val timestamp = System.currentTimeMillis()
        
        val entryData = hashMapOf(
            "userId" to userId,
            "title" to title,
            "content" to content,
            "date" to currentDate,
            "timestamp" to timestamp
        )
        
        firestore.collection("journal_entries")
            .add(entryData)
            .addOnSuccessListener { documentReference ->
                val journalEntry = JournalEntry(
                    id = documentReference.id,
                    userId = userId,
                    date = currentDate,
                    title = title,
                    content = content,
                    timestamp = timestamp
                )
                _journalEntries.add(0, journalEntry)
                Log.d("JournalViewModel", "Journal entry saved successfully: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                Log.e("JournalViewModel", "Error saving journal entry", e)
            }
    }
    
    fun loadJournalEntries() {
        val userId = auth.currentUser?.uid
        Log.d("JournalViewModel", "loadJournalEntries called, userId: $userId")
        
        if (userId == null) {
            Log.w("JournalViewModel", "No user logged in, cannot load journal entries")
            return
        }
        
        Log.d("JournalViewModel", "Querying Firestore for userId: $userId")
        firestore.collection("journal_entries")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                Log.d("JournalViewModel", "Firestore query successful, found ${documents.size()} documents")
                _journalEntries.clear()
                
                for (document in documents) {
                    val journalEntry = JournalEntry(
                        id = document.id,
                        userId = document.getString("userId") ?: "",
                        date = document.getString("date") ?: "",
                        title = document.getString("title") ?: "",
                        content = document.getString("content") ?: "",
                        timestamp = document.getLong("timestamp") ?: 0L
                    )
                    _journalEntries.add(journalEntry)
                    Log.d("JournalViewModel", "Added journal entry: ${journalEntry.title}")
                }
                
                Log.d("JournalViewModel", "Loaded ${_journalEntries.size} journal entries for user $userId")
            }
            .addOnFailureListener { e ->
                Log.e("JournalViewModel", "Error loading journal entries for user $userId", e)
            }
    }
    
    fun clearJournalEntries() {
        _journalEntries.clear()
        Log.d("JournalViewModel", "Journal entries cleared")
    }

    // 5-Min Journal entries
    private val _fiveMinEntries = mutableStateListOf<FiveMinEntry>()
    val fiveMinEntries: List<FiveMinEntry> = _fiveMinEntries

    fun saveFiveMinEntry(grateful: String, makeGreat: String, affirmation: String) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        _fiveMinEntries.add(0, FiveMinEntry(currentDate, grateful, makeGreat, affirmation))
    }
}

data class FiveMinEntry(
    val date: String,
    val grateful: String,
    val makeGreat: String,
    val affirmation: String
)
