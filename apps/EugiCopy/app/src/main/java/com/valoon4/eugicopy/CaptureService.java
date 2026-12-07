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
        Button b=new Button(this);b.setText("COPY");b.setAllCaps(false);
        b.setOnClickListener(v->capture());
        WindowManager.LayoutParams p=params(-2,-2,Gravity.END|Gravity.CENTER_VERTICAL);p.x=dp(4);
        mount(b,p);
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
        rows.sort(Comparator.comparingInt((Row r)->r.bounds.top).thenComparingInt(r->r.bounds.left));
        showSelection(rows);
    }
    // Read visible nodes only, only on explicit capture. Prefer real text;
    // a content description is a fallback for nodes without readable children.
    private boolean collect(AccessibilityNodeInfo n,List<Row> out,int depth){
        if(depth>60 || ++visited>2500 || !n.isVisibleToUser() || n.isPassword() || n.isEditable())return false;
        boolean childText=false;
        for(int i=0;i<n.getChildCount() && visited<2500;i++){
            AccessibilityNodeInfo child=n.getChild(i);
            if(child==null)continue;
            try {childText |= collect(child,out,depth+1);} finally {child.recycle();}
        }
        if(childText)return true;
        CharSequence value=n.getText();
        if(value==null || value.toString().trim().isEmpty())value=n.getContentDescription();
        if(value==null)return false;
        String s=value.toString().trim();
        if(s.isEmpty())return false;
        Rect b=new Rect();n.getBoundsInScreen(b);
        if(b.isEmpty())return false;
        for(Row r:out)if(r.text.equals(s)&&r.bounds.equals(b))return true;
        out.add(new Row(s,b));return true;
    }
    private Button btn(LinearLayout l,String text,Runnable action){
        Button b=new Button(this);b.setText(text);b.setOnClickListener(v->action.run());l.addView(b);return b;
    }
    private void showSelection(List<Row> rows){
        selecting=true;
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xfffafafa);panel.setPadding(dp(12),dp(12),dp(12),dp(12));
        TextView title=new TextView(this);title.setTextColor(0xff111111);title.setTextSize(18);
        title.setText("EugiCopy · "+rows.size()+" sichtbare Texte\nNachrichten auswählen (auch UI-Texte möglich)");
        panel.addView(title);
        ArrayList<CheckBox> boxes=new ArrayList<>();
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        for(Row r:rows){
            CheckBox c=new CheckBox(this);c.setTextColor(0xff111111);c.setText(r.text);c.setChecked(false);boxes.add(c);list.addView(c);
        }
        LinearLayout actions=new LinearLayout(this);
        btn(actions,"Alle",()->{for(CheckBox c:boxes)c.setChecked(true);});
        btn(actions,"Keine",()->{for(CheckBox c:boxes)c.setChecked(false);});
        btn(actions,"Zurück",()->closeSelection());
        panel.addView(actions);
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
    @Override public void onInterrupt(){selecting=false;remove();}
    @Override public void onDestroy(){connected=false;selecting=false;remove();super.onDestroy();}
}
