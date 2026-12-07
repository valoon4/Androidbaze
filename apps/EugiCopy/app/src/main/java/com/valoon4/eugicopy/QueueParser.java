package com.valoon4.eugicopy;

import java.util.*;
import java.util.regex.*;
import org.json.*;

final class QueueParser {
    static final Pattern FULL=Pattern.compile("^([^,]{1,60}),\\s*(\\d{1,2}\\.\\d{1,2}\\.\\d{4}\\s+\\d{1,2}:\\d{2}),\\s*(.*)$");
    static final Pattern DATE=Pattern.compile("^\\d{1,2}\\.\\s*(?:[\\p{L}]+\\s+\\d{4}|\\d{1,2}\\.\\d{4}(?:\\s+\\d{1,2}:\\d{2})?)$");
    static final Pattern PREVIEW=Pattern.compile("^Antwortvorschau,\\s*(.*)$",Pattern.CASE_INSENSITIVE);
    static final Pattern REPLY=Pattern.compile("^[^,]{1,60} antworten,\\s*",Pattern.CASE_INSENSITIVE);
    static final String SCHEMA="eugicopy.queue.v1";
    static JSONObject empty() throws JSONException {
        return new JSONObject().put("schema",SCHEMA).put("items",new JSONArray()).put("source_text","");
    }
    static JSONObject parse(String raw) throws JSONException {
        JSONObject root=empty().put("source_text",raw);
        JSONArray items=root.getJSONArray("items");
        Set<String> names=new HashSet<>();
        for(String line:raw.split("\\r?\\n",-1)){
            Matcher m=FULL.matcher(line.trim());
            if(m.matches())names.add(m.group(1).toLowerCase(Locale.ROOT));
        }
        // Exports without timestamped headers cannot safely infer names.
        String author="", timestamp="", kind="review", context="";
        StringBuilder text=new StringBuilder();
        String pendingPreview="";
        JSONArray previews=new JSONArray();root.put("reply_previews",previews);
        int lineNumber=0;
        for(String sourceLine:raw.split("\\r?\\n",-1)){
            lineNumber++;
            String line=sourceLine.trim();
            if(line.isEmpty())continue;
            Matcher full=FULL.matcher(line);
            Matcher preview=PREVIEW.matcher(line);
            int comma=line.indexOf(',');
            boolean shortHeader=comma>0 && names.contains(line.substring(0,comma).toLowerCase(Locale.ROOT));
            if(full.matches() || shortHeader){
                emit(items,author,timestamp,kind,text.toString(),context);
                text.setLength(0);
                if(full.matches()){author=full.group(1);timestamp=full.group(2);line=full.group(3);}
                else {author=line.substring(0,comma);timestamp="";line=line.substring(comma+1).trim();}
                kind="message";context="";pendingPreview="";
                text.append(REPLY.matcher(line).replaceFirst(""));
            } else if(preview.matches()){
                emit(items,author,timestamp,kind,text.toString(),context);
                text.setLength(0);author="";timestamp="";kind="review";context="";
                pendingPreview=preview.group(1);
                previews.put(new JSONObject().put("source_line",lineNumber).put("text",pendingPreview));
            } else if(DATE.matcher(line).matches() || line.matches(".*Reaktion, zum Entfernen.*") || line.equals("Ganzes Video abspielen")){
                // Raw export retained above, so UI metadata is not lost.
            } else {
                if(text.length()==0 && kind.equals("review") && !pendingPreview.isEmpty())context="[Zuordnung unsicher] "+pendingPreview;
                if(text.length()>0)text.append("\n");
                text.append(sourceLine);
            }
        }
        emit(items,author,timestamp,kind,text.toString(),context);
        return root;
    }
    private static void emit(JSONArray items,String author,String time,String kind,String body,String context) throws JSONException {
        if(body.trim().isEmpty() && author.isEmpty())return;
        if(body.trim().isEmpty())kind="review"; // missing attachment or body
        JSONObject item=new JSONObject().put("id",UUID.randomUUID().toString()).put("source_index",items.length()+1)
            .put("author",author).put("timestamp",time).put("kind",kind).put("text",body)
            .put("reply_context",context).put("status","todo").put("draft","");
        items.put(item);
    }
    static JSONObject validate(String input) throws JSONException {
        JSONObject root=new JSONObject(input);
        if(!SCHEMA.equals(root.optString("schema")))throw new JSONException("Unbekanntes Queue-Format");
        JSONArray items=root.getJSONArray("items");
        if(items.length()>10000)throw new JSONException("Zu viele Einträge");
        Set<String> ids=new HashSet<>();
        for(int i=0;i<items.length();i++){
            JSONObject item=items.getJSONObject(i);
            String id=item.getString("id");
            if(id.isEmpty() || !ids.add(id))throw new JSONException("Fehlende oder doppelte ID");
            item.getString("text");item.getString("draft");
            String status=item.getString("status");
            if(!Arrays.asList("todo","draft","done","skip").contains(status))throw new JSONException("Unbekannter Status");
        }
        return root;
    }
}
