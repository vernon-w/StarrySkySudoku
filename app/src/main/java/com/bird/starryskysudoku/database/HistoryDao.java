package com.bird.starryskysudoku.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.bird.starryskysudoku.entity.HistoryData;

public class HistoryDao {
    private final SQLiteDatabase mDatabase;
    private static final String TAG = "HistoryDao";

    public HistoryDao(SQLiteDatabase database) {
        mDatabase = database;
        refreshData();
    }

    /*查询历史记录*/
    @SuppressLint("Range")
    public HistoryData selectHistory() {
        HistoryData historyData = new HistoryData();
        Cursor cursor = mDatabase.rawQuery("SELECT * FROM history ORDER BY id DESC", null);
        if (cursor.getCount() > 0) {
            cursor.moveToPosition(0);
            historyData.row = cursor.getInt(cursor.getColumnIndex("row"));
            historyData.col = cursor.getInt(cursor.getColumnIndex("col"));
            historyData.type = cursor.getInt(cursor.getColumnIndex("type"));
            historyData.rowid = cursor.getString(cursor.getColumnIndex("id"));
            historyData.value = cursor.getString(cursor.getColumnIndex("value"));
            int deleteCode = mDatabase.delete("history", "id=?",
                    new String[]{historyData.rowid});
            if (deleteCode > 0) {
                Log.w(TAG, "Delete success!");
            } else {
                Log.w(TAG, "Delete fail!");
            }
        } else {
            return null;
        }
        cursor.close();
        return historyData;
    }

    /*插入历史记录*/
    public void putHistory(int row, int col, int type, String value) {
        ContentValues values = new ContentValues();
        values.put("row", row);
        values.put("col", col);
        values.put("type", type);
        values.put("value", value);
        long insertCode = mDatabase.insert("history", null, values);
        if (insertCode != -1) {
            Log.w(TAG, "Insert success!");
        } else {
            Log.w(TAG, "Insert fail!");
        }
    }

    /*清空历史记录*/
    public void refreshData() {
        int deleteCode = mDatabase.delete("history", null, null);
        if (deleteCode > 0) {
            Log.w(TAG, "Refresh success!");
        } else {
            Log.w(TAG, "Refresh fail!");
        }
    }

}
