package com.exteragram.messenger.preferences

import android.view.View
import com.exteragram.messenger.disableAds
import com.exteragram.messenger.ghostStatusInDialogs
import com.exteragram.messenger.localPremium
import com.exteragram.messenger.showDeletedMark
import com.exteragram.messenger.translucentDeletedMessages
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList
import com.exteragram.messenger.deletedMarkColor
import org.telegram.ui.Components.ItemOptions

class CustomizationPreferencesActivity : BasePreferencesActivity() {

    enum class CustomItem {
        TRANSLUCENT_DELETED,
        SHOW_DELETED_MARK,
        DELETED_MARK_COLOR,
        LOCAL_PREMIUM,
        DISABLE_ADS,
        GHOST_STATUS_IN_DIALOGS;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.AyuCustomization)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.AyuCustomization)))
        items.add(uCheck(CustomItem.TRANSLUCENT_DELETED, getString(R.string.TranslucentDeletedMessages), translucentDeletedMessages, linkAlias = "translucentDeleted"))
        items.add(uCheck(CustomItem.SHOW_DELETED_MARK, getString(R.string.ShowDeletedMark), showDeletedMark, linkAlias = "showDeletedMark"))
           items.add(uButton(CustomItem.DELETED_MARK_COLOR, getString(R.string.DeletedMarkColor), value = getDeletedMarkColorName(), linkAlias = "deletedMarkColor"))
     items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.AyuUsefulFeatures)))
        items.add(uCheck(CustomItem.LOCAL_PREMIUM, getString(R.string.LocalPremium), localPremium, linkAlias = "localPremium"))
        items.add(uCheck(CustomItem.DISABLE_ADS, getString(R.string.DisableAds), disableAds, linkAlias = "disableAds"))
        items.add(uCheck(CustomItem.GHOST_STATUS_IN_DIALOGS, getString(R.string.GhostStatusInDialogs), ghostStatusInDialogs, linkAlias = "ghostStatusInDialogs"))
        items.add(UItem.asShadow(getString(R.string.GhostStatusInDialogsInfo)))
     }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > CustomItem.entries.size) return
        when (CustomItem.entries[item.id - 1]) {
            CustomItem.TRANSLUCENT_DELETED -> toggleBooleanSettingAndRefresh(item) { translucentDeletedMessages = it }
            CustomItem.SHOW_DELETED_MARK -> toggleBooleanSettingAndRefresh(item) { showDeletedMark = it }
            CustomItem.DELETED_MARK_COLOR -> showDeletedMarkColorOptions(view)
            CustomItem.LOCAL_PREMIUM -> toggleBooleanSettingAndRefresh(item) { localPremium = it }
            CustomItem.DISABLE_ADS -> toggleBooleanSettingAndRefresh(item) { disableAds = it }
            CustomItem.GHOST_STATUS_IN_DIALOGS -> toggleBooleanSettingAndRefresh(item) { ghostStatusInDialogs = it }
        }
    }

    private fun getDeletedMarkColorName(): String = when (deletedMarkColor) {
        1 -> getString(R.string.AyuColorRed)
        2 -> getString(R.string.AyuColorOrange)
        3 -> getString(R.string.AyuColorPink)
        4 -> getString(R.string.AyuColorPurple)
        5 -> getString(R.string.AyuColorBlue)
        else -> getString(R.string.AyuColorDefault)
    }

    private fun showDeletedMarkColorOptions(view: View) {
        ItemOptions.makeOptions(this, view).apply {
            val colors = listOf(
                0 to R.string.AyuColorDefault,
                1 to R.string.AyuColorRed,
                2 to R.string.AyuColorOrange,
                3 to R.string.AyuColorPink,
                4 to R.string.AyuColorPurple,
                5 to R.string.AyuColorBlue
            )
            for ((code, strRes) in colors) {
                add(0, getString(strRes)) {
                    deletedMarkColor = code
                    listView.adapter?.update(true)
                }
            }
            setScrimViewBackground(listView.getClipBackground(view))
            setDismissOnMoveOutside(true)
            show()
        }
    }
}
