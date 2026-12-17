package com.inator.calculator.adapters

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.inator.calculator.R
import com.inator.calculator.databinding.ItemHistoryBinding
import com.inator.calculator.databinding.ItemSectionBinding
import com.inator.calculator.helper.SwipeItemTouchHelper
import com.inator.calculator.model.History
import com.inator.calculator.util.NumberDisplay
import com.inator.calculator.util.displayPrecision
import com.inator.calculator.util.toSpanned
import com.inator.calculator.viewmodel.HistoryViewModel

class HistoryAdapter(
    private val context: Context,
    historyItems: ArrayList<History>,
    private val listener: HistoryItemClickListener,
    private val viewModel: HistoryViewModel
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(),
    SwipeItemTouchHelper.SwipeHelperAdapter {

    private val VIEW_CONTENT = 1
    private val VIEW_SECTION = 0

    // Enthält Datums-Kopfzeilen (isHeader) als eigene Zeilen vor den Einträgen eines Tages.
    private var swippableHistoryItems: ArrayList<SwippableHistoryItem> = withHeaders(historyItems)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val pendingRemovalCallbacks = mutableMapOf<Int, Runnable>()
    private val removalDelayMillis = 5_000L

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val vh: RecyclerView.ViewHolder = if (viewType == VIEW_CONTENT) {
            ContentViewHolder(
                ItemHistoryBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
            )
        } else {
            SectionViewHolder(
                ItemSectionBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
            )
        }
        return vh

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val history = swippableHistoryItems[position].history

        if (holder is ContentViewHolder) {
            holder.binding.run {
                dateHeader.isVisible = false
                expression.text = history.expr
                answer.text = history.answer.toBigDecimalOrNull()
                    ?.let { NumberDisplay.format(it, displayPrecision(context)).toSpanned() }
                    ?: history.answer
                viewMain.visibility =
                    if (swippableHistoryItems[position].swiped) View.GONE else View.VISIBLE

            }
        } else {
            (holder as SectionViewHolder).binding.run {
                titleSection.text = history.date
            }
        }


    }

    override fun getItemCount(): Int {
        return swippableHistoryItems.size
    }

    override fun getItemViewType(position: Int): Int {
        return if (swippableHistoryItems[position].isHeader) VIEW_SECTION else VIEW_CONTENT
    }


    fun updateList(list: List<History>) {
        // Keep pending removals visible while Room emits updates for new history entries.
        val swipedIds = swippableHistoryItems
            .filter { it.swiped && !it.isHeader }
            .mapTo(HashSet()) { it.history.eid }
        swippableHistoryItems.clear()
        swippableHistoryItems.addAll(withHeaders(list))
        swippableHistoryItems.forEach { if (!it.isHeader) it.swiped = it.history.eid in swipedIds }
        val existingIds = list.mapTo(HashSet()) { it.eid }
        pendingRemovalCallbacks.keys.toList().filterNot { it in existingIds }.forEach(::cancelPendingRemoval)
        notifyDataSetChanged()
    }

    private fun schedulePendingRemoval(id: Int) {
        cancelPendingRemoval(id)
        val callback = Runnable { deleteItemById(id) }
        pendingRemovalCallbacks[id] = callback
        mainHandler.postDelayed(callback, removalDelayMillis)
    }

    private fun cancelPendingRemoval(id: Int) {
        pendingRemovalCallbacks.remove(id)?.let(mainHandler::removeCallbacks)
    }

    private fun deleteItemById(id: Int) {
        val position = swippableHistoryItems.indexOfFirst { !it.isHeader && it.history.eid == id }
        cancelPendingRemoval(id)
        if (position == -1) return
        swippableHistoryItems.removeAt(position)
        viewModel.deleteHistoryById(id)
        notifyItemRemoved(position)
        // Kopfzeile ohne verbleibende Einträge des Tages ebenfalls entfernen.
        val headerPos = position - 1
        val nextIsEntry = position < swippableHistoryItems.size && !swippableHistoryItems[position].isHeader
        if (headerPos >= 0 && swippableHistoryItems[headerPos].isHeader && !nextIsEntry) {
            swippableHistoryItems.removeAt(headerPos)
            notifyItemRemoved(headerPos)
        }
    }

    fun commitPendingRemovals() {
        val pendingIds = swippableHistoryItems
            .filter { it.swiped && !it.isHeader }
            .map { it.history.eid }
        pendingIds.forEach(::deleteItemById)
    }

    inner class ContentViewHolder(val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root),
        View.OnClickListener, SwipeItemTouchHelper.TouchViewHolder {

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition
            if (position == RecyclerView.NO_POSITION) return

            if (v == binding.viewUndoSwipe.buttonUndo) {
                val id = swippableHistoryItems[position].history.eid
                cancelPendingRemoval(id)
                swippableHistoryItems[position].swiped = false
                notifyItemChanged(position)
            } else {
                listener.onItemClicked(swippableHistoryItems[position].history)
            }
        }

        init {
            binding.run {
                root.setOnClickListener(this@ContentViewHolder)
                answer.setOnClickListener(this@ContentViewHolder)
                expression.setOnClickListener(this@ContentViewHolder)
                viewUndoSwipe.buttonUndo.setOnClickListener(this@ContentViewHolder)
            }
        }

        override fun onItemSelected() {
            itemView.setBackgroundColor(MaterialColors.getColor(itemView, R.attr.historyHighlightColor))
        }

        override fun onItemClear() {
            itemView.setBackgroundColor(0)
        }
    }


    class SectionViewHolder(val binding: ItemSectionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onItemDismiss(position: Int) {
        if (position !in swippableHistoryItems.indices) return
        if (!swippableHistoryItems[position].isHeader) {
            val item = swippableHistoryItems[position]
            if (item.swiped) return
            item.swiped = true
            schedulePendingRemoval(item.history.eid)
            notifyItemChanged(position)
        }

    }
}


interface HistoryItemClickListener {
    fun onItemClicked(history: History)
}

private fun withHeaders(list: List<History>): ArrayList<SwippableHistoryItem> {
    val rows = ArrayList<SwippableHistoryItem>()
    var lastDate: String? = null
    list.forEach {
        if (rows.isEmpty() || it.date != lastDate) {
            rows.add(SwippableHistoryItem(history = it, isHeader = true))
            lastDate = it.date
        }
        rows.add(SwippableHistoryItem.fromHistory(it))
    }
    return rows
}

data class SwippableHistoryItem(
    val history: History,
    var swiped: Boolean = false,
    val isHeader: Boolean = false
) {
    companion object {
        fun fromHistory(history: History): SwippableHistoryItem {
            return SwippableHistoryItem(
                history = history
            )
        }
    }
}