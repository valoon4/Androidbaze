package com.valoon4.yunotower;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int WORLD_COUNT = 4;
    private static final int MENU = -1;
    private static final int WORLD_SELECT = 0;
    private int screen = MENU;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            screen = savedInstanceState.getInt("screen", MENU);
        }
        showScreen(screen);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("screen", screen);
        super.onSaveInstanceState(outState);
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
            addButton(content, "Spielen", v -> showScreen(WORLD_SELECT));
        } else if (screen == WORLD_SELECT) {
            addTitle(content, "Weltauswahl");
            for (int i = 1; i <= WORLD_COUNT; i++) {
                final int world = i;
                addButton(content, "Welt " + world, v -> showScreen(world));
            }
            addButton(content, "Zurück", v -> showScreen(MENU));
        } else {
            addTitle(content, "Welt " + screen);
            addButton(content, "Zurück", v -> showScreen(WORLD_SELECT));
        }

        setContentView(scroll);
    }

    private void addTitle(LinearLayout content, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        content.addView(title);
    }

    private void addButton(LinearLayout content, String text, View.OnClickListener action) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(action);
        content.addView(button);
    }

    @Override
    public void onBackPressed() {
        if (screen > WORLD_SELECT) {
            showScreen(WORLD_SELECT);
        } else if (screen == WORLD_SELECT) {
            showScreen(MENU);
        } else {
            super.onBackPressed();
        }
    }
}
