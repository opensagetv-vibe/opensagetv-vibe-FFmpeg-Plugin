package org.opensagetv.vibe.ffmpeg;

import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Optional stock quality-profile custody. Core alone launches/stops/seeks and
 * sends the media socket. This owner never guesses a source, Process or PID.
 * Only public SageTV property APIs are used; no private Core state/reflection. */
final class ContinuousPushService implements Closeable {
    interface Properties {
        void put(String key,String value)throws Exception;void remove(String key)throws Exception;
        default String[] names()throws Exception{return new String[0];}
    }
    private static final String PREFIX="media_server/transcode_quality/";
    private final RuntimePaths paths;
    private final Properties properties;
    private final Map<String,Lease> leases=new LinkedHashMap<String,Lease>();
    private final java.util.function.BooleanSupplier available;
    private java.util.function.BooleanSupplier pipelineAvailable=()->false;
    private java.util.function.BooleanSupplier startupAvailable=()->false;
    private java.util.function.BooleanSupplier fastStopAvailable=()->false;
    private java.util.function.BooleanSupplier audioAvailable=()->false;
    private java.util.function.Supplier<String> runtimeBackend=()->"qsv";
    ContinuousPushService withRuntimeBackend(java.util.function.Supplier<String> value){runtimeBackend=value;return this;}
    ContinuousPushService withAudio(java.util.function.BooleanSupplier available){audioAvailable=available;return this;}
    ContinuousPushService withFastStop(java.util.function.BooleanSupplier available){fastStopAvailable=available;return this;}
    ContinuousPushService withPipeline(java.util.function.BooleanSupplier available){pipelineAvailable=available;return this;}
    ContinuousPushService withStartup(java.util.function.BooleanSupplier available){startupAvailable=available;return this;}
    synchronized int pipelineRevision(){return pipelineAvailable.getAsBoolean()?1:0;}
    synchronized int startupRevision(){return revision()==1&&startupAvailable.getAsBoolean()?1:0;}
    synchronized int audioMenuRevision(){return audioAvailable.getAsBoolean()?1:0;}
    private static String handle(){return UUID.randomUUID().toString().replace("-","");}
    private static final class Lease {
        String token=handle(),owner=handle(),format,generation="",state="warming-up";
        boolean runtime=true,startup,audio;
        String sourceKey="";
        PushAudioMenu audioMenu;
        final int min,max;BufferAdaptiveController adaptive;
        long requestId,reportId,requestAt,seen=System.nanoTime();int current,target;
        Path generationDir;
        Lease(int min,int max){this.min=min;this.max=max;current=target=max;adaptive=new BufferAdaptiveController(min,max,true);}
    }
    ContinuousPushService(RuntimePaths paths,Properties properties,java.util.function.BooleanSupplier available){
        this.paths=paths;this.properties=properties;this.available=available;
    }
    synchronized int revision(){return available.getAsBoolean()?1:0;}
    static boolean platformSupported(RuntimePaths paths,Map<String,Object> caps){
        return !paths.windows || RuntimeBitrateControl.revision(caps,"pushWindowsRevision")&&RuntimeBitrateControl.platformQualified(paths,caps);
    }
    static boolean supported(RuntimePaths paths,Map<String,Object> caps){
        try{
            if(!platformSupported(paths,caps))return false;
            IniDocument ini=IniDocument.load(paths.ini);
            if(!ini.getBoolean("stdinctrl","runtime_bitrate_control",false)||
               !ini.getBoolean("stdinctrl","enabled",true)||
               !"forward".equalsIgnoreCase(ini.get("stdinctrl","videorateadapt_mode","forward")))return false;
            Path configured=Paths.get(ini.get("status","directory","cache/status").trim());
            if(!configured.isAbsolute())configured=paths.runtimeDir.resolve(configured);
            // Mailbox custody must agree with the native wrapper's directory.
            // Other custom status paths retain ordinary fixed-rate Push.
            if(!configured.toAbsolutePath().normalize().equals(paths.statusDir))return false;
            for(String key:new String[]{"pushRuntimeRevision","runtimeBitrateControlRevision"})
                if(!(caps.get(key) instanceof Number)||((Number)caps.get(key)).doubleValue()!=1.0)return false;
            return !RuntimeBitrateControl.backend(caps).isEmpty();
        }catch(Exception unavailable){return false;}
    }
    synchronized void clearAbandonedProfiles()throws Exception {
        if(!leases.isEmpty())throw new IllegalStateException("push_profiles_active");
        for(String name:properties.names())if(name.matches("vibepush_[0-9a-f]{32};container=mpegts;[A-Za-z0-9_=;.]+")){
            properties.remove(PREFIX+name);
            Path root=paths.statusDir.resolve("push-control").resolve(name.substring(9,41));
            if(!Files.isSymbolicLink(root))Files.deleteIfExists(root.resolve("authorized"));
        }
    }
    synchronized String reserve(int min,int max,DirectOutputOptions output)throws Exception {
        return reserve(min,max,output,true);
    }
    synchronized String reserve(int min,int max,DirectOutputOptions output,boolean runtime)throws Exception {
        return reserve(min,max,output,runtime,false);
    }
    synchronized String reserve(int min,int max,DirectOutputOptions output,boolean runtime,boolean startup)throws Exception {
        expire();
        if(startup&&(!runtime||startupRevision()!=1))throw new IllegalStateException("push_startup_unavailable");
        if((runtime?revision():pipelineRevision())!=1)throw new IllegalStateException("push_runtime_unavailable");
        if(leases.size()>=4)throw new IllegalStateException("push_capacity");
        if(min<250||max>50000||min>max)throw new IllegalArgumentException("invalid_bitrate_range");
        output.validate("transcode");
        if("software".equals(output.encoder)||!("auto".equals(output.hardwareBackend)||"qsv".equals(output.hardwareBackend)||"nvenc".equals(output.hardwareBackend)||"amf".equals(output.hardwareBackend)||"vaapi".equals(output.hardwareBackend))||
           "hevc".equals(output.videoCodec)||"source".equals(output.audioCodec)||"source".equals(output.audioKbps))
            throw new IllegalArgumentException("push_runtime_output_unqualified");
        Lease s=new Lease(min,max);s.runtime=runtime;s.startup=startup;
        s.audio=audioAvailable.getAsBoolean();
        if(!runtime)s.state="fixed_rate_pipeline";
        // A valid stock fallback remains after the name. If the optional
        // profile is absent Core's existing parser ignores only that name.
        s.format="vibepush_"+s.owner+";container=mpegts;videobitrate="+(max*1000)+
            ";fps="+output.fps+";resolution="+output.resolution+";audiocodec="+output.audioCodec+
            ";audiobitrate="+(Integer.parseInt(output.audioKbps)*1000)+";"+
            (output.channels.isEmpty()?"":"audiochannels="+output.channels+";");
        String backend=runtime?runtimeBackend.get():"";
        if(runtime&&(!("qsv".equals(backend)||"nvenc".equals(backend)||"amf".equals(backend)||"vaapi".equals(backend))||(!"auto".equals(output.hardwareBackend)&&!output.hardwareBackend.equals(backend))))
            throw new IllegalStateException("push_runtime_backend_unavailable");
        String command="-f mpegts -vcodec mpeg4 -b "+max+" -acodec "+output.audioCodec+" -ab "+output.audioKbps+
            " -ar 48000 -bf 0"+(runtime?" -sagetvruntimebitrate -sagetvencoderpolicy hardware_only -sagetvhardwarebackend "+backend+
            " -sagetvpushowner "+s.owner+" -sagetvpushceiling "+max:"")+
            (pipelineRevision()==1?" -sagetvwaitcaption -sagetvcompletedloop":"");
        if(startup)command+=" -sagetvpushstartup 1";
        if(s.audio)command+=" -sagetvpushaudioowner "+s.owner;
        if(fastStopAvailable.getAsBoolean())command+=" -sagetvpushfaststop";
        if(!"SOURCE".equals(output.fps))command+=" -r "+output.fps;
        // Match stock FFMPEGTranscoder's blank/Source channel default (2).
        // Omitting -ac instead preserves 5.1(side), which native AAC may encode
        // as a PCE/channelConfiguration=0 that this Push extractor cannot use.
        command+=" -ac "+(output.channels.isEmpty()?"2":output.channels);
        if(!"SOURCE".equals(output.resolution)) {
            String size="1080".equals(output.resolution)?"1920x1080":"720".equals(output.resolution)?"1280x720":
                "D1".equals(output.resolution)?"720x480":"352x240";
            command+=" -s "+size;
        }
        Path root=paths.statusDir.resolve("push-control").resolve(s.owner);
        Files.createDirectories(root);
        Files.write(root.resolve("authorized"),new byte[]{1},StandardOpenOption.CREATE_NEW);
        boolean policyCreated=false;
        try{
            if(startup){
                java.io.OutputStream stream=Files.newOutputStream(root.resolve("startup-policy"),StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);policyCreated=true;
                try(java.io.OutputStream owned=stream){owned.write(("1 "+min+" "+max+" "+BufferAdaptiveController.startupBitrate(min,max)+"\n").getBytes(StandardCharsets.US_ASCII));}
            }
            properties.put(PREFIX+s.format,command);leases.put(s.token,s);
        }catch(Exception failed){Files.deleteIfExists(root.resolve("authorized"));if(policyCreated)Files.deleteIfExists(root.resolve("startup-policy"));throw failed;}
        return "{\"revision\":1,\"token\":\""+s.token+"\",\"fixedFormat\":\""+s.format+"\"}";
    }
    private Lease lease(String token)throws IOException {
        expire();Lease s=leases.get(token);if(s==null)throw new IllegalStateException("push_owner_unavailable");
        s.seen=System.nanoTime();refresh(s);return s;
    }
    synchronized boolean selectAudio(String profile,String source,int ordinal)throws IOException {
        expire();
        if(profile==null||source==null||source.length()>4096||source.indexOf('\n')>=0||source.indexOf('\r')>=0
                ||ordinal<0||ordinal>=128)return refuseAudio("invalid_request");
        Lease selected=null;
        for(Lease value:leases.values())if(value.audio&&value.format.equals(profile)){selected=value;break;}
        if(selected==null)return refuseAudio("profile_lease");
        Path input=Paths.get(source);
        if(!input.isAbsolute()||!Files.isRegularFile(input,LinkOption.NOFOLLOW_LINKS)
                ||!input.toRealPath().toString().equals(source))return refuseAudio("canonical_source");
        Path root=paths.statusDir.resolve("push-control").resolve(selected.owner);
        Path authorized=root.resolve("authorized"),target=root.resolve("audio-selection");
        if(Files.isSymbolicLink(root)||Files.isSymbolicLink(authorized)||Files.isSymbolicLink(target)
                ||!Files.isRegularFile(authorized,LinkOption.NOFOLLOW_LINKS))return refuseAudio("owner_authorization");
        Path temporary=Files.createTempFile(root,"audio-selection-",".new");
        try{
            Files.write(temporary,("1\n"+source+"\n"+ordinal+"\n").getBytes(StandardCharsets.UTF_8));
            Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(temporary);}
        selected.seen=System.nanoTime();return true;
    }
    private static boolean refuseAudio(String reason){
        System.out.println("[SageTVFFmpegPlugin] Push audio selection refused: "+reason);
        return false;
    }
    synchronized boolean bindAudioMenu(String profile,String source,PushAudioMenu menu)throws IOException {
        expire();
        for(Lease value:leases.values())if(value.audio&&value.format.equals(profile)) {
            Path input=Paths.get(source);
            if(!input.isAbsolute()||!Files.isRegularFile(input,LinkOption.NOFOLLOW_LINKS)
                    ||!input.toRealPath().toString().equals(source))return false;
            if(value.audioMenu!=null)value.audioMenu.retire();
            value.audioMenu=menu;return true;
        }
        return false;
    }
    private PushAudioMenu audioMenuOwner(String token)throws IOException {
        synchronized(this){Lease s=lease(token);
            if(!s.audio||s.audioMenu==null)throw new IllegalStateException("push_audio_menu_unavailable");
            return s.audioMenu;}
    }
    String audioMenu(String token)throws IOException {return audioMenuOwner(token).json();}
    String selectAudioMenu(String token,String generation,long request,int index)throws IOException {
        return audioMenuOwner(token).select(generation,request,index);
    }
    private void refresh(Lease s)throws IOException {
        if(!s.runtime)return;
        Path root=paths.statusDir.resolve("push-control").resolve(s.owner),selected=null;
        String[] values=null;
        try(DirectoryStream<Path> entries=Files.newDirectoryStream(root)) {
            for(Path dir:entries) {
                if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(dir))continue;
                Path alive=dir.resolve("alive");
                if(paths.windows&&(!Files.isRegularFile(alive,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(alive)))continue;
                Path state=dir.resolve("state");
                if(!Files.isRegularFile(state,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(state)||Files.size(state)>256||
                   System.currentTimeMillis()-Files.getLastModifiedTime(state).toMillis()>5000)continue;
                String[] v=new String(Files.readAllBytes(state),StandardCharsets.US_ASCII).trim().split(" +");
                if(v.length!=6||!v[0].equals(dir.getFileName().toString())||!v[0].matches("[0-9]{1,12}-[0-9]{1,20}")||
                   !Arrays.asList("warming-up","ready","pending","applied","unconfirmed").contains(v[1]))continue;
                if(selected!=null){s.state="ambiguous_generation";return;}
                selected=dir;values=v;
            }
        }
        if(selected==null){s.state="encoder_unavailable";return;}
        if(!values[0].equals(s.generation)) {
            if(s.startup){
                Path source=selected.resolve("source");
                if(Files.isSymbolicLink(source)||!Files.isRegularFile(source,LinkOption.NOFOLLOW_LINKS)||Files.size(source)>32){s.state="source_unavailable";return;}
                String key=new String(Files.readAllBytes(source),StandardCharsets.US_ASCII).trim();
                if(!key.matches("[0-9a-f]{16}")){s.state="source_unavailable";return;}
                if(!key.equals(s.sourceKey)){s.sourceKey=key;s.adaptive=new BufferAdaptiveController(s.min,s.max,true);}
            }
            s.generation=values[0];s.generationDir=selected;s.adaptive.epoch();s.requestId=0;
        }
        try {
            long id=Long.parseLong(values[2]);int current=Integer.parseInt(values[3]),target=Integer.parseInt(values[4]),max=Integer.parseInt(values[5]);
            if(id<s.requestId&&"pending".equals(s.state)){
                if(System.nanoTime()-s.requestAt>java.util.concurrent.TimeUnit.SECONDS.toNanos(15))s.state="unconfirmed";
                return;
            }
            if(current<250||current>s.max||target<250||target>s.max||max!=s.max||id<s.requestId)throw new NumberFormatException();
            s.current=current;s.target=target;s.state=values[1];s.requestId=id;
        }catch(NumberFormatException invalid){s.state="unconfirmed";}
    }
    synchronized String status(String token)throws IOException{return json(lease(token));}
    synchronized String buffer(String token,String generation,long report,long buffer,boolean buffering,boolean eligible)throws IOException {
        Lease s=lease(token);
        if(report<=s.reportId)throw new IllegalStateException("stale_push_report");s.reportId=report;
        if(!s.runtime)return json(s);
        boolean ready=("ready".equals(s.state)||"applied".equals(s.state))&&s.generation.equals(generation);
        int target=s.adaptive.observe(System.nanoTime()/1000000L,report,buffer,buffering,eligible,ready,s.current);
        if(target>0)rate(s,s.generation,s.requestId+1,target);
        else if(ready&&s.startup)saveRestart(s,s.adaptive.restartBitrate(System.nanoTime()/1000000L,s.current));
        return json(s);
    }
    private void saveRestart(Lease s,int safe)throws IOException {
        if(!s.startup)return;
        if(s.generationDir==null||!s.sourceKey.matches("[0-9a-f]{16}")||safe<s.min||safe>s.current||s.current>s.max)throw new IOException("push_memory_not_owned");
        Path root=s.generationDir.getParent(),source=s.generationDir.resolve("source");
        if(Files.isSymbolicLink(root)||Files.isSymbolicLink(s.generationDir)||Files.isSymbolicLink(source)||!Files.isRegularFile(source,LinkOption.NOFOLLOW_LINKS)||Files.size(source)>32||!new String(Files.readAllBytes(source),StandardCharsets.US_ASCII).trim().equals(s.sourceKey))throw new IOException("push_memory_source_changed");
        Path target=root.resolve("restart-memory"),temporary=root.resolve("restart-memory-new");
        if(Files.isSymbolicLink(target)||Files.exists(target,LinkOption.NOFOLLOW_LINKS)&&(!Files.isRegularFile(target,LinkOption.NOFOLLOW_LINKS)||Files.size(target)>256))throw new IOException("push_memory_not_regular");
        if(Files.exists(target,LinkOption.NOFOLLOW_LINKS)&&!new String(Files.readAllBytes(target),StandardCharsets.US_ASCII).trim().matches("1 [0-9a-f]{16} [0-9]{1,12}-[0-9]{1,20} [0-9]{1,5} [0-9]{1,5} [0-9]{1,16}"))throw new IOException("push_memory_unknown_content");
        boolean created=false;
        try{
            java.io.OutputStream stream=Files.newOutputStream(temporary,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);created=true;
            try(java.io.OutputStream owned=stream){owned.write(("1 "+s.sourceKey+" "+s.generation+" "+safe+" "+s.current+" "+System.currentTimeMillis()+"\n").getBytes(StandardCharsets.US_ASCII));}
            Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{if(created)Files.deleteIfExists(temporary);}
    }
    synchronized String rate(String token,String generation,long request,int kbps)throws IOException {
        Lease s=lease(token);rate(s,generation,request,kbps);return json(s);
    }
    private void rate(Lease s,String generation,long request,int kbps)throws IOException {
        if(!s.runtime)throw new IllegalStateException("fixed_rate_pipeline");
        if(s.generation.equals(generation)&&request==s.requestId&&kbps==s.target)return;
        if(!s.generation.equals(generation)||!("ready".equals(s.state)||"applied".equals(s.state))||
           request<=s.requestId||request>9007199254740991L||kbps<s.min||kbps>s.max||kbps==s.current||kbps>s.current*5/4)
            throw new IllegalStateException("push_rate_not_ready");
        Path temporary=s.generationDir.resolve("request-new"),target=s.generationDir.resolve("request");
        // Persist a conservative cap BEFORE sending a reduction. If storage
        // fails, refuse that optional mutation instead of losing seek custody.
        saveRestart(s,Math.min(kbps,s.adaptive.restartBitrate(System.nanoTime()/1000000L,s.current)));
        Files.write(temporary,(generation+" "+request+" "+kbps+"\n").getBytes(StandardCharsets.US_ASCII),StandardOpenOption.CREATE_NEW);
        try{Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE);}
        finally{Files.deleteIfExists(temporary);}
        s.requestId=request;s.requestAt=System.nanoTime();s.target=kbps;s.state="pending";
    }
    private String json(Lease s){return "{\"revision\":1,\"generation\":\""+s.generation+"\",\"state\":\""+s.state+
        "\",\"requestId\":"+s.requestId+",\"appliedKbps\":"+s.current+",\"requestedKbps\":"+s.target+
        ",\"ceilingKbps\":"+s.max+",\"sameProcess\":"+(!s.generation.isEmpty()&&Arrays.asList("warming-up","ready","pending","applied").contains(s.state))+",\"bufferAdaptation\":"+s.adaptive.json(s.reportId,0)+"}";}
    synchronized void teardown(String token)throws IOException {
        Lease s=leases.remove(token);if(s==null)return;
        if(s.audioMenu!=null)s.audioMenu.retire();
        try{properties.remove(PREFIX+s.format);}catch(Exception failure){throw new IOException("push_profile_cleanup_failed",failure);}
        Path root=paths.statusDir.resolve("push-control").resolve(s.owner);
        Files.deleteIfExists(root.resolve("authorized"));
        Path audio=root.resolve("audio-selection");
        if(!Files.isSymbolicLink(audio)&&Files.isRegularFile(audio,LinkOption.NOFOLLOW_LINKS)&&Files.size(audio)<=8192)Files.delete(audio);
        if(s.startup)for(String file:Arrays.asList("startup-policy","restart-memory")){
            Path path=root.resolve(file);
            if(!Files.isSymbolicLink(path)&&Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)&&Files.size(path)<=256)Files.delete(path);
        }
        // Native stop retires only its own known files. Never recursively
        // delete a generation, unknown content, or a still-running producer.
        try{Files.deleteIfExists(root);}catch(DirectoryNotEmptyException active){}
    }
    private void expire()throws IOException {
        for(Lease s:new ArrayList<Lease>(leases.values()))if(System.nanoTime()-s.seen>java.util.concurrent.TimeUnit.HOURS.toNanos(6))teardown(s.token);
    }
    public synchronized void close()throws IOException{for(String token:new ArrayList<String>(leases.keySet()))teardown(token);}
}
