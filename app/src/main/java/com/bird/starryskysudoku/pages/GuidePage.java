package com.bird.starryskysudoku.pages;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.database.ProblemDao;
import com.bird.starryskysudoku.entity.ProblemData;
import com.bird.starryskysudoku.entity.TagData;
import com.bird.starryskysudoku.music.PlayMusic;
import com.bird.starryskysudoku.view.BroadView;

public class GuidePage extends AppCompatActivity {
    private static final String SHARED_PREFERENCES_NAME = "firstcome";
    private static final String DATABASE_NAME = "sudoku.db";
    private static final String FIRST = "first";
    private static final String TAG = "GuidePage";
    BroadView mBroadView;
    TextView mGuideText;
    ConstraintLayout[] mGuides = new ConstraintLayout[5];
    ConstraintLayout mFinalGuide;
    SQLiteDatabase mDatabase;
    SharedPreferences mFirstComeSharedPrefs;
    ProblemData[][] mProblemData;
    TagData[][] mTagData = new TagData[9][9];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guidepage);

        mBroadView = findViewById(R.id.guide_broad);
        PlayMusic.getInstance().playBGM();
        mGuides[0] = findViewById(R.id.guide_1);
        mGuides[1] = findViewById(R.id.guide_2);
        mGuides[2] = findViewById(R.id.guide_3);
        mGuides[3] = findViewById(R.id.guide_4);
        mGuides[4] = findViewById(R.id.guide_5);
        mFinalGuide = findViewById(R.id.guide_6);
        mGuideText = findViewById(R.id.guide_text);
        mFirstComeSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        initBroad();
        initTouch();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finishAffinity();
        }
        return super.onKeyDown(keyCode, event);
    }

    public void initBroad() {
        String databasePath = getDatabasePath(DATABASE_NAME).toString();
        mDatabase = SQLiteDatabase.openDatabase(databasePath, null,
                SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
        mProblemData = (new ProblemDao()).getProblemData(mDatabase, "1");
        mBroadView.initData(mProblemData);
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (mProblemData[i][j].value.equals("0")) {
                    mTagData[i][j] = new TagData();
                }
            }
        }
        mBroadView.initTagData(mTagData);
        mBroadView.invalidate();
    }

    public void initTouch() {
        mGuideText.startAnimation(AnimationUtils.loadAnimation(this, R.anim.guide_text));
        for (int i=0; i<5; i++) {
            final int I = i;
            mGuides[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PlayMusic.getInstance().playButtonTap();
                    /*Log.d("aaa"," I:"+I);*/
                    mGuides[I].setVisibility(View.GONE);
                    if (I == 4) {
                        //mGuides[I].setVisibility(View.VISIBLE);
                        mFinalGuide.setVisibility(View.VISIBLE);

                    } else {
                        mGuides[I + 1].setVisibility(View.VISIBLE);
                    }
                }
            });
        }
        mFinalGuide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                /*更新 mFirstComeSharedPrefs 为 false*/
                mFirstComeSharedPrefs.edit().putBoolean(FIRST, false).commit();
                startActivity(new Intent(GuidePage.this, MapPage.class));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        PlayMusic.getInstance().playBGM();
    }

    @Override
    protected void onPause() {
        super.onPause();
        PlayMusic.getInstance().stopBGM();
    }
}