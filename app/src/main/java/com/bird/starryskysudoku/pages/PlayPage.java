package com.bird.starryskysudoku.pages;

import android.animation.AnimatorSet;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bird.starryskysudoku.database.HistoryDao;
import com.bird.starryskysudoku.dialog.MyDialog;
import com.bird.starryskysudoku.entity.ProblemData;
import com.bird.starryskysudoku.entity.TagData;
import com.bird.starryskysudoku.view.BroadView;

public class PlayPage extends AppCompatActivity {
    public static final String DATABASE_NAME = "sudoku.db";
    private static final String SHARED_PREFERENCES_NAME = "music_set";
    private static final String MUSIC = "music";
    private static final String AUDIO = "audio";
    public static final int SELECT_NONE = 0;
    public static final int SELECT_ON = 1;
    public static final int BE_SELECTED = -1;
    public static final int WRONG = 2;
    public static final int PROBLEM = 1;
    public static final int EMPTY = 0;
    static final int NUMBER = 0;
    static final int TAG = 1;
    static boolean mMusicIsOpened = true;
    static boolean mAudioIsOpened = true;
    boolean mTagMode = false;
    boolean mHasDone = false;
    boolean mHasLose = false;
    boolean mIsPaused = false;
    Context mContext = this;
    MyDialog mDialog;
    MyDialog mWinningDialog;
    MyDialog mLosingDialog;
    ImageView mPause;
    ImageView mReput;
    ImageView mTag;
    TextView[] mNumbers = new TextView[9];
    TextView mRemainingMins;
    TextView mRemainingSecs;
    TextView mPlayNum;
    BroadView mBroadView;
    SharedPreferences mMusicSetSharedPrefs;
    SQLiteDatabase mDatabase;
    HistoryDao mHistory;
    ProblemData[][] mProblemData;
    TagData[][] mTagData = new TagData[9][9];
    ProgressBar mTimeProgressBar;
    CountDownTimer mRemainingTimes;
    Long mRemainingTime = Long.valueOf(600000);/*10min*/
    int mX, mY, mBlock;
    Runnable mShowWinning;
    Runnable mShowLosing;
    AnimatorSet[] mWinning = new AnimatorSet[9];
    Handler mHandler = new Handler();
    String mNum;
    int mMaxNum = 8;
    String mPassStatus;
    String mLastValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}