package com.bird.starryskysudoku.database;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.bird.starryskysudoku.entity.ProblemData;

public class ProblemDao {
    public static final int PROBLEM = 1;
    public static final int EMPTY = 0;
    public static final int SELECT_NONE = 0;
    private ProblemData[][] mProblemData = new ProblemData[9][9];

    @SuppressLint("Range")
    public ProblemData[][] getProblemData(SQLiteDatabase database, String passNum) {
        Cursor cursor = database.rawQuery("SELECT * FROM problem WHERE pass_num=" + passNum, null);
        if (cursor.getCount() > 0) {
            cursor.moveToFirst();
            int position = 0;
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    cursor.moveToPosition(position);
                    if (cursor.getString(cursor.getColumnIndex("pass_num")) == null) {
                        break;
                    }
                    ProblemData problemData = new ProblemData();
                    mProblemData[i][j] = problemData;//? problemData=mProblemData[i][j]
                    problemData.row = String.valueOf(i);//? i+1
                    problemData.col = String.valueOf(j);//? j+1
                    problemData.value = cursor.getString(cursor.getColumnIndex("value"));
                    problemData.block = String.valueOf(getBigBlock(i, j));
                    if (problemData.value.equals("0")) {
                        problemData.type = EMPTY;
                    } else {
                        problemData.type = PROBLEM;
                    }
                    problemData.status = SELECT_NONE;
                    position++;
                }
            }

        }
        cursor.close();
        return mProblemData;
    }

    public int getBigBlock(int row, int col) {
        /* 检查行和列索引是否在有效范围内*/
        if (row < 0 || row > 8 || col < 0 || col > 8) {
            return 0;
        }
        /* 通过数学计算得到大区块编号*/
        return (row / 3) * 3 + (col / 3) + 1;
    }
}
