   package com.babelganna.app;

   import android.content.BroadcastReceiver;
   import android.content.Context;
   import android.content.Intent;
   import android.os.Build;

   public class AdhanReceiver extends BroadcastReceiver {
       @Override
       public void onReceive(Context context, Intent intent) {
           Intent service = new Intent(context, AdhanService.class);
           service.putExtra("name", intent.getStringExtra("name"));
           service.putExtra("fajr", intent.getBooleanExtra("fajr", false));
           if (Build.VERSION.SDK_INT >= 26) {
               context.startForegroundService(service);
           } else {
               context.startService(service);
           }
           PrayerScheduler.schedule(context);
       }
   }
