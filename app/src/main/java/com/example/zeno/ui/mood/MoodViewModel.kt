package com.example.zeno.mood

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

// DATA CLASS
data class MoodEntry(
    val id: String = "",
    val userId: String = "",
    val day: String,
    val date: String,
    val mood: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class MoodViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _moodList = mutableStateListOf<MoodEntry>()
    val moodList: List<MoodEntry> get() = _moodList

    private val _todayMood = mutableStateOf(1)
    val todayMood: State<Int> get() = _todayMood

    @SuppressLint("NewApi")
    fun setMood(mood: Int) {
        _todayMood.value = mood

        val userId = auth.currentUser?.uid ?: return
        val day = "Today"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = dateFormat.format(Date())
        val timestamp = System.currentTimeMillis()

        val moodData = hashMapOf(
            "userId" to userId,
            "mood" to mood,
            "day" to day,
            "date" to date,
            "timestamp" to timestamp
        )

        firestore.collection("moods")
            .add(moodData)
            .addOnSuccessListener { documentReference ->
                val moodEntry = MoodEntry(
                    id = documentReference.id,
                    userId = userId,
                    day = day,
                    date = date,
                    mood = mood,
                    timestamp = timestamp
                )
                _moodList.add(0, moodEntry)

                // Keep only the last 6 entries
                if (_moodList.size > 6) {
                    _moodList.removeLast()
                }

                Log.d("MoodViewModel", "Mood saved successfully: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                Log.e("MoodViewModel", "Error saving mood", e)
            }
    }


    fun loadMoods() {
        val userId = auth.currentUser?.uid
        Log.d("MoodViewModel", "loadMoods called, userId: $userId")

        if (userId == null) {
            Log.w("MoodViewModel", "No user logged in, cannot load moods")
            return
        }


        Log.d("MoodViewModel", "Querying Firestore for userId: $userId")
        firestore.collection("moods")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(6)
            .get()
            .addOnSuccessListener { documents ->
                Log.d(
                    "MoodViewModel",
                    "Firestore query successful, found ${documents.size()} documents"
                )
                _moodList.clear()

                for (document in documents) {
                    val moodEntry = MoodEntry(
                        id = document.id,
                        userId = document.getString("userId") ?: "",
                        day = document.getString("day") ?: "",
                        date = document.getString("date") ?: "",
                        mood = document.getLong("mood")?.toInt() ?: 1,
                        timestamp = document.getLong("timestamp") ?: 0L
                    )
                    _moodList.add(moodEntry)
                    Log.d("MoodViewModel", "Added mood: ${moodEntry.mood} from ${moodEntry.date}")
                }

                // Update today's mood if available
                if (_moodList.isNotEmpty()) {
                    _todayMood.value = _moodList[0].mood
                }

                Log.d("MoodViewModel", "Loaded ${_moodList.size} moods for user $userId")
            }
            .addOnFailureListener { e ->
                Log.e("MoodViewModel", "Error loading moods for user $userId", e)
            }
    }

    fun clearMoods() {
        _moodList.clear()
        _todayMood.value = 1
        Log.d("MoodViewModel", "Moods cleared")
    }

    fun updateMood(day: String, date: String, mood: Int) {
        _todayMood.value = mood
        val userId = auth.currentUser?.uid ?: return
        _moodList.add(
            0, MoodEntry(
                userId = userId,
                day = day,
                date = date,
                mood = mood
            )
        )
    }
}


