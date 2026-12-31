   package com.babelganna.app;

   import android.app.Notification;
   import android.app.NotificationChannel;
   import android.app.NotificationManager;
   import android.app.Service;
   import android.content.Intent;
   import android.media.AudioAttributes;
   import android.media.MediaPlayer;
   import android.os.Build;
   import android.os.IBinder;
   import android.os.PowerManager;

   public class AdhanService extends Service {
       MediaPlayer player;

       @Override
       public int onStartCommand(Intent intent, int flags, int startId) {
           String name = intent != null ? intent.getStringExtra("name") : "الصلاة";
           boolean fajr = intent != null && intent.getBooleanExtra("fajr", false);

           NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
           if (Build.VERSION.SDK_INT >= 26) {
               nm.createNotificationChannel(new NotificationChannel(
                   "adhan", "الأذان", NotificationManager.IMPORTANCE_HIGH));
           }
           Notification.Builder b = Build.VERSION.SDK_INT >= 26
               ? new Notification.Builder(this, "adhan")
               : new Notification.Builder(this);
           Notification n = b.setContentTitle("حان الآن وقت صلاة " + name)
               .setContentText("باب الجنة")
               .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
               .build();
           startForeground(1, n);

           String url = fajr
               ? "https://www.islamcan.com/audio/adhan/azan2.mp3"
               : "https://www.islamcan.com/audio/adhan/azan1.mp3";
           try {
               player = new MediaPlayer();
               player.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
               player.setAudioAttributes(new AudioAttributes.Builder()
                   .setUsage(AudioAttributes.USAGE_ALARM)
                   .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                   .build());
               player.setDataSource(url);
               player.setOnPreparedListener(MediaPlayer::start);
               player.setOnCompletionListener(mp -> stopSelf());
               player.setOnErrorListener((mp, w, e) -> { stopSelf(); return true; });
               player.prepareAsync();
           } catch (Exception e) {
               stopSelf();
           }
           return START_NOT_STICKY;
       }

       @Override
       public void onDestroy() {
           if (player != null) {
               try { player.stop(); } catch (Exception ignored) {}
               player.release();
           }
           super.onDestroy();
       }

       @Override
       public IBinder onBind(Intent intent) { return null; }
   }
