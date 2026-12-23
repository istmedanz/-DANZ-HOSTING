package com.danz.hosting;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.database.Cursor;
import android.provider.OpenableColumns;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    final int BG=0xff0b0d12, PANEL=0xff151923, PANEL2=0xff1b2030, PURPLE=0xff9875ff, MUTED=0xff9da5b5, GREEN=0xff55d69e;
    LinearLayout base, body, nav;
    TextView pageTitle, statusLine;
    String page="Overview";
    final ArrayList<String> projects=new ArrayList<>();
    final HashMap<String,String> states=new HashMap<>();
    File home;
    static final int PICK_ZIP=44;
    @Override public void onCreate(Bundle b){super.onCreate(b); home=new File(getFilesDir(),"deployments");home.mkdirs(); showShell();}
    TextView txt(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void showShell(){
        base=vertical();base.setBackgroundColor(BG);
        LinearLayout top=horizontal();top.setPadding(18,18,18,14);
        TextView brand=txt("DANZ HOSTING",22,Color.WHITE);brand.setTypeface(null,1);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView dot=txt("● LOCAL",11,GREEN);top.addView(dot);base.addView(top);
        LinearLayout shell=horizontal();base.addView(shell,new LinearLayout.LayoutParams(-1,0,1));
        nav=vertical();nav.setPadding(10,8,6,8);nav.setBackgroundColor(0xff10131b);shell.addView(nav,new LinearLayout.LayoutParams(122,-1));
        ScrollView sc=new ScrollView(this);body=vertical();body.setPadding(14,14,14,24);sc.addView(body);shell.addView(sc,new LinearLayout.LayoutParams(0,-1,1));
        String[] menus={"Overview","Projects","Deployments","Templates","Console","Files","Backups","Environment","Settings"};
        for(String m:menus){TextView item=txt(m,13, m.equals(page)?Color.WHITE:MUTED);item.setPadding(10,14,4,14);if(m.equals(page))item.setBackground(bg(PANEL2,12));item.setOnClickListener(v->{page=m;showShell();});nav.addView(item);}
        renderPage();setContentView(base);
    }
    void heading(String title,String sub){TextView h=txt(title,24,Color.WHITE);h.setTypeface(null,1);body.addView(h);TextView s=txt(sub,12,MUTED);s.setPadding(0,5,0,16);body.addView(s);}
    void card(String title,String value,String sub){LinearLayout c=vertical();c.setPadding(14,14,14,14);c.setBackground(bg(PANEL,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;body.addView(c,p);c.addView(txt(title,12,MUTED));TextView v=txt(value,23,Color.WHITE);v.setTypeface(null,1);c.addView(v);c.addView(txt(sub,11,MUTED));}
    Button action(String label,Runnable r){Button b=new Button(this);b.setText(label);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PURPLE));b.setOnClickListener(v->r.run());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;body.addView(b,p);return b;}
    void renderPage(){body.removeAllViews();
        switch(page){
        case "Overview":
            heading("Overview","Manage your local deployments");
            card("PROJECTS",String.valueOf(countProjects()),"Stored on this device");
            card("RUNNING",String.valueOf(countState("RUNNING")),"Local process status");
            card("STORAGE",mb(home.getTotalSpace()-home.getUsableSpace())+" MB","App-private storage");
            card("HOST STATUS","LOCAL DEVICE","Android background execution may be restricted");
            action("+ Create project",()->createProject());
            action("Import ZIP deployment",()->pickZip());
            action("Open deployments",()->go("Deployments"));
            break;
        case "Projects":
            heading("Projects","Your local source projects");
            action("+ New project",()->createProject());
            listProjects(false);break;
        case "Deployments":
            heading("Deployments","Start and manage project deployments");
            action("+ Import ZIP",()->pickZip());
            listProjects(true);break;
        case "Templates":
            heading("Templates","Create a project workspace");
            action("Discord.js project",()->createNamed("discord-bot"));
            action("WhatsApp Baileys project",()->createNamed("whatsapp-bot"));
            action("Node.js application",()->createNamed("node-app"));
            action("Python project (files only)",()->createNamed("python-app"));
            break;
        case "Console":
            heading("Console","Local activity console");
            TextView console=txt("DANZ HOSTING local manager ready.\nProject files are stored in the app's private directory.\nNode.js execution runtime is not bundled in this build.\n",12,0xffcbd3e1);console.setPadding(12,16,12,16);console.setBackground(bg(0xff080a0f,12));body.addView(console);
            break;
        case "Files":
            heading("Files","Browse local project folders");
            action("Open app storage folder",()->showPath(home));
            listProjects(false);break;
        case "Backups":
            heading("Backups","Local backup workspace");
            action("Create backup folder",()->{File f=new File(home,"backups");f.mkdirs();toast("Backup folder ready");});
            body.addView(txt("Backups are local folders. ZIP export/restore is not implemented in this build.",12,MUTED));break;
        case "Environment":
            heading("Environment","Project configuration");
            body.addView(txt("Store secrets in private project configuration. Never share bot tokens or WhatsApp session files.",13,MUTED));break;
        default:
            heading("Settings","DANZ HOSTING preferences");
            body.addView(txt("Storage root: "+home.getAbsolutePath(),12,MUTED));
            body.addView(txt("Execution: file manager mode. A compatible Android Node.js runtime is still required for live bot processes.",12,MUTED));
        }
    }
    void go(String p){page=p;showShell();}
    int countProjects(){File[] f=home.listFiles();int n=0;if(f!=null)for(File x:f)if(x.isDirectory()&&!x.getName().equals("backups"))n++;return n;}
    int countState(String s){int n=0;for(String v:states.values())if(v.equals(s))n++;return n;}
    long mb(long n){return n/1024/1024;}
    void listProjects(boolean controls){File[] dirs=home.listFiles();if(dirs==null)return;for(File f:dirs){if(!f.isDirectory()||f.getName().equals("backups"))continue;
        LinearLayout c=vertical();c.setPadding(12,12,12,12);c.setBackground(bg(PANEL,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=9;body.addView(c,p);
        TextView name=txt(f.getName(),15,Color.WHITE);name.setTypeface(null,1);c.addView(name);
        c.addView(txt(states.getOrDefault(f.getName(),"STOPPED")+"  •  "+f.getAbsolutePath(),10,MUTED));
        if(controls){Button start=new Button(this);start.setText("START");start.setAllCaps(false);start.setOnClickListener(v->{states.put(f.getName(),"NOT AVAILABLE");toast("Node.js runtime belum tersedia; source belum bisa dieksekusi.");renderPage();});c.addView(start);
            Button stop=new Button(this);stop.setText("STOP");stop.setAllCaps(false);stop.setOnClickListener(v->{states.put(f.getName(),"STOPPED");renderPage();});c.addView(stop);}
    }}
    void createProject(){EditText e=new EditText(this);e.setHint("Project name");new AlertDialog.Builder(this).setTitle("Create project").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Create",(d,w)->createNamed(e.getText().toString())).show();}
    void createNamed(String raw){String n=raw.trim().replaceAll("[^A-Za-z0-9_-]","-");if(n.isEmpty()){toast("Enter a project name");return;}File f=new File(home,n);if(f.exists()){toast("Project already exists");return;}f.mkdirs();new File(f,"README.txt").delete();try{write(new File(f,"README.txt"),"DANZ HOSTING project: "+n+"\nAdd your source files here.\n");}catch(Exception ignored){}toast("Project created");page="Projects";showShell();}
    void pickZip(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/zip");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_ZIP);}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==PICK_ZIP&&c==RESULT_OK&&d!=null){Uri u=d.getData();String name=queryName(u);if(name.toLowerCase().endsWith(".zip"))name=name.substring(0,name.length()-4);File target=new File(home,name.replaceAll("[^A-Za-z0-9_-]","_"));target.mkdirs();try(InputStream in=getContentResolver().openInputStream(u);FileOutputStream out=new FileOutputStream(new File(target,"source.zip"))){byte[] b=new byte[8192];int n;while((n=in.read(b))>0)out.write(b,0,n);toast("ZIP copied to "+target.getName()+" (not extracted)");}catch(Exception e){toast("Import failed: "+e.getMessage());}page="Deployments";showShell();}}
    String queryName(Uri u){String n="deployment";try(Cursor c=getContentResolver().query(u,null,null,null,null)){if(c!=null&&c.moveToFirst()){int x=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(x>=0)n=c.getString(x);}}catch(Exception ignored){}return n;}
    void showPath(File f){new AlertDialog.Builder(this).setTitle("Storage location").setMessage(f.getAbsolutePath()).setPositiveButton("OK",null).show();}
    void write(File f,String s)throws Exception{try(FileOutputStream o=new FileOutputStream(f)){o.write(s.getBytes("UTF-8"));}}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
