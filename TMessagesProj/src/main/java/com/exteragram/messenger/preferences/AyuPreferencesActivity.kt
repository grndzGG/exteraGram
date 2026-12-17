package com.exteragram.messenger.preferences

import android.view.View
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class AyuPreferencesActivity : BasePreferencesActivity() {

    enum class AyuCategory {
        GHOST_MODE,
        SPY_MODE,
        FILTERS,
        CUSTOMIZATION;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.AyuFeatures)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.Categories)))
        items.add(uButton(AyuCategory.GHOST_MODE, getString(R.string.GhostMode), R.drawable.msg_secret, linkAlias = "ghostCategory"))
        items.add(uButton(AyuCategory.SPY_MODE, getString(R.string.SpyMode), R.drawable.msg_data, linkAlias = "spyCategory"))
        items.add(uButton(AyuCategory.FILTERS, getString(R.string.AyuFilters), R.drawable.msg_archive, linkAlias = "ayuFilters"))
        items.add(uButton(AyuCategory.CUSTOMIZATION, getString(R.string.AyuCustomization), R.drawable.msg_theme, linkAlias = "ayuCustomization"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > AyuCategory.entries.size) return
        when (AyuCategory.entries[item.id - 1]) {
            AyuCategory.GHOST_MODE -> presentFragment(GhostPreferencesActivity())
            AyuCategory.SPY_MODE -> presentFragment(SpyPreferencesActivity())
            AyuCategory.FILTERS -> presentFragment(FiltersPreferencesActivity())
            AyuCategory.CUSTOMIZATION -> presentFragment(CustomizationPreferencesActivity())
        }
    }
}
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class AyuPreferencesActivity : BasePreferencesActivity() {

    enum class AyuCategory {
        GHOST_MODE,
        SPY_MODE,
        CUSTOMIZATION;

        val id: Int = ordinal + 1
    }

    override fun getTitle(): String = getString(R.string.AyuFeatures)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(getString(R.string.Categories)))
        items.add(uButton(AyuCategory.GHOST_MODE, getString(R.string.GhostMode), R.drawable.msg_secret, linkAlias = "ghostCategory"))
        items.add(uButton(AyuCategory.SPY_MODE, getString(R.string.SpyMode), R.drawable.msg_data, linkAlias = "spyCategory"))
        items.add(uButton(AyuCategory.CUSTOMIZATION, getString(R.string.AyuCustomization), R.drawable.msg_theme, linkAlias = "ayuCustomization"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > AyuCategory.entries.size) return
        when (AyuCategory.entries[item.id - 1]) {
            AyuCategory.GHOST_MODE -> presentFragment(GhostPreferencesActivity())
            AyuCategory.SPY_MODE -> presentFragment(SpyPreferencesActivity())
            AyuCategory.CUSTOMIZATION -> presentFragment(CustomizationPreferencesActivity())
        }
    }
}
