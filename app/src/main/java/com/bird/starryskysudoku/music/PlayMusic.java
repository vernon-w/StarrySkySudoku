package com.bird.starryskysudoku.music;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.util.Log;

import com.bird.starryskysudoku.R;

import java.util.HashMap;

public class PlayMusic {
    private static final String SHARED_PREFERENCES_NAME = "music_set";
    private static final String MUSIC = "music";
    private static final String AUDIO = "audio";
    private static final String TAG = "PlayMusic";
    private static volatile PlayMusic mPlayMusic = null;
    private SoundPool mSoundPool;
    private MediaPlayer mPlayBGM;
    private SoundPool mTimesUp;
    private Context mContext;
    private SharedPreferences mMusicSetSharedPrefs;
    private HashMap<Music, Integer> mMusicMap;
    private HashMap<Music, Integer> mMusicID;
    private HashMap<Music, Integer> mMusicStream;

    /*单例模式，双重检查锁（DCL）解决线程安全，实现懒汉式*/
    private PlayMusic() {
    }

    public static PlayMusic getInstance() {
        if (mPlayMusic == null) {
            synchronized (PlayMusic.class) {
                if (mPlayMusic == null) {
                    mPlayMusic = new PlayMusic();
                }
            }
        }
        return mPlayMusic;
    }

    enum Music {
        BUTTONTAP, WRONG, DIALOGSHOW,
        WINNING, LOSING, GETSTAR,
        MAPLIGHTSTAR, BGM, TIMESUP;
    }

    public void initResource() {
        mMusicMap = new HashMap<>();
        mMusicID = new HashMap<>();
        mMusicStream = new HashMap<>();
        /*资源映射表*/
        mMusicMap.put(Music.BUTTONTAP, R.raw.button_tap);
        mMusicMap.put(Music.WRONG, R.raw.wrong_placement);
        mMusicMap.put(Music.DIALOGSHOW, R.raw.popup_appear);
        mMusicMap.put(Music.WINNING, R.raw.puzzle_complete);
        mMusicMap.put(Music.LOSING, R.raw.puzzle_fail);
        mMusicMap.put(Music.GETSTAR, R.raw.popup_star);
        mMusicMap.put(Music.MAPLIGHTSTAR, R.raw.map_star_on);
        mMusicMap.put(Music.BGM, R.raw.bgm);
        mMusicMap.put(Music.TIMESUP, R.raw.time);
        mMusicStream.put(Music.TIMESUP, 0);
    }

    public void initPlayMusic(Application application) {
        initResource();
        mSoundPool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        mTimesUp = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        mContext = application;
        mMusicSetSharedPrefs = application.getSharedPreferences(SHARED_PREFERENCES_NAME,
                Context.MODE_PRIVATE);
        loadMusic(application);
    }

    private void loadMusic(Context context) {
        mPlayBGM = MediaPlayer.create(context, mMusicMap.get(Music.BGM));
        mPlayBGM.setLooping(true);
        mPlayBGM.setVolume(0.2f, 0.2f);
        mPlayBGM.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                Log.d(TAG, "onError: what=" + what + ",extra=" + extra);
                return true;
            }
        });
        mPlayBGM.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                if (isOpened(MUSIC)) {
                    mPlayBGM.start();
                }
            }
        });

        for (Music music : mMusicMap.keySet()) {
            mMusicID.put(music, mSoundPool.load(context, mMusicMap.get(music), 1));
        }
        /*覆盖TIMESUP*/
        mMusicID.put(Music.TIMESUP, mTimesUp.load(context, mMusicMap.get(Music.TIMESUP), 1));

        Log.w(TAG, "Load music success!");
    }

    private Integer playSound(Music music) {
        Integer soundId = mMusicID.get(music);
        if (soundId != null) {
            return mSoundPool.play(soundId, 1f, 1f, 1, 0, 1f);
        }
        Log.w(TAG, "Sound ID for " + music + " is null, cannot play sound.");
        return null;
    }

    private Integer playSound(Music music, float leftVolume, float rightVolume,
                              int priority, int loop, float rate) {
        Integer soundId=mMusicID.get(music);
        if(soundId!=null) {
            return mSoundPool.play(soundId, leftVolume, rightVolume, priority, loop, rate);
        }
        Log.w(TAG, "Sound ID for " + music + " is null, cannot play sound.");
        return null;
    }

    private boolean isOpened(String type) {
        if((!type.equals(MUSIC))&&(!type.equals(AUDIO))) {
            return false;
        }
        return mMusicSetSharedPrefs.getBoolean(type, true);
    }

    public void playBGM() {
        try {
            if (isOpened(MUSIC)) {
                if (!mPlayBGM.isPlaying()) {
                    mPlayBGM.start();
                }
            }
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    public void stopBGM() {
        try {
            if (mPlayBGM.isPlaying()) {
                mPlayBGM.pause();
            }
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    public void playButtonTap() {
        if (isOpened(AUDIO)) {
            MediaPlayer buttonTap = MediaPlayer.create(mContext, mMusicMap.get(Music.BUTTONTAP));
            buttonTap.start();
            buttonTap.setVolume(0.4f, 0.4f);
            buttonTap.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    mp.release();
                }
            });
        }
    }

    public void playDialogShow() {
        if(isOpened(AUDIO)) {
            playSound(Music.DIALOGSHOW);
        }
    }

    public void stopDialogShow() {
        playSound(Music.BUTTONTAP,0f,0f,1,0,1f);
    }

    public void playWinning() {
        if(isOpened(AUDIO)) {
            mMusicStream.put(Music.WINNING,playSound(Music.WINNING));
        }
    }

    public void stopWinning() {
        if(mMusicStream.get(Music.WINNING)!=0) {
            mSoundPool.stop(mMusicStream.get(Music.WINNING));
        }
    }

    public void playLosing() {
        if(isOpened(AUDIO)) {
            mMusicStream.put(Music.LOSING,playSound(Music.LOSING));
        }
    }

    public void stopLosing() {
        if(mMusicStream.get(Music.LOSING)!=0) {
            mSoundPool.stop(mMusicStream.get(Music.LOSING));
        }
    }

    public void playGetStar() {
        if(isOpened(AUDIO)) {
            playSound(Music.GETSTAR);
        }
    }

    public void playInputWrong() {
        if(isOpened(AUDIO)) {
            playSound(Music.WRONG,0.6f,0.6f,1,0,1f);
        }
    }

    public void playTimesUp() {
        if(isOpened(AUDIO)) {
            mMusicStream.put(Music.TIMESUP,mTimesUp.play(mMusicID.get(Music.TIMESUP),
                    1f,1f,1,0,1f));
        }
    }

    public void stopTimesUp() {
        if(mMusicStream.get(Music.TIMESUP)!=0) {
            mTimesUp.stop(mMusicStream.get(Music.TIMESUP));
        }
    }

    public void playMapLightStar() {
        if(isOpened(AUDIO)) {
            playSound(Music.MAPLIGHTSTAR);
        }
    }

    public void release() {
        try {
            mSoundPool.release();
            mTimesUp.release();
            mPlayBGM.stop();
            mPlayBGM.release();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }
}
