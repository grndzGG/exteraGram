package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.ghostHideOnline
import com.exteragram.messenger.ghostHideStoryViews
import com.exteragram.messenger.ghostMode
import com.exteragram.messenger.saveDeletedMessages
import com.exteragram.messenger.saveEditedMessages
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class AyuPreferencesActivity : BasePreferencesActivity() {

    enum class AyuItem {
        GHOST_MODE,
        GHOST_HIDE_ONLINE,
        GHOST_HIDE_STORY_VIEWS,
        SAVE_DELETED_MESSAGES,
        SAVE_EDITED_MESSAGES;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.AyuFeatures)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.GhostMode)))
        items.add(uCheck(AyuItem.GHOST_MODE, getString(R.string.GhostMode), ghostMode, getString(R.string.GhostModeInfo), linkAlias = "ghostMode"))
        items.add(uCheck(AyuItem.GHOST_HIDE_ONLINE, getString(R.string.GhostHideOnline), ghostHideOnline, getString(R.string.GhostHideOnlineInfo), linkAlias = "ghostHideOnline"))
        items.add(uCheck(AyuItem.GHOST_HIDE_STORY_VIEWS, getString(R.string.GhostHideStoryViews), ghostHideStoryViews, getString(R.string.GhostHideStoryViewsInfo), linkAlias = "ghostHideStoryViews"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.SearchAllChatsShort)))
        items.add(uCheck(AyuItem.SAVE_DELETED_MESSAGES, getString(R.string.SaveDeletedMessages), saveDeletedMessages, getString(R.string.SaveDeletedMessagesInfo), linkAlias = "saveDeletedMessages"))
        items.add(uCheck(AyuItem.SAVE_EDITED_MESSAGES, getString(R.string.SaveEditedMessages), saveEditedMessages, getString(R.string.SaveEditedMessagesInfo), linkAlias = "saveEditedMessages"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > AyuItem.entries.size) return
        val clickedItem = AyuItem.entries[item.id - 1]
        when (clickedItem) {
            AyuItem.GHOST_MODE -> toggleBooleanSettingAndRefresh(item) { ghostMode = it }
            AyuItem.GHOST_HIDE_ONLINE -> toggleBooleanSettingAndRefresh(item) { ghostHideOnline = it }
            AyuItem.GHOST_HIDE_STORY_VIEWS -> toggleBooleanSettingAndRefresh(item) { ghostHideStoryViews = it }
            AyuItem.SAVE_DELETED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveDeletedMessages = it }
            AyuItem.SAVE_EDITED_MESSAGES -> toggleBooleanSettingAndRefresh(item) { saveEditedMessages = it }
        }
    }
}
