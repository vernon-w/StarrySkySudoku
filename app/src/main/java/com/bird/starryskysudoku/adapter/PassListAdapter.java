package com.bird.starryskysudoku.adapter;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.dialog.MyDialog;
import com.bird.starryskysudoku.dialog.MyDialogManager;
import com.bird.starryskysudoku.entity.MapData;
import com.bird.starryskysudoku.music.PlayMusic;

import java.util.List;

public class PassListAdapter extends RecyclerView.Adapter<PassListAdapter.LinearViewHolder> {
    private List<MapData[]> mPassList;
    private int mPosition;
    private int mLightStar;
    private Context mContext;
    private MyDialog mDialog;
    private TextView mPassNumView;
    private TextView mPassTimesView;
    private ImageView mPassStarView;
    private OpenPlayPage mOpenPlayPage;

    public interface OpenPlayPage {
        void onOpen(String num);
    }

    class LinearViewHolder extends RecyclerView.ViewHolder {
        ImageView[] mStars = new ImageView[4];
        ImageView[] mLines = new ImageView[5];
        ImageView[] mLights = new ImageView[4];
        TextView[] mNums = new TextView[4];
        String[] mStatus = new String[4];

        public LinearViewHolder(@NonNull View itemView) {
            super(itemView);
            mStars[0] = itemView.findViewById(R.id.star_1);
            mStars[1] = itemView.findViewById(R.id.star_2);
            mStars[2] = itemView.findViewById(R.id.star_3);
            mStars[3] = itemView.findViewById(R.id.star_4);

            mLines[0] = itemView.findViewById(R.id.line_0);
            mLines[1] = itemView.findViewById(R.id.line_1);
            mLines[2] = itemView.findViewById(R.id.line_2);
            mLines[3] = itemView.findViewById(R.id.line_3);
            mLines[4] = itemView.findViewById(R.id.line_4);

            mLights[0] = itemView.findViewById(R.id.light_1);
            mLights[1] = itemView.findViewById(R.id.light_2);
            mLights[2] = itemView.findViewById(R.id.light_3);
            mLights[3] = itemView.findViewById(R.id.light_4);

            mNums[0] = itemView.findViewById(R.id.num_1);
            mNums[1] = itemView.findViewById(R.id.num_2);
            mNums[2] = itemView.findViewById(R.id.num_3);
            mNums[3] = itemView.findViewById(R.id.num_4);
        }

    }

    public void setOpenListener(OpenPlayPage openPlayPage) {
        mOpenPlayPage = openPlayPage;
    }

    public PassListAdapter(List<MapData[]> passList, int lightStar) {
        mPassList = passList;
        mLightStar = lightStar;
    }

    @NonNull
    @Override
    public LinearViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LinearViewHolder linearViewHolder;
        mContext = parent.getContext();
        if (viewType == 0) {
            linearViewHolder = new LinearViewHolder(LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.pass_first_item, parent, false));
        } else {
            mDialog = MyDialogManager.getInstance().
                    initView(parent.getContext(), R.layout.dialog_passcheck);
            mPassNumView = mDialog.findViewById(R.id.passcheck_num);
            mPassTimesView = mDialog.findViewById(R.id.passcheck_passtimes);
            mPassStarView = mDialog.findViewById(R.id.passcheck_star);

            mDialog.findViewById(R.id.passcheck_close).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PlayMusic.getInstance().playButtonTap();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            MyDialogManager.getInstance().hide(mDialog);
                        }
                    }, 200);
                }
            });
            TextView passNum = mDialog.findViewById(R.id.passcheck_num);

            mDialog.findViewById(R.id.passcheck_start).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PlayMusic.getInstance().playButtonTap();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (mOpenPlayPage != null) {
                                mOpenPlayPage.onOpen(passNum.getText().toString());
                            }
                            MyDialogManager.getInstance().hide(mDialog);
                        }
                    }, 165);
                }
            });

            linearViewHolder = new LinearViewHolder(LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.pass_item, parent, false));
        }
        return linearViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull LinearViewHolder holder, int position) {
        if (position == 0) {
            return;
        }
        /*倒着排*/
        MapData[] item = mPassList.get(mPassList.size() - position);
        for (int i = 0; i < 4; i++) {
            final int I = i;
            holder.mNums[i].setText(item[i].passNum);
            holder.mStatus[i] = item[i].passStatus;
            holder.mLights[i].setVisibility(View.GONE);
            if (item[i].passStatus != null && item[i].passStatus.equals("已通关")) {
                holder.mNums[i].setTextColor(mContext.getResources().getColor(R.color.map_pass));
                holder.mStars[i].setImageResource(R.drawable.ic_map_star_small_on);

                if (item[i].passNum.equals(String.valueOf(mLightStar))) {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            PlayMusic.getInstance().playMapLightStar();
                            holder.mStars[I].setScaleX(0f);
                            holder.mStars[I].setScaleY(0f);
                            ObjectAnimator scale2 = ObjectAnimator.ofFloat(holder.mStars[I],
                                    "scaleY", 0f, 1.2f, 1f).setDuration(400);
                            scale2.start();
                            ObjectAnimator scale1 = ObjectAnimator.ofFloat(holder.mStars[I],
                                    "scaleX", 0f, 1.2f, 1f).setDuration(400);
                            scale1.start();
                            ObjectAnimator light = ObjectAnimator.ofFloat(holder.mStars[I],
                                    "alpha", 0f, 1f).setDuration(400);
                            light.start();
                        }
                    }, 180);
                }
                holder.mStars[i].setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PlayMusic.getInstance().playDialogShow();
                        mPassStarView.setImageResource(R.drawable.ic_pop_star);
                        mPassNumView.setText(holder.mNums[I].getText());
                        mPassTimesView.setText(item[I].passTimes);
                        MyDialogManager.getInstance().show(mDialog);
                    }
                });
                holder.mLines[i].setImageResource(R.drawable.ic_map_line_left_on);
                if (i == 2) {
                    holder.mLines[i].setImageResource(R.drawable.ic_map_line_right_on);
                }
                if (i == 3) {
                    holder.mLines[i].setImageResource(R.drawable.ic_map_line_right_on);
                    holder.mLines[4].setImageResource(R.drawable.ic_map_line_left_on);
                }
            } else if (item[i].passStatus != null && item[i].passStatus.equals("待通关")) {
                holder.mLights[i].setVisibility(View.VISIBLE);
                ObjectAnimator animator = ObjectAnimator.ofFloat(holder.mLights[i],
                        "alpha", 0.1f, 1f).setDuration(1500);
                animator.setRepeatCount(ObjectAnimator.INFINITE);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.start();
                holder.mLines[i].setImageResource(R.drawable.ic_map_line_left_on);
                if (i == 2) {
                    holder.mLines[i].setImageResource(R.drawable.ic_map_line_right_on);
                }
                if (i == 3) {
                    holder.mLines[i].setImageResource(R.drawable.ic_map_line_right_on);
                }
                if (i == 0) {
                    holder.mLines[0].setImageResource(R.drawable.ic_map_line_left_on);
                }

                holder.mStars[i].setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        PlayMusic.getInstance().playDialogShow();
                        mPassStarView.setImageResource(R.drawable.ic_pop_star_bg);
                        mPassNumView.setText(holder.mNums[I].getText());
                        mPassTimesView.setText(item[I].passTimes);
                        MyDialogManager.getInstance().show(mDialog);
                    }
                });
            } else {
                holder.mNums[i].setTextColor(Color.parseColor("#E7E8E9"));
                holder.mStars[i].setImageResource(R.drawable.ic_map_star_small_off);
                holder.mLines[i].setImageResource(R.drawable.ic_map_line_left_off);
                if (i == 2 | i == 3) {
                    holder.mLines[i].setImageResource(R.drawable.ic_map_line_right_off);
                }
            }
            if (holder.mNums[i].getText().toString().equals("1")) {
                holder.mLines[0].setVisibility(View.GONE);
            }
        }

    }

    @Override
    public int getItemCount() {
        return mPassList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public int getPosition() {
        for (int i = 0; i < mPassList.size(); i++) {
            for (int j = 0; j < 4; j++) {
                if (mPassList.get(i)[j].passStatus != null &&
                        mPassList.get(i)[j].passStatus.equals("待通关")) {
                    mPosition = mPassList.size() - i;
                }
            }
        }
        return mPosition;
    }
}
