package com.mahmoud.phonemanager;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Main extends Activity {
    private GameView view;
    private DevicePolicyManager dpm;
    private ComponentName adminComp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComp = new ComponentName(this, DeviceAdminReceiver.class);
        view = new GameView(this);
        setContentView(view);
    }

    public void requestAdmin() {
        if (!dpm.isAdminActive(adminComp)) {
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComp);
            intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "تفعيل إدارة الجهاز");
            startActivity(intent);
        }
    }

    public static class DeviceAdminReceiver extends android.app.admin.DeviceAdminReceiver {}

    public static class GameView extends View {
        private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Context ctx;
        private int screenW, screenH;
        private int selectedTab = 0;
        private String[] tabs = {"الرئيسية", "التطبيقات", "البطارية", "التخزين", "الشبكة", "الأمان", "الإعدادات"};
        private int scrollY = 0;
        private float touchStartY = 0;
        private boolean dragging = false;
        private List<AppInfo> apps = new ArrayList<>();
        private boolean appsLoaded = false;

        private class AppInfo {
            String name, packageName;
            boolean isSystem;
            AppInfo(String n, String p, boolean s){name=n;packageName=p;isSystem=s;}
        }

        public GameView(Context context) {
            super(context);
            ctx = context;
            loadApps();
        }

        private void loadApps() {
            new Thread(() -> {
                PackageManager pm = ctx.getPackageManager();
                List<ApplicationInfo> installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
                for (ApplicationInfo ai : installed) {
                    apps.add(new AppInfo(pm.getApplicationLabel(ai).toString(), ai.packageName, (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0));
                }
                appsLoaded = true;
                postInvalidate();
            }).start();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            screenW = w; screenH = h;
        }

        private String getBatteryInfo() {
            BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
            int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            int charge = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
            int current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
            int temp = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_TEMPERATURE);
            return "مستوى: " + level + "%\n" +
                   "الشحن: " + (charge/1000) + " mAh\n" +
                   "التيار: " + (current/1000) + " mA\n" +
                   "الحرارة: " + (temp/10) + "°C";
        }

        private String getStorageInfo() {
            File dataDir = Environment.getDataDirectory();
            StatFs stat = new StatFs(dataDir.getPath());
            long blockSize = stat.getBlockSizeLong();
            long totalBlocks = stat.getBlockCountLong();
            long availBlocks = stat.getAvailableBlocksLong();
            long total = totalBlocks * blockSize / (1024*1024*1024);
            long avail = availBlocks * blockSize / (1024*1024*1024);
            long used = total - avail;
            return "الإجمالي: " + total + " GB\n" +
                   "المستخدم: " + used + " GB\n" +
                   "المتاح: " + avail + " GB\n" +
                   "نسبة الاستخدام: " + (used*100/total) + "%";
        }

        private String getNetworkInfo() {
            TelephonyManager tm = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
            String operator = tm.getNetworkOperatorName();
            String country = tm.getNetworkCountryIso();
            int simState = tm.getSimState();
            String simStatus = simState == TelephonyManager.SIM_STATE_READY ? "جاهز" : "غير جاهز";
            return "المشغل: " + operator + "\n" +
                   "الدولة: " + country + "\n" +
                   "SIM: " + simStatus + "\n" +
                   "نوع الشبكة: " + tm.getNetworkType();
        }

        private String getDeviceInfo() {
            return "الجهاز: " + android.os.Build.MODEL + "\n" +
                   "الشركة: " + android.os.Build.MANUFACTURER + "\n" +
                   "Android: " + android.os.Build.VERSION.RELEASE + "\n" +
                   "SDK: " + android.os.Build.VERSION.SDK_INT + "\n" +
                   "اللوحة: " + android.os.Build.BOARD + "\n" +
                   "المعالج: " + android.os.Build.HARDWARE;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            float x = event.getX();
            float y = event.getY();

            if (action == MotionEvent.ACTION_DOWN) {
                touchStartY = y;
                dragging = true;
                // Tab selection
                if (y < 80) {
                    float tabWidth = screenW / (float) tabs.length;
                    int idx = (int)(x / tabWidth);
                    if (idx >= 0 && idx < tabs.length) {
                        selectedTab = idx;
                        scrollY = 0;
                    }
                }
                // App actions
                if (selectedTab == 1 && appsLoaded) {
                    int itemHeight = 70;
                    int startIdx = scrollY / itemHeight;
                    int idx = startIdx + (int)((y - 100) / itemHeight);
                    if (idx >= 0 && idx < apps.size()) {
                        AppInfo app = apps.get(idx);
                        if (x > screenW - 120) {
                            // Uninstall
                            Intent intent = new Intent(Intent.ACTION_DELETE);
                            intent.setData(Uri.parse("package:" + app.packageName));
                            ctx.startActivity(intent);
                        } else if (x > screenW - 240) {
                            // Open app info
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            intent.setData(Uri.parse("package:" + app.packageName));
                            ctx.startActivity(intent);
                        }
                    }
                }
                // Quick actions on main tab
                if (selectedTab == 0) {
                    if (y > screenH - 120) {
                        // Bottom buttons
                        if (x < screenW/3) {
                            // WiFi settings
                            ctx.startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                        } else if (x < 2*screenW/3) {
                            // Bluetooth
                            ctx.startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                        } else {
                            // Location
                            ctx.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                        }
                    }
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (dragging) {
                    float dy = y - touchStartY;
                    scrollY -= (int)dy;
                    if (scrollY < 0) scrollY = 0;
                    touchStartY = y;
                    postInvalidate();
                }
            } else if (action == MotionEvent.ACTION_UP) {
                dragging = false;
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.rgb(15, 15, 30));

            // Header
            paint.setColor(Color.rgb(30, 30, 60));
            canvas.drawRect(0, 0, screenW, 80, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            paint.setFakeBoldText(true);
            canvas.drawText("📱 Phone Manager Pro", 20, 50, paint);
            paint.setFakeBoldText(false);

            // Tabs
            float tabWidth = screenW / (float) tabs.length;
            for (int i = 0; i < tabs.length; i++) {
                if (i == selectedTab) {
                    paint.setColor(Color.rgb(60, 60, 120));
                } else {
                    paint.setColor(Color.rgb(30, 30, 60));
                }
                canvas.drawRect(i * tabWidth, 80, (i+1) * tabWidth, 130, paint);
                paint.setColor(Color.WHITE);
                paint.setTextSize(14);
                canvas.drawText(tabs[i], i * tabWidth + 10, 110, paint);
            }

            // Content
            int y = 150 - scrollY;
            paint.setTextSize(18);

            switch (selectedTab) {
                case 0: // Main
                    paint.setColor(Color.WHITE);
                    canvas.drawText("📋 معلومات الجهاز", 20, y, paint);
                    y += 30;
                    paint.setTextSize(16);
                    for (String line : getDeviceInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 25;
                    }
                    y += 20;
                    paint.setTextSize(18);
                    canvas.drawText("🔋 البطارية", 20, y, paint);
                    y += 30;
                    paint.setTextSize(16);
                    for (String line : getBatteryInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 25;
                    }
                    y += 20;
                    paint.setTextSize(18);
                    canvas.drawText("💾 التخزين", 20, y, paint);
                    y += 30;
                    paint.setTextSize(16);
                    for (String line : getStorageInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 25;
                    }
                    // Quick actions
                    y = screenH - 100;
                    paint.setColor(Color.rgb(50, 50, 100));
                    canvas.drawRoundRect(20, y, screenW/3-10, y+60, 10, 10, paint);
                    canvas.drawRoundRect(screenW/3+10, y, 2*screenW/3-10, y+60, 10, 10, paint);
                    canvas.drawRoundRect(2*screenW/3+10, y, screenW-20, y+60, 10, 10, paint);
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(14);
                    canvas.drawText("📶 WiFi", 40, y+35, paint);
                    canvas.drawText("🔵 Bluetooth", screenW/3+30, y+35, paint);
                    canvas.drawText("📍 Location", 2*screenW/3+30, y+35, paint);
                    break;

                case 1: // Apps
                    if (!appsLoaded) {
                        paint.setColor(Color.WHITE);
                        canvas.drawText("جاري تحميل التطبيقات...", 20, y, paint);
                    } else {
                        paint.setColor(Color.GRAY);
                        paint.setTextSize(14);
                        canvas.drawText("التطبيقات (" + apps.size() + ") — اضغط على تطبيق لفتح إعداداته، اضغط على 🗑 للحذف", 20, y, paint);
                        y += 30;
                        int itemH = 70;
                        int startIdx = scrollY / itemH;
                        int visibleCount = (screenH - 150) / itemH + 2;
                        for (int i = startIdx; i < Math.min(startIdx + visibleCount, apps.size()); i++) {
                            AppInfo app = apps.get(i);
                            int iy = 150 + (i - startIdx) * itemH - (scrollY % itemH);
                            if (iy < 130 || iy > screenH) continue;
                            paint.setColor(app.isSystem ? Color.rgb(40, 40, 60) : Color.rgb(30, 50, 30));
                            canvas.drawRect(10, iy, screenW-10, iy+itemH-5, paint);
                            paint.setColor(Color.WHITE);
                            paint.setTextSize(16);
                            canvas.drawText(app.name, 20, iy+25, paint);
                            paint.setColor(Color.GRAY);
                            paint.setTextSize(12);
                            canvas.drawText(app.packageName, 20, iy+45, paint);
                            // Buttons
                            paint.setColor(Color.rgb(200, 50, 50));
                            canvas.drawRoundRect(screenW-110, iy+10, screenW-20, iy+itemH-15, 8, 8, paint);
                            paint.setColor(Color.WHITE);
                            paint.setTextSize(14);
                            canvas.drawText("🗑", screenW-75, iy+35, paint);
                            paint.setColor(Color.rgb(50, 100, 200));
                            canvas.drawRoundRect(screenW-230, iy+10, screenW-120, iy+itemH-15, 8, 8, paint);
                            paint.setColor(Color.WHITE);
                            canvas.drawText("ℹ", screenW-185, iy+35, paint);
                        }
                    }
                    break;

                case 2: // Battery
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(20);
                    canvas.drawText("🔋 معلومات البطارية", 20, y, paint);
                    y += 40;
                    paint.setTextSize(18);
                    for (String line : getBatteryInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 30;
                    }
                    y += 30;
                    paint.setTextSize(16);
                    paint.setColor(Color.GRAY);
                    canvas.drawText("💡 نصائح لتوفير البطارية:", 20, y, paint);
                    y += 30;
                    String[] tips = {"• خفض سطوع الشاشة", "• إيقاف WiFi/Bluetooth غير المستخدم", "• إغلاق التطبيقات في الخلفية", "• تفعيل وضع توفير الطاقة", "• تقليل وقت إيقاف الشاشة"};
                    for (String tip : tips) {
                        canvas.drawText(tip, 30, y, paint);
                        y += 25;
                    }
                    break;

                case 3: // Storage
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(20);
                    canvas.drawText("💾 معلومات التخزين", 20, y, paint);
                    y += 40;
                    paint.setTextSize(18);
                    for (String line : getStorageInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 30;
                    }
                    y += 30;
                    paint.setTextSize(16);
                    paint.setColor(Color.GRAY);
                    canvas.drawText("💡 لتحرير مساحة:", 20, y, paint);
                    y += 30;
                    String[] storageTips = {"• حذف ذاكرة التخزين المؤقت", "• حذف الملفات غير المستخدمة", "• نقل الملفات إلى SD card", "• حذف التطبيقات غير المستخدمة"};
                    for (String tip : storageTips) {
                        canvas.drawText(tip, 30, y, paint);
                        y += 25;
                    }
                    break;

                case 4: // Network
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(20);
                    canvas.drawText("📶 معلومات الشبكة", 20, y, paint);
                    y += 40;
                    paint.setTextSize(18);
                    for (String line : getNetworkInfo().split("\n")) {
                        canvas.drawText(line, 30, y, paint);
                        y += 30;
                    }
                    y += 30;
                    // Quick network actions
                    paint.setColor(Color.rgb(50, 50, 100));
                    canvas.drawRoundRect(20, y, screenW/2-10, y+50, 10, 10, paint);
                    canvas.drawRoundRect(screenW/2+10, y, screenW-20, y+50, 10, 10, paint);
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(14);
                    canvas.drawText("📶 إعدادات WiFi", 40, y+30, paint);
                    canvas.drawText("🔵 إعدادات Bluetooth", screenW/2+30, y+30, paint);
                    break;

                case 5: // Security
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(20);
                    canvas.drawText("🔒 الأمان والخصوصية", 20, y, paint);
                    y += 40;
                    paint.setTextSize(16);
                    String[] secItems = {
                        "• قفل الشاشة: " + (Settings.Secure.getInt(ctx.getContentResolver(), Settings.Secure.LOCK_PATTERN_ENABLED, 0) == 1 ? "مفعل" : "غير مفعل"),
                        "• مصادر غير معروفة: " + (Settings.Secure.getInt(ctx.getContentResolver(), Settings.Secure.INSTALL_NON_MARKET_APPS, 0) == 1 ? "مفعل" : "معطل"),
                        "• ADB: " + (Settings.Global.getInt(ctx.getContentResolver(), Settings.Global.ADB_ENABLED, 0) == 1 ? "مفعل" : "معطل"),
                        "• GPS: " + (Settings.Secure.getInt(ctx.getContentResolver(), Settings.Secure.LOCATION_MODE, 0) > 0 ? "مفعل" : "معطل"),
                    };
                    for (String item : secItems) {
                        canvas.drawText(item, 30, y, paint);
                        y += 30;
                    }
                    y += 20;
                    // Security actions
                    paint.setColor(Color.rgb(50, 50, 100));
                    canvas.drawRoundRect(20, y, screenW/2-10, y+50, 10, 10, paint);
                    canvas.drawRoundRect(screenW/2+10, y, screenW-20, y+50, 10, 10, paint);
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(14);
                    canvas.drawText("🔒 إعدادات الأمان", 40, y+30, paint);
                    canvas.drawText("📋 إدارة الأذونات", screenW/2+30, y+30, paint);
                    break;

                case 6: // Settings
                    paint.setColor(Color.WHITE);
                    paint.setTextSize(20);
                    canvas.drawText("⚙️ إعدادات سريعة", 20, y, paint);
                    y += 40;
                    paint.setTextSize(16);
                    String[] settingsItems = {
                        "• إعدادات النظام",
                        "• إعدادات العرض",
                        "• إعدادات الصوت",
                        "• إعدادات التطبيقات",
                        "• إعدادات الحسابات",
                        "• إعدادات النسخ الاحتياطي",
                        "• إعدادات إمكانية الوصول",
                        "• إعدادات المطور",
                    };
                    for (String item : settingsItems) {
                        paint.setColor(Color.rgb(40, 40, 70));
                        canvas.drawRoundRect(20, y-5, screenW-20, y+35, 8, 8, paint);
                        paint.setColor(Color.WHITE);
                        canvas.drawText(item, 30, y+20, paint);
                        y += 50;
                    }
                    break;
            }

            // Footer
            paint.setColor(Color.rgb(30, 30, 60));
            canvas.drawRect(0, screenH-40, screenW, screenH, paint);
            paint.setColor(Color.GRAY);
            paint.setTextSize(12);
            canvas.drawText("Phone Manager Pro — إدارة كاملة للهاتف", 20, screenH-15, paint);
            canvas.drawText("الإصدار 1.0", screenW-120, screenH-15, paint);
        }
    }
}