package com.example.cybercandle;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private TextView countdownTimer;
    private Button startButton, pauseButton, resetButton, setTimeButton;
    private CandleAnimationView candleView;
    private CountDownTimer countDownTimer;
    private long totalTimeInMillis = 60_000; // 默认倒计时 60s
    private long timeLeftInMillis = totalTimeInMillis;
    private boolean isTimerRunning = false;

    private LinearLayout setTimeLayout;

    private final long maxTimeInMillis = 3 * 60 * 60 * 1000; // 3h

    private void showTimePickerDialog() {
        final NumberPicker hourPicker = new NumberPicker(this);
        final NumberPicker minutePicker = new NumberPicker(this);
        final NumberPicker secondPicker = new NumberPicker(this);

        hourPicker.setMinValue(0);
        hourPicker.setMaxValue(3);
        minutePicker.setMinValue(0);
        minutePicker.setMaxValue(59);
        secondPicker.setMinValue(0);
        secondPicker.setMaxValue(59);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.addView(hourPicker);
        layout.addView(minutePicker);
        layout.addView(secondPicker);
        layout.setPadding(20, 20, 20, 20);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Set Countdown Time")
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    int h = hourPicker.getValue();
                    int m = minutePicker.getValue();
                    int s = secondPicker.getValue();

                    totalTimeInMillis = h * 3600_000L + m * 60_000L + s * 1000L;
                    if (totalTimeInMillis > maxTimeInMillis) totalTimeInMillis = maxTimeInMillis;

                    timeLeftInMillis = totalTimeInMillis;
                    updateCountdownText();
                    candleView.setCandleHeightSmooth(950f); // 重置蜡烛
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        countdownTimer = findViewById(R.id.countdownTimer);
        startButton = findViewById(R.id.startButton);
        pauseButton = findViewById(R.id.pauseButton);
        resetButton = findViewById(R.id.resetButton);
        candleView = findViewById(R.id.candleView);
        setTimeButton = findViewById(R.id.setTimeButton);

        // 设置时间按钮
        setTimeButton.setOnClickListener(v -> showTimePickerDialog());

        // 启动按钮
        startButton.setOnClickListener(v -> {
            startTimer();
            // startButton.setVisibility(View.GONE); // 保持设置时间按钮可见
        });

        // 暂停按钮
        pauseButton.setOnClickListener(v -> pauseTimer());

        // 重置按钮
        resetButton.setOnClickListener(v -> resetTimer());

        // 初始化倒计时
        createCountDownTimer(timeLeftInMillis);
    }

    // 创建倒计时
    private void createCountDownTimer(long millisInFuture) {
        // 如果之前有计时器，取消掉
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(millisInFuture, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountdownText();

                float meltStep = 0.08f; // 每秒蜡烛融化量
                float newHeight = candleView.getCandleHeight() - meltStep;
                if (newHeight < 0) newHeight = 0;
                candleView.setCandleHeightSmooth(newHeight);
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                startButton.setVisibility(View.VISIBLE);
                pauseButton.setVisibility(View.INVISIBLE);
                setTimeButton.setVisibility(View.VISIBLE); // 倒计时结束后显示设置时间按钮

                // 火焰消失
                candleView.flameHeight = 0f;
                candleView.flameWidth = 0f;

                // 弹出“已专注多长时间”的提示
                long elapsedTimeInMillis = totalTimeInMillis - timeLeftInMillis;
                int elapsedMinutes = (int) (elapsedTimeInMillis / 1000 / 60); // 转换为分钟
                String message = String.format("已专注 %d 分钟", elapsedMinutes);

                // 显示弹出提示
                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("专注完成")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show();
            }
        };
    }

    // 启动定时器
    private void startTimer() {
        createCountDownTimer(timeLeftInMillis); // 每次 start 重新创建计时器
        countDownTimer.start();
        isTimerRunning = true;
        startButton.setVisibility(View.INVISIBLE);
        pauseButton.setVisibility(View.VISIBLE);
    }

    // 暂停定时器
    private void pauseTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        isTimerRunning = false;
        startButton.setVisibility(View.VISIBLE);
        pauseButton.setVisibility(View.INVISIBLE);
    }

    // 重置定时器
    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timeLeftInMillis = totalTimeInMillis; // 保留用户设置时间
        updateCountdownText();
        candleView.setCandleHeightSmooth(950); // 最大高度重置
        isTimerRunning = false;
        startButton.setVisibility(View.VISIBLE);
        pauseButton.setVisibility(View.INVISIBLE);
        setTimeButton.setVisibility(View.VISIBLE); // 显示设置时间按钮
        // 重新初始化火焰
        candleView.flameHeight = 160f;
        candleView.flameWidth = 100f;
    }

    // 更新倒计时文本
    private void updateCountdownText() {
        int hours = (int) (timeLeftInMillis / 1000) / 3600;
        int minutes = (int) (timeLeftInMillis / 1000 % 3600) / 60;
        int seconds = (int) (timeLeftInMillis / 1000 % 60);
        String timeLeft;
        if (hours > 0) {
            timeLeft = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            timeLeft = String.format("%02d:%02d", minutes, seconds);
        }
        countdownTimer.setText(timeLeft);
    }
}
