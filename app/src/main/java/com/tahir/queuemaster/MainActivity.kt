package com.tahir.queuemaster

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.tahir.queuemaster.ui.theme.QueueMasterTheme

data class Token(
    val customerName: String,
    val tokenNumber: String,
    var position: Int
)

data class Category (
    val id: String = "",
    val name: String = "",
    val prefix: String = "",
    val isActive: Boolean = true
)

private fun testFirestore() {
    val db = Firebase.firestore

    // write a test document
    db.collection("test")
        .document("connection")
        .set(mapOf("status" to "connected", "app" to "QueueMaster"))
        .addOnSuccessListener {
            Log.d("Firebase", "✅ Firestore connected successfully!")
        }
        .addOnFailureListener { e ->
            Log.d("Firebase", "❌ Firestore failed: ${e.message}")
        }
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        testFirestore()
        enableEdgeToEdge()
        setContent {
            QueueMasterTheme {
                val authViewModel: AuthViewModel = viewModel()
                val isLoggedIn by authViewModel.isLoggedIn

                val navController = rememberNavController()

                if (!isLoggedIn) {
                    LoginScreen(authViewModel = authViewModel)
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = "categories"
                    ) {
                        composable("categories") {
                            CategoryScreen(
                                onCategorySelected = { category ->
                                    navController.navigate(
                                        "join/${category.id}/${category.name}/${category.prefix}"
                                    )
                                },
                                onStaffLogin = {
                                    navController.navigate("staffCategories")
                                }
                            )
                        }
                        composable("kiosk/{categoryId}") { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                            KioskScreen(
                                categoryId = categoryId,
                                authViewModel = authViewModel,
                                onNavigateStaff = { catId ->
                                    navController.navigate("staff/$catId")
                                }
                            )
                        }
                        composable("staffCategories") {
                            StaffCategoryScreen(
                                onCategorySelected = { category ->
                                    navController.navigate("staff/${category.id}")
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("staff/{categoryId}") { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                            StaffScreen(
                                categoryId = categoryId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("join/{categoryId}/{categoryName}/{prefix}") { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
                            val prefix = backStackEntry.arguments?.getString("prefix") ?: ""
                            JoinQueueScreen(
                                categoryId = categoryId,
                                categoryName = categoryName,
                                prefix = prefix,
                                onTokenIssued = { customerName ->
                                    navController.navigate("token/$categoryName/$customerName")
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("token/{categoryName}/{customerName}") { backStackEntry ->
                            val customerName = backStackEntry.arguments?.getString("customerName") ?: ""
                            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
                            TokenConfirmationScreen(
                                customerName = customerName,
                                categoryName = categoryName,
                                onBackToCategories = {
                                    navController.navigate("categories") {
                                        popUpTo("categories") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}