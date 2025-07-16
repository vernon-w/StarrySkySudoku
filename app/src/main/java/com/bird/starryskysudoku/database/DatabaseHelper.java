package com.bird.starryskysudoku.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseHelper {
    private static final String DATABASE_NAME = "sudoku.db";
    private SQLiteDatabase mDatabase;
    private Context mContext;

    public DatabaseHelper(Context context) {
        mContext = context;
    }

    /*游戏数据较多3000+条数据，因此事先建立好SQLite数据库，
    然后将建立好的数据库直接拷贝到APP的数据目录中*/
    public void copyDatabase() throws IOException {
        InputStream inputStream=null;
        OutputStream outputStream=null;

        File dir = new File("data/data" +
                mContext.getPackageName() + "/databases");
        if (!dir.exists() || !dir.isDirectory()) {
            dir.mkdir();
        }
        File file = new File(dir, DATABASE_NAME);
        if (!file.exists()) {

        }


    }

}
