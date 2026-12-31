   package com.babelganna.app;

   import android.Manifest;
   import android.app.Activity;
   import android.app.AlarmManager;
   import android.content.Intent;
   import android.content.SharedPreferences;
   import android.content.pm.PackageManager;
   import android.graphics.Color;
   import android.net.Uri;
   import android.os.Build;
   import android.os.Bundle;
   import android.provider.Settings;
   import android.view.Gravity;
   import android.view.View;
   import android.widget.AdapterView;
   import android.widget.ArrayAdapter;
   import android.widget.Button;
   import android.widget.LinearLayout;
   import android.widget.ScrollView;
   import android.widget.Spinner;
   import android.widget.TextView;
   import java.util.Calendar;
   import java.util.Locale;

   public class MainActivity extends Activity {
       String[] keys = {"Cairo","Giza","Qalyubia","Alexandria","Beheira","Matrouh","Dakahlia","KafrElSheikh","Gharbia","Monufia","Sharqia","Damietta","PortSaid","Ismailia","Suez","NorthSinai","SouthSinai","Faiyum","BeniSuef","Minya","Asyut","Sohag","Qena","Luxor","Aswan","RedSea","NewValley"};
       String[] names = {"القاهرة","الجيزة","القليوبية","الإسكندرية","البحيرة","مطروح","الدقهلية","كفر الشيخ","الغربية","المنوفية","الشرقية","دمياط","بورسعيد","الإسماعيلية","السويس","شمال سيناء","جنوب سيناء","الفيوم","بني سويف","المنيا","أسيوط","سوهاج","قنا","الأقصر","أسوان","البحر الأحمر","الوادي الجديد"};
       TextView timesView;
       SharedPreferences prefs;

       @Override
       protected void onCreate(Bundle savedInstanceState) {
           super.onCreate(savedInstanceState);
           prefs = getSharedPreferences("settings", MODE_PRIVATE);

           if (Build.VERSION.SDK_INT >= 33 &&
               checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
               requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
           }

           LinearLayout root = new LinearLayout(this);
           root.setOrientation(LinearLayout.VERTICAL);
           root.setPadding(48, 64, 48, 48);
           root.setBackgroundColor(Color.parseColor("#0B3D2E"));

           TextView title = new TextView(this);
           title.setText("باب الجنة");
           title.setTextSize(34);
           title.setTextColor(Color.WHITE);
           title.setGravity(Gravity.CENTER);
           root.addView(title);

           TextView sub = new TextView(this);
           sub.setText("مواقيت الصلاة والأذان");
           sub.setTextSize(18);
           sub.setTextColor(Color.parseColor("#C9A227"));
           sub.setGravity(Gravity.CENTER);
           root.addView(sub);

           Spinner spinner = new Spinner(this);
           spinner.setAdapter(new ArrayAdapter<>(this,
               android.R.layout.simple_spinner_dropdown_item, names));
           String saved = prefs.getString("city", "Sohag");
           for (int i = 0; i < keys.length; i++) {
               if (keys[i].equals(saved)) spinner.setSelection(i);
           }
           root.addView(spinner);

           timesView = new TextView(this);
           timesView.setTextSize(24);
           timesView.setTextColor(Color.WHITE);
           timesView.setGravity(Gravity.CENTER);
           timesView.setPadding(0, 48, 0, 48);
           root.addView(timesView);

           Button test = new Button(this);
           test.setText("تجربة صوت الأذان");
           test.setOnClickListener(v -> {
               Intent s = new Intent(this, AdhanService.class);
               s.putExtra("name", "التجربة");
               if (Build.VERSION.SDK_INT >= 26) startForegroundService(s);
               else startService(s);
           });
           root.addView(test);

           Button exact = new Button(this);
           exact.setText("السماح بالمنبهات الدقيقة");
           exact.setOnClickListener(v -> {
               if (Build.VERSION.SDK_INT >= 31) {
                   AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
                   if (!am.canScheduleExactAlarms()) {
                       startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                           Uri.parse("package:" + getPackageName())));
                   }
               }
           });
           root.addView(exact);

           spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
               public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                   prefs.edit().putString("city", keys[pos]).apply();
                   showTimes(keys[pos]);
                   PrayerScheduler.schedule(MainActivity.this);
               }
               public void onNothingSelected(AdapterView<?> p) {}
           });

           ScrollView scroll = new ScrollView(this);
           scroll.addView(root);
           setContentView(scroll);
           PrayerScheduler.schedule(this);
       }

       void showTimes(String city) {
           double[] c = PrayerScheduler.CITIES.get(city);
           double[] t = PrayerScheduler.prayerTimes(Calendar.getInstance(), c[0], c[1]);
           StringBuilder sb = new StringBuilder();
           for (int i = 0; i < 6; i++) {
               int h = (int) t[i];
               int m = (int) Math.round((t[i] - h) * 60);
               if (m == 60) { h++; m = 0; }
               String ap = h >= 12 ? "م" : "ص";
               int h12 = h % 12 == 0 ? 12 : h % 12;
               sb.append(PrayerScheduler.NAMES[i]).append("   ")
                 .append(String.format(Locale.US, "%d:%02d %s", h12, m, ap))
                 .append("\n\n");
           }
           timesView.setText(sb.toString());
       }
   }
