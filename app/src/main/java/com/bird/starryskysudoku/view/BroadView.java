package com.bird.starryskysudoku.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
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
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Rect rect = new Rect((int) (28 + (mWidth * j)), (int) (28 + (mWidth * i)),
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

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
        Paint tag=new Paint();
        tag.setTextSize(20);
        tag.setColor(Color.GRAY);
        tag.setAntiAlias(true);
        for (int i=0;i<9;i++) {
            for (int j=0;j<9;j++) {
                if(mData[i][j].value.equals("0")) {
                    float x,y;
                    x=mWidth*j+28;
                    y=mWidth*i+28;
                    int position=0;
                    for(int m=0;m<3;m++) {
                        for(int n=0;n<3;n++) {
                            if(!mTagData[i][j].tags[position].equals("0")) {

                            }
                        }
                    }
                }
            }
        }
    }
}
