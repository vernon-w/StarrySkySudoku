package com.bird.starryskysudoku.pages;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.database.DatabaseHelper;
import com.bird.starryskysudoku.music.PlayMusic;

import java.io.IOException;
import java.util.Locale;

public class SplashPage extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "firstcome";
    private static final String SHARED_PREFERENCES_LANGUAGE = "language";
    private static final String FIRST = "first";
    private static final String LANGUAGE = "language";
    private static final String ENGLISH = "en";
    private static final String CHINESE = "zh";
    private static final String TAG = "SplashPage";
    private SharedPreferences mFirstComeSharedPrefs;
    private SharedPreferences mLanguageSharedPrefs;
    private ConstraintLayout mSplashPageLayout;
    private boolean mIsFirstCome;
    private String mLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        mSplashPageLayout = findViewById(R.id.splash);
        mFirstComeSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        mLanguageSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_LANGUAGE, MODE_PRIVATE);
        mIsFirstCome = mFirstComeSharedPrefs.getBoolean(FIRST, true);
        mLanguage = mLanguageSharedPrefs.getString(LANGUAGE, CHINESE);

        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();

        if (mLanguage.equals(CHINESE)) {
            configuration.setLocale(new Locale(CHINESE));
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            mSplashPageLayout.setBackgroundResource(R.drawable.sudoku_default_ch);
        } else {
            configuration.setLocale(new Locale(ENGLISH));
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            mSplashPageLayout.setBackgroundResource(R.drawable.sudoku_default_eg);
        }
        /*闪屏动画，初始化动画：透明度从0到1（淡入），缩放从0.8到1（放大）*/
        ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(mSplashPageLayout,
                "alpha", 0.5f, 1f);
        /*ObjectAnimator scaleXAnim = ObjectAnimator.ofFloat(mSplashPageLayout,
                "scaleX", 0.8f, 1f);
        ObjectAnimator scaleYAnim = ObjectAnimator.ofFloat(mSplashPageLayout,
                "scaleY", 0.8f, 1f);*/

        alphaAnim.setDuration(150);
        /*scaleXAnim.setDuration(150);
        scaleYAnim.setDuration(150);*/

        alphaAnim.setRepeatCount(6);
        /*scaleXAnim.setRepeatCount(5);
        scaleYAnim.setRepeatCount(5);*/

        alphaAnim.setRepeatMode(ValueAnimator.REVERSE);
        alphaAnim.start();
        /*scaleXAnim.setRepeatMode(ValueAnimator.REVERSE);
        scaleYAnim.setRepeatMode(ValueAnimator.REVERSE);*/

        /*AnimatorSet animSet = new AnimatorSet();
        animSet.playTogether(alphaAnim);
        animSet.start();*/

        PlayMusic.getInstance().initPlayMusic(getApplication());
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        String databasePath = null;
        try {
            databasePath = databaseHelper.copyDatabase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mIsFirstCome) {
                    startActivity(new Intent(SplashPage.this,GuidePage.class));
                    overridePendingTransition(R.anim.playpage_show,R.anim.playpage_hide);
                } else {
                    startActivity(new Intent(SplashPage.this,MapPage.class));
                    overridePendingTransition(R.anim.playpage_show,R.anim.playpage_hide);
                }
            }
        },2000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        PlayMusic.getInstance().release();
    }
}