package org.opensagetv.vibe.ffmpeg;
import java.util.*;

public final class DirectAudioSelectionTest {
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static void refuses(Runnable r){try{r.run();throw new AssertionError("invalid selection accepted");}catch(IllegalArgumentException expected){}}
    public static void main(String[] args){
        Map<String,Object> source=DirectOutputOptions.parseProbe("{\"streams\":["+
            "{\"index\":0,\"codec_type\":\"video\",\"codec_name\":\"mpeg2video\",\"width\":1920,\"height\":1080},"+
            "{\"index\":2,\"codec_type\":\"audio\",\"codec_name\":\"ac3\",\"bit_rate\":\"384000\",\"channels\":6,\"tags\":{\"language\":\"eng\"},\"disposition\":{\"default\":1}},"+
            "{\"index\":5,\"codec_type\":\"audio\",\"codec_name\":\"aac\",\"bit_rate\":\"128000\",\"channels\":2,\"tags\":{\"language\":\"spa\"}}]}");
        Map<String,String> q=new LinkedHashMap<String,String>();q.put("outputRevision","1");
        check("0:a?".equals(DirectOutputOptions.from(q).audioMap()),"old clients changed");
        q.put("audioStreamIndex","5");refuses(()->DirectOutputOptions.from(q));
        q.put("audioSelectionRevision","2");refuses(()->DirectOutputOptions.from(q));q.put("audioSelectionRevision","1");
        DirectOutputOptions explicit=DirectOutputOptions.from(q).resolveAudio(source);
        check("0:5".equals(explicit.audioMap()),"source index treated as ordinal");
        check(explicit.audioSelection.json(source).contains("\"outputAudioStreams\":1"),"missing single-audio contract");
        q.put("audioStreamIndex","1");refuses(()->DirectOutputOptions.from(q).resolveAudio(source));
        q.put("audioStreamIndex","-1");check("0:2".equals(DirectOutputOptions.from(q).resolveAudio(source).audioMap()),"default lost");
        q.put("audioLanguage","es-MX");check("0:5".equals(DirectOutputOptions.from(q).resolveAudio(source).audioMap()),"preferred language lost");
        q.put("audioCodec","source");q.put("audioKbps","source");
        List<String> command=new ArrayList<String>();DirectOutputOptions.from(q).resolveAudio(source).append(command,source);
        check(command.contains("aac")&&command.contains("128000")&&!command.contains("384000"),"source settings came from unused audio");
        q.put("audioStreamIndex","5;evil");refuses(()->DirectOutputOptions.from(q));
        q.put("audioStreamIndex","9999");refuses(()->DirectOutputOptions.from(q));
        q.put("audioStreamIndex","-1");q.put("audioLanguage","en&evil");refuses(()->DirectOutputOptions.from(q));
        Map<String,Object> empty=DirectOutputOptions.parseProbe("{\"streams\":[]}");
        check("0:a:0?".equals(new DirectOutputOptions("server","h264","SOURCE","SOURCE","aac","128","2","mpegts","needed")
            .withAudioSelection(new DirectAudioSelection(-1,"")).resolveAudio(empty).audioMap()),"silent source rejected");
        check(DirectOutputOptions.observedJson(source).contains("\"audioStreamCount\":\"2\""),"observed stream count missing");
        DirectAudioSelection.tracks(source).get(0).put("title","Narrative Audio");
        check(DirectOutputOptions.number(new DirectAudioSelection(-1,"").choose(source).get("index"))==5,"Auto differs from Web primary-versus-narrative policy");
        check(DirectOutputOptions.number(new DirectAudioSelection(2,"").choose(source).get("index"))==2,"explicit secondary audio was overridden");
        System.out.println("PASS audio selection negotiation/index/language/source format/one output/legacy/invalid/silent guards");
    }
}
