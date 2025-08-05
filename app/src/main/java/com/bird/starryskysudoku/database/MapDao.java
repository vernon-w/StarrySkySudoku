package com.bird.starryskysudoku.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.bird.starryskysudoku.entity.MapData;

import java.util.ArrayList;
import java.util.List;

public class MapDao {
    @SuppressLint("Range")
    public List<MapData[]> getMapData(SQLiteDatabase database) {
        List<MapData[]> data = new ArrayList<>();

        Cursor cursor = database.rawQuery("SELECT * FROM map", null);
        if (cursor.getCount() > 0) {
            cursor.moveToFirst();
            for (int i = 0; i < cursor.getCount(); i += 4) {
                MapData[] bundle = new MapData[4];
                for (int j = 0; j < 4; j++) {
                    cursor.moveToPosition(i + j);
                    if (cursor.getString(cursor.getColumnIndex("pass_num")) == null) {
                        break;
                    }
                    MapData mapData = new MapData();
                    mapData.passNum = cursor.getString(cursor.getColumnIndex("pass_num"));
                    mapData.passTimes = cursor.getString(cursor.getColumnIndex("play_time"));
                    mapData.passStatus = cursor.getString(cursor.getColumnIndex("status"));
                    bundle[j] = mapData;
                }
                data.add(bundle);
            }
        }
        cursor.close();
        return data;
    }

    /*下一关通关状态*/
    @SuppressLint("Range")
    public String getPassStatus(SQLiteDatabase database, String num) {
        String passStatus = null;
        Cursor cursor = database.rawQuery("SELECT * FROM map WHERE pass_num=" + num, null);
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            passStatus = cursor.getString(cursor.getColumnIndex("status"));
        }
        cursor.close();
        return passStatus;
    }

    /*当前关卡通过次数*/
    /*@SuppressLint("Range")
    public String getPassTime(SQLiteDatabase database, String num) {
        String passTime = null;
        Cursor cursor = database.rawQuery("SELECT * FROM map WHERE pass_num=" + num, null);
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            passTime = cursor.getString(cursor.getColumnIndex("status"));//maybe play_time
        }
        cursor.close();
        return passTime;
    }*/

    @SuppressLint("Range")
    public String getPassTimes(SQLiteDatabase database, String passNum) {
        // 查询指定关卡的游玩次数
        Cursor cursor = database.rawQuery("SELECT play_time FROM map WHERE pass_num = ?", new String[]{passNum});
        String playTimes = "0";
        if (cursor.moveToFirst()) {
            playTimes = cursor.getString(cursor.getColumnIndex("play_time"));
        }
        cursor.close();
        return playTimes;
    }

    /*更新通过次数*/
    @SuppressLint("Range")
    public void updateCompleteNum(SQLiteDatabase database, String num) {
        String passNum = null;
        Cursor cursor = database.rawQuery("SELECT play_time FROM map WHERE pass_num=" + num, null);
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            passNum = cursor.getString(cursor.getColumnIndex("play_time"));
        }
        passNum = String.valueOf(Integer.valueOf(passNum) + 1);
        ContentValues values = new ContentValues();
        values.put("play_time", passNum);
        database.update("map", values, "pass_num=" + num, null);
        cursor.close();
    }
}
