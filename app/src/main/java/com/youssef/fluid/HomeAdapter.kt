package com.youssef.fluid

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class HomeAdapter(
    private val onClick: (AppInfo) -> Unit,
    private val onMenu: (AppInfo) -> Unit
) : RecyclerView.Adapter<HomeAdapter.Holder>() {

    private var _apps: List<AppInfo> = emptyList()
    var apps: List<AppInfo>
        get() = _apps
        set(value) {
            _apps = value
            notifyDataSetChanged()
        }

    fun moveItem(from: Int, to: Int) {
        if (from == to || from !in _apps.indices || to !in _apps.indices) return
        val list = _apps.toMutableList()
        val item = list.removeAt(from)
        list.add(to, item)
        _apps = list
        notifyItemMoved(from, to)
    }

    var tileSizePx: Int = 0
    var gridMode: Boolean = false
    var cellWidthPx: Int = 0
    var cellHeightPx: Int = 0
    var gridIconSizePx: Int = 0
    var reorderMode: Boolean = false

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long = apps[position].packageName.hashCode().toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(AppTileView(parent.context))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = apps[position]
        if (gridMode && cellWidthPx > 0) {
            holder.tile.setCellSize(cellWidthPx, cellHeightPx, gridIconSizePx)
        } else if (tileSizePx > 0) {
            holder.tile.setTileSize(tileSizePx)
        }
        holder.tile.setReorderMode(reorderMode)
        holder.tile.bind(app, { onClick(app) }, { onMenu(app) })
    }

    override fun getItemCount(): Int = apps.size

    class Holder(val tile: AppTileView) : RecyclerView.ViewHolder(tile)
}
