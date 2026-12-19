package com.exteragram.messenger.preferences

import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import com.exteragram.messenger.getGhostAlwaysReadDialogs
import com.exteragram.messenger.getGhostNeverReadDialogs
import com.exteragram.messenger.ghostDontReadContents
import com.exteragram.messenger.ghostDontSendTyping
import com.exteragram.messenger.ghostHideOnline
import com.exteragram.messenger.ghostHideStoryViews
import com.exteragram.messenger.ghostMode
import com.exteragram.messenger.ghostReadBots
import com.exteragram.messenger.ghostReadChannels
import com.exteragram.messenger.ghostReadGroups
import com.exteragram.messenger.ghostReadPrivateChats
import com.exteragram.messenger.markReadAfterAction
import com.exteragram.messenger.sendWithoutSound
import com.exteragram.messenger.setGhostDialogRuleRaw
import com.exteragram.messenger.showLocalReadMark
import com.exteragram.messenger.suggestGhostForStories
import com.exteragram.messenger.useScheduledMessages
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ChatObject
import org.telegram.messenger.DialogObject
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.UserObject
import org.telegram.ui.ActionBar.AlertDialog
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
        SHOW_LOCAL_READ_MARK,
        GHOST_PRIVATE_CHATS,
        GHOST_GROUPS,
        GHOST_CHANNELS,
        GHOST_BOTS,
        ADD_ALWAYS_READ,
        ADD_NEVER_READ,
        USE_SCHEDULED,
        SEND_WITHOUT_SOUND,
        SUGGEST_GHOST_STORIES;

        val id: Int = ordinal + 1
    }

    private val ALWAYS_READ_BASE_ID = 1000
    private val NEVER_READ_BASE_ID = 2000

    private val ghostGroup = SwitchGroup(this, GhostItem.GHOST_GROUP, R.string.GhostMode, linkAlias = "ghostMode").apply {
        add(GhostItem.GHOST_READ_MESSAGES, R.string.GhostDontReadMessages, ::ghostMode)
        add(GhostItem.GHOST_HIDE_STORIES, R.string.GhostHideStoryViews, ::ghostHideStoryViews)
        add(GhostItem.GHOST_TYPING, R.string.GhostDontSendTyping, ::ghostDontSendTyping)
        add(GhostItem.GHOST_HIDE_ONLINE, R.string.GhostHideOnline, ::ghostHideOnline)
        add(GhostItem.GHOST_READ_CONTENTS, R.string.GhostDontReadContents, ::ghostDontReadContents)
    }

    override fun getTitle(): String = getString(R.string.GhostMode)

    private fun resolveDialogName(rawId: String): String {
        val parsed = rawId.toLongOrNull() ?: return rawId
        return when {
            DialogObject.isUserDialog(parsed) -> {
                val user = messagesController.getUser(parsed)
                if (user != null) UserObject.getUserName(user) else rawId
            }
            else -> {
                val chat = messagesController.getChat(-parsed) ?: messagesController.getChat(parsed)
                chat?.title ?: rawId
            }
        }
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.GhostMode)))
        ghostGroup.fill(items)
        items.add(uCheck(GhostItem.MARK_READ_AFTER_ACTION, getString(R.string.MarkReadAfterAction), markReadAfterAction, linkAlias = "markReadAfterAction"))
        items.add(UItem.asShadow(getString(R.string.MarkReadAfterActionInfo)))

        items.add(uCheck(GhostItem.SHOW_LOCAL_READ_MARK, getString(R.string.GhostReadMark), showLocalReadMark, linkAlias = "showLocalReadMark"))
        items.add(UItem.asShadow(getString(R.string.GhostReadMarkInfo)))

        items.add(UItem.asHeader(getString(R.string.GhostApplyIn)))
        items.add(uCheck(GhostItem.GHOST_PRIVATE_CHATS, getString(R.string.GhostPrivateChats), ghostReadPrivateChats, linkAlias = "ghostReadPrivateChats"))
        items.add(uCheck(GhostItem.GHOST_GROUPS, getString(R.string.GhostGroups), ghostReadGroups, linkAlias = "ghostReadGroups"))
        items.add(uCheck(GhostItem.GHOST_CHANNELS, getString(R.string.GhostChannels), ghostReadChannels, linkAlias = "ghostReadChannels"))
        items.add(uCheck(GhostItem.GHOST_BOTS, getString(R.string.GhostBots), ghostReadBots, linkAlias = "ghostReadBots"))
        items.add(UItem.asShadow(null))

        items.add(UItem.asHeader(getString(R.string.GhostAlwaysRead)))
        items.add(UItem.asButton(GhostItem.ADD_ALWAYS_READ.id, R.drawable.msg_add, getString(R.string.GhostAddException)))
        val alwaysList = getGhostAlwaysReadDialogs()
        if (alwaysList.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.GhostExceptionsEmpty)))
        } else {
            alwaysList.forEachIndexed { idx, rawId ->
                items.add(UItem.asButton(ALWAYS_READ_BASE_ID + idx, R.drawable.msg_delete, "${resolveDialogName(rawId)} ($rawId)"))
            }
            items.add(UItem.asShadow(null))
        }

        items.add(UItem.asHeader(getString(R.string.GhostNeverRead)))
        items.add(UItem.asButton(GhostItem.ADD_NEVER_READ.id, R.drawable.msg_add, getString(R.string.GhostAddException)))
        val neverList = getGhostNeverReadDialogs()
        if (neverList.isEmpty()) {
            items.add(UItem.asShadow(getString(R.string.GhostExceptionsEmpty)))
        } else {
            neverList.forEachIndexed { idx, rawId ->
                items.add(UItem.asButton(NEVER_READ_BASE_ID + idx, R.drawable.msg_delete, "${resolveDialogName(rawId)} ($rawId)"))
            }
            items.add(UItem.asShadow(null))
        }

        items.add(uCheck(GhostItem.USE_SCHEDULED, getString(R.string.UseScheduledMessages), useScheduledMessages, linkAlias = "useScheduledMessages"))
        items.add(UItem.asShadow(getString(R.string.UseScheduledMessagesInfo)))

        items.add(uButton(GhostItem.SEND_WITHOUT_SOUND, getString(R.string.AyuSendWithoutSound), value = getSendWithoutSoundValue(), linkAlias = "sendWithoutSound"))
        items.add(UItem.asShadow(getString(R.string.SendWithoutSoundInfo)))

        items.add(uCheck(GhostItem.SUGGEST_GHOST_STORIES, getString(R.string.SuggestGhostForStories), suggestGhostForStories, linkAlias = "suggestGhostForStories"))
        items.add(UItem.asShadow(getString(R.string.SuggestGhostForStoriesInfo)))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id >= NEVER_READ_BASE_ID) {
            val list = getGhostNeverReadDialogs()
            val idx = item.id - NEVER_READ_BASE_ID
            if (idx in list.indices) {
                confirmRemoveException(list[idx])
            }
            return
        }
        if (item.id >= ALWAYS_READ_BASE_ID) {
            val list = getGhostAlwaysReadDialogs()
            val idx = item.id - ALWAYS_READ_BASE_ID
            if (idx in list.indices) {
                confirmRemoveException(list[idx])
            }
            return
        }
        if (item.id <= 0 || item.id > GhostItem.entries.size) return
        when (GhostItem.entries[item.id - 1]) {
            GhostItem.GHOST_GROUP,
            GhostItem.GHOST_READ_MESSAGES,
            GhostItem.GHOST_HIDE_STORIES,
            GhostItem.GHOST_TYPING,
            GhostItem.GHOST_READ_CONTENTS,
            GhostItem.GHOST_HIDE_ONLINE -> ghostGroup.onClick(item)
            GhostItem.MARK_READ_AFTER_ACTION -> toggleBooleanSettingAndRefresh(item) { markReadAfterAction = it }
            GhostItem.SHOW_LOCAL_READ_MARK -> toggleBooleanSettingAndRefresh(item) { showLocalReadMark = it }
            GhostItem.GHOST_PRIVATE_CHATS -> toggleBooleanSettingAndRefresh(item) { ghostReadPrivateChats = it }
            GhostItem.GHOST_GROUPS -> toggleBooleanSettingAndRefresh(item) { ghostReadGroups = it }
            GhostItem.GHOST_CHANNELS -> toggleBooleanSettingAndRefresh(item) { ghostReadChannels = it }
            GhostItem.GHOST_BOTS -> toggleBooleanSettingAndRefresh(item) { ghostReadBots = it }
            GhostItem.ADD_ALWAYS_READ -> showAddExceptionPicker(1)
            GhostItem.ADD_NEVER_READ -> showAddExceptionPicker(2)
            GhostItem.USE_SCHEDULED -> toggleBooleanSettingAndRefresh(item) { useScheduledMessages = it }
            GhostItem.SEND_WITHOUT_SOUND -> showSendWithoutSoundOptions(view)
            GhostItem.SUGGEST_GHOST_STORIES -> toggleBooleanSettingAndRefresh(item) { suggestGhostForStories = it }
        }
    }

    private fun confirmRemoveException(rawId: String) {
        val ctx = context ?: return
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.GhostMode))
            .setMessage("${resolveDialogName(rawId)} ($rawId) → ${getString(R.string.GhostRuleDefault)}?")
            .setPositiveButton(getString(R.string.Delete)) { _, _ ->
                setGhostDialogRuleRaw(rawId, 0)
                listView.adapter?.update(true)
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .show()
    }

    private fun showAddExceptionPicker(rule: Int) {
        val ctx = context ?: return
        val recent = messagesController.allDialogs
            .filter { it.id != 0L }
            .take(15)
        val labels = ArrayList<CharSequence>()
        val ids = ArrayList<Long>()
        for (d in recent) {
            val name = resolveDialogName(d.id.toString())
            val tag = when {
                DialogObject.isUserDialog(d.id) -> {
                    val u = messagesController.getUser(d.id)
                    if (u != null && u.bot) "bot" else "DM"
                }
                else -> {
                    val c = messagesController.getChat(-d.id)
                    if (c != null && ChatObject.isChannel(c) && !c.megagroup) "ch" else "grp"
                }
            }
            labels.add("$name [$tag]")
            ids.add(d.id)
        }
        labels.add("Ввести ID вручную...")
        AlertDialog.Builder(ctx)
            .setTitle(getString(if (rule == 1) R.string.GhostAlwaysRead else R.string.GhostNeverRead))
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < ids.size) {
                    setGhostDialogRuleRaw(ids[which].toString(), rule)
                    listView.adapter?.update(true)
                } else {
                    showManualIdDialog(rule)
                }
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .show()
    }

    private fun showManualIdDialog(rule: Int) {
        val ctx = context ?: return
        val edit = EditText(ctx).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            hint = "-1001234567890"
        }
        val wrap = FrameLayout(ctx).apply {
            val pad = AndroidUtilities.dp(20f)
            setPadding(pad, AndroidUtilities.dp(8f), pad, 0)
            addView(edit)
        }
        AlertDialog.Builder(ctx)
            .setTitle(getString(R.string.GhostAddException))
            .setView(wrap)
            .setPositiveButton(getString(R.string.OK)) { _, _ ->
                val raw = edit.text?.toString()?.trim().orEmpty()
                if (raw.isNotEmpty()) {
                    setGhostDialogRuleRaw(raw, rule)
                    listView.adapter?.update(true)
                }
            }
            .setNegativeButton(getString(R.string.Cancel), null)
            .show()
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
