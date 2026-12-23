package com.danz.hosting;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.Manifest;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    static final int BG=0xff090b11, SIDE=0xff10141e, CARD=0xff171c28, CARD2=0xff20283a, PURPLE=0xff9675ff, TEXT=0xfff4f5fa, MUTED=0xff9ba4b5, GREEN=0xff4bd69a, RED=0xffff707b;
    LinearLayout root, top, content, drawer;
    FrameLayout frame;
    TextView title, subtitle, runtimeStatus;
    String current="Overview";
    File hostRoot, projectsDir, logsDir;
    boolean drawerOpen=false;
    final ArrayList<String> logs=new ArrayList<>();
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        hostRoot=new File(Environment.getExternalStorageDirectory(),"DANZ-HOSTING");
        projectsDir=new File(hostRoot,"Projects"); logsDir=new File(hostRoot,"Logs");
        hostRoot.mkdirs(); projectsDir.mkdirs(); logsDir.mkdirs();
        if (Build.VERSION.SDK_INT>=23 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE},9);
        shell();
    }
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void shell(){
        frame=new FrameLayout(this);frame.setBackgroundColor(BG);
        root=col();frame.addView(root);
        top=row();top.setPadding(16,16,16,14);top.setBackgroundColor(BG);
        TextView menu=label("☰",27,TEXT);top.addView(menu);menu.setPadding(0,0,18,0);menu.setOnClickListener(v->toggleDrawer());
        LinearLayout brand=col();TextView b=label("DANZ HOSTING",20,TEXT);b.setTypeface(null,Typeface.BOLD);brand.addView(b);brand.addView(label("LOCAL DEPLOYMENT PANEL",9,MUTED));top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        runtimeStatus=label("● LOCAL",11,GREEN);top.addView(runtimeStatus);root.addView(top);
        ScrollView scroll=new ScrollView(this);content=col();content.setPadding(16,12,16,28);scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(frame);render();
    }
    void toggleDrawer(){
        if(drawerOpen){frame.removeView(drawer);drawerOpen=false;return;}
        drawerOpen=true;drawer=col();drawer.setPadding(12,14,12,14);drawer.setBackground(shape(SIDE,18));
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.72),-1,Gravity.LEFT|Gravity.TOP);p.topMargin=78;p.bottomMargin=12;p.leftMargin=8;frame.addView(drawer,p);
        String[] items={"Overview","Projects","Deployments","Templates","Console","Files","Backups","Environment","Settings"};
        for(String item:items){TextView t=label((item.equals(current)?"●  ":"     ")+item,15,item.equals(current)?TEXT:MUTED);t.setPadding(12,15,8,15);if(item.equals(current))t.setBackground(shape(CARD2,12));drawer.addView(t);t.setOnClickListener(v->{current=item;toggleDrawer();render();});}
    }
    void heading(String h,String s){TextView t=label(h,25,TEXT);t.setTypeface(null,Typeface.BOLD);content.addView(t);TextView st=label(s,12,MUTED);st.setPadding(0,5,0,18);content.addView(st);}
    void card(String h,String value,String note){LinearLayout c=col();c.setPadding(16,15,16,15);c.setBackground(shape(CARD,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=11;content.addView(c,p);c.addView(label(h.toUpperCase(Locale.ROOT),10,MUTED));TextView v=label(value,25,TEXT);v.setTypeface(null,Typeface.BOLD);v.setPadding(0,7,0,4);c.addView(v);c.addView(label(note,11,MUTED));}
    void button(String text,Runnable action){TextView b=label(text,14,Color.WHITE);b.setGravity(Gravity.CENTER);b.setTypeface(null,Typeface.BOLD);b.setPadding(14,16,14,16);b.setBackground(shape(PURPLE,13));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;content.addView(b,p);b.setOnClickListener(v->action.run());}
    void render(){content.removeAllViews();
        switch(current){
            case "Overview":
                heading("Overview","Your phone. Your projects. Your runtime.");
                card("Projects",String.valueOf(projectCount()),"Project folders in "+hostRoot.getAbsolutePath());
                card("Active deployments",String.valueOf(activeCount()),"Managed by the embedded Node.js runtime");
                card("Storage used",human(hostRoot.getTotalSpace()-hostRoot.getUsableSpace()),"Shared internal storage");
                card("Runtime","Node.js 18.20.4","Embedded native runtime • ARM64");
                button("+ Create project",this::createProject);
                button("Import project ZIP",this::pickZip);
                button("Start runtime service",this::startRuntime);
                button("Open deployments",()->go("Deployments"));
                break;
            case "Projects": heading("Projects","Source folders stored on shared internal storage");button("+ New project",this::createProject);listProjects(false);break;
            case "Deployments": heading("Deployments","Run project entry points inside Node.js worker threads");button("+ Import ZIP",this::pickZip);listProjects(true);break;
            case "Templates":
                heading("Templates","Starter source folders");
                button("Discord.js bot template",()->template("discord-bot","discord.js"));
                button("WhatsApp Baileys template",()->template("whatsapp-bot","@whiskeysockets/baileys"));
                button("Generic Node.js app",()->template("node-app",""));
                break;
            case "Console":
                heading("Console","Runtime and project logs");
                button("Refresh logs",()->{loadLogs();render();});
                TextView log=label(readAllLogs(),11,0xffd6dced);log.setPadding(14,14,14,14);log.setBackground(shape(0xff05070b,12));content.addView(log);
                break;
            case "Files":
                heading("File manager","Shared folder: "+hostRoot.getAbsolutePath());
                button("Open shared folder in file manager",()->{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADANZ-HOSTING"),"*/*");i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{startActivity(i);}catch(Exception e){toast("Gunakan File Manager: Internal storage/DANZ-HOSTING");}});
                listProjects(false);break;
            case "Backups":
                heading("Backups","Create local ZIP snapshots");
                button("Backup all projects",this::backupAll);
                File backup=new File(hostRoot,"Backups");File[] bs=backup.listFiles();if(bs!=null)for(File f:bs)content.addView(label("• "+f.getName(),13,MUTED));
                break;
            case "Environment":
                heading("Environment","Project environment variables");
                content.addView(label("Create a .env file inside each project. Keep bot tokens private. Never upload .env or WhatsApp session files to public repositories.",13,MUTED));
                button("Create .env for selected project",this::createEnv);
                break;
            default:
                heading("Settings","DANZ HOSTING V3");
                card("Storage root",hostRoot.getAbsolutePath(),"Shared internal storage");
                card("Runtime limitations","One embedded Node runtime","Deployments are isolated with worker_threads. Native npm modules must be Android-compatible.");
                content.addView(label("The Android OS may stop background work. Keep the foreground notification visible and disable battery optimization only through normal device settings if appropriate.",12,MUTED));
        }
    }
    void go(String p){current=p;render();}
    int projectCount(){File[] f=projectsDir.listFiles();int n=0;if(f!=null)for(File x:f)if(x.isDirectory())n++;return n;}
    int activeCount(){return 0;}
    String human(long n){return String.format(Locale.US,"%.1f MB",n/1048576.0);}
    void listProjects(boolean deploy){File[] fs=projectsDir.listFiles();if(fs==null)return;Arrays.sort(fs,Comparator.comparing(File::getName));for(File f:fs){if(!f.isDirectory())continue;LinearLayout c=col();c.setPadding(14,13,14,13);c.setBackground(shape(CARD,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;content.addView(c,p);TextView n=label(f.getName(),15,TEXT);n.setTypeface(null,Typeface.BOLD);c.addView(n);c.addView(label(entryFor(f),10,MUTED));if(deploy){TextView start=label("▶  START",12,GREEN);start.setPadding(0,12,0,4);c.addView(start);start.setOnClickListener(v->startProject(f));TextView stop=label("■  STOP",12,RED);c.addView(stop);stop.setOnClickListener(v->stopProject(f));}}}
    String entryFor(File f){File p=new File(f,"package.json");return p.exists()?"package.json":"main.js / index.js";}
    void createProject(){EditText e=new EditText(this);e.setSingleLine(true);e.setHint("project-name");new AlertDialog.Builder(this).setTitle("Create project").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Create",(d,w)->makeProject(e.getText().toString())).show();}
    void makeProject(String raw){String n=safe(raw);if(n.isEmpty()){toast("Nama project tidak valid");return;}File f=new File(projectsDir,n);if(f.exists()){toast("Project sudah ada");return;}f.mkdirs();write(new File(f,"main.js"),"console.log('DANZ HOSTING project started: "+n+"');\n");write(new File(f,"package.json"),"{\n  \"name\": \""+n+"\",\n  \"version\": \"1.0.0\",\n  \"main\": \"main.js\"\n}\n");go("Projects");}
    void template(String name,String dep){File f=new File(projectsDir,name);if(f.exists()){toast("Template sudah ada");return;}f.mkdirs();String code=dep.equals("discord.js")?"const { Client, GatewayIntentBits } = require('discord.js');\nconst client = new Client({ intents: [GatewayIntentBits.Guilds] });\nclient.once('ready', () => console.log('Discord bot online: ' + client.user.tag));\nclient.login(process.env.DISCORD_TOKEN);\n":dep.contains("baileys")?"const { default: makeWASocket, useMultiFileAuthState } = require('@whiskeysockets/baileys');\n(async()=>{ const { state, saveCreds } = await useMultiFileAuthState('./auth'); const sock=makeWASocket({ auth: state }); sock.ev.on('creds.update', saveCreds); sock.ev.on('connection.update', u => console.log('WhatsApp:', u.connection)); })();\n":"console.log('Hello from DANZ HOSTING Node.js');\n";
        write(new File(f,"main.js"),code);String pkg="{\n  \"name\": \""+name+"\",\n  \"version\": \"1.0.0\",\n  \"main\": \"main.js\""+(dep.isEmpty()?"":",\n  \"dependencies\": { \""+dep+"\": \"latest\" }")+"\n}\n";write(new File(f,"package.json"),pkg);toast("Template dibuat. Sertakan node_modules agar dependency tersedia di Android.");go("Projects");}
    void pickZip(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/zip");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==42&&c==RESULT_OK&&d!=null){String name="deployment";try(android.database.Cursor cur=getContentResolver().query(d.getData(),null,null,null,null)){if(cur!=null&&cur.moveToFirst()){int ix=cur.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);if(ix>=0)name=cur.getString(ix);}}catch(Exception ignored){}if(name.toLowerCase().endsWith(".zip"))name=name.substring(0,name.length()-4);File dest=new File(projectsDir,safe(name));dest.mkdirs();try(InputStream in=getContentResolver().openInputStream(d.getData())){unzip(in,dest);toast("Project imported and extracted");}catch(Exception e){toast("Import gagal: "+e.getMessage());}go("Projects");}}
    void unzip(InputStream input,File dest)throws Exception{try(ZipInputStream zis=new ZipInputStream(new BufferedInputStream(input))){ZipEntry e;byte[] buf=new byte[8192];String rootPath=dest.getCanonicalPath()+File.separator;while((e=zis.getNextEntry())!=null){File out=new File(dest,e.getName());String canonical=out.getCanonicalPath();if(!canonical.startsWith(rootPath))throw new SecurityException("ZIP path tidak aman");if(e.isDirectory())out.mkdirs();else{File parent=out.getParentFile();if(parent!=null)parent.mkdirs();try(FileOutputStream fos=new FileOutputStream(out)){int n;while((n=zis.read(buf))>0)fos.write(buf,0,n);}}zis.closeEntry();}}}
    void startRuntime(){try{Intent i=new Intent(this,NodeHostService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);runtimeStatus.setText("● RUNTIME STARTING");toast("Node.js manager dimulai. Periksa Console.");}catch(Exception e){toast("Runtime gagal: "+e.getMessage());}}
    void startProject(File f){startRuntime();new Thread(()->{try{Thread.sleep(1800);URL u=new URL("http://127.0.0.1:37291/start?name="+URLEncoder.encode(f.getName(),"UTF-8"));HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setRequestMethod("POST");c.setConnectTimeout(2500);c.setReadTimeout(5000);int code=c.getResponseCode();runOnUiThread(()->toast(code==200?"Project start diminta":"Manager belum siap / project gagal start"));c.disconnect();}catch(Exception e){runOnUiThread(()->toast("Node manager belum siap: "+e.getMessage()));}}).start();}
    void stopProject(File f){new Thread(()->{try{URL u=new URL("http://127.0.0.1:37291/stop?name="+URLEncoder.encode(f.getName(),"UTF-8"));HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setRequestMethod("POST");c.setConnectTimeout(2500);int code=c.getResponseCode();runOnUiThread(()->toast(code==200?"Stop diminta":"Manager belum siap"));c.disconnect();}catch(Exception e){runOnUiThread(()->toast("Manager belum siap"));}}).start();}
    void backupAll(){File dir=new File(hostRoot,"Backups");dir.mkdirs();File out=new File(dir,"backup-"+System.currentTimeMillis()+".zip");try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(out))){zipFolder(projectsDir,projectsDir,z);}catch(Exception e){toast("Backup gagal: "+e.getMessage());return;}toast("Backup dibuat: "+out.getName());}
    void zipFolder(File base,File f,ZipOutputStream z)throws Exception{File[] a=f.listFiles();if(a==null)return;for(File x:a){if(x.isDirectory())zipFolder(base,x,z);else{z.putNextEntry(new ZipEntry(base.toURI().relativize(x.toURI()).getPath()));try(FileInputStream in=new FileInputStream(x)){byte[] b=new byte[8192];int n;while((n=in.read(b))>0)z.write(b,0,n);}z.closeEntry();}}}
    void createEnv(){EditText e=new EditText(this);e.setHint("project-name");new AlertDialog.Builder(this).setTitle("Project .env").setView(e).setPositiveButton("Create",(d,w)->{File f=new File(projectsDir,safe(e.getText().toString()));if(!f.exists())f.mkdirs();write(new File(f,".env"),"# Keep this file private\nDISCORD_TOKEN=\n");toast(".env dibuat");}).setNegativeButton("Cancel",null).show();}
    String safe(String s){return s==null?"":s.trim().replaceAll("[^A-Za-z0-9_-]","-");}
    void write(File f,String s){try{File p=f.getParentFile();if(p!=null)p.mkdirs();try(FileOutputStream o=new FileOutputStream(f)){o.write(s.getBytes("UTF-8"));}}catch(Exception e){toast("File error: "+e.getMessage());}}
    void loadLogs(){}
    String readAllLogs(){StringBuilder b=new StringBuilder("DANZ HOSTING V3\nRuntime log folder: ").append(logsDir).append("\n");File[] fs=logsDir.listFiles();if(fs!=null)for(File f:fs){b.append("\n--- ").append(f.getName()).append(" ---\n");try(BufferedReader r=new BufferedReader(new FileReader(f))){String line;while((line=r.readLine())!=null)b.append(line).append('\n');}catch(Exception ignored){}}return b.toString();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
