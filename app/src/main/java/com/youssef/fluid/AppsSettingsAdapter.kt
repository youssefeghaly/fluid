package com.youssef.fluid

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AppsSettingsAdapter(
    private val isHidden: (String) -> Boolean,
    private val onToggle: (AppInfo, Boolean) -> Unit
) : RecyclerView.Adapter<AppsSettingsAdapter.Holder>() {

    var apps: List<AppInfo> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val context = parent.context
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isFocusable = true
            isFocusableInTouchMode = true
            isClickable = true
            background = ContextCompat.getDrawable(context, R.drawable.bg_row_selector)
            setPadding(context.px(28), 0, context.px(60), 0)
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT, context.px(130)
            )
        }
        val icon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(context.px(52), context.px(52))
            importantForAccessibility = ImageView.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val name = TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { marginStart = context.px(24) }
            sizePx(45)
            setTextColor(context.getColor(R.color.white))
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        val toggle = RectSwitchView(context)
        row.addView(icon)
        row.addView(name)
        row.addView(toggle, LinearLayout.LayoutParams(context.px(110), context.px(56)))
        return Holder(row, icon, name, toggle)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = apps[position]
        val context = holder.itemView.context
        holder.icon.setImageDrawable(app.icon)
        holder.name.text = app.label
        holder.toggle.setChecked(!isHidden(app.packageName), animate = false)
        holder.itemView.contentDescription = app.label
        holder.itemView.setOnClickListener {
            holder.toggle.toggle()
            onToggle(app, holder.toggle.isOn())
        }
    }

    override fun getItemCount(): Int = apps.size

    class Holder(
        itemView: LinearLayout,
        val icon: ImageView,
        val name: TextView,
        val toggle: RectSwitchView
    ) : RecyclerView.ViewHolder(itemView)
}
