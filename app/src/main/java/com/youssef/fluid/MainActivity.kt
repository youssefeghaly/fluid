package com.youssef.fluid

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.provider.Settings
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.youssef.fluid.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs
    private lateinit var repository: AppRepository

    private lateinit var adapter: HomeAdapter
    private lateinit var spacing: SpacingDecoration

    private var sidePanel: View? = null
    private var sidePanelDim: View? = null
    private val panelOptions = mutableListOf<TextView>()
    private var reorderPackage: String? = null
    private var reorderOriginalOrder: List<String> = emptyList()
    private var reorderSavePending = false

    private val clockHandler = Handler(Looper.getMainLooper())
    private val clockTick = object : Runnable {
        override fun run() {
            updateClock()
            clockHandler.postDelayed(this, 1000)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView)
            .hide(WindowInsetsCompat.Type.systemBars())

        binding = ActivityMainBinding.inflate(layoutInflater)
        applyScale()
        setContentView(binding.root)

        prefs = (application as FluidApp).prefs
        repository = (application as FluidApp).repository

        adapter = HomeAdapter(
            onClick = { repository.launch(it) },
            onMenu = { showAppMenu(it) }
        )
        spacing = SpacingDecoration(px(20), px(20))
        binding.appList.layoutManager = GridLayoutManager(this, prefs.appsPerRow)
        binding.appList.adapter = adapter
        binding.appList.addItemDecoration(spacing)
        binding.appList.itemAnimator = DefaultItemAnimator().apply {
            moveDuration = 160
            addDuration = 120
            removeDuration = 120
        }

        binding.wifiButton.setOnClickListener { BoostManager.openWifiSettings(this) }
        binding.settingsButton.setOnClickListener {
            showSettingsMenu()
        }

        updateClock()
        renderApps()

        repository.load { renderApps() }
    }

    override fun onResume() {
        super.onResume()
        RenderState.requestedFocusPackage = null
        renderApps()
        binding.appList.postDelayed({
            binding.appList.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
        }, 300)
    }

    override fun onStart() {
        super.onStart()
        clockHandler.post(clockTick)
    }

    override fun onStop() {
        clockHandler.removeCallbacks(clockTick)
        super.onStop()
    }

    private fun applyScale() {
        binding.topBar.setPadding(px(60), px(60), px(69), 0)
        binding.topBar.gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.END
        binding.wifiButton.layoutParams = binding.wifiButton.layoutParams.apply {
            width = px(72)
            height = px(72)
        }
        binding.settingsButton.layoutParams =
            (binding.settingsButton.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
                width = px(72)
                height = px(72)
                marginStart = px(25)
            }
        val clockBox = binding.clockTime.parent as android.widget.LinearLayout
        clockBox.layoutParams = (clockBox.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
            marginStart = px(25)
        }
        clockBox.gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
        binding.clockTime.sizePx(72)
        binding.clockAmPm.sizePx(37)
        binding.clockAmPm.setTypeface(
            ResourcesCompat.getFont(this, R.font.manrope_bold),
            Typeface.BOLD
        )
        binding.clockAmPm.gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
        (binding.clockAmPm.layoutParams as android.widget.LinearLayout.LayoutParams).apply {
            marginStart = px(8)
            topMargin = 0
        }
        binding.clockAmPm.layoutParams = binding.clockAmPm.layoutParams
        binding.clockAmPm.translationY = 0f
        binding.homeDate.sizePx(36)
        binding.homeDate.setTypeface(
            ResourcesCompat.getFont(this, R.font.manrope_bold),
            Typeface.BOLD
        )
        binding.homeDate.gravity = android.view.Gravity.END
        (binding.homeDate.layoutParams as android.widget.FrameLayout.LayoutParams).apply {
            gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
            rightMargin = px(69)
            bottomMargin = px(60)
        }
        binding.homeDate.layoutParams = binding.homeDate.layoutParams
    }

    private fun updateClock() {
        val now = Date()
        if (prefs.clock24) {
            binding.clockTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            binding.clockAmPm.visibility = View.GONE
        } else {
            binding.clockTime.text = SimpleDateFormat("h:mm", Locale.getDefault()).format(now)
            binding.clockAmPm.text =
                SimpleDateFormat("a", Locale.getDefault()).format(now).lowercase(Locale.getDefault())
            binding.clockAmPm.visibility = View.VISIBLE
        }
        binding.homeDate.text = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(now)
    }

    private fun showSettingsMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_popup)
            setPadding(px(8), px(8), px(8), px(8))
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
        var first: TextView? = null
        fun option(label: String, action: () -> Unit) {
            val item = TextView(this).apply {
                text = label
                sizePx(35)
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(px(28), 0, px(28), 0)
                setTextColor(getColor(R.color.white))
                background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_dropdown_item)
                isFocusable = true
                isFocusableInTouchMode = true
                setOnClickListener {
                    popup.dismiss()
                    action()
                }
            }
            content.addView(item, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, px(72)
            ))
            if (first == null) first = item
        }
        option("Android") {
            // Same task: Back from system settings returns to Fluid, not the stock launcher.
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
        option("Fluid") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.settingsButton.post {
            val clockBox = binding.clockTime.parent as LinearLayout
            val belowClock = (clockBox.bottom - binding.settingsButton.bottom + px(8))
                .coerceAtLeast(px(8))
            popup.showAsDropDown(binding.settingsButton, -px(50), belowClock)
            first?.post { first?.requestFocus() }
        }
    }

    private fun renderApps() {
        val apps = repository.homeApps()
        val columns = prefs.appsPerRow

        binding.appList.layoutManager = GridLayoutManager(this, columns)

        val gridWidth = columns * px(260)
        val listParams = binding.appList.layoutParams as android.widget.FrameLayout.LayoutParams
        listParams.width = gridWidth
        listParams.height = android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        listParams.gravity = android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL
        binding.appList.layoutParams = listParams
        binding.appList.setPadding(0, 0, 0, 0)

        adapter.gridMode = true
        adapter.cellWidthPx = px(240)
        adapter.cellHeightPx = px(240)
        adapter.gridIconSizePx = px(200)
        spacing.horizontal = px(20)
        spacing.vertical = px(20)

        adapter.apps = apps
        binding.emptyState.visibility = if (apps.isEmpty()) View.VISIBLE else View.GONE

        val rows = if (apps.isEmpty()) 0 else (apps.size + columns - 1) / columns
        binding.appList.post {
            val contentHeight = rows * px(260)
            val screenHeight = resources.displayMetrics.heightPixels
            val location = IntArray(2)
            binding.appList.getLocationOnScreen(location)
            val topPad = max(0, (screenHeight - contentHeight) / 2 - location[1])
            binding.appList.setPadding(0, topPad, 0, 0)
        }

        if (apps.isNotEmpty()) {
            binding.appList.postDelayed({
                if (binding.appList.findFocus() == null) {
                    binding.appList.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
                }
            }, 300)
        }
        RenderState.requestedFocusPackage?.let { pkg ->
            RenderState.requestedFocusPackage = null
            val index = apps.indexOfFirst { it.packageName == pkg }
            if (index >= 0) {
                binding.appList.scrollToPosition(index)
                binding.appList.post {
                    binding.appList.findViewHolderForAdapterPosition(index)
                        ?.itemView?.requestFocus()
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (reorderPackage != null) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                if (event.keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER ||
                    event.keyCode == android.view.KeyEvent.KEYCODE_ENTER
                ) {
                    reorderSavePending = true
                }
                handleReorderKey(event.keyCode)
            } else if (event.action == android.view.KeyEvent.ACTION_UP) {
                if (reorderSavePending) {
                    reorderSavePending = false
                    reorderPackage = null
                    // Keep tiles click-blocked briefly so the OK key-up cannot launch.
                    binding.appList.postDelayed({
                        adapter.reorderMode = false
                        adapter.notifyDataSetChanged()
                        binding.appList.findViewHolderForAdapterPosition(0)
                            ?.itemView?.requestFocus()
                    }, 220)
                }
            }
            return true
        }
        if (sidePanel != null) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                        movePanelFocus(1); return true
                    }
                    android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                        movePanelFocus(-1); return true
                    }
                    android.view.KeyEvent.KEYCODE_BACK -> {
                        dismissSidePanel(); return true
                    }
                }
            }
        }
        if (event.action == android.view.KeyEvent.ACTION_DOWN &&
            event.keyCode == android.view.KeyEvent.KEYCODE_BACK
        ) {
            // On the launcher home, Back must never finish Fluid and expose the stock launcher.
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onBackPressed() {
        when {
            reorderPackage != null -> {
                prefs.setOrder(reorderOriginalOrder)
                reorderPackage = null
                adapter.reorderMode = false
                adapter.notifyDataSetChanged()
                RenderState.requestedFocusPackage = null
                renderApps()
            }
            sidePanel != null -> dismissSidePanel()
            else -> Unit
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent): Boolean {
        if (reorderPackage != null) return handleReorderKey(keyCode)
        if (sidePanel != null) return true
        if (keyCode == android.view.KeyEvent.KEYCODE_MENU) {
            val pkg = currentFocus?.tag as? String
            val app = repository.homeApps().firstOrNull { it.packageName == pkg }
            if (app != null) {
                showAppMenu(app)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun handleReorderKey(keyCode: Int): Boolean {
        val pkg = reorderPackage ?: return false
        when (keyCode) {
            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> moveReorder(pkg, -1)
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> moveReorder(pkg, 1)
            android.view.KeyEvent.KEYCODE_DPAD_UP,
            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> Unit
            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
            android.view.KeyEvent.KEYCODE_ENTER -> {
                // Cleared on ACTION_UP so the matching AppTileView key-up cannot launch.
            }
            android.view.KeyEvent.KEYCODE_BACK -> {
                prefs.setOrder(reorderOriginalOrder)
                reorderPackage = null
                adapter.reorderMode = false
                adapter.notifyDataSetChanged()
                RenderState.requestedFocusPackage = null
                renderApps()
            }
        }
        return true
    }

    private fun moveReorder(packageName: String, delta: Int) {
        val apps = repository.homeApps().toMutableList()
        val from = apps.indexOfFirst { it.packageName == packageName }
        if (from < 0) return
        val to = from + delta
        if (to !in apps.indices) return
        val item = apps.removeAt(from)
        apps.add(to, item)
        prefs.setOrder(apps.map { it.packageName })
        adapter.moveItem(from, to)
        binding.appList.scrollToPosition(to)
        binding.appList.post {
            binding.appList.findViewHolderForAdapterPosition(to)
                ?.itemView?.requestFocus()
        }
    }

    private fun startReorder(app: AppInfo) {
        adapter.reorderMode = true
        reorderPackage = app.packageName
        reorderOriginalOrder = prefs.order().ifEmpty {
            repository.homeApps().map { it.packageName }
        }
        RenderState.requestedFocusPackage = app.packageName
        renderApps()
    }

    private fun showAppMenu(app: AppInfo) {
        if (sidePanel != null) dismissSidePanel(restoreFocus = false)
        panelOptions.clear()
        val dim = View(this).apply {
            setBackgroundColor(Color.argb(150, 0, 0, 0))
            isClickable = true
            setOnClickListener { dismissSidePanel() }
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_popup)
            setPadding(px(24), px(32), px(24), px(24))
        }
        panel.addView(TextView(this).apply {
            text = app.label
            sizePx(40)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(R.color.white))
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(px(24), 0, px(24), 0)
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = px(24) })

        var first: TextView? = null
        fun option(label: String, action: () -> Unit) {
            val item = TextView(this).apply {
                text = label
                sizePx(35)
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(px(24), 0, px(24), 0)
                setTextColor(getColor(R.color.white))
                background = ContextCompat.getDrawable(
                    this@MainActivity, R.drawable.bg_dropdown_item
                )
                isFocusable = true
                isFocusableInTouchMode = true
                setOnClickListener {
                    if (label == getString(R.string.reorder)) {
                        adapter.reorderMode = true
                        for (i in 0 until binding.appList.childCount) {
                            (binding.appList.getChildAt(i) as? AppTileView)
                                ?.setReorderMode(true)
                        }
                    }
                    postDelayed({
                        dismissSidePanel()
                        action()
                    }, 160)
                }
            }
            panel.addView(item, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, px(84)
            ))
            panelOptions.add(item)
            if (first == null) first = item
        }
        option(getString(R.string.reorder)) { startReorder(app) }
        option(
            if (repository.isHidden(app.packageName)) getString(R.string.unhide)
            else getString(R.string.hide)
        ) {
            repository.setHidden(app.packageName, !repository.isHidden(app.packageName))
            renderApps()
        }
        option(getString(R.string.app_info)) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:${app.packageName}"))
            )
        }

        binding.root.addView(
            dim,
            android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        binding.root.addView(
            panel,
            android.widget.FrameLayout.LayoutParams(
                px(480),
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.view.Gravity.END
            )
        )
        sidePanel = panel
        sidePanelDim = dim
        first?.postDelayed({ first?.requestFocus() }, 100)
    }

    private fun movePanelFocus(direction: Int) {
        if (panelOptions.isEmpty()) return
        val current = panelOptions.indexOfFirst { it.hasFocus() }
        val next = if (current < 0) 0 else (current + direction).coerceIn(0, panelOptions.lastIndex)
        panelOptions[next].requestFocus()
    }

    private fun dismissSidePanel(restoreFocus: Boolean = true) {
        sidePanelDim?.let { binding.root.removeView(it) }
        sidePanel?.let { binding.root.removeView(it) }
        sidePanelDim = null
        sidePanel = null
        panelOptions.clear()
        if (restoreFocus) {
            binding.appList.post {
                binding.appList.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
            }
        }
    }

    private class SpacingDecoration(
        var horizontal: Int,
        var vertical: Int
    ) : RecyclerView.ItemDecoration() {
        override fun getItemOffsets(
            outRect: android.graphics.Rect,
            view: View,
            parent: RecyclerView,
            state: RecyclerView.State
        ) {
            outRect.left = horizontal / 2
            outRect.right = horizontal / 2
            outRect.top = vertical / 2
            outRect.bottom = vertical / 2
        }
    }
}

object RenderState {
    var requestedFocusPackage: String? = null
}
