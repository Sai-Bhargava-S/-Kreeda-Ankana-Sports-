package com.kreeda.ankana

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase

class FirebaseChallengeRepository {
    private val fallbackChallenges = mutableListOf<Challenge>()
    private var firebaseAvailable = false
    private val databaseRef = try {
        firebaseAvailable = true
        Firebase.database.reference.child("challenge_board")
    } catch (exception: Exception) {
        firebaseAvailable = false
        Log.w("FirebaseRepo", "Firebase initialization failed", exception)
        null
    }

    fun fetchChallenges(onLoaded: (List<Challenge>) -> Unit) {
        if (!firebaseAvailable || databaseRef == null) {
            onLoaded(fallbackChallenges.toList())
            return
        }

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { child ->
                    child.getValue(FirebaseChallenge::class.java)?.toChallenge()
                }
                onLoaded(items.ifEmpty { fallbackChallenges.toList() })
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                onLoaded(fallbackChallenges.toList())
            }
        })
    }

    fun postChallenge(challenge: Challenge) {
        if (!firebaseAvailable || databaseRef == null) {
            fallbackChallenges.add(challenge)
            return
        }

        val firebaseModel = FirebaseChallenge.fromChallenge(challenge)
        databaseRef.child(challenge.id).setValue(firebaseModel)
            .addOnFailureListener { Log.w("FirebaseRepo", "Failed to post challenge", it) }
    }

    fun replyToChallenge(challengeId: String, reply: String, onUpdated: (Challenge?) -> Unit) {
        if (!firebaseAvailable || databaseRef == null) {
            val index = fallbackChallenges.indexOfFirst { it.id == challengeId }
            if (index >= 0) {
                val current = fallbackChallenges[index]
                val updated = current.copy(replies = current.replies + reply)
                fallbackChallenges[index] = updated
                onUpdated(updated)
            } else {
                onUpdated(null)
            }
            return
        }

        val repliesNode = databaseRef.child(challengeId).child("replies")
        repliesNode.get().addOnSuccessListener { snapshot ->
            val currentReplies = snapshot.children.mapNotNull { it.getValue(String::class.java) }
            repliesNode.setValue(currentReplies + reply)
                .addOnSuccessListener {
                    onUpdated(null)
                }
                .addOnFailureListener {
                    onUpdated(null)
                }
        }.addOnFailureListener {
            onUpdated(null)
        }
    }
}

data class FirebaseChallenge(
    var id: String = "",
    var title: String = "",
    var sport: String = "",
    var description: String = "",
    var postedBy: String = "",
    var postedAt: String = "",
    var replies: List<String> = emptyList()
) {
    fun toChallenge(): Challenge = Challenge(id, title, sport, description, postedBy, postedAt, replies)
    companion object {
        fun fromChallenge(challenge: Challenge) = FirebaseChallenge(
            id = challenge.id,
            title = challenge.title,
            sport = challenge.sport,
            description = challenge.description,
            postedBy = challenge.postedBy,
            postedAt = challenge.postedAt,
            replies = challenge.replies
        )
    }
}
