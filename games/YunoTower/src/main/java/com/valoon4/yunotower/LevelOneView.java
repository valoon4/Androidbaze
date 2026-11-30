package com.valoon4.yunotower;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

final class LevelOneView extends View {
    // D: Randloop. Open route, ending at the central capsule station.
    private static final float[][] ROUTE = {
            {0, 76}, {580, 76}, {580, 300}, {64, 300},
            {64, 190}, {270, 190}
    };
    private static final float MAP_W = 640f, MAP_H = 360f;
    private static final float ROUTE_LENGTH = routeLength();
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

    private static float segmentLength(int i) {
        return (float) Math.hypot(ROUTE[i + 1][0] - ROUTE[i][0],
                ROUTE[i + 1][1] - ROUTE[i][1]);
    }

    private static float routeLength() {
        float total = 0;
        for (int i = 0; i < ROUTE.length - 1; i++) total += segmentLength(i);
        return total;
    }

    private void drawRoute(Canvas canvas) {
        shape.reset();
        shape.moveTo(ROUTE[0][0], ROUTE[0][1]);
        for (int i = 1; i < ROUTE.length; i++) {
            shape.lineTo(ROUTE[i][0], ROUTE[i][1]);
        }
        paint.setColor(0xFF777777);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(34);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawPath(shape, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawAlien(Canvas canvas, float progress) {
        float remaining = progress * ROUTE_LENGTH;
        int i = 0;
        while (i < ROUTE.length - 2 && remaining > segmentLength(i)) {
            remaining -= segmentLength(i++);
        }
        float fraction = Math.min(1f, remaining / segmentLength(i));
        float x = ROUTE[i][0] + fraction * (ROUTE[i + 1][0] - ROUTE[i][0]);
        float y = ROUTE[i][1] + fraction * (ROUTE[i + 1][1] - ROUTE[i][1]);
        shape.reset();
        shape.moveTo(x, y - 10);
        shape.lineTo(x + 9, y - 3);
        shape.lineTo(x + 6, y + 9);
        shape.lineTo(x - 6, y + 9);
        shape.lineTo(x - 9, y - 3);
        shape.close();
        paint.setColor(0xFF77CC44);
        canvas.drawPath(shape, paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x, y - 2, 4, paint);
        paint.setColor(Color.BLACK);
        canvas.drawCircle(x + 1, y - 2, 2, paint);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (running) {
            long now = SystemClock.uptimeMillis();
            sim.advance(Math.min(0.1f, (now - lastFrame) / 1000f));
            lastFrame = now;
        }
        // Fixed logical coordinate system scaled to available screen.
        float scale = Math.min(getWidth() / MAP_W, getHeight() / MAP_H);
        if (scale <= 0f) return;
        canvas.save();
        canvas.translate((getWidth() - MAP_W * scale) / 2f, (getHeight() - MAP_H * scale) / 2f);
        canvas.scale(scale, scale);

        paint.setColor(0xFF31412D);
        canvas.drawRect(0, 38, MAP_W, MAP_H, paint);
        drawRoute(canvas);

        paint.setColor(0xFF999999);
        canvas.drawRect(0, 53, 26, 99, paint);
        paint.setColor(0xFF555555);
        canvas.drawRect(270, 145, 410, 237, paint);
        for (int i = 0; i < sim.capsules(); i++) {
            float x = 280 + (i % 5) * 24;
            float y = 154 + (i / 5) * 37;
            paint.setColor(0xFF49C7E9);
            canvas.drawRect(x, y, x + 17, y + 29, paint);
        }

        for (int i = 0; i < LevelOne.COUNT; i++) {
            float t = sim.position(i);
            if (t >= 0f && t < 1f) drawAlien(canvas, t);
        }

        paint.setColor(Color.WHITE);
        paint.setTextSize(15);
        canvas.drawText("Kapseln: " + sim.capsules() + "/10", 12, 24, paint);
        canvas.drawText("Aliens: " + sim.spawned() + "/10", 170, 24, paint);
        canvas.drawText("Tutorial", 500, 24, paint);
        if (sim.gameOver()) {
            paint.setColor(0xFF202020);
            canvas.drawRect(216, 112, 424, 147, paint);
            paint.setColor(0xFFFF5555);
            paint.setTextSize(25);
            canvas.drawText("GAME OVER", 240, 139, paint);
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
