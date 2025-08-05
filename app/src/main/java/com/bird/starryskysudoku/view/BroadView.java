package com.bird.starryskysudoku.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.entity.ProblemData;
import com.bird.starryskysudoku.entity.TagData;

public class BroadView extends AppCompatImageView {
    private final int SELECT_NONE = 0;
    private final int SELECT_ON = 1;
    private final int BE_SELECTED = -1;
    private final int WRONG = 2;
    public static final int PROBLEM = 1;
    public static final int EMPTY = 0;

    private ProblemData[][] mData;
    private TagData[][] mTagData;
    private ImageView mBroad;
    private float mWidth;
    private float mHeight;
    private int mRow;
    private int mCol;
    private int mBigBlock;
    private int mTextSize;
    private int mTextAlpha;
    private int mLine;
    private boolean mWrong = false;
    private boolean mHasDone = false;
    private Listener mListener;
    private Bitmap mProblemNormal;
    private Bitmap mProblemLight;
    private Bitmap mProblemWrong;
    private Bitmap mEmptyNormal;
    private Bitmap mEmptyLight;
    private Bitmap mEmptyWrong;
    private Bitmap mEmptySelected;
    private MotionEvent mEvent = null;

    public interface Listener {
        void onTouch(int row, int col, int block);
    }

    public BroadView(@NonNull Context context) {
        super(context);
        initView();
    }

    public BroadView(@NonNull Context context, @NonNull AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public BroadView(@NonNull Context context, @NonNull AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    public void setListener(Listener listener) {
        mListener = listener;
    }

    public void setTextSize(int size) {
        mTextSize = size;
        invalidate();
    }

    public void setTextAlpha(int alpha) {
        mTextAlpha = alpha;
        invalidate();
    }

    public void setLine(int line) {
        mLine = line;
    }

    public void initView() {
        mProblemNormal = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_filled_off);
        mProblemLight = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_filled_on);
        mProblemWrong = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_filled_clash);
        mEmptyNormal = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_none_off);
        mEmptyLight = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_none_on);
        mEmptyWrong = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_focus_clash);
        mEmptySelected = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_play_grid_focus_off);
    }

    public void initData(ProblemData[][] data) {
        mData = data;
    }

    public void initTagData(TagData[][] tagData) {
        mTagData = tagData;
    }

    public void overDone(ProblemData[][] data) {
        mData = data;
        mHasDone = true;
    }

    public void setWrong(boolean wrong) {
        mWrong = wrong;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mWidth = (float) ((w - 54) / 9.0);
        mHeight = (float) ((h - 54) / 9.0);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
    }

    @Override
    @SuppressLint("DrawAllocation")
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Rect rect = new Rect();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                rect.set((int) (28 + (mWidth * j)), (int) (28 + (mWidth * i)),
                        (int) (28 + (mWidth * (j + 1))), (int) (28 + (mWidth * (i + 1))));
                if (mData[i][j].type == PROBLEM) {
                    if (mData[i][j].status == SELECT_ON | mData[i][j].status == BE_SELECTED) {
                        canvas.drawBitmap(mProblemLight, null, rect, new Paint());
                    } else if (mData[i][j].status == WRONG) {
                        canvas.drawBitmap(mProblemWrong, null, rect, new Paint());
                    } else {
                        canvas.drawBitmap(mProblemNormal, null, rect, new Paint());
                    }
                } else if (mData[i][j].type == EMPTY) {
                    if (mData[i][j].status == BE_SELECTED) {
                        canvas.drawBitmap(mEmptySelected, null, rect, new Paint());
                    } else if (mData[i][j].status == SELECT_ON) {
                        canvas.drawBitmap(mEmptyLight, null, rect, new Paint());
                    } else if (mData[i][j].status == WRONG) {
                        canvas.drawBitmap(mEmptyWrong, null, rect, new Paint());
                    } else {
                        canvas.drawBitmap(mEmptyNormal, null, rect, new Paint());
                    }
                } else {

                }

            }
        }
    }

    /*@Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
        Paint tag = new Paint();
        tag.setTextSize(30);
        tag.setColor(Color.GRAY);
        tag.setAntiAlias(true);
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (mData[i][j].value.equals("0")) {
                    float x, y;
                    x = mWidth * j + 28;
                    y = mWidth * i + 28;
                    int position = 0;
                    for (int m = 0; m < 3; m++) {
                        for (int n = 0; n < 3; n++) {
                            if (!mTagData[i][j].tags[position].equals("0")) {
                                canvas.drawText(mTagData[i][j].tags[position],
                                        (float) (x + (mWidth / 3) * (n + 0.32)),
                                        (float) (y + (mHeight / 3) * (m + 0.7)), tag);
                            }
                            position++;
                        }
                    }
                }
            }
        }
    }*/

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
        Paint tag = new Paint();
        tag.setTextSize(33);
        tag.setColor(Color.GRAY);
        tag.setTypeface(Typeface.DEFAULT_BOLD);
        tag.setAntiAlias(true);
        tag.setTextAlign(Paint.Align.CENTER); // 水平居中对齐（关键）
        float subWidth = mWidth / 3;  // 3x3子网格的单个子区域宽度
        float subHeight = mHeight / 3; // 3x3子网格的单个子区域高度

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (mData[i][j].value.equals("0")) {
                    // 当前格子左上角坐标（x=列起始，y=行起始）
                    float cellLeft = 28 + mWidth * j;
                    float cellTop = 28 + mWidth * i;
                    int position = 0;

                    // 遍历3x3子网格（m=行索引，n=列索引）
                    for (int m = 0; m < 3; m++) {
                        for (int n = 0; n < 3; n++) {
                            if (!mTagData[i][j].tags[position].equals("0")) {
                                // 计算当前子区域的中心坐标
                                float subCenterX = cellLeft + n * subWidth + subWidth / 2; // 子区域中心X
                                float subCenterY = cellTop + m * subHeight + subHeight / 2; // 子区域中心Y

                                // 计算文字基线（垂直居中补偿）
                                float baseline = subCenterY - (tag.ascent() + tag.descent()) / 2;

                                // 绘制居中文字（水平居中通过setTextAlign实现，垂直居中通过baseline）
                                canvas.drawText(mTagData[i][j].tags[position], subCenterX, baseline, tag);
                            }
                            position++;
                        }
                    }
                }
            }
        }
    }

/*    @Override
    public void onDrawForeground(@NonNull Canvas canvas) {
        super.onDrawForeground(canvas);
        Paint number = new Paint();
        number.setAntiAlias(true);
        number.setColor(Color.BLACK);
        if (!mHasDone) {
            number.setTextSize(78);
            number.setTypeface(Typeface.DEFAULT_BOLD);
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (mData[i][j].value != null && !mData[i][j].value.equals("0")) {
                        canvas.drawText(mData[i][j].value, (float) (52 + (mWidth * j)),
                                (float) (83 + (mWidth * i)), number);
                    }
                }
            }
        } else {
            number.setTextSize(mTextSize);
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (i == mLine) {
                        number.setColor(Color.BLACK);
                        number.setTextSize(mTextSize);
                        number.setAlpha(mTextAlpha);
                        canvas.drawText(mData[i][j].value,
                                (float) (52 + (mWidth * j) - mTextSize * 0.04),
                                (float) (83 + (mWidth * i) + mTextSize * 0.02), number);
                    } else {
                        number.setColor(Color.BLACK);
                        number.setTextSize(48);
                        number.setAlpha(255);
                        canvas.drawText(mData[i][j].value, (float) (52 + (mWidth * j)),
                                (float) (83 + (mWidth * i)), number);

                    }
                }
            }
        }*/

    @Override
    public void onDrawForeground(@NonNull Canvas canvas) {
        super.onDrawForeground(canvas);
        Paint number = new Paint();
        number.setAntiAlias(true);
        number.setColor(Color.BLACK);
        number.setTextAlign(Paint.Align.CENTER); // 水平居中对齐（核心设置）

        if (!mHasDone) {
            number.setTextSize(80);
            number.setTypeface(Typeface.DEFAULT_BOLD);
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (mData[i][j].value != null && !mData[i][j].value.equals("0")) {
                        // 计算格子左上角坐标
                        float cellLeft = 28 + mWidth * j;  // 格子左边界（与onDraw中rect一致）
                        float cellTop = 28 + mWidth * i;   // 格子上边界
                        // 计算格子中心坐标
                        float centerX = cellLeft + mWidth / 2;  // 水平中心
                        float centerY = cellTop + mWidth / 2;   // 垂直中心（格子为正方形）
                        // 计算文字基线（垂直居中补偿）
                        float baseline = centerY - (number.ascent() + number.descent()) / 2;

                        // 绘制居中文字（x=中心X，y=基线）
                        canvas.drawText(mData[i][j].value, centerX, baseline, number);
                    }
                }
            }
        } else {
            number.setTextSize(80);
            number.setTypeface(Typeface.DEFAULT_BOLD);
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (i == mLine) {
                        number.setColor(Color.BLACK);
                        number.setTextSize(mTextSize);
                        number.setAlpha(mTextAlpha);

                        // 计算格子中心和基线（与普通状态逻辑一致）
                        float cellLeft = 28 + mWidth * j;
                        float cellTop = 28 + mWidth * i;
                        float centerX = cellLeft + mWidth / 2;
                        float centerY = cellTop + mWidth / 2;
                        float baseline = centerY - (number.ascent() + number.descent()) / 2;

                        canvas.drawText(mData[i][j].value, centerX, baseline, number);
                    } else {
                        number.setColor(Color.BLACK);
                        number.setTextSize(80);
                        number.setAlpha(255);

                        // 计算格子中心和基线（与普通状态逻辑一致）
                        float cellLeft = 28 + mWidth * j;
                        float cellTop = 28 + mWidth * i;
                        float centerX = cellLeft + mWidth / 2;
                        float centerY = cellTop + mWidth / 2;
                        float baseline = centerY - (number.ascent() + number.descent()) / 2;

                        canvas.drawText(mData[i][j].value, centerX, baseline, number);
                    }
                }
            }
        }
        /*---*/
        Paint rectangular = new Paint();
        rectangular.setColor(Color.BLACK);
        rectangular.setStrokeWidth(1);
        rectangular.setStyle(Paint.Style.STROKE);
        Rect rect = new Rect();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                rect.set((int) (28 + (mWidth * j)), (int) (28 + (mWidth * i)),
                        (int) (28 + (mWidth * (j + 1))), (int) (28 + (mWidth * (i + 1))));
                canvas.drawRect(rect, rectangular);
            }
        }
        Paint line = new Paint();
        line.setColor(Color.BLACK);
        line.setStrokeWidth(9);
        line.setStyle(Paint.Style.STROKE);
        line.setAntiAlias(true);  // 抗锯齿，避免边缘模糊
        // 修复：计算线条偏移量（线条宽度的一半，避免边缘裁剪）
        float lineOffset = line.getStrokeWidth() / 2;  // 5px（10px宽度的一半）

        /*横线：包含顶部、中间、底部边框（共4条线）*/
        for (int i = 0; i < 4; i++) {
            float y = 28 - lineOffset + (mWidth * i * 3);  // 原y=26 → 增加偏移量，避免顶部裁剪
            // 左右边界也偏移，避免两侧裁剪
            canvas.drawLine(28 - lineOffset, y, 28 + (mWidth * 9) + lineOffset, y, line);
        }

        /*竖线：包含左侧、中间、右侧边框（共4条线）*/
        for (int i = 0; i < 4; i++) {
            float x = 28 - lineOffset + (mWidth * i * 3);  // 原x=28 → 增加偏移量，避免左侧裁剪
            // 上下边界也偏移，避免顶部/底部裁剪
            canvas.drawLine(x, 28 - lineOffset, x, 28 + (mWidth * 9) + lineOffset, line);
        }

        /*横线*//*
        for (int i = 1; i < 3; i++) {
            canvas.drawLine(26, 26 + (mWidth * i * 3), 27 + (mWidth * 9),
                    26 + (mWidth * i * 3), line);
        }
        *//*竖线*//*
        for (int i = 1; i < 3; i++) {
            canvas.drawLine(28 + (mWidth * i * 3), 26, 28 + (mWidth * i * 3),
                    27 + (mWidth * 9), line);
        }*/

        /*
        *//*横线：绘制3条水平线（包含顶部、中间、底部，共4条线形成3个区块）*//*
        // 修改循环范围：i从0到3（原1到2），增加顶部和底部外边框
        for (int i = 0; i < 4; i++) {
            float y = 26 + (mWidth * i * 3);  // y坐标：i=0（顶部）、1、2、3（底部）
            canvas.drawLine(26, y, 27 + (mWidth * 9), y, line);
        }

        *//*竖线：绘制3条垂直线（包含左侧、中间、右侧，共4条线形成3个区块）*//*
        // 修改循环范围：i从0到3（原1到2），增加左侧和右侧外边框
        for (int i = 0; i < 4; i++) {
            float x = 28 + (mWidth * i * 3);  // x坐标：i=0（左侧）、1、2、3（右侧）
            canvas.drawLine(x, 26, x, 27 + (mWidth * 9), line);
        }*/

        /*绘制大棋盘外边框*/
        Paint outerBorder = new Paint();
        outerBorder.setColor(Color.WHITE);          // 白色边框
        outerBorder.setStrokeWidth(2);              // 边框宽度（可调整）
        outerBorder.setStyle(Paint.Style.STROKE);   // 描边模式
        outerBorder.setAntiAlias(true);             // 抗锯齿

        // 计算外边框矩形（基于现有棋盘边距和总宽度）
        int borderMargin = 24; // 边框与棋盘的间距（比内部格子边距28小4，确保边框完全显示）
        Rect outerRect = new Rect(
                borderMargin,  // 左边界
                borderMargin,  // 上边界
                (int)(borderMargin + mWidth * 9),  // 右边界（9个格子总宽度）
                (int)(borderMargin + mWidth * 9)   // 下边界（9个格子总高度，假设正方形）
        );
        canvas.drawRect(outerRect, outerBorder);    // 绘制外边框
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        super.draw(canvas);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mHasDone | mWrong) {
            return false;
        }
        mEvent = event;
        if (mEvent.getAction() == MotionEvent.ACTION_DOWN) {
            float x = mEvent.getX();
            float y = mEvent.getY();
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (x > (28 + (mWidth * j)) && x < (28 + (mWidth * (j + 1)))) {
                        if (y > (28 + (mWidth * i)) && y < (28 + (mWidth * (i + 1)))) {
                            mRow = i;
                            mCol = j;
                            mBigBlock = getBigBlock(i, j);
                            break;
                        }
                    }
                }
            }
            if (mListener != null) {
                mListener.onTouch(mRow, mCol, mBigBlock);
            }
        }
        return super.onTouchEvent(event);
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
