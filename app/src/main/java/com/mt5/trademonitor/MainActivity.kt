
package com.mt5.trademonitor

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val notifications = mutableStateListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadNotifications()

        setContent {
            MaterialTheme {
                MainScreen(
                    notifications = notifications,
                    onPermissionClick = {
                        startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        )
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        val preferences = getSharedPreferences(
            "mt5_notifications",
            MODE_PRIVATE
        )

        val saved = preferences.all
            .entries
            .filter { it.value is String }
            .sortedByDescending { it.key }
            .mapNotNull { it.value as? String }

        notifications.clear()
        notifications.addAll(saved)
    }
}

@Composable
fun MainScreen(
    notifications: List<String>,
    onPermissionClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "MT5 Trade Monitor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPermissionClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("فعال‌سازی دسترسی اعلان‌ها")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "تعداد اعلان‌ها: ${notifications.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (notifications.isEmpty()) {
            Text("هنوز اعلانی از متاتریدر دریافت نشده است.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notifications) { notification ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = notification,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
