package com.exteragram.messenger.preferences

import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import com.exteragram.messenger.addMessageFilter
import com.exteragram.messenger.clearMessageFilters
import com.exteragram.messenger.enableMessageFilters
import com.exteragram.messenger.getMessageFilters
import com.exteragram.messenger.removeMessageFilter
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class FiltersPreferencesActivity : BasePreferencesActivity() {

    enum class FilterItem {
        ENABLE_FILTERS,
        ADD_FILTER,
        CLEAR_FILTERS,
        FILTER_ROW_START;

        val id: Int = ordinal + 1
    }

    private var currentFilters: List<String> = emptyList()

    override fun getTitle(): String = getString(R.string.AyuFilters)

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        currentFilters = getMessageFilters()
        items.add(uCheck(FilterItem.ENABLE_FILTERS, getString(R.string.EnableFilters), enableMessageFilters, linkAlias = "enableFilters"))
        items.add(UItem.asShadow(getString(R.string.EnableFiltersInfo)))

        items.add(uButton(FilterItem.ADD_FILTER, getString(R.string.AddFilter), R.drawable.msg_add, linkAlias = "addFilter"))
        currentFilters.forEachIndexed { index, pattern ->
            items.add(uButton(FilterItem.FILTER_ROW_START.id + index, pattern, R.drawable.msg_delete))
        }
        if (currentFilters.isNotEmpty()) {
            items.add(uButton(FilterItem.CLEAR_FILTERS, getString(R.string.ClearFilters), R.drawable.msg_clearcache, red = true))
        }
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val id = item.id
        if (id >= FilterItem.FILTER_ROW_START.id) {
            val idx = id - FilterItem.FILTER_ROW_START.id
            if (idx in currentFilters.indices) {
                removeMessageFilter(currentFilters[idx])
                listView.adapter?.update(true)
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_delete, getString(R.string.FilterRemoved)).show()
            }
            return
        }
        if (id <= 0 || id >= FilterItem.FILTER_ROW_START.id) return
        when (FilterItem.entries[id - 1]) {
            FilterItem.ENABLE_FILTERS -> toggleBooleanSettingAndRefresh(item) { enableMessageFilters = it }
            FilterItem.ADD_FILTER -> showAddFilterDialog()
            FilterItem.CLEAR_FILTERS -> {
                val ctx = parentActivity ?: return
                AlertDialog.Builder(ctx).apply {
                    setTitle(getString(R.string.ClearFilters))
                    setMessage(getString(R.string.AreYouSure))
                    setPositiveButton(getString(R.string.Clear)) { _, _ ->
                        clearMessageFilters()
                listView.adapter?.update(true)
                    }
                setNegativeButton(getString(R.string.Cancel), null)
                }.create().also { showDialog(it) }
            }
            else -> {}
        }
    }

    private fun showAddFilterDialog() {
        val context = parentActivity ?: return
        val editText = EditText(context).apply {
            hint = getString(R.string.AddFilterHint)
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack))
            setHintTextColor(Theme.getColor(Theme.key_dialogTextHint))
            setSingleLine(true)
        }
        val container = FrameLayout(context).apply {
            val pad = AndroidUtilities.dp(24f)
            setPadding(pad, AndroidUtilities.dp(8f), pad, 0)
            addView(editText)
        }
        AlertDialog.Builder(context).apply {
            setTitle(getString(R.string.AddFilter))
            setView(container)
            setPositiveButton(getString(R.string.OK)) { _, _ ->
                val text = editText.text?.toString() ?: ""
                if (text.isNotBlank()) {
                    addMessageFilter(text)
                    listView.adapter?.update(true)
                }
            }
            setNegativeButton(getString(R.string.Cancel), null)
        }.create().also { showDialog(it) }
    }
}
