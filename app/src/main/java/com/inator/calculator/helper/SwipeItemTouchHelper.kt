package com.inator.calculator.helper

import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.inator.calculator.R
import com.inator.calculator.adapters.HistoryAdapter


class SwipeItemTouchHelper(adapter: SwipeHelperAdapter) :
    ItemTouchHelper.SimpleCallback(0, 0) {

    private val mAdapter: SwipeHelperAdapter


    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        return if (viewHolder is HistoryAdapter.ContentViewHolder) {
            val swipeFlags = ItemTouchHelper.START
            makeMovementFlags(0, swipeFlags)
        } else {
            makeMovementFlags(0, 0)
        }

    }

    override fun onMove(
        recyclerView: RecyclerView,
        source: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

    override fun getSwipeDirs(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        if (viewHolder !is HistoryAdapter.ContentViewHolder) return 0
        return super.getSwipeDirs(recyclerView, viewHolder)
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, i: Int) {
        // Ignore holders that are no longer attached to a valid adapter position.
        val position = viewHolder.bindingAdapterPosition
        if (position != RecyclerView.NO_POSITION) {
            mAdapter.onItemDismiss(position)
        }
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
            val itemView: View = viewHolder.itemView
            val background: Drawable = ColorDrawable()
            (background as ColorDrawable).color =
                MaterialColors.getColor(itemView, R.attr.historySwipeColor)
            if (dX > 0) { // swipe right
                background.setBounds(
                    itemView.left,
                    itemView.top,
                    dX.toInt(),
                    itemView.bottom
                )
            } else { // swipe left
                background.setBounds(
                    itemView.right + dX.toInt(),
                    itemView.top,
                    itemView.right,
                    itemView.bottom
                )
            }
            background.draw(c)
            drawDeleteIcon(c, itemView, dX)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }

    // Mülleimer auf der freigelegten Seite, damit die Löschfunktion erkennbar ist.
    private fun drawDeleteIcon(c: Canvas, itemView: View, dX: Float) {
        val icon = ContextCompat.getDrawable(itemView.context, R.drawable.ic_delete_history)
            ?.mutate() ?: return
        icon.setTint(MaterialColors.getColor(itemView, R.attr.historySwipeIconColor))
        val size = (24 * itemView.resources.displayMetrics.density).toInt()
        val margin = (20 * itemView.resources.displayMetrics.density).toInt()
        val top = itemView.top + (itemView.height - size) / 2
        val left = if (dX > 0) itemView.left + margin else itemView.right - margin - size
        val revealed = if (dX > 0) dX else -dX
        if (revealed < margin + size) return
        icon.setBounds(left, top, left + size, top + size)
        icon.draw(c)
    }

    override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
        // We only want the active item to change
        if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
            if (viewHolder is TouchViewHolder) {
                // Let the view holder know that this item is being moved or dragged
                val itemViewHolder: TouchViewHolder? =
                    viewHolder
                itemViewHolder!!.onItemSelected()
            }
        }
        super.onSelectedChanged(viewHolder, actionState)
    }

    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
        super.clearView(recyclerView, viewHolder)
        viewHolder.itemView.alpha = ALPHA_FULL
        if (viewHolder is TouchViewHolder) {
            // Tell the view holder it's time to restore the idle state
            val itemViewHolder: TouchViewHolder =
                viewHolder
            itemViewHolder.onItemClear()
        }
    }

    interface SwipeHelperAdapter {
        fun onItemDismiss(position: Int)
    }

    interface TouchViewHolder {
        fun onItemSelected()
        fun onItemClear()
    }

    companion object {
        const val ALPHA_FULL = 1.0f
    }

    init {
        mAdapter = adapter
    }
}