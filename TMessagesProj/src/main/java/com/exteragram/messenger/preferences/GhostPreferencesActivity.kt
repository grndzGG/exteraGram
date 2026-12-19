package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.ghostDontReadContents
import com.exteragram.messenger.ghostDontSendTyping
import com.exteragram.messenger.ghostHideOnline
import com.exteragram.messenger.ghostHideStoryViews
import com.exteragram.messenger.ghostMode
import com.exteragram.messenger.markReadAfterAction
import com.exteragram.messenger.sendWithoutSound
import com.exteragram.messenger.suggestGhostForStories
import com.exteragram.messenger.useScheduledMessages
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.ItemOptions
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class GhostPreferencesActivity : BasePreferencesActivity() {

    enum class GhostItem {
        GHOST_GROUP,
        GHOST_READ_MESSAGES,
        GHOST_HIDE_STORIES,
        GHOST_TYPING,
        GHOST_HIDE_ONLINE,
        GHOST_READ_CONTENTS,
        MARK_READ_AFTER_ACTION,
        USE_SCHEDULED,
        SEND_WITHOUT_SOUND,
        SUGGEST_GHOST_STORIES;

        val id: Int = ordinal + 1
    }

    private val ghostGroup = SwitchGroup(this, GhostItem.GHOST_GROUP, R.string.GhostMode, linkAlias = "ghostMode").apply {
        add(GhostItem.GHOST_READ_MESSAGES, R.string.GhostDontReadMessages, ::ghostMode)
        add(GhostItem.GHOST_HIDE_STORIES, R.string.GhostHideStoryViews, ::ghostHideStoryViews)
        add(GhostItem.GHOST_TYPING, R.string.GhostDontSendTyping, ::ghostDontSendTyping)
        add(GhostItem.GHOST_HIDE_ONLINE, R.string.GhostHideOnline, ::ghostHideOnline)
        add(GhostItem.GHOST_READ_CONTENTS, R.string.GhostDontReadContents, ::ghostDontReadContents)
    }

    override fun getTitle(): String = getString(R.string.GhostMode)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.GhostMode)))
        ghostGroup.fill(items)
        items.add(uCheck(GhostItem.MARK_READ_AFTER_ACTION, getString(R.string.MarkReadAfterAction), markReadAfterAction, linkAlias = "markReadAfterAction"))
        items.add(UItem.asShadow(getString(R.string.MarkReadAfterActionInfo)))

        items.add(uCheck(GhostItem.USE_SCHEDULED, getString(R.string.UseScheduledMessages), useScheduledMessages, linkAlias = "useScheduledMessages"))
        items.add(UItem.asShadow(getString(R.string.UseScheduledMessagesInfo)))

        items.add(uButton(GhostItem.SEND_WITHOUT_SOUND, getString(R.string.AyuSendWithoutSound), value = getSendWithoutSoundValue(), linkAlias = "sendWithoutSound"))
        items.add(UItem.asShadow(getString(R.string.SendWithoutSoundInfo)))

        items.add(uCheck(GhostItem.SUGGEST_GHOST_STORIES, getString(R.string.SuggestGhostForStories), suggestGhostForStories, linkAlias = "suggestGhostForStories"))
        items.add(UItem.asShadow(getString(R.string.SuggestGhostForStoriesInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > GhostItem.entries.size) return
        when (GhostItem.entries[item.id - 1]) {
            GhostItem.GHOST_GROUP,
            GhostItem.GHOST_READ_MESSAGES,
            GhostItem.GHOST_HIDE_STORIES,
            GhostItem.GHOST_TYPING,
            GhostItem.GHOST_READ_CONTENTS,
            GhostItem.GHOST_HIDE_ONLINE -> ghostGroup.onClick(item)
            GhostItem.MARK_READ_AFTER_ACTION -> toggleBooleanSettingAndRefresh(item) { markReadAfterAction = it }
            GhostItem.USE_SCHEDULED -> toggleBooleanSettingAndRefresh(item) { useScheduledMessages = it }
            GhostItem.SEND_WITHOUT_SOUND -> showSendWithoutSoundOptions(view)
            GhostItem.SUGGEST_GHOST_STORIES -> toggleBooleanSettingAndRefresh(item) { suggestGhostForStories = it }
        }
    }

    private fun getSendWithoutSoundValue(): String = when (sendWithoutSound) {
        1 -> getString(R.string.SendWithoutSoundAlways)
        2 -> getString(R.string.SendWithoutSoundInGhost)
        else -> getString(R.string.SendWithoutSoundNever)
    }

    private fun showSendWithoutSoundOptions(view: View) {
        ItemOptions.makeOptions(this, view).apply {
            add(0, getString(R.string.SendWithoutSoundNever)) {
                sendWithoutSound = 0
                listView.adapter?.update(true)
            }
            add(0, getString(R.string.SendWithoutSoundAlways)) {
                sendWithoutSound = 1
                listView.adapter?.update(true)
            }
            add(0, getString(R.string.SendWithoutSoundInGhost)) {
                sendWithoutSound = 2
                listView.adapter?.update(true)
            }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }
}
