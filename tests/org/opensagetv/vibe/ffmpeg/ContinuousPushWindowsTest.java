package org.opensagetv.vibe.ffmpeg;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
/** Portable Windows negotiation/dead-generation negatives, not native proof. */
public final class ContinuousPushWindowsTest {
    static void check(boolean pass){if(!pass)throw new AssertionError("Windows custody guard");}
    static void write(Path p,String s)throws Exception{Files.write(p,s.getBytes(StandardCharsets.US_ASCII));}
    static String field(String json,String key){return String.valueOf(((Map<?,?>)MiniJson.parse(json)).get(key));}
    public static void main(String[] args)throws Exception{
        System.setProperty("vibe.ffmpeg.sageHome",args[0]);String originalOs=System.getProperty("os.name");
        RuntimePaths p;
        try{System.setProperty("os.name","Windows 11");p=RuntimePaths.detect();}
        finally{System.setProperty("os.name",originalOs);}
        check(p.windows);Files.createDirectories(p.runtimeDir);
        write(p.ini,"[stdinctrl]\nruntime_bitrate_control=true\n");
        Map<String,Object> c=new HashMap<String,Object>();c.put("platform","windows-x64");c.put("selectedBackend","qsv");
        c.put("runtimeBitrateControlRevision",1);c.put("pushRuntimeRevision",1);
        Map<String,Object> b=new HashMap<String,Object>();b.put("qsv",Collections.singletonMap("usable",true));b.put("nvenc",Collections.singletonMap("usable",true));c.put("backends",b);
        check(!ContinuousPushService.supported(p,c));check(RuntimeBitrateControl.backend(c).isEmpty());
        c.put("runtimeBitrateNvencRevision",1);check(!ContinuousPushService.supported(p,c));
        c.put("runtimeBitrateWindowsRevision",1);check(!ContinuousPushService.supported(p,c));
        check(RuntimeBitrateControl.backend(c).equals("nvenc"));
        c.put("pushWindowsRevision",1);check(ContinuousPushService.supported(p,c));
        c.put("runtimeBitrateWindowsRevision","1");check(!ContinuousPushService.supported(p,c));c.put("runtimeBitrateWindowsRevision",1);
        b.put("nvenc",Collections.singletonMap("usable",false));check(!ContinuousPushService.supported(p,c));b.put("nvenc",Collections.singletonMap("usable",true));
        final Map<String,String> props=new HashMap<String,String>();
        ContinuousPushService owner=new ContinuousPushService(p,new ContinuousPushService.Properties(){
            public void put(String k,String v){props.put(k,v);}public void remove(String k){props.remove(k);}
        },()->true).withRuntimeBackend(()->"nvenc");
        DirectOutputOptions output=new DirectOutputOptions("server","auto","SOURCE","SOURCE","aac","128","","mpegts","needed");
        String receipt=owner.reserve(1000,4000,output),token=field(receipt,"token"),profile=field(receipt,"fixedFormat");
        Path root=p.statusDir.resolve("push-control").resolve(profile.substring(9,41));
        Path dead=root.resolve("123-456"),live=root.resolve("234-567");Files.createDirectory(dead);Files.createDirectory(live);
        write(dead.resolve("state"),"123-456 ready 0 4000 4000 4000\n");write(live.resolve("state"),"234-567 ready 0 4000 4000 4000\n");
        check(field(owner.status(token),"state").equals("encoder_unavailable"));
        write(live.resolve("alive"),"1");check(field(owner.status(token),"generation").equals("234-567"));
        owner.rate(token,"234-567",1,2000);Files.delete(live.resolve("alive"));
        check(field(owner.status(token),"state").equals("encoder_unavailable"));
        try{owner.rate(token,"234-567",2,2500);throw new AssertionError();}catch(IllegalStateException expected){}
        owner.close();check(props.isEmpty());check(Files.exists(dead.resolve("state")));
        b.put("nvenc",Collections.singletonMap("usable",false));b.put("amf",Collections.singletonMap("usable",true));c.put("selectedBackend","amf");
        check(!ContinuousPushService.supported(p,c));c.put("runtimeBitrateAmfRevision",1);
        check(ContinuousPushService.supported(p,c));check(RuntimeBitrateControl.backend(c).equals("amf"));
        c.put("runtimeBitrateAmfRevision","1");check(!ContinuousPushService.supported(p,c));
        System.out.println("PASS Windows exact NVENC/AMF/old-engine revisions and dead/alive generation custody guards");
    }
}
