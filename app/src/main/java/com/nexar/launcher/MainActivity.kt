package com.nexar.launcher

import android.app.*
import android.app.PictureInPictureParams
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("nexar", MODE_PRIVATE) }
    private var english = false
    private var page = "home"
    private var wallpaper = 0
    private var profile = "حسن"
    private lateinit var root: LinearLayout
    private val bg = Color.rgb(9, 15, 27)
    private val panel = Color.rgb(20, 32, 51)
    private val blue = Color.rgb(54, 184, 255)
    private val white = Color.WHITE
    private val recent = LinkedHashSet<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        english = prefs.getBoolean("english", false)
        wallpaper = prefs.getInt("wallpaper", 0)
        profile = prefs.getString("profile", if (english) "User" else "حسن") ?: "حسن"
        render()
    }

    private fun s(fa: String, en: String) = if (english) en else fa
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun cardBg(c: Int = panel) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(c, Color.rgb(27, 49, 76))
    ).apply { cornerRadius = dp(18).toFloat() }
    private fun text(t: String, size: Float = 16f, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = t; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    private fun button(t: String, action: () -> Unit): TextView =
        text(t, 15f, white, true).apply {
            gravity = Gravity.CENTER; setPadding(dp(12), dp(12), dp(12), dp(12))
            background = cardBg(); isFocusable = true; isClickable = true
            setOnClickListener { action() }
            setOnFocusChangeListener { v, has -> v.alpha = if (has) 1f else .86f }
        }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }

    private fun render() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(18), dp(28), dp(18))
            setBackground(GradientDrawable(GradientDrawable.Orientation.TL_BR,
                wallpapers()[wallpaper % wallpapers().size]))
            layoutDirection = if (english) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(text("NEXAR", 27f, white, true), LinearLayout.LayoutParams(0, dp(48), 1f))
        header.addView(text(SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()), 13f, Color.LTGRAY))
        root.addView(header)
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf(s("خانه","Home"), s("برنامه‌ها","Apps"), s("تنظیمات","Settings")).forEachIndexed { i, label ->
            nav.addView(button(label) { when(i) { 0 -> { page="home"; render() }; 1 -> showApps(); else -> showSettings() } },
                LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), dp(8), dp(4), 0) })
        }
        root.addView(nav)
        setContentView(root)
        when(page) {
            "home" -> home(body)
            "apps" -> apps(body)
            "settings" -> settings(body)
            "system" -> system(body)
            "connect" -> connect(body)
            "recent" -> recentPage(body)
        }
    }

    private fun section(body: LinearLayout, title: String) {
        body.addView(text(title, 19f, white, true), LinearLayout.LayoutParams(-1, dp(48)))
    }
    private fun tile(body: LinearLayout, title: String, subtitle: String = "", action: () -> Unit) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(12))
            background = cardBg(); isFocusable = true; isClickable = true
            setOnClickListener { action() }
        }
        box.addView(text(title, 17f, white, true))
        if (subtitle.isNotBlank()) box.addView(text(subtitle, 12f, Color.LTGRAY))
        body.addView(box, LinearLayout.LayoutParams(-1, dp(if(subtitle.isBlank()) 58 else 76)).apply {
            bottomMargin = dp(9)
        })
    }

    private fun home(body: LinearLayout) {
        body.addView(space(12))
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(20), dp(22), dp(20))
            background = cardBg(Color.rgb(17, 57, 91))
        }
        hero.addView(text(s("سلام، $profile","Welcome, $profile"), 26f, white, true))
        hero.addView(text(s("تجربه هوشمند تلویزیون","A smarter TV experience"), 15f, blue))
        hero.addView(text("CINEMATIC  •  CONNECTED  •  PERSONAL", 11f, Color.LTGRAY))
        body.addView(hero, LinearLayout.LayoutParams(-1, dp(142)))
        section(body, s("دسترسی سریع","Quick access"))
        val entries = listOf(
            Triple("▦",s("فهرست برنامه‌ها","Applications"),{ showApps() }),
            Triple("◈",s("تنظیمات سریع","Quick panel"),{ quickPanel() }),
            Triple("▣",s("برنامه‌های اخیر","Recent apps"),{ page="recent"; render() }),
            Triple("▤",s("شخصی‌سازی","Personalization"),{ personalize() }),
            Triple("⌁", "NEXAR Connect",{ page="connect"; render() }),
            Triple("⚙",s("تنظیمات","Settings"),{ showSettings() }),
            Triple("◉",s("وضعیت سخت‌افزار","System information"),{ page="system"; render() }),
            Triple("▣",s("پنجره تلویزیون","TV mini window"),{ openMiniTv() })
        )
        entries.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (icon, name, action) ->
                row.addView(button("$icon\n$name", action), LinearLayout.LayoutParams(0, dp(82), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }
            if(pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, dp(82), 1f))
            body.addView(row)
        }
        section(body, s("اخیراً اجرا شده","Recently launched"))
        if(recent.isEmpty()) body.addView(text(s("هنوز برنامه‌ای اجرا نشده است","No apps launched yet"),13f,Color.LTGRAY))
        else recent.take(4).forEach { pkg ->
            val app = appInfo(pkg)
            if(app != null) tile(body, app.loadLabel(packageManager).toString()) { launch(pkg) }
        }
    }

    private data class AppEntry(val label: String, val pkg: String, val icon: android.graphics.drawable.Drawable)
    private fun installedApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0).mapNotNull {
            val ai = it.activityInfo.applicationInfo
            if(ai.packageName == packageName) null else AppEntry(
                it.loadLabel(packageManager).toString(), ai.packageName, it.loadIcon(packageManager))
        }.distinctBy { it.pkg }.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    private fun appInfo(pkg: String) = try { packageManager.getApplicationInfo(pkg, 0) } catch (_: Exception) { null }
    private fun launch(pkg: String) {
        try {
            val i = packageManager.getLaunchIntentForPackage(pkg)
            if(i != null) { recent.remove(pkg); recent.add(pkg); startActivity(i) }
        } catch (_: Exception) { toast(s("اجرای برنامه ممکن نیست","Unable to launch app")) }
    }
    private fun showApps() { page="apps"; render() }
    private fun apps(body: LinearLayout) {
        section(body, s("همه برنامه‌ها","All applications"))
        val search = EditText(this).apply {
            hint = s("جست‌وجوی برنامه...","Search apps...")
            setTextColor(white); setHintTextColor(Color.LTGRAY); textSize = 15f
            setSingleLine(true); setPadding(dp(14), dp(8), dp(14), dp(8)); background = cardBg()
        }
        body.addView(search, LinearLayout.LayoutParams(-1, dp(52)))
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(list)
        fun fill(query: String) {
            list.removeAllViews()
            val found = installedApps().filter { it.label.contains(query, true) || it.pkg.contains(query, true) }
            val groups = found.groupBy { category(it.label) }
            groups.forEach { (cat, items) ->
                list.addView(text(cat, 15f, blue, true), LinearLayout.LayoutParams(-1, dp(42)))
                items.forEach { app ->
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(8), dp(6), dp(8), dp(6)); background = cardBg()
                        isClickable = true; isFocusable = true; setOnClickListener { launch(app.pkg) }
                    }
                    val iv = ImageView(this).apply { setImageDrawable(app.icon) }
                    row.addView(iv, LinearLayout.LayoutParams(dp(42), dp(42)))
                    row.addView(text(app.label, 15f), LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart=dp(12) })
                    row.addView(button("▶") { launch(app.pkg) }, LinearLayout.LayoutParams(dp(54), dp(44)))
                    list.addView(row, LinearLayout.LayoutParams(-1, dp(58)).apply { bottomMargin=dp(6) })
                }
            }
            if(found.isEmpty()) list.addView(text(s("برنامه‌ای پیدا نشد","No apps found"),14f,Color.LTGRAY))
        }
        fill("")
        search.addTextChangedListener(SimpleWatcher { fill(it) })
    }
    private fun category(label: String): String {
        val x=label.lowercase(Locale.ROOT)
        return when {
            listOf("youtube","netflix","video","فیلم","تلویزیون").any{x.contains(it)} -> s("رسانه و سرگرمی","Media & entertainment")
            listOf("setting","تنظیم").any{x.contains(it)} -> s("ابزارها","Tools")
            listOf("game","بازی").any{x.contains(it)} -> s("بازی‌ها","Games")
            else -> s("سایر برنامه‌ها","Other apps")
        }
    }
    private class SimpleWatcher(val changed:(String)->Unit): android.text.TextWatcher {
        override fun beforeTextChanged(s:CharSequence?, start:Int,count:Int,after:Int) {}
        override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { changed(s?.toString() ?: "") }
        override fun afterTextChanged(s:android.text.Editable?) {}
    }

    private fun quickPanel() {
        val options = arrayOf(s("وای‌فای","Wi-Fi"),s("بلوتوث","Bluetooth"),s("تنظیمات تصویر","Display settings"),
            s("تنظیمات صدا","Sound settings"),s("تنظیمات شبکه","Network settings"),s("تنظیمات دستگاه","Device settings"))
        AlertDialog.Builder(this).setTitle(s("پنل تنظیمات سریع","Quick panel")).setItems(options) { _, which ->
            when(which) {
                0 -> openSettings(Settings.ACTION_WIFI_SETTINGS)
                1 -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
                2 -> openSettings(Settings.ACTION_DISPLAY_SETTINGS)
                3 -> openSettings(Settings.ACTION_SOUND_SETTINGS)
                4 -> openSettings(Settings.ACTION_WIRELESS_SETTINGS)
                else -> openSettings(Settings.ACTION_SETTINGS)
            }
        }.setNegativeButton(s("بستن","Close"),null).show()
    }
    private fun personalize() {
        val names = arrayOf(s("آبی اقیانوسی","Ocean blue"),s("بنفش سینمایی","Cinematic purple"),
            s("سبز زمردی","Emerald"),s("تیره مینیمال","Minimal dark"))
        AlertDialog.Builder(this).setTitle(s("تصویر و ظاهر","Wallpaper & appearance")).setSingleChoiceItems(names, wallpaper) { d, which ->
            wallpaper=which; prefs.edit().putInt("wallpaper",which).apply(); d.dismiss(); render()
        }.setNegativeButton(s("انصراف","Cancel"),null).show()
    }
    private fun wallpapers() = listOf(
        intArrayOf(Color.rgb(7,22,43),Color.rgb(13,72,108)),
        intArrayOf(Color.rgb(25,12,48),Color.rgb(74,34,105)),
        intArrayOf(Color.rgb(5,35,34),Color.rgb(18,91,75)),
        intArrayOf(Color.rgb(9,15,27),Color.rgb(28,36,49))
    )
    private fun showSettings() { page="settings"; render() }
    private fun settings(body: LinearLayout) {
        section(body,s("تنظیمات NEXAR","NEXAR settings"))
        tile(body,s("زبان / Language", if(english) "English" else "فارسی")) {
            val opts=arrayOf("فارسی","English")
            AlertDialog.Builder(this).setTitle(s("انتخاب زبان","Choose language")).setSingleChoiceItems(opts,if(english)1 else 0) { d,w ->
                english=w==1; prefs.edit().putBoolean("english",english).apply(); d.dismiss(); render()
            }.show()
        }
        tile(body,s("پروفایل کاربر","User profile"),profile) { editProfile() }
        tile(body,s("تصاویر پس‌زمینه","Wallpapers & personalization")) { personalize() }
        tile(body,s("تنظیمات سریع","Quick settings")) { quickPanel() }
        tile(body,s("اطلاعات و نگهداری دستگاه","Device information & maintenance")) { page="system"; render() }
        tile(body,s("اتصال گوشی","NEXAR Connect")) { page="connect"; render() }
        tile(body,s("بازنشانی تنظیمات لانچر","Reset launcher preferences")) {
            AlertDialog.Builder(this).setMessage(s("تنظیمات شخصی پاک شود؟","Reset personal settings?"))
                .setNegativeButton(s("لغو","Cancel"),null).setPositiveButton(s("بازنشانی","Reset")) { _,_ ->
                    prefs.edit().clear().apply(); english=false; wallpaper=0; profile="حسن"; render()
                }.show()
        }
    }
    private fun editProfile() {
        val input=EditText(this).apply { setText(profile); setSingleLine(true) }
        AlertDialog.Builder(this).setTitle(s("نام پروفایل","Profile name")).setView(input)
            .setNegativeButton(s("لغو","Cancel"),null).setPositiveButton(s("ذخیره","Save")) { _,_ ->
                profile=input.text.toString().ifBlank { s("کاربر","User") }
                prefs.edit().putString("profile",profile).apply(); render()
            }.show()
    }
    private fun system(body: LinearLayout) {
        section(body,s("اطلاعات سخت‌افزاری","Hardware information"))
        val info=listOf(
            s("سازنده","Manufacturer") to Build.MANUFACTURER,
            s("مدل دستگاه","Device model") to Build.MODEL,
            s("نسخه اندروید","Android version") to Build.VERSION.RELEASE,
            "SDK" to Build.VERSION.SDK_INT.toString(),
            s("معماری پردازنده","CPU ABI") to Build.SUPPORTED_ABIS.joinToString(),
            s("حافظه قابل دسترس","Available memory") to run {
                val m=android.app.ActivityManager.MemoryInfo(); (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(m)
                "${m.availMem/1024/1024} MB"
            },
            s("رزولوشن نمایشگر","Display resolution") to "${resources.displayMetrics.widthPixels} × ${resources.displayMetrics.heightPixels}"
        )
        info.forEach { (k,v) -> tile(body,k,v) {} }
        tile(body,s("باز کردن تنظیمات سیستم","Open Android settings")) { openSettings(Settings.ACTION_SETTINGS) }
        tile(body,s("پاک‌سازی حافظه موقت","Memory maintenance")) {
            val m=android.app.ActivityManager.MemoryInfo(); (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(m)
            toast("${m.availMem/1024/1024} MB")
        }
    }
    private fun recentPage(body: LinearLayout) {
        section(body,s("برنامه‌های اخیر","Recent apps"))
        if(recent.isEmpty()) body.addView(text(s("فهرست برنامه‌های اجراشده توسط NEXAR خالی است","No recently launched apps"),14f,Color.LTGRAY))
        recent.toList().asReversed().forEach { pkg ->
            val ai=appInfo(pkg)
            if(ai!=null) tile(body,ai.loadLabel(packageManager).toString(),pkg) { launch(pkg) }
        }
        tile(body,s("پاک‌کردن فهرست","Clear list")) { recent.clear(); render() }
        body.addView(text(s("توجه: اندروید دسترسی به فهرست کامل برنامه‌های اخیر سیستم را محدود می‌کند؛ این بخش اجرای برنامه‌ها از داخل NEXAR را ثبت می‌کند.","Note: Android restricts access to the system-wide recent task list. This list tracks apps launched from NEXAR."),11f,Color.LTGRAY))
    }
    private fun connect(body: LinearLayout) {
        section(body,"NEXAR Connect")
        tile(body,s("اتصال گوشی به تلویزیون","Connect phone to TV"),s("آماده‌سازی زیرساخت اتصال محلی","Local connection foundation")) {}
        val code=(100000..999999).random()
        body.addView(text(s("کد اتصال نمونه","Pairing code preview"),13f,Color.LTGRAY))
        body.addView(text(code.toString(),34f,blue,true))
        body.addView(text(s("این کد نمایشی است؛ ارتباط واقعی گوشی و تلویزیون به سرویس همراه و شبکه محلی نیاز دارد که در این نسخه هنوز فعال نشده است.","This is a display-only code. Real phone pairing requires a companion app and local network service, not yet included."),12f,Color.LTGRAY))
        tile(body,s("تنظیمات شبکه","Network settings")) { openSettings(Settings.ACTION_WIRELESS_SETTINGS) }
    }
    private fun openMiniTv() {
        if(Build.VERSION.SDK_INT>=26 && packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            try {
                enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(android.util.Rational(16,9)).build())
            } catch (_: Exception) { toast(s("حالت تصویر در تصویر در این دستگاه در دسترس نیست","Picture-in-picture unavailable")) }
        } else toast(s("این دستگاه از تصویر در تصویر پشتیبانی نمی‌کند","This device does not support picture-in-picture"))
    }
    private fun openSettings(action:String) { try { startActivity(Intent(action)) } catch (_:Exception) { toast(s("این تنظیم در دستگاه موجود نیست","Setting unavailable")) } }
    private fun toast(msg:String) = Toast.makeText(this,msg,Toast.LENGTH_SHORT).show()

    override fun onKeyDown(keyCode:Int,event:KeyEvent?):Boolean {
        when(keyCode) {
            KeyEvent.KEYCODE_HOME -> { page="home"; render(); return true }
            KeyEvent.KEYCODE_MENU -> { quickPanel(); return true }
            KeyEvent.KEYCODE_SETTINGS -> { showSettings(); return true }
            KeyEvent.KEYCODE_BACK -> { if(page!="home") { page="home"; render(); return true } }
        }
        return super.onKeyDown(keyCode,event)
    }
    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if(page!="home") { page="home"; render() }
        else AlertDialog.Builder(this).setTitle(s("خروج از NEXAR؟","Exit NEXAR?"))
            .setMessage(s("آیا می‌خواهید از لانچر خارج شوید؟","Do you want to exit the launcher?"))
            .setNegativeButton(s("ماندن","Stay"),null)
            .setPositiveButton(s("خروج","Exit")) { _,_ -> finish() }.show()
    }
}
