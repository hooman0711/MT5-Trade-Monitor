package com.mt5.trademonitor

import android.content.Intent
import android.provider.Settings
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                MainScreen {
                    startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(onPermissionClick: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "MT5 Trade Monitor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("مدیریت اعلان‌های معاملاتی متاتریدر")

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onPermissionClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("فعال‌سازی دسترسی اعلان‌ها")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "وضعیت برنامه",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("در انتظار اتصال به اعلان‌های MT5")
                Spacer(modifier = Modifier.height(8.dp))
                Text("هنوز اعلانی دریافت نشده است.")
            }
        }
    }
}
