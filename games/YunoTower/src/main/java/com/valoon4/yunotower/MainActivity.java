package com.valoon4.yunotower;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int WORLD_COUNT = 4;
    private static final int LEVELS_PER_WORLD = 10;
    private static final int TOTAL_LEVELS = WORLD_COUNT * LEVELS_PER_WORLD;
    private static final int MENU = 0, WORLDS = 1, LEVELS = 2, GAME = 3;
    private int screen = MENU, world = 1, level = 1;
    private SharedPreferences progress;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        progress = getSharedPreferences("progress", MODE_PRIVATE);
        if (state != null) {
            screen = state.getInt("screen", MENU);
            world = state.getInt("world", 1);
            level = state.getInt("level", 1);
        }
        showScreen(screen);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putInt("screen", screen);
        state.putInt("world", world);
        state.putInt("level", level);
        super.onSaveInstanceState(state);
    }

    private int levelId(int world, int level) {
        return (world - 1) * LEVELS_PER_WORLD + level;
    }

    private int clearedThrough() {
        return Math.max(0, Math.min(TOTAL_LEVELS, progress.getInt("clearedThrough", 0)));
    }

    private boolean unlocked(int world, int level) {
        return levelId(world, level) <= clearedThrough() + 1;
    }

    private void startLevel(int selectedLevel) {
        if (selectedLevel < 1 || selectedLevel > LEVELS_PER_WORLD
                || !unlocked(world, selectedLevel)) return;
        level = selectedLevel;
        showScreen(GAME);
    }

    // Only call on victory. For now the debug-only test button simulates it.
    private void onLevelWon() {
        if (screen != GAME || !unlocked(world, level)) return;
        int completed = levelId(world, level);
        if (completed > clearedThrough()) {
            progress.edit().putInt("clearedThrough", completed).apply();
        }
        showScreen(LEVELS);
    }

    private void showScreen(int destination) {
        screen = destination;
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        scroll.addView(content);

        if (screen == MENU) {
            addTitle(content, "YUNO TOWER");
            addButton(content, "Spielen", v -> showScreen(WORLDS));
        } else if (screen == WORLDS) {
            addTitle(content, "Weltauswahl");
            for (int i = 1; i <= WORLD_COUNT; i++) {
                final int selected = i;
                String label = "Welt " + i;
                if (!unlocked(i, 1)) label += " (gesperrt)";
                addButton(content, label, v -> {
                    world = selected;
                    showScreen(LEVELS);
                });
            }
            addButton(content, "Zurück", v -> showScreen(MENU));
        } else if (screen == LEVELS) {
            addTitle(content, "Welt " + world);
            for (int i = 1; i <= LEVELS_PER_WORLD; i++) {
                final int selected = i;
                boolean available = unlocked(world, i);
                String label = "Level " + i;
                if (!available) label += " (gesperrt)";
                else if (levelId(world, i) <= clearedThrough()) label += " (geschafft)";
                Button button = addButton(content, label, v -> startLevel(selected));
                button.setEnabled(available);
            }
            addButton(content, "Zurück", v -> showScreen(WORLDS));
        } else if (screen == GAME) {
            addTitle(content, "Welt " + world + " – Level " + level);
            // Empty level screen; gameplay will be defined separately.
            if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                addButton(content, "DEBUG: Sieg simulieren", v -> onLevelWon());
            }
            addButton(content, "Zurück", v -> showScreen(LEVELS));
        }

        setContentView(scroll);
    }

    private void addTitle(LinearLayout content, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        content.addView(title);
    }

    private Button addButton(LinearLayout content, String text, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(action);
        content.addView(button);
        return button;
    }

    @Override
    public void onBackPressed() {
        if (screen == GAME) showScreen(LEVELS);
        else if (screen == LEVELS) showScreen(WORLDS);
        else if (screen == WORLDS) showScreen(MENU);
        else super.onBackPressed();
    }
}
