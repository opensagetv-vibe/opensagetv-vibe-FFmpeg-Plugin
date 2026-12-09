package org.opensagetv.vibe.ffmpeg;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** One public player-hook load; no path, arbitrary API or seek exposed by HTTP. */
final class PushAudioMenu {
    final String generation=java.util.UUID.randomUUID().toString().replace("-", "");
    private final Supplier<String[]> languages;
    private final Supplier<String> selected;
    private final IntConsumer change;
    private final BooleanSupplier valid;
    private long requestId;
    private int requested=-1;
    private volatile boolean retired;
    void retire(){retired=true;}
    PushAudioMenu(Supplier<String[]> languages,Supplier<String> selected,
            IntConsumer change,BooleanSupplier valid) {
        this.languages=languages;this.selected=selected;this.change=change;this.valid=valid;
    }
    private String[] checked() {
        if(retired||!valid.getAsBoolean())throw new IllegalStateException("push_audio_source_retired");
        String[] values=languages.get();
        if(values==null||values.length<1||values.length>32)throw new IllegalStateException("push_audio_inventory_unavailable");
        values=values.clone();
        for(String value:values)if(value==null||value.length()>256)throw new IllegalStateException("push_audio_inventory_invalid");
        if(retired||!valid.getAsBoolean())throw new IllegalStateException("push_audio_source_retired");
        return values;
    }
    synchronized String json() {
        String[] values=checked();String current=selected.get();int index=-1,matches=0;
        for(int i=0;i<values.length;i++)if(values[i].equals(current)){index=i;matches++;}
        if(matches!=1)throw new IllegalStateException("push_audio_selection_ambiguous");
        StringBuilder out=new StringBuilder("{\"revision\":1,\"menuGeneration\":\"").append(generation)
                .append("\",\"audioSelection\":{\"revision\":1,\"selectedStreamIndex\":").append(index).append(",\"tracks\":[");
        for(int i=0;i<values.length;i++) {
            if(i>0)out.append(',');
            out.append("{\"streamIndex\":").append(i).append(",\"title\":\"");
            for(char c:values[i].toCharArray()) {
                if(c=='"'||c=='\\')out.append('\\').append(c);
                else if(c<32)out.append(' ');else out.append(c);
            }
            out.append("\"}");
        }
        return out.append("]}}").toString();
    }
    synchronized String select(String expected,long id,int index) {
        String[] values=checked();
        if(!generation.equals(expected)||id<1||id>9007199254740991L||index<0||index>=values.length)
            throw new IllegalArgumentException("push_audio_request_invalid");
        if(id==requestId&&index==requested)return "{\"revision\":1,\"accepted\":true,\"duplicate\":true}";
        if(id<=requestId)throw new IllegalStateException("push_audio_request_stale");
        // Claim before enqueueing; timeout never authorizes replaying a control.
        requestId=id;requested=index;change.accept(index);
        return "{\"revision\":1,\"accepted\":true}";
    }
}
