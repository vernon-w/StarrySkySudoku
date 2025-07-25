package com.bird.starryskysudoku.dialog;

import android.content.Context;
import android.text.Layout;
import android.view.Gravity;

import com.bird.starryskysudoku.R;

public class MyDialogManager {
    private static volatile MyDialogManager mMyDialogManager = null;
    private Layout mLayout;

    /*单例模式，双重检查锁（DCL）解决线程安全，实现懒汉式*/
    private MyDialogManager() {
    }

    public static MyDialogManager getInstance() {
        if (mMyDialogManager == null) {
            synchronized (MyDialogManager.class) {
                if (mMyDialogManager == null) {
                    mMyDialogManager = new MyDialogManager();
                }
            }
        }
        return mMyDialogManager;
    }

    public MyDialog initView(Context context, int layout) {
        return new MyDialog(context, layout, R.style.MyDialog, Gravity.CENTER);
    }

    public void show(MyDialog dialog) {
        if (dialog != null) {
            if (!dialog.isShowing()) {
                dialog.show();
            }
        }
    }

    public void hide(MyDialog dialog) {
        if (dialog!= null) {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        }
    }
}
