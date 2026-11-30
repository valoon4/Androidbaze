package com.valoon4.yunotower;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View blank = new View(this);
        blank.setBackgroundColor(0xFF000000);
        setContentView(blank);
    }
}
