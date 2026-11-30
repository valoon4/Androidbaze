package com.valoon4.yunotower;

import android.app.Activity;
import android.content.SharedPreferences;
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
    private static final int MENU = 0, WORLDS = 1, LEVELS = 2, GAME = 3, SHOP = 4;
    private int screen = MENU, world = 1, level = 1;
    private SharedPreferences progress;
    private LevelOneView levelView;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        progress = getSharedPreferences("progress", MODE_PRIVATE);
        migrateBossInsertion();
        if (state != null) {
            screen = state.getInt("screen", MENU);
            world = state.getInt("world", 1);
            level = state.getInt("level", 1);
        }
        showScreen(screen);
    }

    @Override protected void onResume() {
        super.onResume();
        if (levelView != null) levelView.resume();
    }

    @Override protected void onPause() {
        if (levelView != null) levelView.pause();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putInt("screen", screen);
        state.putInt("world", world);
        state.putInt("level", level);
        super.onSaveInstanceState(state);
    }

    // The inserted boss stage must be beaten, but prior wins on shifted maps are preserved.
    private void migrateBossInsertion() {
        if(progress.getInt("campaignRevision",0)>=1) return;
        int previous=clearedThrough();
        SharedPreferences.Editor edit=progress.edit().putInt("campaignRevision",1);
        if(previous>=3) edit.putInt("shiftedClearedThrough",Math.min(TOTAL_LEVELS,previous+1))
                .putInt("clearedThrough",2);
        edit.apply();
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

    // Persist real victory and unlock the next level.
    private void onLevelWon() {
        if (screen != GAME || !unlocked(world, level)) return;
        int completed = levelId(world, level);
        if (completed > clearedThrough()) {
            if(completed==3) completed=Math.max(completed,progress.getInt("shiftedClearedThrough",0));
            progress.edit().putInt("clearedThrough", completed).remove("shiftedClearedThrough").apply();
        }
    }

    private void showScreen(int destination) {
        if (levelView != null) {
            levelView.pause();
            levelView = null;
        }
        screen = destination;
        if (screen == GAME && world == 1 && (level >= 1 && level <= 7)) {
            showLevelOne();
            return;
        }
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
            addButton(content, "Shop", v -> showScreen(SHOP));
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
        } else if (screen == SHOP) {
            addTitle(content, "Shop");
            for (int i = 1; i <= 3; i++) {
                Button slot = addButton(content, "Item " + i + " – noch nicht verfügbar", v -> {});
                slot.setEnabled(false);
            }
            addButton(content, "Zurück", v -> showScreen(WORLDS));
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
            addTitle(content, "Noch nicht implementiert");
            addButton(content, "Zurück", v -> showScreen(LEVELS));
        }

        setContentView(scroll);
    }

    private void showLevelOne() {
        LinearLayout content = new LinearLayout(this);
        content.setFitsSystemWindows(true);
        content.setOrientation(LinearLayout.VERTICAL);
        addTitle(content, level == 1 ? "Welt 1 – Level 1: Tutorial" : "Welt 1 – Level " + level);
        Button retry = new Button(this);
        retry.setText("Erneut versuchen");
        retry.setVisibility(View.GONE);
        Button next = new Button(this);
        next.setText("Weiter zur Levelauswahl");
        next.setVisibility(View.GONE);
        Button start = new Button(this);
        start.setText("Welle starten");
        final int currentLevel=level;
        levelView = new LevelOneView(this, level, clearedThrough() >= 2, clearedThrough() >= 6, () -> {
            if (levelView == null || screen != GAME || world != 1 || level != currentLevel) return;
            if (levelView.won()) {
                boolean newSlowUnlock = currentLevel == 2 && clearedThrough() < 2;
                boolean newElectricUnlock = currentLevel == 6 && clearedThrough() < 6;
                onLevelWon();
                if (newSlowUnlock) android.widget.Toast.makeText(this, "Slow-Turm freigeschaltet!", android.widget.Toast.LENGTH_LONG).show();
                if (newElectricUnlock) android.widget.Toast.makeText(this, "Elektroturm freigeschaltet!", android.widget.Toast.LENGTH_LONG).show();
                next.setVisibility(View.VISIBLE);
            }
            retry.setVisibility(View.VISIBLE);
        }, () -> {
            if (levelView != null && screen == GAME && world == 1 && level == currentLevel) {
                start.setText("Nächste Welle starten");
                start.setVisibility(View.VISIBLE);
            }
        });
        content.addView(levelView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        retry.setOnClickListener(v -> showScreen(GAME));
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        start.setOnClickListener(v -> {
            if (levelView != null) levelView.startWave();
            v.setVisibility(View.GONE);
        });
        controls.addView(start);
        addButton(controls, "1x", v -> {
            if(levelView!=null) ((Button)v).setText(levelView.cycleSpeed()+"x");
        });
        controls.addView(retry);
        next.setOnClickListener(v -> showScreen(LEVELS));
        controls.addView(next);
        addButton(controls, "Zurück", v -> showScreen(LEVELS));
        content.addView(controls);
        setContentView(content);
        levelView.resume();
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
        else if (screen == LEVELS || screen == SHOP) showScreen(WORLDS);
        else if (screen == WORLDS) showScreen(MENU);
        else super.onBackPressed();
    }
}
