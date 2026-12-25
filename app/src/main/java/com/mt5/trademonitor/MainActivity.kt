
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

    private val notifications =
        mutableStateListOf<ParsedTradeNotification>()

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
                    },
                    onRefresh = {
                        loadNotifications()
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

        val saved = preferences.all.entries
            .filter { it.value is String }
            .sortedByDescending { it.key }
            .mapNotNull { it.value as? String }

        notifications.clear()

        notifications.addAll(
            saved.map { raw ->
                TradeNotificationParser.parse(raw)
            }
        )
    }
}

@Composable
fun MainScreen(
    notifications: List<ParsedTradeNotification>,
    onPermissionClick: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "MT5 Trade Monitor",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPermissionClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("دسترسی اعلان‌ها")
            }

            OutlinedButton(
                onClick = onRefresh
            ) {
                Text("به‌روزرسانی")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "تعداد اعلان‌ها: ${notifications.size}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (notifications.isEmpty()) {
            Text("هنوز اعلانی دریافت نشده است.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications) { trade ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = trade.eventType,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            TradeField("نماد", trade.symbol)
                            TradeField("نوع معامله", trade.side)
                            TradeField("حجم", trade.volume)
                            TradeField("قیمت", trade.price)
                            TradeField("حد ضرر", trade.sl)
                            TradeField("حد سود", trade.tp)
                            TradeField("شماره سفارش", trade.orderId)
                            TradeField("شماره معامله", trade.dealId)

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp)
                            )

                            Text(
                                text = "متن اصلی اعلان:",
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = trade.rawText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TradeField(
    title: String,
    value: String?
) {
    if (!value.isNullOrBlank()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        ) {
            Text(
                text = "$title: ",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
