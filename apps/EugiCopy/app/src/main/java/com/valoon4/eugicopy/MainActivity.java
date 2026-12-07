package com.valoon4.eugicopy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import android.view.View;

public class MainActivity extends Activity {
    private TextView status;
    private EditText buffer;
    private String loaded = "";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int p = (int)(16 * getResources().getDisplayMetrics().density);
        layout.setPadding(p,p,p,p);
        layout.setFitsSystemWindows(true);
        TextView title = new TextView(this);
        title.setText("EugiCopy · v5 Debug"); title.setTextSize(24);
        layout.addView(title);
        status = new TextView(this); layout.addView(status);
        TextView info = new TextView(this);
        info.setText("Aktiviere EugiCopy in den Bedienungshilfen. In Discord COPY für die Liste oder ✓ für Markierungen am Chat-Rand antippen. Im Markiermodus aktualisieren sich die sichtbaren Haken beim Scrollen; nur angetippte Texte werden gespeichert. Der Puffer bleibt lokal; teile ihn nur bewusst.");
        layout.addView(info);
        button(layout, "Bedienungshilfen öffnen", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        buffer = new EditText(this);
        buffer.setGravity(android.view.Gravity.TOP);
        buffer.setTextSize(15);
        buffer.setHint("Gesammelte Nachrichten – hier editierbar");
        layout.addView(buffer, new LinearLayout.LayoutParams(-1,0,1));
        button(layout,"Änderungen speichern", () -> persist());
        button(layout,"Alles kopieren", () -> {
            String s = buffer.getText().toString();
            if(s.isEmpty()) { toast("Puffer leer"); return; }
            ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("EugiCopy",s));
            toast("Kopiert");
        });
        button(layout,"Teilen…", () -> {
            String s = buffer.getText().toString();
            if(s.isEmpty()) { toast("Puffer leer"); return; }
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,s);
            startActivity(Intent.createChooser(i,"Nachrichten teilen"));
        });
        button(layout,"Inbox / Nachrichten-ToDos", () -> {
            String s=buffer.getText().toString();
            if(!s.equals(loaded) && !Buffer.save(this,s)){toast("Speicherfehler");return;}
            loaded=s;startActivity(new Intent(this,QueueActivity.class));
        });
        button(layout,"Puffer leeren", () -> new AlertDialog.Builder(this).setMessage("Alle lokal gesammelten Texte löschen?").setNegativeButton("Abbrechen",null).setPositiveButton("Löschen",(d,w)->{
            if(Buffer.save(this,"")) { loaded=""; buffer.setText(""); } else toast("Speicherfehler");
        }).show());
        setContentView(layout);
    }
    private void button(LinearLayout l,String text,Runnable action) { Button b=new Button(this);b.setText(text);b.setOnClickListener(v->action.run());l.addView(b); }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    private void persist() { String s=buffer.getText().toString(); if(Buffer.save(this,s)){loaded=s;toast("Gespeichert");}else toast("Speicherfehler"); }
    @Override protected void onResume() {
        super.onResume();
        if(buffer==null) return;
        String s=Buffer.read(this);
        if(buffer.getText().toString().equals(loaded)) {loaded=s;buffer.setText(s);}
        else if(!s.equals(loaded)) {toast("Puffer extern geändert – App neu öffnen oder Änderungen bewusst speichern");}
        status.setText(CaptureService.connected ? "Dienst aktiv" : "Dienst aus");
    }
}
