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
    private Context mContext;

    public DatabaseHelper(Context context) {
        mContext = context;
    }

    /*游戏数据较多3000+条数据，因此事先建立好SQLite数据库，
    然后将建立好的数据库直接拷贝到APP的数据目录中*/
    public String copyDatabase() throws IOException {
        InputStream inputStream=null;
        OutputStream outputStream=null;

        File dir = new File("data/data/" +
                mContext.getPackageName() + "/databases");
        if (!dir.exists() || !dir.isDirectory()) {
             /*检查目录创建是否成功*/
            if (!dir.mkdir()) {
                throw new IOException("Failed to create database directory");
            }
        }
        File file = new File(dir, DATABASE_NAME);
        if (!file.exists()) {
            try {
                 /*检查文件创建是否成功*/
                if (!file.createNewFile()) {
                    throw new IOException("Failed to create database file");
                }
                inputStream = mContext.getClass().getClassLoader().
                        getResourceAsStream("assets/" + DATABASE_NAME);
                /* 检查输入流是否为 null*/
                if (inputStream == null) {
                    throw new IOException("Database file not found in assets");
                }
                outputStream = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, length);
                }

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            }
        }
        return file.getPath();
    }

}
