package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.clearDeletedMessages
import com.exteragram.messenger.clearEditHistory
import com.exteragram.messenger.saveDeletedMessages
import com.exteragram.messenger.saveEditedMessages
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class SpyPreferencesActivity : BasePreferencesActivity() {

    enum class SpyItem {
        SAVE_DELETED_MESSAGES,
        SAVE_EDITED_MESSAGES,
        CLEAR_SPY,
        CLEAR_EDIT_HISTORY;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.SpyMode)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.SpyMode)))
        items.add(uCheck(SpyItem.SAVE_DELETED_MESSAGES, getString(R.string.SaveDeletedMessages), saveDeletedMessages, getString(R.string.SaveDeletedMessagesInfo), linkAlias = "saveDeletedMessages"))
        items.add(uCheck(SpyItem.SAVE_EDITED_MESSAGES, getString(R.string.SaveEditedMessages), saveEditedMessages, getString(R.string.SaveEditedMessagesInfo), linkAlias = "saveEditedMessages"))
        items.add(UItem.asShadow())
        items.add(uButton(SpyItem.CLEAR_SPY, getString(R.string.ClearSpyDatabase), R.drawable.msg_delete, red = true, linkAlias = "clearSpy"))
        items.add(uButton(SpyItem.CLEAR_EDIT_HISTORY, getString(R.string.ClearEditHistory), R.drawable.msg_clearcache, red = true, linkAlias = "clearEditHistory"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > SpyItem.entries.size) return
        when (SpyItem.entries[item.id - 1]) {
            SpyItem.SAVE_DELETED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveDeletedMessages = it }
            SpyItem.SAVE_EDITED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveEditedMessages = it }
            SpyItem.CLEAR_SPY -> {
                clearDeletedMessages()
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_delete, getString(R.string.ClearSpyDatabaseDone)).show()
            }
            SpyItem.CLEAR_EDIT_HISTORY -> {
                clearEditHistory()
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_clearcache, getString(R.string.ClearEditHistoryDone)).show()
            }
        }
    }
}
