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
        migrateStraightTutorial();
        if (state != null) {
            screen = state.getInt("screen", MENU);
            world = state.getInt("world", 1);
            level = state.getInt("level", 1);
            if(screen==GAME && state.getInt("campaignRevision",1)<CampaignDesign.REVISION) {
                int shifted=Math.min(TOTAL_LEVELS,levelId(world,level)+1);
                world=(shifted-1)/10+1;level=(shifted-1)%10+1;
            }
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
        state.putInt("campaignRevision",CampaignDesign.REVISION);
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

    private void migrateStraightTutorial() {
        if(progress.getInt("campaignRevision",0)>=CampaignDesign.REVISION) return;
        int previous=clearedThrough(), pending=progress.getInt("shiftedClearedThrough",0);
        SharedPreferences.Editor edit=progress.edit().putInt("campaignRevision",CampaignDesign.REVISION)
                .putInt("clearedThrough",CampaignDesign.shiftProgress(previous));
        if(pending>0) edit.putInt("shiftedClearedThrough",CampaignDesign.shiftProgress(pending));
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
            if(completed==4) completed=Math.max(completed,progress.getInt("shiftedClearedThrough",0));
            progress.edit().putInt("clearedThrough", completed).remove("shiftedClearedThrough").apply();
        }
    }

    private void showScreen(int destination) {
        if (levelView != null) {
            levelView.pause();
            levelView = null;
        }
        screen = destination;
        applyGameFullscreen();
        if (screen == GAME && CampaignDesign.playable(world,level) && unlocked(world,level)) {
            showLevelOne();
            return;
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(CrayonArt.PAPER);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        scroll.addView(content);

        if (screen == MENU) {
            addTitle(content, "YUNO TOWER");
            addButton(content, "Spielen", v -> showScreen(WORLDS));
        } else if (screen == WORLDS) {
            addTitle(content, "Weltauswahl");
            addButton(content, "Shop", v -> showScreen(SHOP));
            boolean test=progress.getBoolean("testAllTowers",false);
            addButton(content,"Testmodus: alle Türme "+(test?"AN":"AUS"),v->{
                progress.edit().putBoolean("testAllTowers",!test).apply();showScreen(WORLDS);
            });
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
                String label = "Level " + i + (CampaignDesign.playable(world,i)?" – "+CampaignDesign.get(world,i).name:"");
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
        content.setBackgroundColor(world==1 && level==1?0xFFF9B95F:0xFFF6DDA7);
        Button retry = new Button(this);
        retry.setText("↻"); retry.setContentDescription("Erneut versuchen"); styleGameButton(retry);
        Button next = new Button(this);
        next.setText("→"); next.setContentDescription("Weiter zur Levelauswahl"); styleGameButton(next);
        next.setVisibility(View.GONE);
        Button start = new Button(this);
        start.setText("▶"); start.setContentDescription("Welle starten"); styleGameButton(start);
        final int currentLevel=level, currentWorld=world;
        levelView = new LevelOneView(this, world,level,clearedThrough(),progress.getBoolean("testAllTowers",false), () -> {
            if (levelView == null || screen != GAME || world != currentWorld || level != currentLevel) return;
            if (levelView.won()) {
                int before=clearedThrough();
                onLevelWon();
                for(int type=2;type<=LevelOne.TOWER_COUNT;type++) {
                    int threshold=CampaignDesign.unlockedAfter(type);
                    if(before<threshold && clearedThrough()>=threshold)
                        android.widget.Toast.makeText(this,LevelOne.NAMES[type]+" freigeschaltet!",android.widget.Toast.LENGTH_LONG).show();
                }
                next.setVisibility(View.VISIBLE);
            }
            retry.setVisibility(View.VISIBLE);
        }, () -> {
            if (levelView != null && screen == GAME && world == currentWorld && level == currentLevel) {
                start.setContentDescription("Nächste Welle starten");
                start.setVisibility(View.VISIBLE);
            }
        });
        content.addView(levelView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        retry.setOnClickListener(v -> {
            LevelOneView current=levelView;
            if(current==null || current.finished()) {showScreen(GAME);return;}
            current.pause();
            android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setMessage("Level neu starten?")
                    .setPositiveButton("Neu starten",(d,w)->showScreen(GAME))
                    .setNegativeButton("Abbrechen",null).create();
            dialog.setOnDismissListener(d->{if(levelView==current) current.resume();});
            dialog.show();
        });
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(android.view.Gravity.CENTER);
        start.setOnClickListener(v -> {
            if (levelView != null) levelView.startWave();
            v.setVisibility(View.GONE);
        });
        Button speed=addButton(controls, "1×", v -> {
            if(levelView!=null) ((Button)v).setText(levelView.cycleSpeed()+"×");
        });
        speed.setContentDescription("Spielgeschwindigkeit"); styleGameButton(speed);
        controls.addView(start);
        controls.addView(retry);
        next.setOnClickListener(v -> showScreen(LEVELS));
        controls.addView(next);
        Button back=addButton(controls, "‹", v -> showScreen(LEVELS));
        back.setContentDescription("Zurück"); styleGameButton(back);
        // Compact icon controls; real actions and accessibility descriptions stay intact.
        for (int i=0;i<controls.getChildCount();i++) {
            View child=controls.getChildAt(i);
            if(child instanceof Button) {
                Button b=(Button)child;
                b.setMinWidth(0); b.setMinimumWidth(0);
                b.setMinHeight(0); b.setMinimumHeight(0);
                b.setPadding(dp(10),0,dp(10),0);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(b==start?92:62),dp(48));
                lp.setMargins(dp(4),dp(2),dp(4),dp(3)); b.setLayoutParams(lp);
            }
        }
        content.addView(controls);
        setContentView(content);
        levelView.resume();
    }

    private int dp(int value) { return Math.round(value*getResources().getDisplayMetrics().density); }

    private void applyGameFullscreen() {
        boolean game=screen==GAME && CampaignDesign.playable(world,level) && unlocked(world,level);
        View decor=getWindow().getDecorView();
        if(android.os.Build.VERSION.SDK_INT>=30) {
            android.view.WindowInsetsController controller=getWindow().getInsetsController();
            if(controller!=null) {
                controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                if(game) controller.hide(android.view.WindowInsets.Type.systemBars());
                else controller.show(android.view.WindowInsets.Type.systemBars());
            }
        } else {
            decor.setSystemUiVisibility(game ? View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY : 0);
        }
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus) applyGameFullscreen();
    }

    private void addTitle(LinearLayout content, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(CrayonArt.INK);
        title.setTypeface(android.graphics.Typeface.create("casual",android.graphics.Typeface.BOLD));
        title.setTextSize(text.equals("YUNO TOWER")?30:18);
        content.addView(title);
    }

    private Button addButton(LinearLayout content, String text, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(text);
        styleButton(button);
        button.setAllCaps(false);
        button.setOnClickListener(action);
        content.addView(button);
        return button;
    }

    private void styleGameButton(Button b) {
        b.setAllCaps(false);b.setTextColor(0xFFFFFFFF);b.setTextSize(23);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{-android.R.attr.state_enabled},gameButtonShape(0xFF344A61,0xFF22334C));
        bg.addState(new int[]{android.R.attr.state_pressed},gameButtonShape(0xFF288AB2,0xFF123D64));
        bg.addState(new int[]{},gameButtonShape(0xFF173B61,0xFF071A37));
        b.setBackground(bg);
    }
    private android.graphics.drawable.GradientDrawable gameButtonShape(int top,int bottom) {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});
        d.setCornerRadius(dp(15));d.setStroke(dp(2),0xFF55DDF8);return d;
    }
    private void styleButton(Button b) {
        b.setAllCaps(false);
        b.setTextColor(CrayonArt.INK);
        b.setTypeface(android.graphics.Typeface.create("casual",android.graphics.Typeface.BOLD));
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{-android.R.attr.state_enabled},buttonShape(0xFFD8CCB9));
        bg.addState(new int[]{android.R.attr.state_pressed},buttonShape(0xFFE8B975));
        bg.addState(new int[]{},buttonShape(0xFFF6DDA7));
        b.setBackground(bg);
        b.setPadding(12,4,12,4);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
        lp.setMargins(3,3,3,3); b.setLayoutParams(lp);
    }
    private android.graphics.drawable.GradientDrawable buttonShape(int color) {
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(color);d.setCornerRadius(10);d.setStroke(2,CrayonArt.INK);return d;
    }

    @Override
    public void onBackPressed() {
        if (screen == GAME) showScreen(LEVELS);
        else if (screen == LEVELS || screen == SHOP) showScreen(WORLDS);
        else if (screen == WORLDS) showScreen(MENU);
        else super.onBackPressed();
    }
}
