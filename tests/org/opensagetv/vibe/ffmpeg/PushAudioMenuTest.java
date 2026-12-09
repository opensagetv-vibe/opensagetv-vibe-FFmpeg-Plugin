package org.opensagetv.vibe.ffmpeg;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class PushAudioMenuTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    private static void refuses(Runnable action){try{action.run();throw new AssertionError();}
        catch(IllegalArgumentException|IllegalStateException expected){}}
    public static void main(String[] args) {
        AtomicBoolean live=new AtomicBoolean(true);AtomicInteger selected=new AtomicInteger(),calls=new AtomicInteger();
        String[] labels={"eng \"Main\"", "spa\\SAP\n440Hz"};
        PushAudioMenu menu=new PushAudioMenu(()->labels,()->labels[selected.get()],index->{calls.incrementAndGet();selected.set(index);},live::get);
        Map<String,Object> json=MiniJson.object(menu.json());check(json.get("menuGeneration").equals(menu.generation));
        check(((Number)((Map<?,?>)json.get("audioSelection")).get("selectedStreamIndex")).intValue()==0);
        refuses(()->menu.select("foreign",1,1));refuses(()->menu.select(menu.generation,1,2));
        menu.select(menu.generation,1,1);check(selected.get()==1&&calls.get()==1);
        menu.select(menu.generation,1,1);check(calls.get()==1);
        refuses(()->menu.select(menu.generation,1,0));
        menu.select(menu.generation,2,0);check(calls.get()==2);
        live.set(false);refuses(menu::json);refuses(()->menu.select(menu.generation,3,1));
        live.set(true);menu.retire();refuses(menu::json);
        PushAudioMenu duplicate=new PushAudioMenu(()->new String[]{"same","same"},()->"same",i->{},()->true);
        refuses(duplicate::json);
        System.out.println("PASS Push audio menu: escaped/bounded inventory, exact source, stale/duplicate/retired control");
    }
}
