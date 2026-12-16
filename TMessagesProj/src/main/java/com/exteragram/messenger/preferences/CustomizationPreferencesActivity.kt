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

class CustomizationPreferencesActivity : BasePreferencesActivity() {

    enum class CustomItem {
        TRANSLUCENT_DELETED,
        SHOW_DELETED_MARK,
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
            CustomItem.LOCAL_PREMIUM -> toggleBooleanSettingAndRefresh(item) { localPremium = it }
            CustomItem.DISABLE_ADS -> toggleBooleanSettingAndRefresh(item) { disableAds = it }
            CustomItem.GHOST_STATUS_IN_DIALOGS -> toggleBooleanSettingAndRefresh(item) { ghostStatusInDialogs = it }
        }
    }
}
