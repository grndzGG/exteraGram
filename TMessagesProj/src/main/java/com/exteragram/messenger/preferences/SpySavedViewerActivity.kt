package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.ExteraConfig
import com.exteragram.messenger.getDeletedSnapshotsRaw
import com.exteragram.messenger.getEditHistoryKeys
import com.exteragram.messenger.getMessageEditHistory
import org.json.JSONArray
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

class SpySavedViewerActivity : BasePreferencesActivity() {

    private data class SavedEntry(
        val dialogId: Long,
        val messageId: Int,
        val isDeleted: Boolean,
        val timestampSec: Long,
        val text: String,
        val fullDetail: String
    )

    private var typeFilter = 0 // 0 = all, 1 = deleted, 2 = edited
    private var selectedDialogId: Long? = null
    private var allEntries: List<SavedEntry> = emptyList()
    private var shownEntries: List<SavedEntry> = emptyList()
    private val dateFmt = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
    private val fullDateFmt = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())

    override fun getTitle(): String = getString(R.string.SpyViewSaved)

    private fun loadEntries(): List<SavedEntry> {
        val result = ArrayList<SavedEntry>()
        val delRaw = getDeletedSnapshotsRaw()
        if (!delRaw.isNullOrEmpty()) {
            try {
                val arr = JSONArray(delRaw)
                for (idx in 0 until arr.length()) {
                    val obj = arr.optJSONObject(idx) ?: continue
                    val did = obj.optLong("d", 0L)
                    val mid = obj.optInt("m", 0)
                    val ts = obj.optLong("t", 0L)
                    val txt = obj.optString("text", "")
                    if (txt.isEmpty()) continue
                    val detail = "${fullDateFmt.format(Date(ts * 1000L))}\n\n$txt"
                    result.add(SavedEntry(did, mid, true, ts, txt, detail))
                }
            } catch (_: Exception) {}
        }
        for (key in getEditHistoryKeys()) {
            val parts = key.removePrefix("edit_hist_").split("_")
            if (parts.size < 2) continue
            val did = parts[0].toLongOrNull() ?: continue
            val mid = parts[1].toIntOrNull() ?: continue
            val raw = getMessageEditHistory(did, mid) ?: continue
            try {
                val arr = JSONArray(raw)
                if (arr.length() == 0) continue
                val last = arr.optJSONObject(arr.length() - 1) ?: continue
                val ts = last.optLong("t", 0L)
                val lastText = last.optString("text", "")
                val sb = StringBuilder()
                for (h in (arr.length() - 1) downTo 0) {
                    val o = arr.optJSONObject(h) ?: continue
                    val t = o.optLong("t", 0L)
                    val lbl = if (h == 0 && t == 0L) "Исходное" else fullDateFmt.format(Date(t * 1000L))
                    sb.append("• ").append(lbl).append("\n").append(o.optString("text", "")).append("\n\n")
                }
                result.add(SavedEntry(did, mid, false, ts, lastText, sb.toString().trim()))
            } catch (_: Exception) {}
        }
        result.sortByDescending { it.timestampSec }
        return result
    }

    private fun resolveDialogName(dialogId: Long): String {
        if (dialogId == 0L) return getString(R.string.SpyFilterChat)
        if (dialogId > 0L) {
            val u = messagesController.getUser(dialogId)
            if (u != null) return listOfNotNull(u.first_name, u.last_name).joinToString(" ").ifBlank { "ID $dialogId" }
        } else {
            val c = messagesController.getChat(-dialogId)
            if (c != null && !c.title.isNullOrBlank()) return c.title
        }
        return "ID $dialogId"
    }

    private fun getTypeLabel(): String = when (typeFilter) {
        1 -> getString(R.string.SpyFilterDeleted)
        2 -> getString(R.string.SpyFilterEdited)
        else -> getString(R.string.SpyFilterAll)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        allEntries = loadEntries()
        items.add(uButton(1, getString(R.string.SpyFilterAll), value = getTypeLabel(), linkAlias = "spyType"))
        val chatLabel = selectedDialogId?.let { resolveDialogName(it) } ?: getString(R.string.SpyAllChats)
        items.add(uButton(2, getString(R.string.SpyFilterChat), value = chatLabel, linkAlias = "spyChat"))
        items.add(UItem.asShadow())

        shownEntries = allEntries.filter { entry ->
            val matchType = when (typeFilter) {
                1 -> entry.isDeleted
                2 -> !entry.isDeleted
                else -> true
            }
            val matchChat = selectedDialogId == null || entry.dialogId == selectedDialogId
            matchType && matchChat
        }

        if (shownEntries.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.SpyNoEntries)))
            return
        }

        shownEntries.forEachIndexed { idx, entry ->
            val badge = if (entry.isDeleted) "🗑" else "✏️"
            val whenStr = if (entry.timestampSec > 0L) dateFmt.format(Date(entry.timestampSec * 1000L)) else ""
            val title = "$badge ${resolveDialogName(entry.dialogId)}"
            val preview = entry.text.replace('\n', ' ').let { if (it.length > 70) it.substring(0, 70) + "…" else it }
            val sub = if (whenStr.isNotEmpty()) "$whenStr · $preview" else preview
            items.add(uButton(100 + idx, title, sub = sub))
        }
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            1 -> showTypeMenu(view)
            2 -> showChatMenu(view)
            else -> {
                val idx = item.id - 100
                if (idx in shownEntries.indices) {
                    val e = shownEntries[idx]
                    val ctx = parentActivity ?: return
                    AlertDialog.Builder(ctx).apply {
                        setTitle("${if (e.isDeleted) "🗑 " else "✏️ "}${resolveDialogName(e.dialogId)}")
                        setMessage(e.fullDetail)
                        setPositiveButton(getString(R.string.SpyCopyText)) { _, _ ->
                            if (AndroidUtilities.addToClipboard(e.text)) {
                                BulletinFactory.of(this@SpySavedViewerActivity).createSimpleBulletin(R.drawable.msg_copy, getString(R.string.SpyCopied)).show()
                            }
                        }
                        setNegativeButton(getString(R.string.Close), null)
                    }.create().also { showDialog(it) }
                }
            }
        }
    }

    private fun showTypeMenu(view: View) {
        ItemOptions.makeOptions(this, view).apply {
            add(0, getString(R.string.SpyFilterAll)) { typeFilter = 0; listView.adapter?.update(true) }
            add(0, getString(R.string.SpyFilterDeleted)) { typeFilter = 1; listView.adapter?.update(true) }
            add(0, getString(R.string.SpyFilterEdited)) { typeFilter = 2; listView.adapter?.update(true) }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }

    private fun showChatMenu(view: View) {
        val uniqueDialogs = allEntries.map { it.dialogId }.distinct()
        ItemOptions.makeOptions(this, view).apply {
            add(0, getString(R.string.SpyAllChats)) { selectedDialogId = null; listView.adapter?.update(true) }
            for (did in uniqueDialogs.take(15)) {
                add(0, resolveDialogName(did)) { selectedDialogId = did; listView.adapter?.update(true) }
            }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }
}
