package com.danz.hosting;

import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;

public class BotService extends Service {
    @Override public void onCreate(){super.onCreate(); startForeground(7, new Notification.Builder(this)
        .setContentTitle("DANZ HOSTING aktif")
        .setContentText("Layanan hosting lokal berjalan")
        .setSmallIcon(android.R.drawable.stat_sys_upload_done)
        .build());}
    @Override public int onStartCommand(Intent i,int flags,int id){return START_STICKY;}
    @Override public IBinder onBind(Intent i){return null;}
}
