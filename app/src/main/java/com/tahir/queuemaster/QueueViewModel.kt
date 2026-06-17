package com.tahir.queuemaster

import android.net.IpPrefix
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class QueueViewModel: ViewModel() {
 val queue = mutableStateListOf<Token>()
    private val db = Firebase.firestore

    fun listenToQueue(categoryId: String) {
        db.collection("tokens")
            .whereEqualTo("categoryId", categoryId)
            .orderBy("position")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    queue.clear()
                    for (document in snapshot.documents) {
                        val token = Token(
                            customerName = document.getString("customerName") ?: "",
                            tokenNumber = document.getString("tokenNumber") ?: "",
                            position = document.getLong("position")?.toInt() ?: 0
                        )
                        queue.add(token)
                    }
                }
            }
    }

    fun serveNext() {
        if (queue.isEmpty()) return
        db.collection("queue")
            .orderBy("position")
            .limit(1)
            .get()
            .addOnSuccessListener {
                snapshot -> snapshot.documents.firstOrNull()?.reference?.delete()

                db.collection("queue")
                    .orderBy("position")
                    .get()
                    .addOnSuccessListener { remaining -> remaining.documents.forEachIndexed { index, doc -> doc.reference.update("position", index + 1) } }
            }


    }

    fun JoinQueue(categoryId: String, prefix: String, customerName: String){
        val db = Firebase.firestore

        db.collection("tokens")
            .whereEqualTo("categoryId", categoryId)
            .get()
            .addOnSuccessListener {
                snapshot -> val nextNumber = snapshot.size() + 1
                val tokenNumber = "$prefix-${nextNumber.toString().padStart(3, '0')}"

                val token = hashMapOf(
                    "customerName" to customerName,
                    "tokenNumber" to tokenNumber,
                    "position" to nextNumber,
                    "categoryId" to categoryId,
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("tokens")
                    .add(token)
                    .addOnSuccessListener {
                        // Token added successfully
                    }
                    .addOnFailureListener { e ->
                        // Handle error
                    }

            }
    }

    }