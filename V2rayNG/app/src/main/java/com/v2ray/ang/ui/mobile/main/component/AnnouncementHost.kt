package com.v2ray.ang.ui.mobile.main.component

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.v2ray.ang.dto.UrlContentRequest
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.HttpUtil
import com.v2ray.ang.util.JsonUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val ANNOUNCEMENTS_URL = "https://a50.korzelo.ir/announcements.json"
private const val LAST_SEEN_KEY = "darkvpn_last_announcement"

private data class AnnouncementItem(
    val id: Int = 0,
    val title: String? = null,
    val body: String? = null,
    val link: String? = null
)

private data class AnnouncementResponse(val items: List<AnnouncementItem>? = null)

@Composable
fun AnnouncementHost() {
    val context = LocalContext.current
    var current by remember { mutableStateOf<AnnouncementItem?>(null) }

    LaunchedEffect(Unit) {
        current = withContext(Dispatchers.IO) {
            try {
                val text = HttpUtil.getUrlContent(
                    UrlContentRequest(url = ANNOUNCEMENTS_URL, timeout = 5000)
                )
                if (text.isNullOrEmpty()) return@withContext null
                val lastSeen = (MmkvManager.decodeSettingsString(LAST_SEEN_KEY, "0") ?: "0")
                    .toIntOrNull() ?: 0
                JsonUtil.fromJsonSafe(text, AnnouncementResponse::class.java)
                    ?.items
                    ?.firstOrNull { it.id > lastSeen }
            } catch (e: Exception) {
                null
            }
        }
    }

    val item = current ?: return
    val markSeen = {
        MmkvManager.encodeSettings(LAST_SEEN_KEY, item.id.toString())
        current = null
    }
    val link = item.link

    AlertDialog(
        onDismissRequest = markSeen,
        title = { Text(item.title.orEmpty()) },
        text = { Text(item.body.orEmpty()) },
        confirmButton = {
            if (!link.isNullOrBlank()) {
                TextButton(onClick = {
                    markSeen()
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(link))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                    }
                }) { Text("باز کردن") }
            } else {
                TextButton(onClick = markSeen) { Text("باشه") }
            }
        },
        dismissButton = {
            if (!link.isNullOrBlank()) {
                TextButton(onClick = markSeen) { Text("بستن") }
            }
        }
    )
}
