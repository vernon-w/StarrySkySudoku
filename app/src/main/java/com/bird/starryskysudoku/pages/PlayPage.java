package com.bird.starryskysudoku.pages;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.database.HistoryDao;
import com.bird.starryskysudoku.database.MapDao;
import com.bird.starryskysudoku.database.ProblemDao;
import com.bird.starryskysudoku.dialog.MyDialog;
import com.bird.starryskysudoku.dialog.MyDialogManager;
import com.bird.starryskysudoku.entity.HistoryData;
import com.bird.starryskysudoku.entity.ProblemData;
import com.bird.starryskysudoku.entity.TagData;
import com.bird.starryskysudoku.music.PlayMusic;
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
    boolean mCanInsert = true;
    Context mContext = this;
    MyDialog mDialog;
    MyDialog mWinningDialog;
    MyDialog mLosingDialog;
    ImageView mPause;
    ImageView mRevoke;
    ImageView mTag;
    TextView[] mNumbers = new TextView[9];
    TextView mRemainingMins;
    TextView mRemainingSecs;
    TextView mColon;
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
    int mMaxNum = 40;
    String mPassStatus;
    String mLastValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play);
        /*顶部题号*/
        mNum = getIntent().getStringExtra("num");
        mPlayNum = findViewById(R.id.play_num);
        mPlayNum.setText(mNum);
        /*倒计时进度条*/
        mTimeProgressBar = findViewById(R.id.play_time_progressbar);
        mRemainingMins = findViewById(R.id.play_time_min);
        mRemainingSecs = findViewById(R.id.play_time_sec);
        mColon = findViewById(R.id.textview74);
        /*棋盘和输入盘*/
        mBroadView = findViewById(R.id.play_broad);
        mNumbers[0] = findViewById(R.id.play_1);
        mNumbers[1] = findViewById(R.id.play_2);
        mNumbers[2] = findViewById(R.id.play_3);
        mNumbers[3] = findViewById(R.id.play_4);
        mNumbers[4] = findViewById(R.id.play_5);
        mNumbers[5] = findViewById(R.id.play_6);
        mNumbers[6] = findViewById(R.id.play_7);
        mNumbers[7] = findViewById(R.id.play_8);
        mNumbers[8] = findViewById(R.id.play_9);
        mRevoke = findViewById(R.id.play_revoke);
        mTag = findViewById(R.id.play_tag);
        /*音乐模块*/
        mMusicSetSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        mMusicIsOpened = mMusicSetSharedPrefs.getBoolean(MUSIC, true);
        mAudioIsOpened = mMusicSetSharedPrefs.getBoolean(AUDIO, true);
        /*初始化*/
        initTimeCount();
        initDialog();
        initBroad();
        initTagButton();
        initInsertButton();
        initRevokeButton();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mIsPaused = true;
        PlayMusic.getInstance().stopBGM();
        PlayMusic.getInstance().stopTimesUp();
        mRemainingTimes.cancel();
        if (mHasDone) {
            PlayMusic.getInstance().stopWinning();
            mHandler.removeCallbacks(mShowWinning);
        }
        if (mHasLose) {
            PlayMusic.getInstance().stopLosing();
            mHandler.removeCallbacks(mShowLosing);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        PlayMusic.getInstance().playBGM();
        if (mHasDone) {
            MyDialogManager.getInstance().show(mWinningDialog);
        } else if (mHasLose) {
            MyDialogManager.getInstance().show(mLosingDialog);
        } else if (mIsPaused && !mDialog.isShowing()) {
            MyDialogManager.getInstance().show(mDialog);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mRemainingTimes.cancel();
        MyDialogManager.getInstance().hide(mDialog);
        MyDialogManager.getInstance().hide(mWinningDialog);
        MyDialogManager.getInstance().hide(mLosingDialog);
    }

    /*修改back键处理逻辑*/
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            mRemainingTimes.cancel();
            PlayMusic.getInstance().playDialogShow();
            MyDialogManager.getInstance().show(mDialog);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    public void tapNoneEmpty(String number) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (!mProblemData[i][j].equalXY(mX, mY)) {
                    if (mProblemData[i][j].value.equals(number)) {
                        mProblemData[i][j].status = SELECT_ON;
                    } else {
                        mProblemData[i][j].status = SELECT_NONE;
                    }
                }
            }
        }
    }

    public void tapEmpty() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (!mProblemData[i][j].equalXY(mX, mY)) {
                    if (mProblemData[i][j].equalRow(mX) | mProblemData[i][j].equalCol(mY) |
                            mProblemData[i][j].equalBlock(mBlock)) {
                        mProblemData[i][j].status = SELECT_ON;
                    } else {
                        mProblemData[i][j].status = SELECT_NONE;
                    }
                }
            }
        }
    }

    public void initBroad() {
        String mDatabasePath = getDatabasePath(DATABASE_NAME).toString();
        mDatabase = SQLiteDatabase.openDatabase(mDatabasePath, null,
                SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
        mProblemData = (new ProblemDao()).getProblemData(mDatabase, mNum);
        mHistory = new HistoryDao(mDatabase);
        mPassStatus = (new MapDao()).getPassStatus(mDatabase, mNum);

        /*初始化标签数据*/
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (mProblemData[i][j].value.equals("0")) {
                    mTagData[i][j] = new TagData();
                }
            }
        }
        mBroadView.initData(mProblemData);
        mBroadView.initTagData(mTagData);
        mBroadView.invalidate();
        mBroadView.setListener(new BroadView.Listener() {
            @Override
            public void onTouch(int row, int col, int block) {
                mX = row;
                mY = col;
                mBlock = block;
                String mNumber = mProblemData[row][col].value;
                mLastValue = mProblemData[row][col].value;
                mProblemData[row][col].status = BE_SELECTED;

                if (mNumber.equals("0")) {
                    tapEmpty();
                } else {
                    tapNoneEmpty(mNumber);
                }

                if (mProblemData[mX][mY].type == PROBLEM) {
                    for (int i = 0; i < 9; i++) {
                        mNumbers[i].setAlpha(0.55f);
                    }
                    mTag.setAlpha(0.55f);
                } else if (!mProblemData[mX][mY].value.equals("0")) {
                    for (int i = 0; i < 9; i++) {
                        mNumbers[i].setAlpha(1f);
                    }
                    mTag.setAlpha(0.55f);
                } else {
                    mTag.setAlpha(1f);
                    for (int i = 0; i < 9; i++) {
                        if (mTagMode) {
                            if (!mTagData[mX][mY].tags[i].equals("0")) {
                                mNumbers[i].setAlpha(0.55f);
                            } else {
                                mNumbers[i].setAlpha(1f);
                            }
                        } else {
                            mNumbers[i].setAlpha(1f);
                        }
                    }
                }
                mBroadView.invalidate();
                PlayMusic.getInstance().playButtonTap();
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    public void initTagButton() {
        mTag.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (mBlock == 0 | mProblemData[mX][mY].type == PROBLEM | mHasDone) {
                    return false;
                }
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mTag.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        mTag.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        break;
                }
                return false;
            }
        });

        mTag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mHasDone) {
                    return;
                }
                if (mProblemData[mX][mY].type == PROBLEM) {
                    PlayMusic.getInstance().playInputWrong();
                    return;
                }
                PlayMusic.getInstance().playButtonTap();
                if (!mTagMode) {
                    mTag.setImageResource(R.drawable.ic_play_numberbox_markon);
                    mTagMode = true;
                    if (!mProblemData[mX][mY].value.equals("0")) {
                        return;
                    }
                    for (int i = 0; i < 9; i++) {
                        if (!mTagData[mX][mY].tags[i].equals("0")) {
                            mNumbers[i].setAlpha(0.55f);
                        } else {
                            mNumbers[i].setAlpha(1f);
                        }
                    }
                } else {
                    for (int i = 0; i < 9; i++) {
                        mNumbers[i].setAlpha(1f);
                    }
                    mTag.setImageResource(R.drawable.ic_play_numberbox_markoff);
                    mTagMode = false;
                }

            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    public void initInsertButton() {
        for (int i = 0; i < 9; i++) {
            final int I = i;
            mNumbers[i].setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (mBlock == 0 | mProblemData[mX][mY].type == PROBLEM | mHasDone) {
                        return false;
                    }
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            mNumbers[I].animate().scaleX(0.8f).scaleY(0.8f).
                                    setDuration(100).start();
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            mNumbers[I].animate().scaleX(1f).scaleY(1f).
                                    setDuration(100).start();
                            break;
                    }
                    return false;
                }
            });

            mNumbers[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mHasDone | !mCanInsert) {
                        return;
                    }
                    if (mProblemData[mX][mY].type == PROBLEM | mBlock == 0) {
                        PlayMusic.getInstance().playInputWrong();
                        return;
                    }
                    String Number = mNumbers[I].getText().toString();
                    if (!mTagMode) {
                        int wrong = 0;
                        /*输入相同数字时，取消输入还原选中状态*/
                        if (mProblemData[mX][mY].value.equals(Number)) {
                            PlayMusic.getInstance().playButtonTap();
                            mHistory.putHistory(Integer.parseInt(mProblemData[mX][mY].row),
                                    Integer.parseInt(mProblemData[mX][mY].col), NUMBER, mLastValue);
                            mLastValue = "0";
                            mRevoke.setAlpha(1f);
                            mTag.setAlpha(1f);
                            mProblemData[mX][mY].value = "0";
                            mProblemData[mX][mY].status = BE_SELECTED;
                            tapEmpty();
                            mBroadView.initData(mProblemData);
                            mBroadView.invalidate();
                            return;
                        }
                        mProblemData[mX][mY].value = Number;
                        mProblemData[mX][mY].status = SELECT_ON;/*? BE_SELECTED*/
                        mTag.setAlpha(0.55f);
                        for (int i = 0; i < 9; i++) {
                            for (int j = 0; j < 9; j++) {
                                if (!mProblemData[i][j].equalXY(mX, mY)) {
                                    if (mProblemData[i][j].value.equals(Number)) {
                                        if (mProblemData[i][j].equalRow(mX) |
                                                mProblemData[i][j].equalCol(mY) |
                                                mProblemData[i][j].equalBlock(mBlock)) {
                                            mProblemData[i][j].status = WRONG;
                                            mProblemData[mX][mY].status = WRONG;
                                        } else {
                                            mProblemData[i][j].status = SELECT_ON;
                                        }
                                    } else {
                                        mProblemData[i][j].status = SELECT_NONE;
                                    }
                                }
                                if (mProblemData[i][j].value.equals("0") |
                                        mProblemData[i][j].status == WRONG) {
                                    wrong++;
                                }
                            }
                        }
                        mBroadView.initData(mProblemData);
                        mBroadView.invalidate();
                        if (mProblemData[mX][mY].status == WRONG) {
                            PlayMusic.getInstance().playInputWrong();
                            mBroadView.setWrong(true);
                            mCanInsert = false;
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    /*输入错误，恢复上一步*/
                                    mProblemData[mX][mY].value = mLastValue;
                                    mProblemData[mX][mY].status = BE_SELECTED;
                                    if (mLastValue.equals("0")) {
                                        mTag.setAlpha(1f);
                                        tapEmpty();
                                    } else {
                                        tapNoneEmpty(mLastValue);
                                        mTag.setAlpha(0.55f);
                                    }
                                    mBroadView.initData(mProblemData);
                                    mBroadView.invalidate();
                                    mBroadView.setWrong(false);
                                    mCanInsert = true;
                                }
                            }, 200);
                        } else {
                            PlayMusic.getInstance().playButtonTap();
                            mHistory.putHistory(Integer.parseInt(mProblemData[mX][mY].row),
                                    Integer.parseInt(mProblemData[mX][mY].col), NUMBER, mLastValue);
                            mLastValue = mProblemData[mX][mY].value;
                            mRevoke.setAlpha(1f);
                        }
                        if (wrong == 0) {
                            mHasDone = true;
                            PlayMusic.getInstance().playWinning();
                            mRemainingTimes.cancel();
                            PlayMusic.getInstance().stopTimesUp();
                            for (int i = 0; i < 9; i++) {
                                for (int j = 0; j < 9; j++) {
                                    mProblemData[i][j].status = SELECT_NONE;
                                }
                            }
                            mBroadView.overDone(mProblemData);
                            mBroadView.invalidate();
                            if (mPassStatus.equals("待通关")) {
                                ContentValues valuesNow = new ContentValues();
                                ContentValues valuesNext = new ContentValues();
                                valuesNow.put("status", "已通关");
                                mDatabase.update("map", valuesNow,
                                        "pass_num=" + mNum, null);
                                if (Integer.parseInt(mNum) <= mMaxNum) {
                                    valuesNext.put("status", "待通关");
                                    mDatabase.update("map", valuesNext, "pass_num="
                                            + (Integer.parseInt(mNum) + 1), null);
                                }
                            }
                            new MapDao().updateCompleteNum(mDatabase, mNum);
                            /*播放胜利动画*/
                            for (int i = 8; i >= 0; i--) {
                                mWinning[i] = new AnimatorSet();
                                mWinning[i].playTogether(ObjectAnimator.ofInt(mBroadView,
                                                "TextSize", 80, 100, 80)
                                        , ObjectAnimator.ofInt(mBroadView, "TextAlpha",
                                                255, 0, 255)
                                        , ObjectAnimator.ofInt(mBroadView, "Line", i, i)
                                );
                                mWinning[i].setInterpolator(new LinearInterpolator());
                                mWinning[i].setDuration(500).setStartDelay((8 - i) * 200);
                                mWinning[i].start();
                            }
                            mShowWinning = new Runnable() {
                                @Override
                                public void run() {
                                    MyDialogManager.getInstance().show(mWinningDialog);
                                    PlayMusic.getInstance().playGetStar();
                                    ImageView winStar = mWinningDialog.findViewById(R.id.win_star_on);
                                    ObjectAnimator win1 = ObjectAnimator.ofFloat(winStar,
                                            "alpha", 0f, 1f).setDuration(500);
                                    ObjectAnimator win2 = ObjectAnimator.ofFloat(winStar,
                                            "scaleX", 0.5f, 1.1f, 1f).setDuration(500);
                                    ObjectAnimator win3 = ObjectAnimator.ofFloat(winStar,
                                            "scaleY", 0.5f, 1.1f, 1f).setDuration(500);
                                    win1.start();
                                    win2.start();
                                    win3.start();
                                }
                            };
                            mHandler.postDelayed(mShowWinning, 2030);
                        }
                    } else {/*标记模式*/
                        if (!mProblemData[mX][mY].value.equals("0")) {
                            PlayMusic.getInstance().playInputWrong();
                            return;
                        }
                        PlayMusic.getInstance().playButtonTap();
                        mRevoke.setAlpha(1f);
                        mHistory.putHistory(Integer.parseInt(mProblemData[mX][mY].row),
                                Integer.parseInt(mProblemData[mX][mY].col), TAG,
                                mNumbers[I].getText().toString());
                        if (!mTagData[mX][mY].haveTag(Number)) {
                            mNumbers[I].setAlpha(0.55f);
                            mTagData[mX][mY].setTag(Number);
                        } else {
                            mNumbers[I].setAlpha(1f);
                            mTagData[mX][mY].deleteTag(Number);
                        }
                        mBroadView.initTagData(mTagData);
                    }
                    mBroadView.invalidate();
                }
            });
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    public void initRevokeButton() {
        mRevoke.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (mBlock == 0 | mProblemData[mX][mY].type == PROBLEM | mHasDone) {
                    return false;
                }
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mRevoke.animate().scaleX(0.8f).scaleY(0.8f).
                                setDuration(100).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        mRevoke.animate().scaleX(1.0f).scaleY(1.0f).
                                setDuration(100).start();
                        break;
                }
                return false;
            }
        });
        mRevoke.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mHasDone | mBlock == 0) {
                    return;
                }
                HistoryData historyData = mHistory.selectHistory();
                if (historyData == null) {/*无历史记录时，禁用撤销按钮，并清除棋盘点击状态*/
                    PlayMusic.getInstance().playInputWrong();
                    mRevoke.setAlpha(0.55f);
                    mTag.setAlpha(1f);
                    mTag.setImageResource(R.drawable.ic_play_numberbox_markoff);
                    mTagMode = false;
                    mBlock = 0;
                    for (int i = 0; i < 9; i++) {
                        for (int j = 0; j < 9; j++) {
                            mProblemData[i][j].status = SELECT_NONE;
                        }
                    }
                    mBroadView.initData(mProblemData);
                    mBroadView.invalidate();
                    return;
                }
                mX = historyData.row;
                mY = historyData.col;
                mBlock = Integer.parseInt(mProblemData[mX][mY].block);
                PlayMusic.getInstance().playButtonTap();
                if (historyData.type == NUMBER) {
                    mTagMode = false;
                    mLastValue = historyData.value;
                    mTag.setImageResource(R.drawable.ic_play_numberbox_markoff);
                    for (int i = 0; i < 9; i++) {
                        mNumbers[i].setAlpha(1f);
                    }
                    mProblemData[mX][mY].value = historyData.value;
                    mProblemData[mX][mY].status = BE_SELECTED;
                    if (historyData.value.equals("0")) {
                        tapEmpty();
                        mTag.setAlpha(1f);
                    } else {
                        tapNoneEmpty(historyData.value);
                        mTag.setAlpha(0.55f);
                    }
                } else {/*撤回类型为tag*/
                    mProblemData[mX][mY].status = BE_SELECTED;
                    mTag.setAlpha(1f);
                    mTagMode = true;
                    mTag.setImageResource(R.drawable.ic_play_numberbox_markon);
                    for (int i = 0; i < 9; i++) {
                        if (mTagData[mX][mY].haveTag(String.valueOf(i + 1))) {
                            mNumbers[i].setAlpha(0.55f);
                        } else {
                            mNumbers[i].setAlpha(1f);
                        }
                    }
                    if (mTagData[mX][mY].haveTag(historyData.value)) {
                        mTagData[mX][mY].deleteTag(historyData.value);
                        mNumbers[Integer.parseInt(historyData.value) - 1].setAlpha(1f);
                    } else {
                        mTagData[mX][mY].setTag(historyData.value);
                        mNumbers[Integer.parseInt(historyData.value) - 1].setAlpha(0.55f);
                    }
                    tapEmpty();
                }
                mBroadView.initData(mProblemData);
                mBroadView.invalidate();
            }
        });
    }

    public void initDialog() {
        mDialog = MyDialogManager.getInstance().initView(this, R.layout.dialog_pause);
        mDialog.setCanceledOnTouchOutside(false);
        mPause = findViewById(R.id.play_pause);
        mPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mHasDone) {
                    return;
                }
                PlayMusic.getInstance().playDialogShow();
                PlayMusic.getInstance().stopTimesUp();
                mRemainingTimes.cancel();
                MyDialogManager.getInstance().show(mDialog);
            }
        });
        /*关闭对话框*/
        mDialog.findViewById(R.id.pause_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                MyDialogManager.getInstance().hide(mDialog);
                /*继续计时*/
                mRemainingTimes = new CountDownTimer(mRemainingTime, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        int seconds = (int) (millisUntilFinished / 1000);
                        int min = seconds / 60;
                        int sec = seconds % 60;
                        mTimeProgressBar.setProgress(seconds);
                        /*if (min == 0 && sec <= 10) {
                            PlayMusic.getInstance().playTimesUp();
                        }*/

                        if (min == 0 && sec <= 10) {
                            PlayMusic.getInstance().playTimesUp();
                            // 设置最后10秒字体为红色
                            mRemainingMins.setTextColor(getResources().getColor(R.color.red));
                            mRemainingSecs.setTextColor(getResources().getColor(R.color.red));
                            mColon.setTextColor(getResources().getColor(R.color.red));
                        } else {
                            // 恢复默认字体颜色
                            mRemainingMins.setTextColor(getResources().getColor(R.color.white));
                            mRemainingSecs.setTextColor(getResources().getColor(R.color.white));
                            mColon.setTextColor(getResources().getColor(R.color.white));
                        }
                        mRemainingMins.setText(String.format("%02d", min));
                        mRemainingSecs.setText(String.format("%02d", sec));
                        mRemainingTime = millisUntilFinished;
                    }

                    @Override
                    public void onFinish() {
                        failed();
                    }
                };
                mRemainingTimes.start();
            }
        });
        /*重新开始*/
        mDialog.findViewById(R.id.pause_restart).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                MyDialogManager.getInstance().hide(mDialog);
                finish();
                startActivity(new Intent(PlayPage.this, PlayPage.class).
                        putExtra("num", mNum));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
            }
        });

        /*返回地图*/
        mDialog.findViewById(R.id.pause_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                MyDialogManager.getInstance().hide(mDialog);
                startActivity(new Intent(PlayPage.this, MapPage.class)
                        .putExtra("roll", mNum));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                finish();
            }
        });

        /*音乐按键*/
        ImageView musicButton = mDialog.findViewById(R.id.pause_music);
        if (mMusicIsOpened) {
            musicButton.setImageResource(R.drawable.ic_pop_music_on);
        } else {
            musicButton.setImageResource(R.drawable.ic_pop_music_off);
        }
        musicButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                if (mMusicIsOpened) {
                    musicButton.setImageResource(R.drawable.ic_pop_music_off);
                    mMusicSetSharedPrefs.edit().putBoolean(MUSIC, false).commit();
                    PlayMusic.getInstance().stopBGM();
                    mMusicIsOpened = false;
                } else {
                    musicButton.setImageResource(R.drawable.ic_pop_music_on);
                    mMusicSetSharedPrefs.edit().putBoolean(MUSIC, true).commit();
                    PlayMusic.getInstance().playBGM();
                    mMusicIsOpened = true;
                }
            }
        });

        /*音效按键*/
        ImageView audioButton = mDialog.findViewById(R.id.pause_audio);
        if (mAudioIsOpened) {
            audioButton.setImageResource(R.drawable.ic_pop_audio_on);
        } else {
            audioButton.setImageResource(R.drawable.ic_pop_audio_off);
        }
        audioButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mAudioIsOpened) {
                    audioButton.setImageResource(R.drawable.ic_pop_audio_off);
                    mMusicSetSharedPrefs.edit().putBoolean(AUDIO, false).commit();
                    mAudioIsOpened = false;
                } else {
                    audioButton.setImageResource(R.drawable.ic_pop_audio_on);
                    mMusicSetSharedPrefs.edit().putBoolean(AUDIO, true).commit();
                    PlayMusic.getInstance().playButtonTap();
                    mAudioIsOpened = true;
                }
            }
        });

        /*游玩失败时弹出失败对话框相关逻辑*/
        mLosingDialog = MyDialogManager.getInstance().initView(this, R.layout.dialog_lose);
        mLosingDialog.setCanceledOnTouchOutside(false);
        /*“取消”按键*/
        mLosingDialog.findViewById(R.id.lose_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                startActivity(new Intent(PlayPage.this, MapPage.class).
                        putExtra("lose", mNum));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                finish();
            }
        });
        /*“重试”按键*/
        mLosingDialog.findViewById(R.id.lose_retry).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                finish();
                startActivity(new Intent(PlayPage.this, PlayPage.class).
                        putExtra("num", mNum));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
            }
        });
        /*游玩胜利时弹出胜利对话框相关逻辑*/
        mWinningDialog = MyDialogManager.getInstance().initView(this, R.layout.dialog_win);
        mWinningDialog.setCanceledOnTouchOutside(false);
        /*“取消”按键*/
        mWinningDialog.findViewById(R.id.win_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                startActivity(new Intent(PlayPage.this, MapPage.class).
                        putExtra("next", String.valueOf(Integer.parseInt(mNum) + 1)));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                finish();
            }
        });
        /*“下一关”按键*/
        mWinningDialog.findViewById(R.id.win_next).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                finish();
                if (Integer.parseInt(mNum) == mMaxNum) {
                    finish();
                    startActivity(new Intent(PlayPage.this, MapPage.class));
                    overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                    return;
                }
                startActivity(new Intent(PlayPage.this, PlayPage.class).
                        putExtra("num", String.valueOf(Integer.parseInt(mNum) + 1)));
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
            }
        });
    }

    public void initTimeCount() {
        mRemainingTimes = new CountDownTimer(mRemainingTime, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                int min = seconds / 60;
                int sec = seconds % 60;
                mTimeProgressBar.setProgress(seconds);
                mRemainingMins.setText(String.format("%02d", min));
                mRemainingSecs.setText(String.format("%02d", sec));
                /*if (min == 0 && sec <= 10) {
                    PlayMusic.getInstance().playTimesUp();
                }*/
                if (min == 0 && sec <= 10) {
                    PlayMusic.getInstance().playTimesUp();
                    // 设置最后10秒字体为红色
                    mRemainingMins.setTextColor(getResources().getColor(R.color.red));
                    mRemainingSecs.setTextColor(getResources().getColor(R.color.red));
                    mColon.setTextColor(getResources().getColor(R.color.red));
                } else {
                    // 恢复默认字体颜色
                    mRemainingMins.setTextColor(getResources().getColor(R.color.white));
                    mRemainingSecs.setTextColor(getResources().getColor(R.color.white));
                    mColon.setTextColor(getResources().getColor(R.color.white));
                }
                mRemainingTime = millisUntilFinished;
            }

            @Override
            public void onFinish() {
                failed();
            }
        };
        mRemainingTimes.start();
    }

    public void failed() {
        mHasLose = true;
        mBroadView.setWrong(true);
        PlayMusic.getInstance().stopTimesUp();
        PlayMusic.getInstance().playLosing();
        mShowLosing = new Runnable() {
            @Override
            public void run() {
                MyDialogManager.getInstance().show(mLosingDialog);
            }
        };
        mHandler.postDelayed(mShowLosing, 1500);
    }
}