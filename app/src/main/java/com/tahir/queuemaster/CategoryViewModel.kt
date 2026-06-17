package com.tahir.queuemaster

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class CategoryViewModel: ViewModel() {
    val categories = mutableStateListOf<Category>()
    private val db = Firebase.firestore

    init {
        listenToCategories()
    }

    private fun listenToCategories() {
        db.collection("categories")
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null ) return@addSnapshotListener
                if (snapshot != null) {
                    categories.clear()
                    for (document in snapshot.documents) {
                        val category = Category(
                            id = document.id,
                            name = document.getString("name") ?: "",
                            prefix = document.getString("prefix") ?: "",
                            isActive = document.getBoolean("isActive") ?: true
                        )
                        categories.add(category)
                    }
                }
            }
    }
}