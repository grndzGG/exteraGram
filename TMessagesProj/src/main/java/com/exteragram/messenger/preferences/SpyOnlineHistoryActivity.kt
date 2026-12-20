package com.exteragram.messenger.preferences

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.Toast
import com.exteragram.messenger.clearOnlineJournal
import com.exteragram.messenger.getOnlineJournalEntries
import com.exteragram.messenger.getOnlineJournalUsers
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

class SpyOnlineHistoryActivity : BasePreferencesActivity() {

    private val CLEAR_ID = 1
    private val USER_BASE_ID = 100
    private var trackedUsers: List<Long> = emptyList()
    private val dateFmt = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())

    override fun getTitle(): String = getString(R.string.SpyOnlineJournal)

    private fun formatEntry(raw: String): String {
        val parts = raw.split(":")
        val ts = parts.getOrNull(0)?.toLongOrNull() ?: return raw
        val type = parts.getOrNull(1) ?: "o"
        val label = when (type) {
            "t" -> "⌨️ " + getString(R.string.SpyOnlineTypeTyping)
            "m" -> "💬 " + getString(R.string.SpyOnlineTypeMessage)
            else -> "🟢 " + getString(R.string.SpyOnlineTypeOnline)
        }
        return "${dateFmt.format(Date(ts * 1000L))} — $label"
    }

    private fun userName(uid: Long): String {
        val u = messagesController.getUser(uid)
        return if (u != null) UserObject.getUserName(u) else "ID $uid"
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        trackedUsers = getOnlineJournalUsers()
        if (trackedUsers.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.SpyOnlineJournalEmpty)))
            return
        }
        items.add(UItem.asHeader(getString(R.string.SpyOnlineJournal)))
        trackedUsers.forEachIndexed { idx, uid ->
            val entries = getOnlineJournalEntries(uid)
            val last = entries.firstOrNull()?.let { formatEntry(it) } ?: ""
            items.add(uButton(USER_BASE_ID + idx, userName(uid), subtext = "$last (${entries.size})"))
        }
        items.add(UItem.asShadow(null))
        items.add(UItem.asButton(CLEAR_ID, R.drawable.msg_delete, getString(R.string.SpyOnlineJournalClear)).red())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id == CLEAR_ID) {
            val ctx = context ?: return
            AlertDialog.Builder(ctx)
                .setTitle(getString(R.string.SpyOnlineJournalClear))
                .setMessage(getString(R.string.SpyOnlineJournal) + "?")
                .setPositiveButton(getString(R.string.Delete)) { _, _ ->
                    clearOnlineJournal()
                    listView.adapter?.update(true)
                    Toast.makeText(ctx, getString(R.string.SpyOnlineJournalCleared), Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(getString(R.string.Cancel), null)
                .show()
            return
        }
        val idx = item.id - USER_BASE_ID
        if (idx in trackedUsers.indices) {
            val uid = trackedUsers[idx]
            val ctx = context ?: return
            val lines = getOnlineJournalEntries(uid).joinToString("\n") { formatEntry(it) }
            AlertDialog.Builder(ctx)
                .setTitle(userName(uid))
                .setMessage(if (lines.isEmpty()) getString(R.string.SpyOnlineJournalEmpty) else lines)
                .setPositiveButton(getString(R.string.SpyCopyText)) { _, _ ->
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("online_journal", lines))
                    Toast.makeText(ctx, getString(R.string.SpyCopied), Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(getString(R.string.Close), null)
                .show()
        }
    }
}