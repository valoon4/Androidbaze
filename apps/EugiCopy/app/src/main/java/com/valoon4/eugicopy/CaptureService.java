package com.valoon4.eugicopy;

import android.accessibilityservice.AccessibilityService;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.*;
import java.util.*;

public class CaptureService extends AccessibilityService {
    static boolean connected;
    private static final String DISCORD = "com.discord";
    private WindowManager wm;
    private View overlay;
    private boolean selecting;
    private boolean inline;
    private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final ArrayList<View> markers=new ArrayList<>();
    private final LinkedHashMap<String,String> inlineSelected=new LinkedHashMap<>();
    private String inlineBase="";
    private Button inlineDone;
    private final Runnable redraw=()->drawInline();
    private int visited;
    private static class Row {
        final String text; final Rect bounds;
        Row(String t, Rect b){text=t;bounds=b;}
    }
    @Override protected void onServiceConnected() {
        connected=true; wm=(WindowManager)getSystemService(WINDOW_SERVICE); refresh();
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if(wm==null) return;
        if(inline){
            if(!discordForeground()){endInline(false);return;}
            int type=event.getEventType();
            if(DISCORD.contentEquals(event.getPackageName()==null?"":event.getPackageName()) &&
                (type==AccessibilityEvent.TYPE_VIEW_SCROLLED || type==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED || type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)){
                clearMarkers();
                handler.removeCallbacks(redraw);handler.postDelayed(redraw,220);
            }
            return;
        }
        if(selecting) {
            if(!discordForeground()) {selecting=false;remove();}
            return;
        }
        refresh();
    }
    private AccessibilityNodeInfo focusedAppRoot() {
        // The overlay is not focusable. Find the focused application window
        // explicitly so touching our overlay does not select our own UI.
        List<AccessibilityWindowInfo> windows=getWindows();
        try {
            for(AccessibilityWindowInfo w:windows) {
                if(w.getType()==AccessibilityWindowInfo.TYPE_APPLICATION && w.isFocused()) {
                    AccessibilityNodeInfo r=w.getRoot();
                    if(r!=null) return r;
                }
            }
        } finally {for(AccessibilityWindowInfo w:windows) w.recycle();}
        return getRootInActiveWindow();
    }
    private boolean discordForeground() {
        AccessibilityNodeInfo root=focusedAppRoot();
        if(root==null) return false;
        try { return DISCORD.contentEquals(root.getPackageName()==null?"":root.getPackageName()); }
        finally {root.recycle();}
    }
    private void refresh() {
        if(discordForeground()) { if(overlay==null) showBubble(); }
        else remove();
    }
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    private WindowManager.LayoutParams params(int width,int height,int gravity){
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(width,height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT);
        p.gravity=gravity;return p;
    }
    private void mount(View v, WindowManager.LayoutParams p){
        remove();
        try { wm.addView(v,p);overlay=v; } catch(RuntimeException e){ toast("Overlay nicht verfügbar"); }
    }
    private void remove(){if(overlay!=null){try{wm.removeViewImmediate(overlay);}catch(RuntimeException ignored){} overlay=null;}}
    private void showBubble(){
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(LinearLayout.VERTICAL);
        Button b=new Button(this);b.setText("COPY");b.setAllCaps(false);
        b.setOnClickListener(v->capture());bar.addView(b);
        Button mark=new Button(this);mark.setText("✓");mark.setContentDescription("Direkt im Chat markieren");
        mark.setOnClickListener(v->startInline());bar.addView(mark);
        WindowManager.LayoutParams p=params(-2,-2,Gravity.END|Gravity.CENTER_VERTICAL);p.x=dp(4);
        mount(bar,p);
    }
    private void startInline(){
        if(!discordForeground())return;
        inline=true;inlineBase=Buffer.read(this);inlineSelected.clear();
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(LinearLayout.HORIZONTAL);
        inlineDone=btn(bar,"Fertig · 0",()->endInline(true));
        btn(bar,"↻",()->{clearMarkers();handler.removeCallbacks(redraw);handler.postDelayed(redraw,100);});
        WindowManager.LayoutParams p=params(-2,-2,Gravity.TOP|Gravity.END);
        p.y=dp(92);p.x=dp(4);mount(bar,p);
        if(overlay==null){endInline(false);return;}
        handler.postDelayed(redraw,150);
    }
    private void clearMarkers(){
        if(wm!=null)for(View v:markers){try{wm.removeViewImmediate(v);}catch(RuntimeException ignored){}}
        markers.clear();
    }
    private void endInline(boolean openBuffer){
        inline=false;handler.removeCallbacks(redraw);clearMarkers();remove();
        inlineSelected.clear();inlineBase="";inlineDone=null;
        if(openBuffer)startActivity(new android.content.Intent(this,MainActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
        else refresh();
    }
    private void drawInline(){
        clearMarkers();
        if(!inline || !discordForeground())return;
        AccessibilityNodeInfo root=focusedAppRoot();
        if(root==null)return;
        ArrayList<Row> rows=new ArrayList<>();Rect app=new Rect();visited=0;
        try{
            if(!DISCORD.contentEquals(root.getPackageName()==null?"":root.getPackageName()))return;
            root.getBoundsInScreen(app);collect(root,rows,0);
        }finally{root.recycle();}
        if(app.isEmpty())return;
        // Experimental placement: longest candidate per vertical band.
        // This is not a Discord message parser; only exposed nodes can be marked.
        rows.sort(Comparator.comparingInt((Row r)->-r.text.length()));
        ArrayList<Integer> used=new ArrayList<>();
        for(Row r:rows){
            if(markers.size()>=30 || uiLabel(r.text))continue;
            int y=r.bounds.centerY();
            if(y<app.top+dp(165) || y>app.bottom-dp(85))continue;
            if(r.bounds.height()>app.height()/2 || r.bounds.width()<dp(20))continue;
            boolean overlap=false;for(int u:used)if(Math.abs(y-u)<dp(46)){overlap=true;break;}
            if(overlap)continue;
            CheckBox c=new CheckBox(this);
            c.setBackgroundColor(0xeefafafa);
            c.setButtonTintList(android.content.res.ColorStateList.valueOf(0xff176c36));
            c.setContentDescription("Text auswählen: "+r.text);
            c.setChecked(inlineSelected.containsKey(r.text));
            c.setOnClickListener(v->{
                if(!inline || !discordForeground()){c.setChecked(inlineSelected.containsKey(r.text));return;}
                LinkedHashMap<String,String> next=new LinkedHashMap<>(inlineSelected);
                if(c.isChecked())next.put(r.text,r.text);else next.remove(r.text);
                String chosen=String.join("\n",next.values());
                String merged=inlineBase.isEmpty()?chosen:chosen.isEmpty()?inlineBase:inlineBase+"\n"+chosen;
                if(!Buffer.save(this,merged)){c.setChecked(inlineSelected.containsKey(r.text));toast("Speicherfehler");return;}
                inlineSelected.clear();inlineSelected.putAll(next);
                if(inlineDone!=null)inlineDone.setText("Fertig · "+inlineSelected.size());
            });
            WindowManager.LayoutParams p=params(dp(44),dp(44),Gravity.TOP|Gravity.LEFT);
            p.flags|=WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
            p.x=Math.max(app.left,app.right-dp(48));p.y=y-dp(22);
            try{wm.addView(c,p);markers.add(c);used.add(y);}catch(RuntimeException ignored){}
        }
    }
    private void capture(){
        if(!discordForeground()){remove();toast("Bitte Discord öffnen");return;}
        AccessibilityNodeInfo root=focusedAppRoot();
        if(root==null) return;
        ArrayList<Row> rows=new ArrayList<>();
        visited=0;
        try {
            if(!DISCORD.contentEquals(root.getPackageName()==null?"":root.getPackageName()))return;
            collect(root,rows,0);
        } finally {root.recycle();}
        if(rows.isEmpty()){toast("Keine zugänglichen Texte. Discord zeigt sie evtl. nicht an.");return;}
        rows.sort(Comparator.comparingInt((Row r)->r.bounds.top).thenComparingInt(r->r.bounds.left).thenComparing((Row r)->-r.text.length()));
        showSelection(rows);
    }
    // Parent nodes can contain a complete message in their content description
    // while their children expose only the sender name. Read both fields on all
    // visible nodes instead of dropping parents that have readable children.
    private void collect(AccessibilityNodeInfo n,List<Row> out,int depth){
        if(depth>60 || ++visited>2500 || n.isPassword() || n.isEditable())return;
        if(n.isVisibleToUser()){
            Rect bounds=new Rect(); n.getBoundsInScreen(bounds);
            if(!bounds.isEmpty()){
                addCandidate(out,n.getText(),bounds);
                addCandidate(out,n.getContentDescription(),bounds);
            }
        }
        // Some containers are not individually visible although children are.
        for(int i=0;i<n.getChildCount() && visited<2500;i++){
            AccessibilityNodeInfo child=n.getChild(i);
            if(child==null)continue;
            try {collect(child,out,depth+1);} finally {child.recycle();}
        }
    }
    private void addCandidate(List<Row> out,CharSequence value,Rect bounds){
        if(value==null)return;
        String s=value.toString().trim();
        if(s.isEmpty())return;
        for(Row r:out)if(r.text.equals(s)&&r.bounds.equals(bounds))return;
        out.add(new Row(s,new Rect(bounds)));
    }
    private boolean uiLabel(String text){
        return Arrays.asList("Zurück","Sprachanruf starten","Videoanruf starten",
            "Zu neuen Nachrichten springen","Medienauswahl ein- oder ausblenden",
            "Ein Geschenk senden","Sprachnachricht aufnehmen",
            "Back","Start voice call","Start video call","Jump to new messages",
            "Send a gift","Record voice message").contains(text);
    }
    private Button btn(LinearLayout l,String text,Runnable action){
        Button b=new Button(this);b.setText(text);b.setOnClickListener(v->action.run());l.addView(b);return b;
    }
    // Range selection follows the displayed list order, not inferred dates.
    private void selectFrom(List<CheckBox> boxes,int start){
        for(int i=0;i<boxes.size();i++){
            CheckBox c=boxes.get(i);
            c.setChecked(i>=start && c.getVisibility()==View.VISIBLE);
        }
    }
    private void showSelection(List<Row> rows){
        selecting=true;
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xfffafafa);panel.setPadding(dp(12),dp(12),dp(12),dp(12));
        TextView title=new TextView(this);title.setTextColor(0xff111111);title.setTextSize(18);
        title.setText("EugiCopy v4 · "+rows.size()+" Texte\nErste Nachricht antippen → Ab hier ↓ (oder lange drücken)");
        panel.addView(title);
        ArrayList<CheckBox> boxes=new ArrayList<>();
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        for(Row r:rows){
            CheckBox c=new CheckBox(this);c.setTextColor(0xff111111);c.setText(r.text);c.setChecked(false); if(uiLabel(r.text)) c.setVisibility(View.GONE);
            final int index=boxes.size(); boxes.add(c);list.addView(c);
            c.setOnLongClickListener(v->{selectFrom(boxes,index);return true;});
        }
        LinearLayout actions=new LinearLayout(this);
        btn(actions,"Alle",()->{for(CheckBox c:boxes)c.setChecked(c.getVisibility()==View.VISIBLE);});
        btn(actions,"Keine",()->{for(CheckBox c:boxes)c.setChecked(false);});
        btn(actions,"Zurück",()->closeSelection());
        panel.addView(actions);
        btn(panel,"Ab hier ↓ – bis zum Listenende",()->{
            for(int i=0;i<boxes.size();i++){
                CheckBox c=boxes.get(i);
                if(c.getVisibility()==View.VISIBLE && c.isChecked()){selectFrom(boxes,i);return;}
            }
            toast("Erste gewünschte Nachricht markieren");
        });
        btn(panel,"UI-Texte ein-/ausblenden",()->{for(int i=0;i<rows.size();i++)if(uiLabel(rows.get(i).text)){CheckBox c=boxes.get(i);if(c.getVisibility()==View.VISIBLE){c.setChecked(false);c.setVisibility(View.GONE);}else c.setVisibility(View.VISIBLE);}});
        ScrollView scroll=new ScrollView(this);scroll.addView(list);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        btn(panel,"Anhängen & weiter scrollen",()->saveSelection(rows,boxes,false));
        btn(panel,"Vorne einfügen (ältere Texte)",()->saveSelection(rows,boxes,true));
        btn(panel,"Puffer öffnen / kopieren",()->{
            selecting=false;remove();startActivity(new android.content.Intent(this,MainActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        WindowManager.LayoutParams p=params(-1,Math.min(dp(580),getResources().getDisplayMetrics().heightPixels*4/5),Gravity.BOTTOM);
        mount(panel,p);
        if(overlay==null){selecting=false;refresh();}
    }
    private void saveSelection(List<Row> rows,List<CheckBox> boxes,boolean prepend){
        ArrayList<String> chosen=new ArrayList<>();
        for(int i=0;i<rows.size();i++)if(boxes.get(i).isChecked())chosen.add(rows.get(i).text);
        if(chosen.isEmpty()){toast("Bitte Texte auswählen");return;}
        if(!discordForeground()){closeSelection();toast("Discord nicht mehr aktiv");return;}
        if(!Buffer.add(this,String.join("\n",chosen),prepend)){toast("Speicherfehler");return;}
        toast(chosen.size()+" Texte gespeichert");closeSelection();
    }
    private void closeSelection(){selecting=false;remove();refresh();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override public void onInterrupt(){inline=false;selecting=false;handler.removeCallbacks(redraw);clearMarkers();remove();}
    @Override public void onDestroy(){connected=false;inline=false;selecting=false;handler.removeCallbacks(redraw);clearMarkers();remove();super.onDestroy();}
}
