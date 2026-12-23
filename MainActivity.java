package com.danz.hosting;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.net.Uri;
import android.provider.DocumentsContract;
import java.io.*;

public class MainActivity extends Activity {
    LinearLayout root, content;
    TextView status, storage;
    static final int PICK=100;

    int bg=Color.rgb(10,12,17), panel=Color.rgb(21,24,32), accent=Color.rgb(145,105,255);
    public void onCreate(Bundle b){super.onCreate(b); build(); updateStorage();}
    TextView text(String s,int size,int color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setPadding(0,6,0,6); return t; }
    void build(){
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(20,22,20,16); root.setBackgroundColor(bg);
        TextView brand=text("DANZ HOSTING",25,Color.WHITE); brand.setTypeface(null,1); root.addView(brand);
        root.addView(text("LOCAL BOT SERVER  •  ANDROID",11,0xff9b9eaa));
        status=text("●  SERVER READY",13,0xff61d995); status.setPadding(0,18,0,18); root.addView(status);
        ScrollView scroll=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(1); scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        card("SERVER OVERVIEW","Bots berjalan di perangkat ini. Jaga aplikasi tetap aktif agar proses tidak dihentikan Android.");
        card("DISCORD BOT","Kelola folder source bot Discord. Runtime Node.js belum disertakan pada starter ini; integrasi runtime diperlukan sebelum menjalankan source.");
        card("WHATSAPP BOT","Siapkan source Baileys dan sesi login. Simpan kredensial secara privat; jangan bagikan folder session.");
        Button files=button("PILIH FILE BOT (ZIP)"); files.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/zip");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);}); content.addView(files);
        Button folder=button("BUKA FOLDER PENYIMPANAN"); folder.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);startActivityForResult(i,101);}); content.addView(folder);
        storage=text("Storage: checking…",12,0xffb8bbc6); content.addView(storage);
        card("STATUS BUILD","APK debug dibuat otomatis melalui GitHub Actions. Lihat tab Actions → workflow → Artifacts.");
        setContentView(root);
    }
    void card(String title,String body){
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(16,14,16,14); box.setBackgroundColor(panel);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=12; content.addView(box,p);
        TextView h=text(title,14,accent); h.setTypeface(null,1); box.addView(h); box.addView(text(body,13,0xffd5d7df));
    }
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff6550b8)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;b.setLayoutParams(p);return b;}
    void updateStorage(){ File f=getFilesDir(); long total=f.getTotalSpace()/1024/1024, free=f.getUsableSpace()/1024/1024; storage.setText("Penyimpanan aplikasi: "+(total-free)+" MB digunakan • "+free+" MB tersedia"); }
    protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(c==RESULT_OK&&d!=null&&r==PICK){Uri u=d.getData();status.setText("● ZIP dipilih: "+u.getLastPathSegment()+" — belum diekstrak");} }
}
