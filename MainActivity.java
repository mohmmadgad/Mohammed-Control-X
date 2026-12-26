package com.mohammed.controlx;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.StatFs;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(10, 11, 19);
    private final int panel = Color.rgb(25, 27, 42);
    private final int accent = Color.rgb(164, 112, 255);
    private LinearLayout root;
    private LinearLayout content;
    private String current = "home";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        showPage("home");
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(55, 53, 78));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setPadding(0, 5, 0, 5);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void addCard(String title, String value) {
        LinearLayout card = column();
        card.setBackground(shape(panel, 26));
        card.setPadding(22, 17, 22, 17);
        TextView h = text(title, 13, Color.LTGRAY, false);
        TextView v = text(value, 19, Color.WHITE, true);
        card.addView(h);
        card.addView(v);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, 13);
        content.addView(card, p);
    }

    private void showPage(String page) {
        current = page;
        root = column();
        root.setBackgroundColor(bg);
        root.setPadding(20, 24, 20, 12);

        TextView brand = text("MOHAMMED CONTROL X", 13, accent, true);
        brand.setGravity(Gravity.CENTER);
        root.addView(brand);
        TextView heading = text(pageTitle(page), 27, Color.WHITE, true);
        heading.setGravity(Gravity.RIGHT);
        heading.setPadding(0, 18, 0, 18);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);
        content = column();
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if (page.equals("home")) home();
        else if (page.equals("apps")) apps();
        else if (page.equals("tools")) tools();
        else settings();

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(shape(panel, 22));
        String[][] tabs = {{"الرئيسية","home"},{"التطبيقات","apps"},{"الأدوات","tools"},{"الإعدادات","settings"}};
        for (String[] tab : tabs) {
            Button b = navButton(tab[0]);
            b.setTextColor(current.equals(tab[1]) ? accent : Color.WHITE);
            b.setOnClickListener(v -> showPage(tab[1]));
            nav.addView(b, new LinearLayout.LayoutParams(0, 54, 1));
        }
        root.addView(nav);
        setContentView(root);
    }

    private String pageTitle(String p) {
        if (p.equals("home")) return "لوحة التحكم";
        if (p.equals("apps")) return "مدير التطبيقات";
        if (p.equals("tools")) return "أدوات الجهاز";
        return "الإعدادات";
    }

    private Button navButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setBackgroundColor(Color.TRANSPARENT);
        return b;
    }

    private void home() {
        addCard("مرحباً بك", "موبايلك، بطريقتك.");
        addCard("الشركة والموديل", Build.MANUFACTURER + " " + Build.MODEL);
        addCard("إصدار Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        BatteryManager bm = (BatteryManager)getSystemService(BATTERY_SERVICE);
        int battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        addCard("البطارية", battery >= 0 ? battery + "%" : "غير متاح");
        ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        addCard("الذاكرة المتاحة", formatBytes(mi.availMem) + " من " + formatBytes(mi.totalMem));
        StatFs fs = new StatFs(new File(getFilesDir().getAbsolutePath()).getAbsolutePath());
        addCard("مساحة التخزين المتاحة", formatBytes(fs.getAvailableBytes()));
        addCard("إصدار التطبيق", "1.0 • النسخة التجريبية الأولى");
    }

    private String formatBytes(long n) {
        if (n >= 1073741824L) return String.format(Locale.US, "%.1f GB", n / 1073741824.0);
        return String.format(Locale.US, "%.0f MB", n / 1048576.0);
    }

    private void apps() {
        addCard("إدارة التطبيقات", "اضغط على أي تطبيق لفتح صفحة معلوماته في إعدادات Android.");
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> list = pm.queryIntentActivities(query, 0);
        Collections.sort(list, (a,b) -> String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(), b.loadLabel(pm).toString()));
        for (android.content.pm.ResolveInfo ri : list) {
            String label = ri.loadLabel(pm).toString();
            String pkg = ri.activityInfo.packageName;
            Button item = navButton(label + "   ›");
            item.setTextSize(15);
            item.setTextColor(Color.WHITE);
            item.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            item.setPadding(18, 8, 18, 8);
            item.setBackground(shape(panel, 18));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 58);
            lp.setMargins(0, 0, 0, 8);
            content.addView(item, lp);
            item.setOnClickListener(v -> {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(android.net.Uri.parse("package:" + pkg));
                startActivity(i);
            });
        }
    }

    private void tools() {
        addCard("اختصارات النظام", "أدوات آمنة تفتح صفحات إعدادات Android الرسمية.");
        addTool("إعدادات Wi-Fi", Settings.ACTION_WIFI_SETTINGS);
        addTool("إعدادات Bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS);
        addTool("إعدادات الشاشة", Settings.ACTION_DISPLAY_SETTINGS);
        addTool("إعدادات الصوت", Settings.ACTION_SOUND_SETTINGS);
        addTool("إعدادات البطارية", Settings.ACTION_BATTERY_SAVER_SETTINGS);
        addTool("إعدادات التخزين", Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        addTool("إعدادات الجهاز", Settings.ACTION_SETTINGS);
    }

    private void addTool(String label, String action) {
        Button b = navButton(label + "   ↗");
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        b.setPadding(18, 8, 18, 8);
        b.setBackground(shape(panel, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 58);
        lp.setMargins(0, 0, 0, 9);
        content.addView(b, lp);
        b.setOnClickListener(v -> {
            try { startActivity(new Intent(action)); }
            catch (Exception ignored) { }
        });
    }

    private void settings() {
        addCard("المظهر", "النسخة الأولى تستخدم الوضع الداكن.");
        addCard("اللغة", "واجهة عربية مع دعم اتجاه RTL.");
        addCard("الخصوصية", "لا يجمع التطبيق بياناتك ولا يحتاج اتصالاً بالإنترنت.");
        addCard("حول التطبيق", "Mohammed Control X\\nإصدار 1.0\\nمشروع مستقل قيد التطوير.");
    }
}
