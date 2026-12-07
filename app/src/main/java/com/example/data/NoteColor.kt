package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class NoteColor(
  val storageKey: String,
  @StringRes val labelRes: Int,
) {
  DEFAULT(storageKey = "default", labelRes = R.string.color_default),
  TEAL(storageKey = "teal", labelRes = R.string.color_teal),
  AMBER(storageKey = "amber", labelRes = R.string.color_amber),
  SAGE(storageKey = "sage", labelRes = R.string.color_sage),
  CORAL(storageKey = "coral", labelRes = R.string.color_coral),
  INDIGO(storageKey = "indigo", labelRes = R.string.color_indigo),
  PLUM(storageKey = "plum", labelRes = R.string.color_plum);

  companion object {
    fun fromKey(key: String?): NoteColor =
      entries.firstOrNull { it.storageKey == key } ?: DEFAULT
  }
}
