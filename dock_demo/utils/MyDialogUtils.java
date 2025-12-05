package com.newland.nsdk.dock_demo.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;

public class MyDialogUtils {
    public static void createCustomDialog(final Context context, final String title, final int layoutResId, final MyDialogCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Looper.prepare();
                AlertDialog.Builder customDialogBuilder = new AlertDialog.Builder(context);
                View view = LayoutInflater.from(context).inflate(layoutResId, null);
                callback.onInit(view);
                customDialogBuilder.setTitle(title)
                        .setView(view)
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                callback.onResult(i, view);
                            }
                        }).setNegativeButton("Cancel", null)
                        .create().show();
                Looper.loop();
            }
        }).start();
    }

    public static void createCustomDialog(final Context context, final String title, final int layoutResId, final MyDialogCallback2 callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Looper.prepare();
                AlertDialog.Builder customDialogBuilder = new AlertDialog.Builder(context);
                View view = LayoutInflater.from(context).inflate(layoutResId, null);
                customDialogBuilder.setTitle(title)
                        .setView(view)
                        .setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                callback.onResult(i, view);
                            }
                        }).setNegativeButton("Cancel", null)
                        .create().show();
                Looper.loop();
            }
        }).start();
    }






    public interface MyDialogCallback {
        void onInit(View view);

        void onResult(int id, View view);
    }

    public interface MyDialogCallback2 {
        void onResult(int id, View view);
    }
}
