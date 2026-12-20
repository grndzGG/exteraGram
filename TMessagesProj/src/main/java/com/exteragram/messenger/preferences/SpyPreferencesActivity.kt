package com.exteragram.messenger.preferences

import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import com.exteragram.messenger.addSpyExcludedDialog
import com.exteragram.messenger.clearDeletedMessages
import com.exteragram.messenger.clearDeletedSnapshots
import com.exteragram.messenger.clearEditHistory
import com.exteragram.messenger.getSpyExcludedDialogs
import com.exteragram.messenger.getSpyStorageStats
import com.exteragram.messenger.removeSpyExcludedDialog
import com.exteragram.messenger.saveDeletedMessages
import com.exteragram.messenger.saveEditedMessages
import com.exteragram.messenger.spyChannels
import com.exteragram.messenger.spyGroups
import com.exteragram.messenger.spyMaxDeletedEntries
import com.exteragram.messenger.spyMaxEditsPerMessage
import com.exteragram.messenger.spyPrivateChats
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.formatString
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class SpyPreferencesActivity : BasePreferencesActivity() {

    enum class SpyItem {
        SAVE_DELETED_MESSAGES,
        SAVE_EDITED_MESSAGES,
        VIEW_SAVED,
        SAVE_LOCAL_ONLINE,
        ONLINE_JOURNAL,
        PRIVATE_CHATS,
        GROUPS,
        CHANNELS,
        ADD_EXCEPTION,
        MAX_EDITS,
        MAX_DELETED,
        CLEAR_SPY,
        CLEAR_EDIT_HISTORY,
        EXCEPTION_ROW_START;

        val id: Int = ordinal + 1
    }

    private var currentExceptions: List<String> = emptyList()

    override fun getTitle(): String = getString(R.string.SpyMode)
    private fun resolveDialogTitle(rawId: String): String {
        val did = rawId.toLongOrNull() ?: return rawId
        if (did > 0L) {
            val u = messagesController.getUser(did)
            if (u != null) return listOfNotNull(u.first_name, u.last_name).joinToString(" ").ifBlank { rawId }
        } else {
            val c = messagesController.getChat(-did)
            if (c != null && !c.title.isNullOrBlank()) return c.title
        }
        return rawId
    }
    
    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        currentExceptions = getSpyExcludedDialogs()
        val (delCount, editCount, kb) = getSpyStorageStats()

        items.add(UItem.asHeader(getString(R.string.SpyMode)))
        items.add(uCheck(SpyItem.SAVE_DELETED_MESSAGES, getString(R.string.SaveDeletedMessages), saveDeletedMessages, getString(R.string.SaveDeletedMessagesInfo), linkAlias = "saveDeletedMessages"))
        items.add(uCheck(SpyItem.SAVE_EDITED_MESSAGES, getString(R.string.SaveEditedMessages), saveEditedMessages, getString(R.string.SaveEditedMessagesInfo), linkAlias = "saveEditedMessages"))
        items.add(uButton(SpyItem.VIEW_SAVED, getString(R.string.SpyViewSaved), R.drawable.msg_data, linkAlias = "spyViewSaved"))
        items.add(uCheck(SpyItem.SAVE_LOCAL_ONLINE, getString(R.string.SaveLocalOnlineStatus), com.exteragram.messenger.saveLocalOnlineStatus, getString(R.string.SaveLocalOnlineStatusInfo), linkAlias = "saveLocalOnlineStatus"))
        items.add(uButton(SpyItem.ONLINE_JOURNAL, getString(R.string.SpyOnlineJournal), R.drawable.msg_info, value = "${com.exteragram.messenger.getOnlineJournalCount()}", linkAlias = "spyOnlineJournal"))
        items.add(UItem.asShadow(formatString(R.string.SpyUsageFormat, delCount, editCount, kb)))

        items.add(UItem.asHeader(getString(R.string.SpySaveIn)))
        items.add(uCheck(SpyItem.PRIVATE_CHATS, getString(R.string.SpyPrivateChats), spyPrivateChats, linkAlias = "spyPrivate"))
        items.add(uCheck(SpyItem.GROUPS, getString(R.string.SpyGroups), spyGroups, linkAlias = "spyGroups"))
        items.add(uCheck(SpyItem.CHANNELS, getString(R.string.SpyChannels), spyChannels, linkAlias = "spyChannels"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.SpyExceptions)))
        items.add(uButton(SpyItem.ADD_EXCEPTION, getString(R.string.SpyAddException), R.drawable.msg_add, linkAlias = "spyAddException"))
        if (currentExceptions.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.SpyExceptionsEmpty)))
        } else {
            currentExceptions.forEachIndexed { idx, rawId ->
                items.add(uButton(SpyItem.EXCEPTION_ROW_START.id + idx, resolveDialogTitle(rawId), R.drawable.msg_delete, subtext = rawId))
            }
            items.add(UItem.asShadow())
        }

        items.add(UItem.asHeader(getString(R.string.SpyLimits)))
        items.add(uButton(SpyItem.MAX_EDITS, getString(R.string.SpyMaxEdits), value = spyMaxEditsPerMessage.toString(), linkAlias = "spyMaxEdits"))
        items.add(uButton(SpyItem.MAX_DELETED, getString(R.string.SpyMaxDeleted), value = spyMaxDeletedEntries.toString(), linkAlias = "spyMaxDeleted"))
        items.add(uButton(SpyItem.CLEAR_SPY, getString(R.string.ClearSpyDatabase), R.drawable.msg_delete, red = true, linkAlias = "clearSpy"))
        items.add(uButton(SpyItem.CLEAR_EDIT_HISTORY, getString(R.string.ClearEditHistory), R.drawable.msg_clearcache, red = true, linkAlias = "clearEditHistory"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val id = item.id
        if (id >= SpyItem.EXCEPTION_ROW_START.id) {
            val idx = id - SpyItem.EXCEPTION_ROW_START.id
            if (idx in currentExceptions.indices) {
                removeSpyExcludedDialog(currentExceptions[idx])
                listView.adapter?.update(true)
            }
            return
        }
        if (id <= 0 || id >= SpyItem.EXCEPTION_ROW_START.id) return
        when (SpyItem.entries[id - 1]) {
            SpyItem.SAVE_DELETED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveDeletedMessages = it }
            SpyItem.SAVE_EDITED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveEditedMessages = it }
            SpyItem.VIEW_SAVED -> presentFragment(SpySavedViewerActivity())
            SpyItem.SAVE_LOCAL_ONLINE -> toggleBooleanSettingAndRefresh(item) { com.exteragram.messenger.saveLocalOnlineStatus = it }
            SpyItem.ONLINE_JOURNAL -> presentFragment(SpyOnlineHistoryActivity())
            SpyItem.PRIVATE_CHATS -> toggleBooleanSettingAndRefresh(item) { spyPrivateChats = it }
            SpyItem.GROUPS -> toggleBooleanSettingAndRefresh(item) { spyGroups = it }
            SpyItem.CHANNELS -> toggleBooleanSettingAndRefresh(item) { spyChannels = it }
            SpyItem.ADD_EXCEPTION ->{ ItemOptions.makeOptions(this, view).apply { for (d in messagesController.allDialogs.take(12)) { val raw = d.id.toString(); add(0, resolveDialogTitle(raw)) { addSpyExcludedDialog(raw); listView.adapter?.update(true) } }; add(R.drawable.msg_edit, "Ввести ID вручную...") { 
                showAddExceptionDialog() }; setScrimViewBackground(listView.getClipBackground(view)); setDismissOnMoveOutside(true); show() } }
            SpyItem.MAX_EDITS -> showMaxEditsOptions(view)
            SpyItem.MAX_DELETED -> showMaxDeletedOptions(view)
            SpyItem.CLEAR_SPY -> {
                val ctx = parentActivity ?: return
                AlertDialog.Builder(ctx).apply {
                    setTitle(getString(R.string.ClearSpyDatabase))
                    setMessage(getString(R.string.AreYouSure))
                    setPositiveButton(getString(R.string.Clear)) { _, _ ->
                        clearDeletedMessages()
                clearDeletedSnapshots()
                listView.adapter?.update(true)
                BulletinFactory.of(this@SpyPreferencesActivity).createSimpleBulletin(R.drawable.msg_delete, getString(R.string.ClearSpyDatabaseDone)).show()
                    }
                setNegativeButton(getString(R.string.Cancel), null)
                }.create().also { showDialog(it) }
            }
            SpyItem.CLEAR_EDIT_HISTORY -> {
                val ctx = parentActivity ?: return
                AlertDialog.Builder(ctx).apply {
                    setTitle(getString(R.string.ClearEditHistory))
                    setMessage(getString(R.string.AreYouSure))
                    setPositiveButton(getString(R.string.Clear)) { _, _ ->
                        clearEditHistory()
                listView.adapter?.update(true)
                BulletinFactory.of(this@SpyPreferencesActivity).createSimpleBulletin(R.drawable.msg_clearcache, getString(R.string.ClearEditHistoryDone)).show()
                    }
                setNegativeButton(getString(R.string.Cancel), null)
                }.create().also { showDialog(it) }
            }
            else -> {}
        }
    }

    private fun showAddExceptionDialog() {
        val ctx = parentActivity ?: return
        val editText = EditText(ctx).apply {
            hint = "-1001234567890"
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack))
            setHintTextColor(Theme.getColor(Theme.key_dialogTextHint))
            setSingleLine(true)
        }
        val container = FrameLayout(ctx).apply {
            val pad = AndroidUtilities.dp(24f)
            setPadding(pad, AndroidUtilities.dp(8f), pad, 0)
            addView(editText)
        }
        AlertDialog.Builder(ctx).apply {
            setTitle(getString(R.string.SpyAddException))
            setView(container)
            setPositiveButton(getString(R.string.OK)) { _, _ ->
                val v = editText.text?.toString() ?: ""
                if (v.isNotBlank()) {
                    addSpyExcludedDialog(v)
                    listView.adapter?.update(true)
                }
            }
            setNegativeButton(getString(R.string.Cancel), null)
        }.create().also { showDialog(it) }
    }

    private fun showMaxEditsOptions(view: View) {
        ItemOptions.makeOptions(this, view).apply {
            for (v in listOf(3, 5, 10, 25, 50)) {
                add(0, v.toString()) {
                    spyMaxEditsPerMessage = v
                    listView.adapter?.update(true)
                }
            }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }

    private fun showMaxDeletedOptions(view: View) {
        ItemOptions.makeOptions(this, view).apply {
            for (v in listOf(200, 500, 1000, 3000)) {
                add(0, v.toString()) {
                    spyMaxDeletedEntries = v
                    listView.adapter?.update(true)
                }
            }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }
}
