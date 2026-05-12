package com.example.cybercandle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;
import android.graphics.Path;
import android.animation.ValueAnimator;

public class CandleAnimationView extends View {
    public float flameHeight = 160f;
    public float flameWidth = 100f;
    private Paint paint;
    private float candleHeight = 950f;  // 默认蜡烛高度
    private float candleWidth = 100f;   // 默认蜡烛宽度
    private Random random;

    private float flameOffsetX = 0f;
    private float flameOffsetY = 0f;
    private float flameVelocityX = 0f;
    private float flameVelocityY = 0f;
    private Random rand = new Random();

    private ValueAnimator heightAnimator;

    public float getCandleHeight() {
        return candleHeight;
    }

    public CandleAnimationView(Context context) {
        super(context);
        init();
    }

    public CandleAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG); // 抗锯齿
        paint.setColor(Color.parseColor("#FFA500")); // 蜡烛橙色
        random = new Random();
    }

    public void setCandleHeightSmooth(float targetHeight) {
        if (heightAnimator != null && heightAnimator.isRunning()) {
            heightAnimator.cancel();
        }
        heightAnimator = ValueAnimator.ofFloat(this.candleHeight, targetHeight);
        heightAnimator.setDuration(300); // 平滑动画
        heightAnimator.addUpdateListener(animation -> {
            this.candleHeight = (float) animation.getAnimatedValue();
            invalidate();  // 重新绘制
        });
        heightAnimator.start();
    }

    private void drawFlame(Canvas canvas, float cx, float cy) {
        Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerPaint.setColor(Color.YELLOW);
        outerPaint.setStyle(Paint.Style.FILL);
        outerPaint.setAlpha(180);

        Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setColor(Color.RED);
        innerPaint.setStyle(Paint.Style.FILL);
        innerPaint.setAlpha(220);

        float flameHeight = 60f;
        float flameWidth = 30f;

        // 火焰抖动
        float offsetX = (float) Math.sin(System.currentTimeMillis() / 100.0) * 5 + random.nextFloat() * 4 - 2;
        float offsetY = (float) Math.sin(System.currentTimeMillis() / 150.0) * 3;

        // 外焰水滴形
        Path outerPath = new Path();
        outerPath.moveTo(cx + offsetX, cy + offsetY); // 顶点
        outerPath.cubicTo(cx - flameWidth + offsetX, cy + flameHeight / 2 + offsetY,
                cx + flameWidth + offsetX, cy + flameHeight / 2 + offsetY,
                cx + offsetX, cy + flameHeight + offsetY);
        canvas.drawPath(outerPath, outerPaint);

        // 内焰水滴形
        Path innerPath = new Path();
        innerPath.moveTo(cx + offsetX, cy + offsetY);
        innerPath.cubicTo(cx - flameWidth / 2 + offsetX, cy + flameHeight / 3 + offsetY,
                cx + flameWidth / 2 + offsetX, cy + flameHeight / 3 + offsetY,
                cx + offsetX, cy + flameHeight / 2 + offsetY);
        canvas.drawPath(innerPath, innerPaint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float baseY = getHeight() - candleHeight;

        // 绘制蜡烛
        paint.setColor(Color.parseColor("#FFA93A"));
        canvas.drawRect(cx - candleWidth / 2, baseY, cx + candleWidth / 2, getHeight(), paint);

        // 如果火焰的高度或宽度为 0，则不绘制火焰
        if (flameHeight == 0f || flameWidth == 0f) {
            return;
        }

        // 更新火焰偏移（平滑随机漂移）
        flameVelocityX += (rand.nextFloat() - 0.5f) * 0.5f; // 横向缓慢随机加速度
        flameVelocityY += (rand.nextFloat() - 0.5f) * 0.2f; // 纵向缓慢随机加速度

        // 限制最大偏移
        flameVelocityX = Math.max(Math.min(flameVelocityX, 5f), -5f);
        flameVelocityY = Math.max(Math.min(flameVelocityY, 3f), -3f);
        flameOffsetX += flameVelocityX;
        flameOffsetY += flameVelocityY;

        // 阻尼，让速度不会无限增加
        flameVelocityX *= 0.9f;
        flameVelocityY *= 0.9f;

        // 限制最大偏移
        flameOffsetX = Math.max(Math.min(flameOffsetX, candleWidth / 2 - 5f), -candleWidth / 2 + 5f);
        flameOffsetY = Math.max(Math.min(flameOffsetY, 3f), -3f);

        // 外焰光晕渐变
        Paint outerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerGlowPaint.setStyle(Paint.Style.FILL);
        outerGlowPaint.setShader(new android.graphics.RadialGradient(
                cx + flameOffsetX, baseY - flameHeight / 2 + flameOffsetY, flameWidth * 1.5f, // 扩大光晕半径
                Color.parseColor("#FFFE9F"), Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));

        // 外焰渐变
        Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerPaint.setStyle(Paint.Style.FILL);
        outerPaint.setShader(new android.graphics.RadialGradient(
                cx + flameOffsetX, baseY - flameHeight / 2 + flameOffsetY, flameWidth,
                Color.parseColor("#FF8400"), Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));


        // 内焰渐变
        Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setStyle(Paint.Style.FILL);
        innerPaint.setShader(new android.graphics.RadialGradient(
                cx + flameOffsetX, baseY - flameHeight / 2 + flameOffsetY, flameWidth / 2,
                Color.RED, Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));

        // 绘制外焰光晕
        canvas.drawCircle(cx + flameOffsetX, baseY - flameHeight / 2 + flameOffsetY, flameWidth * 1.5f, outerGlowPaint);

        // 外焰水滴形
        Path outerPath = new Path();
        outerPath.moveTo(cx + flameOffsetX, baseY - flameHeight + flameOffsetY); // 顶尖
        outerPath.cubicTo(
                cx - flameWidth / 2 + flameOffsetX, baseY - flameHeight / 3 + flameOffsetY,
                cx + flameWidth / 2 + flameOffsetX, baseY - flameHeight / 3 + flameOffsetY,
                cx + flameOffsetX, baseY + flameOffsetY
        );
        canvas.drawPath(outerPath, outerPaint);

        // 内焰水滴形
        Path innerPath = new Path();
        innerPath.moveTo(cx + flameOffsetX, baseY - flameHeight * 0.9f + flameOffsetY);
        innerPath.cubicTo(
                cx - flameWidth / 4 + flameOffsetX, baseY - flameHeight / 4 + flameOffsetY,
                cx + flameWidth / 4 + flameOffsetX, baseY - flameHeight / 4 + flameOffsetY,
                cx + flameOffsetX, baseY + flameOffsetY
        );
        canvas.drawPath(innerPath, innerPaint);

        // 持续刷新
        postInvalidateOnAnimation();
    }


    public void setCandleHeight(float height) {
        // 平滑插值
        candleHeight += (height - candleHeight) * 0.1f;
        invalidate(); // 重新绘制
    }
}
