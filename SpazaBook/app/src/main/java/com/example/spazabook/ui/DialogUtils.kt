package com.example.spazabook.ui

import android.content.Context
import androidx.annotation.StringRes
import com.example.spazabook.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Context.showComingSoon(@StringRes messageRes: Int) {
    MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_SpazaBook_Dialog)
        .setTitle(R.string.coming_soon_title)
        .setMessage(messageRes)
        .setPositiveButton(R.string.action_ok, null)
        .show()
}