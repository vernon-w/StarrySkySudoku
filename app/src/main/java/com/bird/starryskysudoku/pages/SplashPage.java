package com.bird.starryskysudoku.pages;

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
        },1500);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        PlayMusic.getInstance().release();
    }
}