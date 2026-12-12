package com.launcher.s23

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

/**
 * Launcher S23 - prototype.
 * Fonctions : liste des apps, lancement, recherche, dock (4 apps), bibliothèque par catégories,
 * mode clair/sombre, réglages rapides (ouvre les réglages Android), menu d'appui long.
 */
class MainActivity : Activity() {

    private class AppItem(
        val label: String,
        val pkg: String,
        val cls: String,
        val category: Int,
        val ri: ResolveInfo
    )

    private class Holder(val icon: ImageView, val label: TextView)

    private val matchParent = ViewGroup.LayoutParams.MATCH_PARENT
    private val wrapContent = ViewGroup.LayoutParams.WRAP_CONTENT

    private lateinit var prefs: SharedPreferences

    private var apps: List<AppItem> = emptyList()
    private var shown: List<AppItem> = emptyList()
    private var appsSignature = ""
    private val iconCache = HashMap<String, Drawable>()
    private var dockPkgs = ArrayList<String>()

    private var dark = true
    private var page = 0
    private var query = ""
    private var uiReady = false

    private lateinit var search: EditText
    private lateinit var grid: GridView
    private lateinit var adapter: AppAdapter
    private lateinit var pagesFrame: FrameLayout
    private lateinit var homePage: LinearLayout
    private lateinit var libraryScroll: ScrollView
    private lateinit var libraryBox: LinearLayout
    private lateinit var dockBox: LinearLayout
    private lateinit var dotHome: TextView
    private lateinit var dotLib: TextView

    private var downX = 0f
    private var downY = 0f

    // ------------------------------------------------------------------ cycle de vie

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("launcher_s23", MODE_PRIVATE)
        dark = prefs.getBoolean("dark", true)
        val saved = prefs.getString("dock", "") ?: ""
        dockPkgs = ArrayList(saved.split("|").filter { it.isNotBlank() })
        setContentView(buildUi())
        uiReady = true
    }

    override fun onResume() {
        super.onResume()
        if (uiReady) reloadApps()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (!uiReady) return
        if (search.text.isNotEmpty()) clearSearch()
        setPage(0)
        grid.smoothScrollToPosition(0)
    }

    override fun onBackPressed() {
        // Un launcher ne se ferme pas : on revient simplement à l'accueil.
        if (!uiReady) return
        if (search.text.isNotEmpty()) clearSearch()
        setPage(0)
        grid.smoothScrollToPosition(0)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.rawX
                downY = ev.rawY
            }
            MotionEvent.ACTION_UP -> {
                val dx = ev.rawX - downX
                val dy = ev.rawY - downY
                if (uiReady && abs(dx) > dp(90) && abs(dx) > abs(dy) * 1.8f) {
                    if (dx < 0) setPage(1) else setPage(0)
                }
            }
            else -> {}
        }
        return super.dispatchTouchEvent(ev)
    }

    // ------------------------------------------------------------------ interface

    private fun buildUi(): View {
        window.decorView.systemUiVisibility =
            if (dark) 0 else (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR)

        val rootLayout = LinearLayout(this)
        rootLayout.orientation = LinearLayout.VERTICAL
        rootLayout.setPadding(dp(8), dp(4), dp(8), dp(4))

        // Barre du haut : heure + mode clair/sombre + réglages rapides
        val top = LinearLayout(this)
        top.orientation = LinearLayout.HORIZONTAL
        top.gravity = Gravity.CENTER_VERTICAL
        top.setPadding(dp(10), dp(4), dp(4), dp(4))

        val clock = TextClock(this)
        clock.format12Hour = "h:mm"
        clock.format24Hour = "HH:mm"
        clock.textSize = 24f
        clock.typeface = Typeface.DEFAULT_BOLD
        clock.setTextColor(textColor())
        top.addView(clock)
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(pill(if (dark) "☀️" else "🌙") { toggleTheme() })
        val settingsLp = LinearLayout.LayoutParams(wrapContent, wrapContent)
        settingsLp.leftMargin = dp(8)
        top.addView(pill("⚙️") { showQuickPanel() }, settingsLp)
        rootLayout.addView(top)

        // Zone des pages
        pagesFrame = FrameLayout(this)

        // Page 1 : accueil (recherche + grille)
        homePage = LinearLayout(this)
        homePage.orientation = LinearLayout.VERTICAL

        search = EditText(this)
        search.hint = "Rechercher"
        search.textSize = 16f
        search.setTextColor(textColor())
        search.setHintTextColor(hintColor())
        search.background = rounded(searchColor(), dp(14))
        search.setPadding(dp(14), dp(10), dp(14), dp(10))
        search.inputType = InputType.TYPE_CLASS_TEXT
        search.imeOptions = EditorInfo.IME_ACTION_SEARCH
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                applyFilter()
            }
        })
        search.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val first = shown.firstOrNull()
                if (first != null) {
                    launch(first)
                    clearSearch()
                }
                true
            } else {
                false
            }
        }
        val searchLp = LinearLayout.LayoutParams(matchParent, wrapContent)
        searchLp.setMargins(dp(8), dp(6), dp(8), dp(6))
        homePage.addView(search, searchLp)

        grid = GridView(this)
        grid.numColumns = 4
        grid.stretchMode = GridView.STRETCH_COLUMN_WIDTH
        grid.verticalSpacing = dp(4)
        grid.isVerticalScrollBarEnabled = false
        grid.overScrollMode = View.OVER_SCROLL_NEVER
        grid.clipToPadding = false
        grid.setPadding(dp(4), 0, dp(4), dp(8))
        grid.setSelector(ColorDrawable(Color.TRANSPARENT))
        adapter = AppAdapter()
        grid.adapter = adapter
        homePage.addView(grid, LinearLayout.LayoutParams(matchParent, 0, 1f))

        // Page 2 : bibliothèque d'apps
        libraryScroll = ScrollView(this)
        libraryScroll.isVerticalScrollBarEnabled = false
        libraryBox = LinearLayout(this)
        libraryBox.orientation = LinearLayout.VERTICAL
        libraryBox.setPadding(dp(4), dp(4), dp(4), dp(16))
        libraryScroll.addView(libraryBox, ViewGroup.LayoutParams(matchParent, wrapContent))

        pagesFrame.addView(homePage, FrameLayout.LayoutParams(matchParent, matchParent))
        pagesFrame.addView(libraryScroll, FrameLayout.LayoutParams(matchParent, matchParent))
        rootLayout.addView(pagesFrame, LinearLayout.LayoutParams(matchParent, 0, 1f))

        // Points de pagination
        val dots = LinearLayout(this)
        dots.gravity = Gravity.CENTER
        dots.setPadding(0, dp(4), 0, dp(4))
        dotHome = makeDot()
        dotLib = makeDot()
        dots.addView(dotHome)
        dots.addView(dotLib)
        rootLayout.addView(dots, LinearLayout.LayoutParams(matchParent, wrapContent))

        // Dock
        dockBox = LinearLayout(this)
        dockBox.orientation = LinearLayout.HORIZONTAL
        dockBox.gravity = Gravity.CENTER_VERTICAL
        dockBox.setPadding(dp(10), dp(10), dp(10), dp(10))
        dockBox.background = rounded(panelColor(), dp(30))
        val dockLp = LinearLayout.LayoutParams(matchParent, wrapContent)
        dockLp.setMargins(dp(4), dp(2), dp(4), dp(6))
        rootLayout.addView(dockBox, dockLp)

        pagesFrame.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left != oldRight - oldLeft) positionPages(false)
        }
        updateDots()
        return rootLayout
    }

    private fun pill(label: String, onClick: () -> Unit): TextView {
        val t = TextView(this)
        t.text = label
        t.textSize = 18f
        t.gravity = Gravity.CENTER
        t.setTextColor(textColor())
        t.setPadding(dp(12), dp(6), dp(12), dp(6))
        t.background = rounded(panelColor(), dp(18))
        t.setOnClickListener { onClick() }
        return t
    }

    private fun makeDot(): TextView {
        val t = TextView(this)
        t.text = "●"
        t.textSize = 9f
        t.setPadding(dp(4), 0, dp(4), 0)
        return t
    }

    private fun updateDots() {
        dotHome.setTextColor(if (page == 0) textColor() else dimColor())
        dotLib.setTextColor(if (page == 1) textColor() else dimColor())
    }

    private fun positionPages(animate: Boolean) {
        val w = pagesFrame.width.toFloat()
        if (w <= 0f) return
        val duration = if (animate) 220L else 0L
        homePage.animate().translationX(-page * w).setDuration(duration).start()
        libraryScroll.animate().translationX((1 - page) * w).setDuration(duration).start()
    }

    private fun setPage(p: Int) {
        page = p.coerceIn(0, 1)
        hideKeyboard()
        positionPages(true)
        dockBox.visibility = if (page == 0) View.VISIBLE else View.INVISIBLE
        updateDots()
    }

    private fun toggleTheme() {
        dark = !dark
        prefs.edit().putBoolean("dark", dark).apply()
        query = ""
        setContentView(buildUi())
        applyFilter()
        buildLibrary()
        refreshDock()
        dockBox.visibility = if (page == 0) View.VISIBLE else View.INVISIBLE
    }

    // ------------------------------------------------------------------ cellules d'icônes

    private fun newCell(): View {
        val cell = LinearLayout(this)
        cell.orientation = LinearLayout.VERTICAL
        cell.gravity = Gravity.CENTER_HORIZONTAL
        cell.setPadding(dp(2), dp(8), dp(2), dp(4))

        val icon = ImageView(this)
        styleIcon(icon)
        cell.addView(icon, LinearLayout.LayoutParams(dp(58), dp(58)))

        val label = TextView(this)
        label.textSize = 11f
        label.maxLines = 1
        label.ellipsize = TextUtils.TruncateAt.END
        label.gravity = Gravity.CENTER
        val labelLp = LinearLayout.LayoutParams(matchParent, wrapContent)
        labelLp.topMargin = dp(5)
        cell.addView(label, labelLp)

        cell.tag = Holder(icon, label)
        return cell
    }

    private fun bindCell(cell: View, item: AppItem) {
        val h = cell.tag as Holder
        h.icon.setImageDrawable(iconFor(item))
        h.label.text = item.label
        h.label.setTextColor(textColor())
        if (dark) {
            h.label.setShadowLayer(3f, 0f, 1f, Color.argb(140, 0, 0, 0))
        } else {
            h.label.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT)
        }
        cell.setOnClickListener { launch(item) }
        cell.setOnLongClickListener {
            showAppMenu(item)
            true
        }
    }

    private fun styleIcon(icon: ImageView) {
        icon.scaleType = ImageView.ScaleType.FIT_CENTER
        icon.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, view.width * 0.225f)
            }
        }
        icon.clipToOutline = true
    }

    private inner class AppAdapter : BaseAdapter() {
        override fun getCount(): Int = shown.size
        override fun getItem(position: Int): Any = shown[position]
        override fun getItemId(position: Int): Long = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val cell = convertView ?: newCell()
            bindCell(cell, shown[position])
            return cell
        }
    }

    // ------------------------------------------------------------------ icônes

    private fun iconFor(item: AppItem): Drawable {
        val key = item.pkg + "/" + item.cls
        val cached = iconCache[key]
        val base: Drawable = cached ?: run {
            val d: Drawable = try {
                squareIcon(item.ri.loadIcon(packageManager))
            } catch (e: Exception) {
                packageManager.defaultActivityIcon!!
            }
            iconCache[key] = d
            d
        }
        return base.constantState?.newDrawable(resources) ?: base
    }

    /** Remplace le masque rond/variable des icônes adaptatives par un carré (arrondi ensuite par l'outline). */
    private fun squareIcon(d: Drawable): Drawable {
        if (d is AdaptiveIconDrawable) {
            val size = 192
            val pad = size / 4
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val bg = d.background
            if (bg != null) {
                bg.setBounds(-pad, -pad, size + pad, size + pad)
                bg.draw(canvas)
            }
            val fg = d.foreground
            if (fg != null) {
                fg.setBounds(-pad, -pad, size + pad, size + pad)
                fg.draw(canvas)
            }
            return BitmapDrawable(resources, bmp)
        }
        return d
    }

    // ------------------------------------------------------------------ applications

    private fun reloadApps() {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val found = pm.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
        val signature = found.map { it.activityInfo.packageName + "/" + it.activityInfo.name }
            .sorted()
            .joinToString(",")
        if (signature == appsSignature) return
        appsSignature = signature

        apps = found
            .map {
                AppItem(
                    it.loadLabel(pm).toString(),
                    it.activityInfo.packageName,
                    it.activityInfo.name,
                    it.activityInfo.applicationInfo.category,
                    it
                )
            }
            .sortedBy { it.label.lowercase() }
        iconCache.clear()

        if (prefs.getString("dock", null) == null && apps.isNotEmpty()) {
            dockPkgs = ArrayList(defaultDock())
            saveDock()
        }
        applyFilter()
        buildLibrary()
        refreshDock()
    }

    private fun applyFilter() {
        val q = query.trim()
        shown = if (q.isEmpty()) apps else apps.filter { it.label.contains(q, ignoreCase = true) }
        adapter.notifyDataSetChanged()
        grid.setSelection(0)
    }

    private fun clearSearch() {
        search.setText("")
        query = ""
        hideKeyboard()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(search.windowToken, 0)
        search.clearFocus()
    }

    private fun launch(item: AppItem) {
        try {
            val i = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(item.pkg, item.cls)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, "Impossible d'ouvrir " + item.label, Toast.LENGTH_SHORT).show()
        }
    }

    private fun startSafe(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Action indisponible sur ce téléphone", Toast.LENGTH_SHORT).show()
        }
    }

    // ------------------------------------------------------------------ bibliothèque

    private fun categoryName(c: Int): String = when (c) {
        ApplicationInfo.CATEGORY_GAME -> "Jeux"
        ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> "Divertissement"
        ApplicationInfo.CATEGORY_SOCIAL -> "Social"
        ApplicationInfo.CATEGORY_NEWS -> "Actualités"
        ApplicationInfo.CATEGORY_MAPS -> "Cartes et navigation"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivité"
        else -> "Autres"
    }

    private fun buildLibrary() {
        libraryBox.removeAllViews()

        val title = TextView(this)
        title.text = "Bibliothèque d'apps"
        title.textSize = 26f
        title.typeface = Typeface.DEFAULT_BOLD
        title.setTextColor(textColor())
        title.setPadding(dp(12), dp(8), dp(12), dp(12))
        libraryBox.addView(title)

        val groups = apps.groupBy { categoryName(it.category) }
        val names = groups.keys.sortedWith(compareBy<String>({ it == "Autres" }, { it }))
        val cellWidth = (resources.displayMetrics.widthPixels - dp(56)) / 4

        for (name in names) {
            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.background = rounded(panelColor(), dp(22))
            card.setPadding(dp(10), dp(10), dp(10), dp(10))

            val header = TextView(this)
            header.text = name
            header.textSize = 15f
            header.typeface = Typeface.DEFAULT_BOLD
            header.setTextColor(textColor())
            header.setPadding(dp(6), 0, 0, dp(6))
            card.addView(header)

            val gl = GridLayout(this)
            gl.columnCount = 4
            for (item in groups.getValue(name)) {
                val cell = newCell()
                bindCell(cell, item)
                val lp = GridLayout.LayoutParams()
                lp.width = cellWidth
                lp.height = wrapContent
                gl.addView(cell, lp)
            }
            card.addView(gl)

            val cardLp = LinearLayout.LayoutParams(matchParent, wrapContent)
            cardLp.setMargins(dp(6), dp(6), dp(6), dp(6))
            libraryBox.addView(card, cardLp)
        }
    }

    // ------------------------------------------------------------------ dock

    private fun defaultDock(): List<String> {
        val hints = listOf(
            listOf("dialer", "incallui"),
            listOf("messaging", "mms", "messages"),
            listOf("chrome", "sbrowser", "browser", "firefox"),
            listOf("camera")
        )
        val out = ArrayList<String>()
        for (keys in hints) {
            val found = apps.firstOrNull { a -> keys.any { k -> a.pkg.contains(k, ignoreCase = true) } }
            if (found != null && !out.contains(found.pkg)) out.add(found.pkg)
        }
        return out
    }

    private fun saveDock() {
        prefs.edit().putString("dock", dockPkgs.joinToString("|")).apply()
    }

    private fun toggleDock(pkg: String) {
        if (dockPkgs.contains(pkg)) {
            dockPkgs.remove(pkg)
        } else {
            if (dockPkgs.size >= 4) {
                Toast.makeText(this, "Dock plein (4 apps maximum)", Toast.LENGTH_SHORT).show()
                return
            }
            dockPkgs.add(pkg)
        }
        saveDock()
        refreshDock()
    }

    private fun refreshDock() {
        dockBox.removeAllViews()
        val items = dockPkgs.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }
        if (items.isEmpty()) {
            val hint = TextView(this)
            hint.text = "Appui long sur une app pour l'ajouter au dock"
            hint.textSize = 13f
            hint.gravity = Gravity.CENTER
            hint.setTextColor(hintColor())
            dockBox.addView(hint, LinearLayout.LayoutParams(matchParent, dp(58)))
            return
        }
        for (item in items) {
            val holder = FrameLayout(this)
            val icon = ImageView(this)
            styleIcon(icon)
            icon.setImageDrawable(iconFor(item))
            icon.setOnClickListener { launch(item) }
            icon.setOnLongClickListener {
                showAppMenu(item)
                true
            }
            holder.addView(icon, FrameLayout.LayoutParams(dp(58), dp(58), Gravity.CENTER))
            dockBox.addView(holder, LinearLayout.LayoutParams(0, wrapContent, 1f))
        }
    }

    // ------------------------------------------------------------------ menus

    private fun dialog(): AlertDialog.Builder {
        val theme = if (dark) {
            android.R.style.Theme_DeviceDefault_Dialog_Alert
        } else {
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        }
        return AlertDialog.Builder(this, theme)
    }

    private fun showAppMenu(item: AppItem) {
        val inDock = dockPkgs.contains(item.pkg)
        val options = arrayOf(
            if (inDock) "Retirer du dock" else "Ajouter au dock",
            "Infos de l'application",
            "Désinstaller"
        )
        dialog().setTitle(item.label).setItems(options) { _, which ->
            when (which) {
                0 -> toggleDock(item.pkg)
                1 -> startSafe(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + item.pkg))
                )
                2 -> startSafe(Intent(Intent.ACTION_DELETE, Uri.parse("package:" + item.pkg)))
                else -> {}
            }
        }.show()
    }

    private fun showQuickPanel() {
        val labels = arrayOf(
            "Wi-Fi",
            "Bluetooth",
            "Affichage et luminosité",
            "Son",
            "Écran d'accueil par défaut",
            "Réglages Android"
        )
        val actions = arrayOf(
            Settings.ACTION_WIFI_SETTINGS,
            Settings.ACTION_BLUETOOTH_SETTINGS,
            Settings.ACTION_DISPLAY_SETTINGS,
            Settings.ACTION_SOUND_SETTINGS,
            Settings.ACTION_HOME_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        dialog().setTitle("Réglages rapides").setItems(labels) { _, which ->
            startSafe(Intent(actions[which]))
        }.show()
    }

    // ------------------------------------------------------------------ utilitaires de style

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun textColor(): Int = if (dark) Color.WHITE else Color.rgb(20, 20, 22)
    private fun dimColor(): Int = if (dark) Color.argb(90, 255, 255, 255) else Color.argb(80, 0, 0, 0)
    private fun hintColor(): Int = if (dark) Color.argb(170, 255, 255, 255) else Color.argb(150, 0, 0, 0)
    private fun panelColor(): Int = if (dark) Color.argb(150, 30, 30, 34) else Color.argb(175, 255, 255, 255)
    private fun searchColor(): Int = if (dark) Color.argb(130, 70, 70, 76) else Color.argb(150, 255, 255, 255)

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = radius.toFloat()
        return g
    }
}
