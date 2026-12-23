package com.workbenchnote.locationmemo;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
public class Store {
    public static class Item {
        public double lat, lng; public long time;
        Item(double a, double b, long t){lat=a;lng=b;time=t;}
    }
    private static SharedPreferences prefs(Context c){
        return c.getSharedPreferences("history", Context.MODE_PRIVATE);
    }
    public static synchronized void add(Context c, double lat, double lng, long time){
        try{
            JSONArray arr = new JSONArray(prefs(c).getString("items","[]"));
            JSONObject o = new JSONObject();
            o.put("lat",lat); o.put("lng",lng); o.put("time",time);
            JSONArray out = new JSONArray();
            out.put(o);
            for(int i=0;i<arr.length() && i<199;i++) out.put(arr.get(i));
            prefs(c).edit().putString("items",out.toString()).apply();
        }catch(Exception e){}
    }
    public static synchronized List<Item> list(Context c){
        List<Item> r = new ArrayList<Item>();
        try{
            JSONArray arr = new JSONArray(prefs(c).getString("items","[]"));
            for(int i=0;i<arr.length();i++){
                JSONObject o = arr.getJSONObject(i);
                r.add(new Item(o.getDouble("lat"),o.getDouble("lng"),o.getLong("time")));
            }
        }catch(Exception e){}
        return r;
    }
    public static synchronized void remove(Context c, int index){
        try{
            JSONArray arr = new JSONArray(prefs(c).getString("items","[]"));
            JSONArray out = new JSONArray();
            for(int i=0;i<arr.length();i++) if(i!=index) out.put(arr.get(i));
            prefs(c).edit().putString("items",out.toString()).apply();
        }catch(Exception e){}
    }
}
