package com.bird.starryskysudoku.pages;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.adapter.PassListAdapter;
import com.bird.starryskysudoku.database.MapDao;
import com.bird.starryskysudoku.dialog.MyDialog;
import com.bird.starryskysudoku.dialog.MyDialogManager;
import com.bird.starryskysudoku.entity.MapData;
import com.bird.starryskysudoku.music.PlayMusic;

import java.util.List;

public class MapPage extends AppCompatActivity {
    private static final String TAG = "MapPage";
    private static final String SHARED_PREFERENCES_NAME = "music_set";
    private static final String SHARED_PREFERENCES_LANGUAGE = "language";
    private static final String MUSIC = "music";
    private static final String AUDIO = "audio";
    private static final String LANGUAGE = "language";
    public static final String ENGLISH = "en";
    private static final String CHINESE = "zh";
    public static final String DATABASE_NAME = "sudoku.db";
    SharedPreferences mLanguageSharedPrefs;
    SharedPreferences mMusicSetSharedPrefs;
    SQLiteDatabase mDatabase;
    String mLanguage;
    String mNextNum;
    String mNextStatus;
    String mLoseNum;
    int mLightStars = 0;
    int mDelayTime;
    MyDialog mDialog;
    MyDialog mCheckPassDialog;
    RecyclerView mRecyclerView;
    PassListAdapter mAdapter;
    ImageView mSettings;
    ImageView mBigShootingStar;
    ImageView mSmallShootingStar;
    ImageView mBackgroundStars;
    private int mPressBackCount = 0;
    static boolean mMusicIsOpened;
    static boolean mAudioIsOpened;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mappage);

        mNextNum = getIntent().getStringExtra("next");
        mLoseNum = getIntent().getStringExtra("lose");

        mRecyclerView = findViewById(R.id.pass_list);
        mBigShootingStar = findViewById(R.id.sstar_big);
        mSmallShootingStar = findViewById(R.id.sstar_small);
        mBackgroundStars = findViewById(R.id.map_bgstar);
        mSettings = findViewById(R.id.settings);
        mMusicSetSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE);
        mLanguageSharedPrefs = getSharedPreferences(SHARED_PREFERENCES_LANGUAGE, MODE_PRIVATE);

        mMusicIsOpened = mMusicSetSharedPrefs.getBoolean(MUSIC, true);
        mAudioIsOpened = mMusicSetSharedPrefs.getBoolean(AUDIO, true);
        mLanguage = mLanguageSharedPrefs.getString(LANGUAGE, CHINESE);

        initMapData();
        initList();
        initSettingDialog();
        initShootingStar();
        PlayMusic.getInstance().playBGM();
    }

    /*实现双击Back退出程序*/
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (mPressBackCount == 1) {
                finishAffinity();
            } else {
                Toast.makeText(this, R.string.pressagain, Toast.LENGTH_SHORT).show();
                mPressBackCount++;
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mPressBackCount = 0;
                    }
                }, 1500);
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    public void initMapData() {
        String mDatabasePath = getDatabasePath(DATABASE_NAME).toString();
        mDatabase = SQLiteDatabase.openDatabase(mDatabasePath, null,
                SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
        Log.d(TAG, "initMapData Success!");
        String rollTo = getIntent().getStringExtra("roll");
        if (rollTo != null) {
            mRecyclerView.scrollToPosition(getRollingPosition(rollTo));
        }
        if (mNextNum != null) {
            mDelayTime = 1050;
            String nextStatus = new MapDao().getPassStatus(mDatabase, mNextNum);
            mRecyclerView.scrollToPosition(getRollingPosition(mNextNum));
            if (nextStatus!= null && nextStatus.equals("待通关")) {
                openPassCheck(mNextNum);
            } else if (nextStatus!= null && nextStatus.equals("已通关")){
                openRetryCheck(mNextNum);
            }
        }
        if (mLoseNum != null) {
            mDelayTime = 500;
            String loseStatus = new MapDao().getPassStatus(mDatabase, mLoseNum);
            mRecyclerView.scrollToPosition(getRollingPosition(mLoseNum));
            if (loseStatus!= null && loseStatus.equals("待通关")) {
                openPassCheck(mLoseNum);
            } else if (loseStatus!= null && loseStatus.equals("已通关")){
                openRetryCheck(mLoseNum);
            }
        }
    }

    public void openPassCheck(String checkNum) {
        mNextStatus = new MapDao().getPassStatus(mDatabase, checkNum);
        if (mNextStatus != null && mNextStatus.equals("待通关")) {
            if (mNextNum != null) {
                mLightStars = Integer.valueOf(mNextNum) - 1;
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (Integer.parseInt(mNextNum) % 4 == 0) {
                            mRecyclerView.smoothScrollBy(0, -400);
                            mDelayTime = 1550;
                        }
                    }
                }, 700);
            }
            mCheckPassDialog = MyDialogManager.getInstance().
                    initView(this, R.layout.dialog_passcheck);
            TextView mPassNum = mCheckPassDialog.findViewById(R.id.passcheck_num);
            TextView mPassTimes = mCheckPassDialog.findViewById(R.id.passcheck_passtimes);
            ImageView mPassStar = mCheckPassDialog.findViewById(R.id.passcheck_star);

            mPassStar.setImageResource(R.drawable.ic_pop_star_bg);
            mPassNum.setText(checkNum);
            mPassTimes.setText("0");
            /*关闭对话框*/
            mCheckPassDialog.findViewById(R.id.passcheck_close).
                    setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            PlayMusic.getInstance().playButtonTap();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    MyDialogManager.getInstance().hide(mCheckPassDialog);
                                }
                            }, 200);
                        }
                    });
            /*开始游玩*/
            mCheckPassDialog.findViewById(R.id.passcheck_start).
                    setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            PlayMusic.getInstance().playButtonTap();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    Intent intent = new Intent(MapPage.this,
                                            PlayPage.class);
                                    intent.putExtra("num", mNextNum);
                                    startActivity(intent);
                                    overridePendingTransition(R.anim.playpage_show,
                                            R.anim.playpage_hide);
                                    finish();
                                    MyDialogManager.getInstance().hide(mCheckPassDialog);
                                }
                            }, 165);
                        }
                    });
            /*延迟打开对话框*/
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    MyDialogManager.getInstance().show(mCheckPassDialog);
                }
            }, mDelayTime);
        }
    }

    // 已通关关卡的重试逻辑处理
    public void openRetryCheck(String checkNum) {
        mNextStatus = new MapDao().getPassStatus(mDatabase, checkNum);
        // 仅处理"已通关"状态的关卡
        if (mNextStatus != null && mNextStatus.equals("已通关")) {
            mCheckPassDialog = MyDialogManager.getInstance().initView(this, R.layout.dialog_passcheck);
            TextView mPassNum = mCheckPassDialog.findViewById(R.id.passcheck_num);
            TextView mPassTimes = mCheckPassDialog.findViewById(R.id.passcheck_passtimes);
            ImageView mPassStar = mCheckPassDialog.findViewById(R.id.passcheck_star);

            // 设置已通关关卡数据（从数据库获取真实游玩次数）
            mPassStar.setImageResource(R.drawable.ic_pop_star_bg); // 可替换为已通关专属星星图标
            mPassNum.setText(checkNum);
            mPassTimes.setText(new MapDao().getPassTimes(mDatabase, checkNum)); // 动态获取游玩次数

            /*关闭对话框*/
            mCheckPassDialog.findViewById(R.id.passcheck_close).setOnClickListener(v -> {
                PlayMusic.getInstance().playButtonTap();
                new Handler().postDelayed(() -> MyDialogManager.getInstance().hide(mCheckPassDialog), 200);
            });

            /*开始游玩（复用待通关关卡的跳转逻辑）*/
            mCheckPassDialog.findViewById(R.id.passcheck_start).setOnClickListener(v -> {
                PlayMusic.getInstance().playButtonTap();
                new Handler().postDelayed(() -> {
                    getIntent().removeExtra("next");
                    getIntent().removeExtra("lose");
                    Intent intent = new Intent(MapPage.this, PlayPage.class);
                    intent.putExtra("num", checkNum); // 传递当前关卡编号
                    startActivity(intent);
                    overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                    /*finish();*/
                    MyDialogManager.getInstance().hide(mCheckPassDialog);
                }, 165);
            });

            /*延迟打开对话框（保持与待通关关卡一致的动画节奏）*/
            new Handler().postDelayed(() -> MyDialogManager.getInstance().show(mCheckPassDialog), mDelayTime);
        }
    }

    public void initList() {
        List<MapData[]> data = new MapDao().getMapData(mDatabase);
        mAdapter = new PassListAdapter(data, mLightStars);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(MapPage.this));
        mRecyclerView.setAdapter(mAdapter);
        mRecyclerView.scrollToPosition(mAdapter.getPosition());
        mRecyclerView.smoothScrollBy(0, 150);
        mAdapter.setOpenListener(new PassListAdapter.OpenPlayPage() {
            @Override
            public void onOpen(String num) {
                Intent intent = new Intent(MapPage.this, PlayPage.class);
                intent.putExtra("num", num);
                startActivity(intent);
                overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                finish();
            }
        });
    }

    public void initSettingDialog() {
        mDialog = MyDialogManager.getInstance().
                initView(this, R.layout.dialog_settings);
        mDialog.setCanceledOnTouchOutside(true);
        ImageView musicSwitch = mDialog.findViewById(R.id.settings_music);
        ImageView audioSwitch = mDialog.findViewById(R.id.settings_audio);

        mSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playDialogShow();
                if (mMusicIsOpened) {
                    musicSwitch.setImageResource(R.drawable.ic_pop_music_on);
                } else {
                    musicSwitch.setImageResource(R.drawable.ic_pop_music_off);
                }
                if (mAudioIsOpened) {
                    audioSwitch.setImageResource(R.drawable.ic_pop_audio_on);
                } else {
                    audioSwitch.setImageResource(R.drawable.ic_pop_audio_off);
                }
                MyDialogManager.getInstance().show(mDialog);
            }
        });
        mDialog.findViewById(R.id.settings_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                MyDialogManager.getInstance().hide(mDialog);
            }
        });
        mDialog.findViewById(R.id.settings_howtoplay).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                startActivity(new Intent(MapPage.this, HowToPlayPage.class));
                overridePendingTransition(R.anim.setguide_right_in, R.anim.mappage_gone);
            }
        });
        mDialog.findViewById(R.id.settings_language).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                if (mLanguageSharedPrefs.getString(LANGUAGE, CHINESE).equals(CHINESE)) {
                    mLanguageSharedPrefs.edit().putString(LANGUAGE, ENGLISH).commit();
                    startActivity(new Intent(MapPage.this, SplashPage.class));
                    overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                    finishAffinity();
                } else {
                    mLanguageSharedPrefs.edit().putString(LANGUAGE, CHINESE).commit();
                    startActivity(new Intent(MapPage.this, SplashPage.class));
                    overridePendingTransition(R.anim.playpage_show, R.anim.playpage_hide);
                    finishAffinity();
                }
            }
        });

        musicSwitch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                if (mMusicIsOpened) {
                    musicSwitch.setImageResource(R.drawable.ic_pop_music_off);
                    mMusicIsOpened = false;
                    mMusicSetSharedPrefs.edit().putBoolean(MUSIC, false).commit();
                    PlayMusic.getInstance().stopBGM();
                } else {
                    musicSwitch.setImageResource(R.drawable.ic_pop_music_on);
                    mMusicIsOpened = true;
                    mMusicSetSharedPrefs.edit().putBoolean(MUSIC, true).commit();
                    PlayMusic.getInstance().playBGM();
                }
            }
        });

        audioSwitch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mAudioIsOpened) {
                    audioSwitch.setImageResource(R.drawable.ic_pop_audio_off);
                    mAudioIsOpened = false;
                    mMusicSetSharedPrefs.edit().putBoolean(AUDIO, false).commit();
                } else {
                    audioSwitch.setImageResource(R.drawable.ic_pop_audio_on);
                    mAudioIsOpened = true;
                    mMusicSetSharedPrefs.edit().putBoolean(AUDIO, true).commit();
                    PlayMusic.getInstance().playButtonTap();
                }
            }
        });
    }

    public void initShootingStar() {
        mBigShootingStar.startAnimation(AnimationUtils.loadAnimation(MapPage.this,
                R.anim.shootingstar_big));
        // 延迟2秒后启动小流星动画
        /*new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                mSmallShootingStar.startAnimation(AnimationUtils.loadAnimation(MapPage.this,
                        R.anim.shootingstar_small));
            }
        }, 2000);*/
        mSmallShootingStar.startAnimation(AnimationUtils.loadAnimation(MapPage.this,
                R.anim.shootingstar_small));
        ObjectAnimator backgroundStars = ObjectAnimator.ofFloat(mBackgroundStars,
                "alpha", 0.5f, 1f).setDuration(1500);
        backgroundStars.setRepeatCount(ObjectAnimator.INFINITE);
        backgroundStars.setRepeatMode(ObjectAnimator.REVERSE);
        backgroundStars.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        PlayMusic.getInstance().stopBGM();
    }

    @Override
    protected void onResume() {
        super.onResume();
        PlayMusic.getInstance().playBGM();
        String rollTo = getIntent().getStringExtra("roll");
        if (rollTo != null) {
            mRecyclerView.scrollToPosition(getRollingPosition(rollTo));
        }
        /*String retryNum = intent.getStringExtra("retry_num");*/
        /*成功后点击对话框关闭按钮，跳转到MapPage然后自动弹出下一关卡的对话框方便游玩下一关*/
        mNextNum = getIntent().getStringExtra("next");
        /*失败后点击对话框关闭按钮，跳转到MapPage然后自动弹出失败关卡的对话框方便重试*/
        mLoseNum = getIntent().getStringExtra("lose");
        getIntent().removeExtra("next");
        getIntent().removeExtra("lose");
        if (mNextNum != null) {
            mDelayTime = 1050;
            String nextStatus = new MapDao().getPassStatus(mDatabase, mNextNum);
            mRecyclerView.scrollToPosition(getRollingPosition(mNextNum));
            if (nextStatus!= null && nextStatus.equals("待通关")) {
                openPassCheck(mNextNum);
            } else if (nextStatus!= null && nextStatus.equals("已通关")){
                openRetryCheck(mNextNum);
            }
        }
        if (mLoseNum != null) {
            mDelayTime = 500;
            String loseStatus = new MapDao().getPassStatus(mDatabase, mLoseNum);
            mRecyclerView.scrollToPosition(getRollingPosition(mLoseNum));
            if (loseStatus!= null && loseStatus.equals("待通关")) {
                openPassCheck(mLoseNum);
            } else if (loseStatus!= null && loseStatus.equals("已通关")){
                openRetryCheck(mLoseNum);
            }
        }
        /*String retryStatus = new MapDao().getPassStatus(mDatabase, retryNum);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (retryNum != null) {
                    mRecyclerView.scrollToPosition(getRollingPosition(retryNum));
                    if (retryStatus!= null && retryStatus.equals("待通关")) {
                        openPassCheck(retryNum);
                    } else if (retryStatus!= null && retryStatus.equals("已通关")) {
                        openRetryCheck(retryNum);
                    }
                }
            }
        }, 1000);*/

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MyDialogManager.getInstance().hide(mDialog);
        MyDialogManager.getInstance().hide(mCheckPassDialog);
    }

    public int getRollingPosition(String num) {
        int position;
        try {
            position = Integer.parseInt(num);
        } catch (NumberFormatException e) {
            // 处理无效数字格式，返回默认值1
            return 1;
        }
        // 通过数学计算替代冗长的if-else判断
        int n = (position - 1) / 4;
        // 仅在有效范围内(1-36)应用计算结果，否则返回1
        return (n >= 0 && n <= 8) ? (10 - n) : 1;
    }
}