package com.valoon4.yunotower;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

final class LevelOneView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private final LevelOne sim = new LevelOne();
    private final Runnable ended;
    private boolean running;
    private boolean reported;
    private long lastFrame;

    LevelOneView(Context context, Runnable ended) {
        super(context);
        this.ended = ended;
        setBackgroundColor(0xFF202020);
    }

    void resume() {
        if (running || sim.gameOver()) return;
        running = true;
        lastFrame = SystemClock.uptimeMillis();
        invalidate();
    }

    void pause() { running = false; }

    @Override protected void onDetachedFromWindow() {
        pause();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (running) {
            long now = SystemClock.uptimeMillis();
            sim.advance(Math.min(0.1f, (now - lastFrame) / 1000f));
            lastFrame = now;
        }
        // Fixed logical coordinate system scaled to available screen.
        float scale = Math.min(getWidth() / 360f, getHeight() / 260f);
        if (scale <= 0f) return;
        canvas.save();
        canvas.translate((getWidth() - 360 * scale) / 2f, (getHeight() - 260 * scale) / 2f);
        canvas.scale(scale, scale);

        paint.setColor(Color.WHITE);
        paint.setTextSize(15);
        canvas.drawText("Kapseln: " + sim.capsules() + "/10", 12, 24, paint);
        canvas.drawText("Aliens: " + sim.spawned() + "/10", 12, 44, paint);

        paint.setColor(0xFF555555);
        canvas.drawRect(20, 108, 286, 152, paint);
        paint.setColor(0xFF999999);
        canvas.drawRect(12, 104, 22, 156, paint);
        for (int i = 0; i < sim.capsules(); i++) {
            float x = 290 + (i % 2) * 26;
            float y = 70 + (i / 2) * 26;
            paint.setColor(0xFF49C7E9);
            canvas.drawRect(x, y, x + 20, y + 22, paint);
        }

        for (int i = 0; i < LevelOne.COUNT; i++) {
            float t = sim.position(i);
            if (t < 0f || t >= 1f) continue;
            float x = 20 + t * 266, y = 130;
            shape.reset();
            shape.moveTo(x, y - 15);
            shape.lineTo(x + 13, y - 4);
            shape.lineTo(x + 9, y + 14);
            shape.lineTo(x - 9, y + 14);
            shape.lineTo(x - 13, y - 4);
            shape.close();
            paint.setColor(0xFF77CC44);
            canvas.drawPath(shape, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, y - 4, 6, paint);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(x + 1, y - 4, 3, paint);
        }

        if (sim.gameOver()) {
            paint.setColor(0xFFFF5555);
            paint.setTextSize(25);
            canvas.drawText("GAME OVER", 100, 235, paint);
        }
        canvas.restore();

        if (sim.gameOver() && !reported) {
            reported = true;
            running = false;
            post(ended);
        } else if (running) {
            postInvalidateOnAnimation();
        }
    }
}
