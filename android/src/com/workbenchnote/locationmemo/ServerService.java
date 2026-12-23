package com.workbenchnote.locationmemo;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
public class ServerService extends Service {
    private ServerSocket server;
    private volatile boolean running;
    public IBinder onBind(Intent i){ return null; }
    public int onStartCommand(Intent intent, int flags, int startId){
        NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            nm.createNotificationChannel(new NotificationChannel("loc","位置メモ",NotificationManager.IMPORTANCE_LOW));
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(this,"loc") : new Notification.Builder(this);
        Notification n = b.setContentTitle("位置メモ")
            .setContentText("時計からの位置を受け付けています")
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentIntent(pi).build();
        startForeground(1,n);
        if(!running){ running=true; new Thread(new Runnable(){public void run(){serve();}}).start(); }
        return START_STICKY;
    }
    private void serve(){
        try{
            server = new ServerSocket(8765, 50, InetAddress.getByName("127.0.0.1"));
            while(running){
                final Socket s = server.accept();
                new Thread(new Runnable(){public void run(){handle(s);}}).start();
            }
        }catch(Exception e){}
    }
    private void handle(Socket s){
        try{
            s.setSoTimeout(10000);
            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8"));
            String line = br.readLine();
            if(line==null){ s.close(); return; }
            int len = 0;
            String h;
            while((h=br.readLine())!=null && h.length()>0){
                if(h.toLowerCase().startsWith("content-length:"))
                    len = Integer.parseInt(h.substring(15).trim());
            }
            char[] buf = new char[len];
            int got = 0;
            while(got<len){ int r=br.read(buf,got,len-got); if(r<0)break; got+=r; }
            String body = new String(buf,0,got);
            boolean ok = false;
            if(line.startsWith("POST /save")){
                JSONObject o = new JSONObject(body);
                double lat = o.getDouble("lat"), lng = o.getDouble("lng");
                long time = o.optLong("time", System.currentTimeMillis());
                Store.add(this, lat, lng, time);
                ok = true;
            } else if(line.startsWith("GET /")){
                ok = true;
            }
            String resp = ok ? "{\"ok\":true}" : "{\"ok\":false}";
            OutputStream os = s.getOutputStream();
            os.write(("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: "
                + resp.length() + "\r\nConnection: close\r\n\r\n" + resp).getBytes("UTF-8"));
            os.flush(); s.close();
        }catch(Exception e){ try{s.close();}catch(Exception e2){} }
    }
    public void onDestroy(){
        running=false;
        try{ if(server!=null) server.close(); }catch(Exception e){}
        super.onDestroy();
    }
}
