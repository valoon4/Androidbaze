package com.valoon4.eugicopy;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.text.*;
import android.util.AtomicFile;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class QueueActivity extends Activity {
    private JSONObject queue;
    private AtomicFile store;
    private TextView counter, meta, body, state;
    private EditText draft;
    private final ArrayList<Integer> deck=new ArrayList<>();
    private int pos=0;
    private boolean loading=false;
    private float downX,downY;
    private boolean swipeActive;
    private static final String[] STATES={"todo","draft","done","skip"};

    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        store=new AtomicFile(new File(getFilesDir(),"message_queue.json"));
        try{
            queue=store.getBaseFile().exists() ? QueueParser.validate(new String(store.readFully(),StandardCharsets.UTF_8)) : QueueParser.empty();
        }catch(Exception e){
            toast("Queue konnte nicht geladen werden – Original bleibt erhalten");
            finish();return;
        }
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
        int p=dp(12);l.setPadding(p,p,p,p);l.setFitsSystemWindows(true);
        counter=new TextView(this);counter.setTextSize(19);l.addView(counter);
        LinearLayout imports=new LinearLayout(this);
        button(imports,"Puffer import",()->{
            String raw=Buffer.read(this);
            if(raw.trim().isEmpty()){toast("Puffer leer");return;}
            try{confirmReplace(QueueParser.parse(raw));}catch(Exception e){toast("Importfehler");}
        });
        button(imports,"JSON einfügen",()->pasteDialog());
        button(imports,"JSON kopieren",()->copy(queue.toString(),"Queue JSON"));
        l.addView(imports);
        meta=new TextView(this);meta.setTextSize(13);l.addView(meta);
        ScrollView scroll=new ScrollView(this);
        body=new TextView(this);body.setTextSize(17);body.setPadding(0,p,0,p);scroll.addView(body);
        l.addView(scroll,new LinearLayout.LayoutParams(-1,0,2));
        // Horizontal swipes on the message card move through the current deck;
        // vertical gestures continue to scroll the original message.
        body.setOnTouchListener((v,e)->{
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    downX=e.getX();downY=e.getY();swipeActive=true;return true;
                case MotionEvent.ACTION_MOVE:
                    if(swipeActive && Math.abs(e.getX()-downX)>dp(24) && Math.abs(e.getX()-downX)>Math.abs(e.getY()-downY)*1.5f)
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx=e.getX()-downX,dy=e.getY()-downY;
                    if(swipeActive && Math.abs(dx)>dp(65) && Math.abs(dx)>Math.abs(dy)*1.5f)move(dx<0?1:-1);
                    else v.performClick();
                    swipeActive=false;v.getParent().requestDisallowInterceptTouchEvent(false);return true;
                case MotionEvent.ACTION_CANCEL: swipeActive=false;return false;
            }
            return true;
        });
        state=new TextView(this);l.addView(state);
        draft=new EditText(this);draft.setGravity(Gravity.TOP);draft.setHint("Deine Antwort (wird lokal gespeichert)");
        draft.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        l.addView(draft,new LinearLayout.LayoutParams(-1,0,1));
        draft.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable s){
                if(loading || current()==null)return;
                JSONObject item=current();
                try{
                    String old=item.optString("status");
                    item.put("draft",s.toString());
                    if(old.equals("todo") || old.equals("draft"))item.put("status",s.toString().trim().isEmpty()?"todo":"draft");
                    persist();refreshLabels();
                }catch(JSONException e){toast("Entwurf konnte nicht gespeichert werden");}
            }
        });
        LinearLayout actions=new LinearLayout(this);
        button(actions,"Antwort kopieren",()->{
            JSONObject i=current();if(i!=null && !i.optString("draft").isEmpty())copy(i.optString("draft"),"Antwort");
            else toast("Noch keine Antwort");
        });
        button(actions,"Done",()->setState("done"));
        button(actions,"Skip",()->setState("skip"));
        button(actions,"Todo",()->setState("todo"));
        l.addView(actions);
        LinearLayout nav=new LinearLayout(this);
        button(nav,"←",()->move(-1));button(nav,"Zufall",()->randomPending());
        button(nav,"→",()->move(1));button(nav,"Clear all",()->clearAll());
        l.addView(nav);
        setContentView(l);
        rebuild(false);render();
    }

    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    private void button(LinearLayout l,String text,Runnable run){
        Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(12);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(3),0,dp(3),0);
        b.setOnClickListener(v->run.run());l.addView(b,new LinearLayout.LayoutParams(0,-2,1));
    }
    private JSONArray items(){return queue.optJSONArray("items");}
    private JSONObject current(){
        return deck.isEmpty()||pos<0||pos>=deck.size()?null:items().optJSONObject(deck.get(pos));
    }
    private void rebuild(boolean shuffled){
        deck.clear();for(int i=0;i<items().length();i++)deck.add(i);
        if(shuffled)Collections.shuffle(deck);pos=0;
    }
    private boolean write(JSONObject value){
        FileOutputStream out=null;
        try{
            out=store.startWrite();out.write(value.toString().getBytes(StandardCharsets.UTF_8));store.finishWrite(out);return true;
        }catch(Exception e){if(out!=null)store.failWrite(out);toast("Speicherfehler – bitte JSON sichern");return false;}
    }
    private boolean persist(){return write(queue);}
    private void refreshLabels(){
        int todo=0,drafts=0,done=0,skip=0;
        for(int i=0;i<items().length();i++){
            String s=items().optJSONObject(i).optString("status");
            switch(s){case "todo":todo++;break;case "draft":drafts++;break;case "done":done++;break;case "skip":skip++;break;}
        }
        counter.setText("Inbox · "+items().length()+" | Todo "+todo+" · Draft "+drafts+" · Done "+done+" · Skip "+skip);
        JSONObject i=current();
        state.setText(i==null?"":i.optString("status").toUpperCase(Locale.ROOT));
    }
    private void render(){
        loading=true;
        JSONObject i=current();
        draft.setEnabled(i!=null);
        if(i==null){meta.setText("Keine Nachrichten");body.setText("Importiere deinen Discord-Puffer oder eine EugiCopy-JSON.");draft.setText("");}
        else{
            meta.setText((pos+1)+"/"+deck.size()+" · "+i.optString("author")+" "+i.optString("timestamp")+
                ("review".equals(i.optString("kind"))?" · PRÜFEN":""));
            String c=i.optString("reply_context");
            String t=i.optString("text");
            body.setText((c.isEmpty()?"":"Antwortkontext: "+c+"\n\n")+(t.isEmpty()?"[Kein Text im Export – eventuell Anhang]":t));
            draft.setText(i.optString("draft"));draft.setSelection(draft.length());
        }
        loading=false;refreshLabels();
    }
    private void move(int delta){if(deck.isEmpty())return;pos=(pos+delta+deck.size())%deck.size();render();}
    private void randomPending(){
        ArrayList<Integer> pending=new ArrayList<>();
        for(int i=0;i<deck.size();i++){
            String s=items().optJSONObject(deck.get(i)).optString("status");
            if(s.equals("todo")||s.equals("draft"))pending.add(i);
        }
        if(pending.size()>1)pending.remove(Integer.valueOf(pos));
        if(pending.isEmpty()){toast("Keine offenen Nachrichten");return;}
        pos=pending.get(new Random().nextInt(pending.size()));render();
    }
    private void setState(String s){
        JSONObject i=current();if(i==null)return;
        try{i.put("status",s);persist();refreshLabels();}catch(JSONException e){toast("Statusfehler");}
    }
    private void copy(String text,String label){
        if(!persist())return;
        try{
            ClipData clip=ClipData.newPlainText(label,text);
            if(android.os.Build.VERSION.SDK_INT>=24){
                android.os.PersistableBundle extras=new android.os.PersistableBundle();
                extras.putBoolean("android.content.extra.IS_SENSITIVE",true);clip.getDescription().setExtras(extras);
            }
            ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(clip);
            toast("Kopiert");
        }catch(RuntimeException e){toast("Zwischenablage zu groß oder nicht verfügbar");}
    }
    private void pasteDialog(){
        EditText edit=new EditText(this);edit.setHint("EugiCopy Queue JSON hier einfügen");
        edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        new AlertDialog.Builder(this).setTitle("JSON importieren").setView(edit)
            .setNegativeButton("Abbrechen",null).setPositiveButton("Prüfen",(d,w)->{
                try{confirmReplace(QueueParser.validate(edit.getText().toString()));}
                catch(Exception e){toast("Ungültige Queue JSON: "+e.getMessage());}
            }).show();
    }
    private void confirmReplace(JSONObject incoming){
        int count=incoming.optJSONArray("items").length();
        Runnable apply=()->{if(write(incoming)){queue=incoming;rebuild(false);render();toast(count+" Einträge importiert");}};
        if(items().length()==0){apply.run();return;}
        new AlertDialog.Builder(this).setTitle("Queue ersetzen?")
            .setMessage(count+" neue Einträge ersetzen die aktuelle Queue samt Entwürfen. Vorher JSON sichern.")
            .setNegativeButton("Abbrechen",null).setPositiveButton("Ersetzen",(d,w)->apply.run()).show();
    }
    private void clearAll(){
        new AlertDialog.Builder(this).setTitle("Alle Nachrichten und Entwürfe löschen?")
            .setMessage("Nur die lokale Queue wird geleert. Der Discord-Puffer bleibt separat erhalten. Vorher bei Bedarf JSON kopieren.")
            .setNegativeButton("Abbrechen",null).setPositiveButton("Alles löschen",(d,w)->{
                try{JSONObject empty=QueueParser.empty();if(write(empty)){queue=empty;rebuild(false);render();}}
                catch(JSONException e){toast("Fehler");}
            }).show();
    }
    @Override protected void onPause(){super.onPause();if(queue!=null)persist();}
}
