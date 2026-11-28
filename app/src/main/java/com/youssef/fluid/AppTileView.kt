package com.youssef.fluid

import android.content.Context
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class AppTileView(context: Context) : FrameLayout(context) {

    private var longPressRunnable: Runnable? = null
    private var longPressFired = false
    private var reorderMode = false

    private val redContour: Drawable by lazy {
        val layers = arrayOf(
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = context.px(48).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(context.px(14), 0x40FF3B30)
            },
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = context.px(43).toFloat()
                setColor(Color.TRANSPARENT)
                setStroke(context.px(6), 0xFFFF3B30.toInt())
            }
        )
        LayerDrawable(layers).apply {
            setLayerInset(0, context.px(6), context.px(6), context.px(6), context.px(6))
            setLayerInset(1, context.px(16), context.px(16), context.px(16), context.px(16))
        }
    }

    private val iconView = ImageView(context).apply {
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(
                    0, 0, view.width, view.height,
                    context.px(40).toFloat()
                )
            }
        }
    }

    init {
        layoutParams = RecyclerView.LayoutParams(context.px(240), context.px(240))
        isFocusable = true
        isFocusableInTouchMode = true
        descendantFocusability = FOCUS_BLOCK_DESCENDANTS
        setPadding(context.px(20), context.px(20), context.px(20), context.px(20))
        addView(iconView, LayoutParams(context.px(200), context.px(200), Gravity.CENTER))
        setOnFocusChangeListener { _, hasFocus ->
            background = if (hasFocus) redContour else null
            iconView.scaleX = 1f
            iconView.scaleY = 1f
            elevation = 0f
        }
    }

    fun setReorderMode(enabled: Boolean) {
        reorderMode = enabled
        if (enabled) {
            longPressRunnable?.let { removeCallbacks(it) }
            longPressRunnable = null
            longPressFired = false
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (reorderMode &&
            (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
        ) {
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            if (event.isLongPress || event.repeatCount > 0) {
                if (!longPressFired) {
                    longPressFired = true
                    performLongClick()
                }
                return true
            }
            if (event.repeatCount == 0) {
                longPressFired = false
                val action = Runnable {
                    longPressFired = true
                    performLongClick()
                }
                longPressRunnable = action
                postDelayed(action, 650)
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (reorderMode &&
            (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)
        ) {
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            longPressRunnable?.let { removeCallbacks(it) }
            longPressRunnable = null
            if (!longPressFired) performClick()
            longPressFired = false
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    fun setTileSize(sizePx: Int) {
        layoutParams = RecyclerView.LayoutParams(sizePx, sizePx)
        val pad = (sizePx * 0.09f).toInt()
        setPadding(pad, pad, pad, pad)
        iconView.layoutParams = LayoutParams(sizePx - pad * 2, sizePx - pad * 2, Gravity.CENTER)
    }

    fun setCellSize(widthPx: Int, heightPx: Int, iconSizePx: Int) {
        layoutParams = RecyclerView.LayoutParams(widthPx, heightPx)
        val padX = ((widthPx - iconSizePx) / 2).coerceAtLeast(0)
        val padY = ((heightPx - iconSizePx) / 2).coerceAtLeast(0)
        setPadding(padX, padY, padX, padY)
        iconView.layoutParams = LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER)
    }

    fun bind(app: AppInfo, onClick: () -> Unit, onMenu: () -> Unit) {
        iconView.setImageDrawable(app.icon)
        contentDescription = app.label
        tag = app.packageName
        setOnClickListener { onClick() }
        setOnLongClickListener {
            onMenu()
            true
        }
        setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN &&
                (keyCode == KeyEvent.KEYCODE_MENU)
            ) {
                onMenu()
                true
            } else {
                false
            }
        }
    }

}
