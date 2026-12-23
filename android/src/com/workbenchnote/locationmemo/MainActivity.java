package com.workbenchnote.locationmemo;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class MainActivity extends Activity {
    private ListView listView;
    private TextView header;
    private List<Store.Item> items = new ArrayList<Store.Item>();
    private Handler handler = new Handler();
    private Runnable refresh = new Runnable(){public void run(){ reload(); handler.postDelayed(this,3000); }};
    protected void onCreate(Bundle b){
        super.onCreate(b);
        if(Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
        Intent svc = new Intent(this, ServerService.class);
        if(Build.VERSION.SDK_INT>=26) startForegroundService(svc); else startService(svc);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(18,18,18));
        header = new TextView(this);
        header.setTextSize(18);
        header.setPadding(32,32,32,16);
        header.setTextColor(Color.WHITE);
        root.addView(header);
        listView = new ListView(this);
        listView.setDivider(null);
        listView.setPadding(24,8,24,24);
        root.addView(listView, new LinearLayout.LayoutParams(-1,-1));
        setContentView(root);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            public void onItemClick(AdapterView<?> p, View v, int pos, long id){
                Store.Item it = items.get(pos);
                String url = "https://www.google.com/maps?q="
                    + String.format(Locale.US,"%.6f,%.6f",it.lat,it.lng);
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener(){
            public boolean onItemLongClick(AdapterView<?> p, View v, int pos, long id){
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("削除しますか？")
                    .setMessage("この履歴を削除します。")
                    .setPositiveButton("削除", new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d,int w){ Store.remove(MainActivity.this,pos); reload(); }
                    })
                    .setNegativeButton("やめる", null)
                    .show();
                return true;
            }
        });
    }
    private void reload(){
        items = Store.list(this);
        header.setText(items.isEmpty()
            ? "位置メモ\nまだ保存がありません。時計でSCANを押してください。"
            : "位置メモ（"+items.size()+"件）\nマップでGoogleマップを開きます");
        List<String> labels = new ArrayList<String>();
        SimpleDateFormat f = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN);
        for(Store.Item it: items){
            labels.add(f.format(new Date(it.time))+"\n"
                + String.format(Locale.US,"%.6f, %.6f",it.lat,it.lng));
        }
        listView.setAdapter(new BaseAdapter(){
            public int getCount(){return labels.size();}
            public Object getItem(int i){return labels.get(i);}
            public long getItemId(int i){return i;}
            public View getView(final int i, View cv, ViewGroup parent){
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(36,36,24,36);
                row.setMinimumHeight(190);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.rgb(38,38,38));
                bg.setCornerRadius(36);
                bg.setStroke(3, Color.rgb(31,138,112));
                row.setBackground(bg);
                TextView tv = new TextView(MainActivity.this);
                tv.setText(labels.get(i));
                tv.setTextSize(15);
                tv.setTextColor(Color.WHITE);
                tv.setLineSpacing(6,1.15f);
                tv.setPadding(0,4,0,10);
                row.addView(tv, new LinearLayout.LayoutParams(0,-2,1));
                Button map = new Button(MainActivity.this);
                map.setText("マップ");
                map.setTextSize(12);
                map.setTextColor(Color.WHITE);
                map.setMinWidth(0);
                map.setPadding(12,6,12,6);
                GradientDrawable mbg = new GradientDrawable();
                mbg.setColor(Color.rgb(31,138,112));
                mbg.setCornerRadius(24);
                map.setBackground(mbg);
                map.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        Store.Item it = items.get(i);
                        String url = "https://www.google.com/maps?q="
                            + String.format(Locale.US,"%.6f,%.6f",it.lat,it.lng);
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    }
                });
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-2,-2);
                mlp.setMargins(12,0,12,0);
                row.addView(map, mlp);
                Button del = new Button(MainActivity.this);
                del.setText("削除");
                del.setTextSize(12);
                del.setTextColor(Color.rgb(255,180,180));
                del.setMinWidth(0);
                del.setPadding(12,6,12,6);
                GradientDrawable dbg = new GradientDrawable();
                dbg.setColor(Color.rgb(70,40,40));
                dbg.setCornerRadius(24);
                dbg.setStroke(2, Color.rgb(200,90,90));
                del.setBackground(dbg);
                del.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        new AlertDialog.Builder(MainActivity.this)
                            .setTitle("削除しますか？")
                            .setMessage("この履歴を削除します。")
                            .setPositiveButton("削除", new DialogInterface.OnClickListener(){
                                public void onClick(DialogInterface d,int w){ Store.remove(MainActivity.this,i); reload(); }
                            })
                            .setNegativeButton("やめる", null)
                            .show();
                    }
                });
                row.addView(del);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
                lp.setMargins(0,10,0,10);
                row.setLayoutParams(lp);
                return row;
            }
        });
    }
    protected void onResume(){ super.onResume(); handler.post(refresh); }
    protected void onPause(){ super.onPause(); handler.removeCallbacks(refresh); }
}
