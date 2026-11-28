package com.youssef.fluid

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.youssef.fluid.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: Prefs
    private lateinit var repository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView)
            .hide(WindowInsetsCompat.Type.systemBars())

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        applyScale()
        setContentView(binding.root)

        prefs = (application as FluidApp).prefs
        repository = (application as FluidApp).repository

        showGeneral()
        focusFirstRow()
    }

    override fun onResume() {
        super.onResume()
        showGeneral()
        focusFirstRow()
    }

    private fun applyScale() {
        binding.settingsTitle.sizePx(60)
        binding.settingsTitle.setTypeface(
            ResourcesCompat.getFont(this, R.font.manrope_bold)
        )
        val side = ((resources.displayMetrics.widthPixels - px(1260)) / 2).coerceAtLeast(0)
        binding.settingsTitle.setPadding(side + px(30), px(56), px(100), px(24))
        binding.settingsContent.setPadding(side, 0, side, px(20))
    }

    // ---------------------------------------------------------------- General

    private fun showGeneral() {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, px(8), 0, px(24))
        }
        scroll.addView(column)

        addAppsPerRowRow(column)
        addClockRow(column)
        addHomeFixRow(column)
        addBackgroundActivitiesRow(column)
        addHideAppsRow(column)
        addAdbRow(column)

        setContent(scroll)
    }

    private fun addAppsPerRowRow(parent: LinearLayout) {
        val value = DigitValueView(this, prefs.appsPerRow)
        addRow(
            parent,
            getString(R.string.apps_per_row),
            getString(R.string.apps_per_row_sub),
            value
        ) {
            showAppsPerRowPopup(value)
        }
    }

    private fun addClockRow(parent: LinearLayout) {
        val toggle = RectSwitchView(this).apply {
            setChecked(prefs.clock24, animate = false)
        }
        addRow(
            parent,
            getString(R.string.clock),
            if (prefs.clock24) getString(R.string.clock_sub) else getString(R.string.clock_sub_12),
            toggle
        ) {
            prefs.clock24 = !prefs.clock24
            showGeneral()
            focusFirstRow()
        }
    }

    private fun addHomeFixRow(parent: LinearLayout) {
        val toggle = RectSwitchView(this).apply {
            setChecked(BoostManager.isHomeFixEnabled(this@SettingsActivity), animate = false)
        }
        addRow(
            parent,
            getString(R.string.home_button_fix),
            getString(R.string.home_button_fix_sub),
            toggle
        ) {
            prefs.homeFixWanted = !BoostManager.isHomeFixEnabled(this)
            showHomeFixDialog()
        }
    }

    private fun addBackgroundActivitiesRow(parent: LinearLayout) {
        val toggle = RectSwitchView(this).apply {
            setChecked(prefs.boostEnabled && BoostManager.isBoostActive(this@SettingsActivity), animate = false)
        }
        addRow(
            parent,
            getString(R.string.background_activities),
            getString(R.string.background_activities_sub),
            toggle
        ) {
            val enable = !toggle.isOn()
            if (enable && !BoostManager.canWriteSecureSettings(this)) {
                showAdbDialog()
                return@addRow
            }
            if (BoostManager.setBoost(this, enable)) {
                prefs.boostEnabled = enable
                toggle.setChecked(enable)
            } else {
                showAdbDialog()
            }
        }
    }

    private fun addHideAppsRow(parent: LinearLayout) {
        addRow(
            parent,
            getString(R.string.hide_apps),
            getString(R.string.hide_apps_sub),
            null
        ) {
            showHideAppsDialog()
        }
    }

    private fun addAdbRow(parent: LinearLayout) {
        val ok = BoostManager.canWriteSecureSettings(this)
        val status = TextView(this).apply {
            text = getString(if (ok) R.string.granted else R.string.not_granted)
            sizePx(45)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(if (ok) R.color.green else R.color.red))
            gravity = Gravity.END
        }
        addRow(
            parent,
            getString(R.string.adb_access),
            getString(R.string.adb_access_sub),
            status
        ) {
            showAdbDialog()
        }
    }

    private fun addRow(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        control: View?,
        onClick: (() -> Unit)? = null
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isFocusable = true
            isFocusableInTouchMode = true
            isClickable = onClick != null
            background = ContextCompat.getDrawable(this@SettingsActivity, R.drawable.bg_row_selector)
            setPadding(px(30), 0, px(60), 0)
        }
        row.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, px(140)
        ).apply { bottomMargin = px(8) }

        val textColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        textColumn.addView(TextView(this).apply {
            text = title
            sizePx(45)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(R.color.white))
        })
        textColumn.addView(TextView(this).apply {
            text = subtitle
            sizePx(35)
            setTextColor(getColor(R.color.muted))
        })
        row.addView(
            textColumn,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )

        if (control != null) {
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.marginStart = px(24)
            row.addView(control, lp)
            when (control) {
                is RectSwitchView -> {
                    lp.width = px(110)
                    lp.height = px(56)
                }
                is DigitValueView -> {
                    lp.width = px(90)
                    lp.height = px(64)
                }
            }
        }

        if (onClick != null) row.setOnClickListener { onClick() }
        parent.addView(row)
    }

    private fun focusFirstRow() {
        binding.settingsContent.post {
            val scroll = binding.settingsContent.getChildAt(0) as? ScrollView ?: return@post
            val column = scroll.getChildAt(0) as? LinearLayout ?: return@post
            column.getChildAt(0)?.requestFocus()
        }
    }

    // ------------------------------------------------------- Apps per row popup

    private fun showAppsPerRowPopup(anchor: View) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@SettingsActivity, R.drawable.bg_popup)
            setPadding(px(24), px(8), px(24), px(8))
        }
        val popup = PopupWindow(
            content,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            isFocusable = true
            elevation = px(24).toFloat()
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        var selectedItem: TextView? = null
        for (count in 3..6) {
            val selected = count == prefs.appsPerRow
            val item = TextView(this).apply {
                text = count.toString()
                sizePx(45)
                gravity = Gravity.CENTER
                setTextColor(getColor(if (selected) R.color.white else R.color.muted))
                background = ContextCompat.getDrawable(
                    this@SettingsActivity, R.drawable.bg_dropdown_item
                )
                isFocusable = true
                isFocusableInTouchMode = true
                setOnClickListener {
                    prefs.appsPerRow = count
                    popup.dismiss()
                    showGeneral()
                    focusFirstRow()
                }
            }
            content.addView(item, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, px(64)
            ))
            if (selected) selectedItem = item
        }
        popup.showAsDropDown(anchor, 0, px(10))
        selectedItem?.post { selectedItem?.requestFocus() }
    }

    // ------------------------------------------------------------- Hide apps

    private fun showHideAppsDialog() {
        val dialog = Dialog(this)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@SettingsActivity, R.drawable.bg_popup)
            setPadding(px(24), px(20), px(24), px(20))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(px(28), 0, 0, 0)
        }
        header.addView(TextView(this).apply {
            text = getString(R.string.hide_apps)
            sizePx(45)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(R.color.white))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        panel.addView(header, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = px(16) })

        val recycler = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@SettingsActivity)
            clipToPadding = false
            itemAnimator = null
        }
        val adapter = AppsSettingsAdapter(
            isHidden = { repository.isHidden(it) },
            onToggle = { app, visible -> repository.setHidden(app.packageName, !visible) }
        )
        adapter.apps = repository.userApps()
        recycler.adapter = adapter
        recycler.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: android.graphics.Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                outRect.bottom = px(8)
            }
        })
        panel.addView(
            recycler,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        dialog.setContentView(
            panel,
            ViewGroup.LayoutParams(px(1200), px(800))
        )
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setDimAmount(0.72f)
        dialog.show()
        recycler.post {
            recycler.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
        }
    }

    private fun setContent(view: View) {
        binding.settingsContent.removeAllViews()
        binding.settingsContent.addView(
            view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
    }

    // ------------------------------------------------------------------- dialogs

    private fun showAdbDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.adb_dialog_title)
            .setMessage(R.string.adb_dialog_body)
            .setPositiveButton(R.string.copy) { _, _ ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(
                    ClipData.newPlainText(
                        "ADB command",
                        "adb shell pm grant com.youssef.fluid android.permission.WRITE_SECURE_SETTINGS"
                    )
                )
                Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun showHomeFixDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.home_fix_dialog_title)
            .setMessage(R.string.home_fix_dialog_body)
            .setPositiveButton(R.string.open_settings) { _, _ ->
                BoostManager.openAccessibilitySettings(this)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun px(value: Int): Int =
        (value * resources.displayMetrics.heightPixels / 1080f).toInt()
}
