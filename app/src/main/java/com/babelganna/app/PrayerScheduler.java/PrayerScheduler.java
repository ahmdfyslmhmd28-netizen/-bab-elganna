   package com.babelganna.app;

   import android.app.AlarmManager;
   import android.app.PendingIntent;
   import android.content.Context;
   import android.content.Intent;
   import android.content.SharedPreferences;
   import android.os.Build;
   import java.util.Calendar;
   import java.util.HashMap;
   import java.util.Map;

   public class PrayerScheduler {
       static final String[] NAMES = {"الفجر","الشروق","الظهر","العصر","المغرب","العشاء"};
       static final Map<String,double[]> CITIES = new HashMap<>();
       static {
           CITIES.put("Cairo", new double[]{30.04,31.24});
           CITIES.put("Giza", new double[]{30.01,31.21});
           CITIES.put("Qalyubia", new double[]{30.47,31.18});
           CITIES.put("Alexandria", new double[]{31.20,29.92});
           CITIES.put("Beheira", new double[]{31.03,30.47});
           CITIES.put("Matrouh", new double[]{31.35,27.24});
           CITIES.put("Dakahlia", new double[]{31.04,31.38});
           CITIES.put("KafrElSheikh", new double[]{31.11,30.94});
           CITIES.put("Gharbia", new double[]{30.79,31.00});
           CITIES.put("Monufia", new double[]{30.55,31.01});
           CITIES.put("Sharqia", new double[]{30.59,31.50});
           CITIES.put("Damietta", new double[]{31.42,31.81});
           CITIES.put("PortSaid", new double[]{31.27,32.30});
           CITIES.put("Ismailia", new double[]{30.60,32.27});
           CITIES.put("Suez", new double[]{29.97,32.55});
           CITIES.put("NorthSinai", new double[]{31.13,33.80});
           CITIES.put("SouthSinai", new double[]{28.24,33.62});
           CITIES.put("Faiyum", new double[]{29.31,30.84});
           CITIES.put("BeniSuef", new double[]{29.07,31.10});
           CITIES.put("Minya", new double[]{28.11,30.75});
           CITIES.put("Asyut", new double[]{27.18,31.19});
           CITIES.put("Sohag", new double[]{26.56,31.69});
           CITIES.put("Qena", new double[]{26.16,32.72});
           CITIES.put("Luxor", new double[]{25.69,32.64});
           CITIES.put("Aswan", new double[]{24.09,32.90});
           CITIES.put("RedSea", new double[]{27.26,33.81});
           CITIES.put("NewValley", new double[]{25.45,30.55});
       }

       public static void schedule(Context ctx) {
           SharedPreferences p = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE);
           String city = p.getString("city", "Sohag");
           double[] c = CITIES.containsKey(city) ? CITIES.get(city) : CITIES.get("Sohag");
           AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
           long now = System.currentTimeMillis();

           for (int day = 0; day <= 1; day++) {
               Calendar cal = Calendar.getInstance();
               cal.add(Calendar.DAY_OF_YEAR, day);
               double[] t = prayerTimes(cal, c[0], c[1]);
               for (int i = 0; i < 6; i++) {
                   if (i == 1) continue;
                   Calendar at = (Calendar) cal.clone();
                   at.set(Calendar.HOUR_OF_DAY, 0);
                   at.set(Calendar.MINUTE, 0);
                   at.set(Calendar.SECOND, 0);
                   at.set(Calendar.MILLISECOND, 0);
                   at.add(Calendar.MILLISECOND, (int)(t[i] * 3600000));
                   if (at.getTimeInMillis() <= now) continue;

                   Intent in = new Intent(ctx, AdhanReceiver.class);
                   in.putExtra("name", NAMES[i]);
                   in.putExtra("fajr", i == 0);
                   PendingIntent pi = PendingIntent.getBroadcast(
                       ctx, day * 10 + i, in,
                       PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                   if (Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()) {
                       am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pi);
                   } else if (Build.VERSION.SDK_INT < 31) {
                       am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pi);
                   } else {
                       am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pi);
                   }
               }
           }
       }

       static double sin(double x){ return Math.sin(Math.toRadians(x)); }
       static double cos(double x){ return Math.cos(Math.toRadians(x)); }
       static double tan(double x){ return Math.tan(Math.toRadians(x)); }
       static double asin(double x){ return Math.toDegrees(Math.asin(x)); }
       static double acos(double x){ return Math.toDegrees(Math.acos(x)); }
       static double atan(double x){ return Math.toDegrees(Math.atan(x)); }
       static double atan2(double y,double x){ return Math.toDegrees(Math.atan2(y,x)); }

       static double ha(double angle,double lat,double decl){
           double v = (-sin(angle) - sin(lat)*sin(decl)) / (cos(lat)*cos(decl));
           v = Math.max(-1, Math.min(1, v));
           return acos(v) / 15.0;
       }

       static double[] prayerTimes(Calendar cal,double lat,double lon){
           double d = cal.getTimeInMillis()/86400000.0 + 2440587.5 - 2451545;
           double g = (357.529 + 0.98560028*d) % 360;
           double q = (280.459 + 0.98564736*d) % 360;
           double L = (q + 1.915*sin(g) + 0.02*sin(2*g)) % 360;
           double e = 23.439 - 0.00000036*d;
           double ra = atan2(cos(e)*sin(L), cos(L)) / 15.0;
           if (ra < 0) ra += 24;
           double decl = asin(sin(e)*sin(L));
           double eqt = q/15.0 - ra;
           if (eqt > 12) eqt -= 24;
           if (eqt < -12) eqt += 24;
           int tz = cal.getTimeZone().getOffset(cal.getTimeInMillis()) / 3600000;
           double noon = 12 + tz - lon/15.0 - eqt;
           double asr = atan(1.0/(1.0 + tan(Math.abs(lat-decl))));
           return new double[]{
               noon - ha(19.5,lat,decl),
               noon - ha(0.833,lat,decl),
               noon,
               noon + ha(-asr,lat,decl),
               noon + ha(0.833,lat,decl),
               noon + ha(17.5,lat,decl)
           };
       }
   }
