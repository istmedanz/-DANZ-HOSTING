package com.danz.hosting;

import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;

public class NodeHostService extends Service {
    private static volatile boolean launched = false;
    @Override public void onCreate() {
        super.onCreate();
        Notification notification = new Notification.Builder(this)
            .setContentTitle("DANZ HOSTING runtime")
            .setContentText("Node.js local manager is active")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true).build();
        startForeground(301, notification);
    }
    private void copyAsset(String asset, File target) throws IOException {
        File parent=target.getParentFile();
        if(parent!=null) parent.mkdirs();
        try(InputStream in=getAssets().open(asset); FileOutputStream out=new FileOutputStream(target)) {
            byte[] buffer=new byte[8192]; int n;
            while((n=in.read(buffer))!=-1) out.write(buffer,0,n);
        }
    }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (!launched) {
            launched = true;
            new Thread(() -> {
                try {
                    File root = new File(android.os.Environment.getExternalStorageDirectory(), "DANZ-HOSTING");
                    File runtime = new File(root, "runtime");
                    runtime.mkdirs();
                    File manager = new File(runtime, "manager.js");
                    File worker = new File(runtime, "worker.js");
                    if(!manager.exists()) copyAsset("nodejs/manager.js",manager);
                    if(!worker.exists()) copyAsset("nodejs/worker.js",worker);
                    NodeRuntime.startNode(new String[]{"node", manager.getAbsolutePath(), root.getAbsolutePath()});
                } catch(Exception e) {
                    android.util.Log.e("DANZ-HOSTING","Unable to start Node runtime",e);
                    launched=false;
                }
            }, "DANZ-Node-Runtime").start();
        }
        return START_STICKY;
    }
    @Override public void onDestroy() { super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
