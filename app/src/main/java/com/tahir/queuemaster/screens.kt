package com.tahir.queuemaster

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun KioskScreen(
    categoryId: String,
    viewModel: QueueViewModel = viewModel(),
    authViewModel: AuthViewModel,
    onNavigateStaff: (String) -> Unit
) {
    LaunchedEffect(categoryId) {
        viewModel.listenToQueue(categoryId)
    }

    val queue = viewModel.queue

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        Button(
            onClick = { authViewModel.logout() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Queue Management System",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { viewModel.serveNext() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Serve Next Customer")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onNavigateStaff(categoryId) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Staff Screen")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(queue) { token ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = token.tokenNumber,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Customer: ${token.customerName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Position: ${token.position}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffScreen(
    categoryId: String,
    viewModel: QueueViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {

    LaunchedEffect(categoryId) {
        viewModel.listenToQueue(categoryId)
    }

    val queue = viewModel.queue

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Staff Console",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Currently serving
        if (queue.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Now Serving",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = queue.first().tokenNumber,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = "Customer: ${queue.first().customerName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons
            Button(
                onClick = { viewModel.serveNext() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("✓ Done — Call Next")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Queue depth
            Text(
                text = "${queue.size - 1} people waiting",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Waiting list
            Text(
                text = "Up Next:",
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(queue.drop(1)) { token ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = token.tokenNumber,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = token.customerName,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        } else {
            // Empty queue
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No customers waiting",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go Back")
        }
    }
}

@Composable
fun StaffCategoryScreen(
    categoryViewModel: CategoryViewModel = viewModel(),
    onCategorySelected: (Category) -> Unit,
    onNavigateBack: () -> Unit
) {
    val categories = categoryViewModel.categories

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Select Your Queue",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Choose the category you are serving",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(categories) { category ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    onClick = { onCategorySelected(category) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go Back")
        }
    }
}