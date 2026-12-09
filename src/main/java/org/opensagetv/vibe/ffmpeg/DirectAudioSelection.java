package org.opensagetv.vibe.ffmpeg;

import java.util.*;

/** Source stream indices, never decoder track-group IDs or audio ordinals. */
final class DirectAudioSelection {
    final int index;
    final String language;
    DirectAudioSelection(int index,String language){
        if(index < -1 || index > 8191)throw new IllegalArgumentException("invalid_audio_stream_index");
        this.index=index;this.language=language==null?"":language.trim().toLowerCase(Locale.ROOT);
        if(!this.language.isEmpty()&&!this.language.matches("[a-z]{2,8}(-[a-z0-9]{1,8})*"))
            throw new IllegalArgumentException("invalid_audio_language");
    }
    static String languageKey(String value){
        String key=value==null?"":value.toLowerCase(Locale.ROOT).split("-",2)[0];
        if(key.length()==2)try{return new Locale(key).getISO3Language();}catch(MissingResourceException ignored){}
        if("fre".equals(key))return "fra";if("ger".equals(key))return "deu";
        return key;
    }
    static List<Map<String,Object>> tracks(Map<String,Object> source){
        List<Map<String,Object>> result=new ArrayList<Map<String,Object>>();
        Object value=source.get("audioTracks");
        if(value instanceof List)for(Object row:(List<?>)value)if(row instanceof Map){
            @SuppressWarnings("unchecked") Map<String,Object> track=(Map<String,Object>)row;
            result.add(track);
        }
        return result;
    }
    Map<String,Object> choose(Map<String,Object> source){
        List<Map<String,Object>> tracks=tracks(source);
        if(index>=0){
            for(Map<String,Object> track:tracks)if(DirectOutputOptions.number(track.get("index"))==index)return track;
            throw new IllegalArgumentException("selected_audio_stream_not_found");
        }
        Map<String,Object> best=null;int bestScore=Integer.MIN_VALUE;
        for(Map<String,Object> track:tracks){
            String lang=DirectOutputOptions.string(track.get("language"));
            String title=DirectOutputOptions.string(track.get("title")).toLowerCase(Locale.ROOT);
            boolean secondary=Boolean.TRUE.equals(track.get("visualImpaired"))||"nar".equalsIgnoreCase(lang)
                ||title.contains("commentary")||title.contains("narration")||title.contains("narrative")
                ||title.contains("audio description")||title.contains("descriptive")||title.contains("director");
            int score=(!language.isEmpty()&&languageKey(language).equals(languageKey(lang))?1000:0)
                +(Boolean.TRUE.equals(track.get("default"))?120:0)+(secondary?-250:80);
            if(best==null||score>bestScore){best=track;bestScore=score;}
        }
        return best;
    }
    Map<String,Object> selectedSource(Map<String,Object> source){
        Map<String,Object> selected=choose(source);
        Map<String,Object> result=new LinkedHashMap<String,Object>(source);
        result.remove("audioCodec");result.remove("audioBitrate");result.remove("audioChannels");
        if(selected!=null){
            result.put("audioCodec",selected.get("codec"));result.put("audioBitrate",selected.get("bitrate"));
            result.put("audioChannels",selected.get("channels"));result.put("selectedAudioIndex",selected.get("index"));
        }
        return result;
    }
    String json(Map<String,Object> source){
        Map<String,Object> selected=choose(source);
        StringBuilder out=new StringBuilder("{\"revision\":1,\"selectedStreamIndex\":")
            .append(selected==null?-1:DirectOutputOptions.number(selected.get("index")))
            .append(",\"outputAudioStreams\":").append(selected==null?0:1).append(",\"tracks\":[");
        boolean first=true;
        for(Map<String,Object> track:tracks(source)){
            if(!first)out.append(',');first=false;
            out.append("{\"streamIndex\":").append(DirectOutputOptions.number(track.get("index")));
            for(String key:new String[]{"codec","language","title"})out.append(",\"").append(key).append("\":\"")
                .append(MimDirectSessionService.jsonEscape(DirectOutputOptions.string(track.get(key)))).append('"');
            out.append('}');
        }
        return out.append("]}").toString();
    }
}
