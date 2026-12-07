package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.example.R
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

object NoteUtils {
  fun buildShareText(title: String, body: String): String {
    val cleanTitle = title.trim()
    val cleanBody = body.trim()
    return when {
      cleanTitle.isNotEmpty() && cleanBody.isNotEmpty() -> "$cleanTitle\n\n$cleanBody"
      cleanTitle.isNotEmpty() -> cleanTitle
      else -> cleanBody
    }
  }

  fun shareNoteAsPlainText(context: Context, title: String, body: String) {
    val shareText = buildShareText(title, body)
    if (shareText.isEmpty()) return

    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        if (title.trim().isNotEmpty()) {
          putExtra(Intent.EXTRA_SUBJECT, title.trim())
        }
        putExtra(Intent.EXTRA_TEXT, shareText)
      }

    val chooser =
      Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title)).apply {
        if (context !is Activity) {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      }
    context.startActivity(chooser)
  }

  fun formatTimestamp(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val targetCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }

    val sameDay =
      nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
        nowCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)

    return if (sameDay) {
      DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(timestampMillis))
    } else {
      DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(timestampMillis))
    }
  }
}
