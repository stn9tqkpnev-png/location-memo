package com.workbenchnote.locationmemo;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
public class BootReceiver extends BroadcastReceiver {
    public void onReceive(Context context, Intent intent){
        String action = intent.getAction();
        if(Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){
            Intent svc = new Intent(context, ServerService.class);
            if(Build.VERSION.SDK_INT>=26) context.startForegroundService(svc);
            else context.startService(svc);
        }
    }
}
