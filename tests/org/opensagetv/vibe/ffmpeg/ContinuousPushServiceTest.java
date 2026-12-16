package org.opensagetv.vibe.ffmpeg;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class ContinuousPushServiceTest {
    static void check(boolean value){if(!value)throw new AssertionError("Push custody boundary");}
    static String field(String json,String key){return String.valueOf(((Map<?,?>)MiniJson.parse(json)).get(key));}
    static void write(Path path,String text)throws Exception{Files.write(path,text.getBytes(StandardCharsets.US_ASCII));}
    public static void main(String[] args)throws Exception {
        System.setProperty("vibe.ffmpeg.sageHome",args[0]);RuntimePaths paths=RuntimePaths.detect();
        final Map<String,String> props=new HashMap<String,String>();props.put("unrelated","preserve");
        Files.createDirectories(paths.runtimeDir);
        write(paths.ini,"[stdinctrl]\nruntime_bitrate_control=true\n");
        Map<String,Object> caps=new HashMap<String,Object>();
        caps.put("pushRuntimeRevision",1);caps.put("runtimeBitrateControlRevision",1);
        Map<String,Object> qsv=new HashMap<String,Object>();qsv.put("usable",true);
        caps.put("backends",Collections.singletonMap("qsv",qsv));
        check(ContinuousPushService.supported(paths,caps));
        qsv.put("usable",false);check(!ContinuousPushService.supported(paths,caps));qsv.put("usable",true);
        Map<String,Object> vendors=new HashMap<String,Object>();vendors.put("nvenc",Collections.singletonMap("usable",true));
        Map<String,Object> ncap=new HashMap<String,Object>(caps);ncap.put("backends",vendors);ncap.put("selectedBackend","nvenc");
        check(!ContinuousPushService.supported(paths,ncap)); // old native cannot ACK NVIDIA
        ncap.put("runtimeBitrateNvencRevision",1);check(ContinuousPushService.supported(paths,ncap));
        check(RuntimeBitrateControl.backend(ncap).equals("nvenc"));
        Map<String,Object> vcap=new HashMap<String,Object>(caps);
        vcap.put("backends",Collections.singletonMap("vaapi",Collections.singletonMap("usable",true)));
        vcap.put("selectedBackend","vaapi");
        check(!ContinuousPushService.supported(paths,vcap));
        vcap.put("runtimeBitrateVaapiRevision",1);check(ContinuousPushService.supported(paths,vcap));
        vcap.put("runtimeBitrateVaapiRevision","1");check(!ContinuousPushService.supported(paths,vcap));
        caps.put("pushRuntimeRevision","1");check(!ContinuousPushService.supported(paths,caps));caps.put("pushRuntimeRevision",1);
        write(paths.ini,"[stdinctrl]\nruntime_bitrate_control=true\n[status]\ndirectory=custom/status\n");
        check(!ContinuousPushService.supported(paths,caps));
        write(paths.ini,"[stdinctrl]\nruntime_bitrate_control=false\n");check(!ContinuousPushService.supported(paths,caps));
        ContinuousPushService.Properties api=new ContinuousPushService.Properties(){
            public void put(String key,String value){props.put(key,value);}
            public void remove(String key){props.remove(key);}
        };
        ContinuousPushService owner=new ContinuousPushService(paths,api,()->true);
        ContinuousPushService audioOwner=new ContinuousPushService(paths,api,()->false)
                .withPipeline(()->true).withAudio(()->true);
        DirectOutputOptions audioOutput=new DirectOutputOptions("server","auto","SOURCE","SOURCE","aac","128","","mpegts","needed");
        String audioReservation=audioOwner.reserve(250,4000,audioOutput,false);
        String audioProfile=field(audioReservation,"fixedFormat");
        Path audioRoot=paths.statusDir.resolve("push-control").resolve(audioProfile.substring(9,41));
        Path source=paths.runtimeDir.resolve("audio-test.ts");write(source,"fixture");
        PushAudioBridge.register(audioOwner);
        check(PushAudioBridge.select(audioProfile,source.toRealPath().toString(),1));
        check(new String(Files.readAllBytes(audioRoot.resolve("audio-selection")),StandardCharsets.UTF_8)
                .equals("1\n"+source.toRealPath()+"\n1\n"));
        check(!PushAudioBridge.select(audioProfile+"other",source.toRealPath().toString(),1));
        check(!PushAudioBridge.select(audioProfile,source.toString(),128));
        check(!PushAudioBridge.select(audioProfile,source.toString()+"\nforeign",1));
        check(props.get("media_server/transcode_quality/"+audioProfile).contains("-sagetvpushaudioowner "));
        java.util.concurrent.atomic.AtomicInteger audioIndex=new java.util.concurrent.atomic.AtomicInteger();
        String[] menuLabels={"eng","spa"};
        check(PushAudioBridge.bindMenu(audioProfile,source.toRealPath().toString(),()->menuLabels,
                ()->menuLabels[audioIndex.get()],audioIndex::set,()->true));
        String menu=audioOwner.audioMenu(field(audioReservation,"token"));
        audioOwner.selectAudioMenu(field(audioReservation,"token"),field(menu,"menuGeneration"),1,1);
        check(audioIndex.get()==1);
        check(!PushAudioBridge.bindMenu(audioProfile+"foreign",source.toRealPath().toString(),()->menuLabels,
                ()->"eng",audioIndex::set,()->true));
        PushAudioBridge.unregister(audioOwner);check(!PushAudioBridge.select(audioProfile,source.toString(),1));
        audioOwner.close();check(!Files.exists(audioRoot.resolve("audio-selection")));
        DirectOutputOptions output=new DirectOutputOptions("server","auto","SOURCE","SOURCE","aac","128","","mpegts","needed");
        String first=owner.reserve(1000,4000,output),second=owner.reserve(1000,4000,output);
        String a=field(first,"token"),b=field(second,"token");check(!a.equals(b));check(props.size()==3);
        String profile=field(first,"fixedFormat"),handle=profile.substring(9,41);
        check(profile.contains("container=mpegts;videobitrate=4000000;"));
        check(props.get("media_server/transcode_quality/"+profile).contains("-sagetvpushowner "+handle));
        check(props.get("media_server/transcode_quality/"+profile).contains(" -ac 2"));
        check(!props.get("media_server/transcode_quality/"+profile).contains("-sagetvpushfaststop"));
        ContinuousPushService fast=new ContinuousPushService(paths,api,()->true).withFastStop(()->true);
        String fastProfile=field(fast.reserve(1000,4000,output),"fixedFormat");
        check(props.get("media_server/transcode_quality/"+fastProfile).contains("-sagetvpushfaststop"));
        fast.close();check(props.size()==3);
        Path root=paths.statusDir.resolve("push-control").resolve(handle),generation=root.resolve("123-456");
        Files.createDirectory(generation);write(generation.resolve("state"),"123-456 ready 0 4000 4000 4000\n");
        check(field(owner.status(a),"generation").equals("123-456"));
        try{owner.rate(b,"123-456",1,2000);throw new AssertionError();}catch(IllegalStateException expected){}
        try{owner.rate(a,"wrong",1,2000);throw new AssertionError();}catch(IllegalStateException expected){}
        owner.rate(a,"123-456",1,2000);
        check(new String(Files.readAllBytes(generation.resolve("request")),StandardCharsets.US_ASCII).equals("123-456 1 2000\n"));
        owner.rate(a,"123-456",1,2000); // exact duplicate has no second write
        check(field(owner.status(a),"state").equals("pending"));
        write(generation.resolve("state"),"123-456 applied 1 2000 2000 4000\n");Files.delete(generation.resolve("request"));
        check(((Number)((Map<?,?>)MiniJson.parse(owner.status(a))).get("appliedKbps")).intValue()==2000);
        try{owner.rate(a,"123-456",2,4000);throw new AssertionError();}catch(IllegalStateException expected){}
        write(generation.resolve("state"),"123-456 stopped 1 2000 2000 4000\n");
        Path next=root.resolve("123-789");Files.createDirectory(next);write(next.resolve("state"),"123-789 ready 0 4000 4000 4000\n");
        check(field(owner.status(a),"generation").equals("123-789"));
        try{owner.rate(a,"123-456",2,2500);throw new AssertionError();}catch(IllegalStateException expected){}
        // Two active generation claims must refuse, not choose newest/PID.
        write(generation.resolve("state"),"123-456 ready 0 4000 4000 4000\n");
        check(field(owner.status(a),"state").equals("ambiguous_generation"));
        check(field(owner.status(a),"sameProcess").equals("false"));
        try{owner.rate(a,"123-789",2,2000);throw new AssertionError();}catch(IllegalStateException expected){}
        owner.close();check(props.size()==1&&props.get("unrelated").equals("preserve"));
        check(!Files.exists(root.resolve("authorized")));
        try{owner.status(a);throw new AssertionError();}catch(IllegalStateException expected){}
        ContinuousPushService off=new ContinuousPushService(paths,api,()->false);
        try{off.reserve(250,4000,output);throw new AssertionError();}catch(IllegalStateException expected){}
        check(props.size()==1);
        off.withPipeline(()->true);
        String fixed=off.reserve(250,4000,output,false),fixedToken=field(fixed,"token");
        String fixedCommand=props.get("media_server/transcode_quality/"+field(fixed,"fixedFormat"));
        check(fixedCommand.contains("-sagetvwaitcaption"));
        check(fixedCommand.contains("-sagetvcompletedloop"));
        check(!fixedCommand.contains("sagetvruntimebitrate")&&!fixedCommand.contains("sagetvhardwarebackend"));
        check(field(off.buffer(fixedToken,"",1,10000,false,true),"state").equals("fixed_rate_pipeline"));
        try{off.rate(fixedToken,"",1,2000);throw new AssertionError();}catch(IllegalStateException expected){}
        off.close();check(props.size()==1);
        ContinuousPushService seeded=new ContinuousPushService(paths,api,()->true).withStartup(()->true);
        String selected=seeded.reserve(250,4000,output,true,true),selectedToken=field(selected,"token");
        String selectedProfile=field(selected,"fixedFormat");
        Path selectedRoot=paths.statusDir.resolve("push-control").resolve(selectedProfile.substring(9,41));
        check(new String(Files.readAllBytes(selectedRoot.resolve("startup-policy")),StandardCharsets.US_ASCII).trim().equals("1 250 4000 1000"));
        check(props.get("media_server/transcode_quality/"+selectedProfile).contains("-sagetvpushstartup 1"));
        Path epoch=selectedRoot.resolve("111-111");Files.createDirectory(epoch);write(epoch.resolve("source"),"aaaaaaaaaaaaaaaa\n");write(epoch.resolve("state"),"111-111 ready 0 1000 1000 4000\n");
        check(((Number)MiniJson.object(seeded.status(selectedToken)).get("appliedKbps")).intValue()==1000);
        seeded.rate(selectedToken,"111-111",1,500);
        check(new String(Files.readAllBytes(selectedRoot.resolve("restart-memory")),StandardCharsets.US_ASCII).contains("aaaaaaaaaaaaaaaa 111-111 500 1000 "));
        Files.delete(epoch.resolve("request"));write(epoch.resolve("state"),"111-111 applied 1 500 500 4000\n");seeded.status(selectedToken);
        write(selectedRoot.resolve("restart-memory-new"),"foreign-canary");
        try{seeded.rate(selectedToken,"111-111",2,300);throw new AssertionError("Unpersisted reduction accepted");}catch(java.io.IOException expected){}
        check(!Files.exists(epoch.resolve("request")));check(new String(Files.readAllBytes(selectedRoot.resolve("restart-memory-new")),StandardCharsets.US_ASCII).equals("foreign-canary"));
        Files.delete(selectedRoot.resolve("restart-memory-new"));
        write(epoch.resolve("state"),"111-111 stopped 1 500 500 4000\n");Path changed=selectedRoot.resolve("111-222");Files.createDirectory(changed);write(changed.resolve("source"),"bbbbbbbbbbbbbbbb\n");write(changed.resolve("state"),"111-222 ready 0 1000 1000 4000\n");
        seeded.buffer(selectedToken,"111-222",1,18000,false,true);
        check(new String(Files.readAllBytes(selectedRoot.resolve("restart-memory")),StandardCharsets.US_ASCII).contains("bbbbbbbbbbbbbbbb 111-222 1000 1000 "));
        seeded.close();check(!Files.exists(selectedRoot.resolve("startup-policy"))&&!Files.exists(selectedRoot.resolve("restart-memory"))&&props.size()==1);
        ContinuousPushService nvidia=new ContinuousPushService(paths,api,()->true).withRuntimeBackend(()->"nvenc");
        String nvidiaLease=nvidia.reserve(250,4000,output);
        check(props.get("media_server/transcode_quality/"+field(nvidiaLease,"fixedFormat")).contains("-sagetvhardwarebackend nvenc"));
        nvidia.close();check(props.size()==1);
        try{off.reserve(250,4000,output,true,true);throw new AssertionError("Unqualified startup accepted");}catch(IllegalStateException expected){}
        System.out.println("PASS negotiated source-aware Push policy, persisted-before-reduction, source reset, unknown-file and teardown guards");
        System.out.println("PASS continuous Push profile, isolation, duplicate, seek generation, ambiguous-owner, teardown and absent capability guards");
    }
}
