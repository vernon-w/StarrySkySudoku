package com.bird.starryskysudoku.dialog;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Window;

import androidx.annotation.NonNull;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.music.PlayMusic;

import java.util.concurrent.BlockingDeque;

public class MyDialog extends Dialog {
    private int mLayout;
    private Context mContext;

    private static final String TAG = "MyDialog";

    public MyDialog(@NonNull Context context, int layout, int style, int gravity) {
        super(context,style);
        setContentView(layout);
        this.mLayout = layout;
        this.mContext = context;
        Window window = getWindow();
        window.getAttributes().windowAnimations= R.style.SlideInFromBottomDialogAnimation;
    }

    @Override
    public boolean onKeyDown(int keyCode, @NonNull KeyEvent event) {
        Log.d(TAG, "onKeyDown:");
        if(keyCode == KeyEvent.KEYCODE_BACK) {
            if (mLayout == R.layout.dialog_passcheck || mLayout == R.layout.dialog_settings) {
                dismiss();
                PlayMusic.getInstance().stopDialogShow();
                return super.onKeyDown(keyCode, event);
            } else {
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void show() {
        Log.d(TAG, "show:");
        super.show();
    }

    @Override
    public void dismiss() {
        Log.d(TAG, "dismiss:");
        super.dismiss();
    }

    @Override
    public void cancel() {
        Log.d(TAG, "cancel:");
        super.cancel();
        if (mLayout != R.layout.dialog_pause) {
            PlayMusic.getInstance().stopDialogShow();
        }
    }
}
