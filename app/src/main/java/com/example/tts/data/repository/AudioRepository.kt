package com.example.tts.data.repository

import com.example.tts.data.model.AudioMessage
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AudioRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveAudioMessage(message: AudioMessage) {
        try {
            db.collection("audioMessages").add(message).await()
            println("✅ Saved: ${message.fileName} for user ${message.userId}")
        } catch (e: Exception) {
            println("❌ Error saving to Firestore: ${e.message}")
            e.printStackTrace()
        }
    }

    suspend fun getAudioMessagesForUser(userId: String): List<AudioMessage> {
        try {
            val snapshot = db.collection("audioMessages")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val messages = snapshot.toObjects(AudioMessage::class.java)
            println("✅ Loaded ${messages.size} messages for user $userId")
            return messages
        } catch (e: Exception) {
            println("❌ Error loading from Firestore: ${e.message}")
            e.printStackTrace()
            return emptyList()
        }
    }
}