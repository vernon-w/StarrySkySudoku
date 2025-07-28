package com.bird.starryskysudoku.pages;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bird.starryskysudoku.R;
import com.bird.starryskysudoku.music.PlayMusic;

public class HowToPlayPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_howtoplaypage);
        ImageView backButton = findViewById(R.id.guide_back);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PlayMusic.getInstance().playButtonTap();
                finish();
                overridePendingTransition(R.anim.mappage_back, R.anim.setguide_right_out);
            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            PlayMusic.getInstance().playButtonTap();
            finish();
            overridePendingTransition(R.anim.mappage_back, R.anim.setguide_right_out);
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        PlayMusic.getInstance().playBGM();
    }

    @Override
    protected void onPause() {
        super.onPause();
        PlayMusic.getInstance().stopBGM();
    }
}