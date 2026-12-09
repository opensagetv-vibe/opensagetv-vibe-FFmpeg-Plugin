package org.opensagetv.vibe.ffmpeg;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Optional per-owned-process protocol. Absolute HTTP targets are translated
 * ONCE to the existing engine delta command. An encoder setting log is not an
 * acknowledgement: require native RC receipts AND subsequent produced video time.
 * No process launch, seek, shared INI edit, or client clock is owned here. */
public final class RuntimeBitrateControl {
    private static final Pattern TARGET=Pattern.compile("TargetKbps: (\\d+)");
    private final Process process;
    private int ceiling;
    private int current,requested;
    private long lastId,requestAt,lastChange,progress,resetProgress;
    private boolean ready,reset,mutation,nvencAverage;
    private String encoder="";
    private String state="unavailable";
    public static int protocolVersion(){return 1;}
    /** Optional extension. Old providers expose only QSV; do not infer NVENC
     * control from hardware encoding support or the original protocol version. */
    public static boolean supportsEncoder(String name){
        if("h264_qsv".equals(name))return !RuntimePaths.detect().windows;
        if(!"h264_nvenc".equals(name)&&!"h264_amf".equals(name)&&!"h264_vaapi".equals(name))return false;
        try{RuntimePaths p=RuntimePaths.detect();java.util.Map<String,Object> caps=new MimRuntime(p).capabilities(false).json;
            return revision(caps,"h264_vaapi".equals(name)?"runtimeBitrateVaapiRevision":"h264_amf".equals(name)?"runtimeBitrateAmfRevision":"runtimeBitrateNvencRevision")&&
                (!"h264_amf".equals(name)||p.windows)&&platformQualified(p,caps);
        }catch(Exception unavailable){return false;}
    }
    static String backend(java.util.Map<String,Object> caps){
        Object all=caps.get("backends");if(!(all instanceof java.util.Map))return "";
        String selected=String.valueOf(caps.get("selectedBackend"));
        boolean windows="windows-x64".equals(caps.get("platform"));
        for(String name:new String[]{selected,"qsv","nvenc","amf","vaapi"}){
            if(!"qsv".equals(name)&&!"nvenc".equals(name)&&!"amf".equals(name)&&!"vaapi".equals(name))continue;
            if(windows&&((!"nvenc".equals(name)&&!"amf".equals(name))||!revision(caps,"runtimeBitrateWindowsRevision")))continue;
            if("amf".equals(name)&&(!windows||!revision(caps,"runtimeBitrateAmfRevision")))continue;
            if("vaapi".equals(name)&&(windows||!revision(caps,"runtimeBitrateVaapiRevision")))continue;
            if("nvenc".equals(name)){
                Object revision=caps.get("runtimeBitrateNvencRevision");
                if(!(revision instanceof Number)||((Number)revision).doubleValue()!=1.0)continue;
            }
            Object value=((java.util.Map<?,?>)all).get(name);
            if(value instanceof java.util.Map&&Boolean.TRUE.equals(((java.util.Map<?,?>)value).get("usable")))return name;
        }
        return "";
    }
    static boolean revision(java.util.Map<String,Object> caps,String key){
        Object value=caps.get(key);return value instanceof Number&&((Number)value).doubleValue()==1.0;
    }
    static boolean platformQualified(RuntimePaths paths,java.util.Map<String,Object> caps){
        return !paths.windows || revision(caps,"runtimeBitrateWindowsRevision")&&!backend(caps).isEmpty();
    }
    public static boolean enabled(){
        try{RuntimePaths p=RuntimePaths.detect();
            if(!Boolean.parseBoolean(IniDocument.load(p.ini).get("stdinctrl","runtime_bitrate_control","false")))return false;
            java.util.Map<String,Object> caps=new MimRuntime(p).capabilities(false).json;
            return revision(caps,"runtimeBitrateControlRevision")&&platformQualified(p,caps);
        }catch(Exception unavailable){return false;}
    }
    public synchronized void restoreCeiling(int value){if(value<current||value>50000)throw new IllegalArgumentException("invalid_ceiling");ceiling=value;}
    public RuntimeBitrateControl(Process process,int initial,int ceiling){
        if(process==null||initial<250||initial>50000||ceiling<initial||ceiling>50000)
            throw new IllegalArgumentException("invalid_runtime_rate_owner");
        this.process=process;this.current=initial;this.ceiling=ceiling;
    }
    public synchronized void observe(String line){
        if(line==null)return;
        if(line.equals("VIBE_RATE_CONTROL revision=1 encoder=h264_qsv")||line.equals("VIBE_RATE_CONTROL revision=1 encoder=h264_nvenc")||line.equals("VIBE_RATE_CONTROL revision=1 encoder=h264_amf")||line.equals("VIBE_RATE_CONTROL revision=1 encoder=h264_vaapi")){
            String observed=line.substring(line.lastIndexOf('=')+1);
            if(encoder.isEmpty())encoder=observed;
            if(!encoder.equals(observed)){ready=false;state="unconfirmed";return;}
            ready=true;if(lastId==0)state="ready";
        }
        if(line.startsWith("VIBE_RATE_CONTROL unavailable")||line.contains("Error during resetting")
                ||line.contains("Error during encoding")||line.contains("Failed to render parameter buffer")||line.contains("SageTV VAAPI native rate requires bounded CBR")||line.contains("failed to reconfigure nvenc")||line.contains("SageTV AMF bitrate property update failed")){ready=false;state=lastId==0?"unavailable":"unconfirmed";}
        if(!"pending".equals(state))return;
        if(line.contains("SageTV videorateadapt encoder="+encoder+" ")&&line.endsWith("new="+(requested*1000L)))mutation=true;
        // NVENC logs both native RC changes before its reconfigure call. Any
        // API failure fails closed above; require subsequent output for >2s.
        // Context mutation or an average-rate line alone never acknowledges.
        if(mutation&&"h264_nvenc".equals(encoder)&&line.contains("[h264_nvenc @")&&line.endsWith(" -> "+(requested*1000L))){
            if(line.contains("avg bitrate change: "))nvencAverage=true;
            if(nvencAverage&&line.contains("max bitrate change: ")){reset=true;resetProgress=progress;}
        }
        if(mutation&&"h264_amf".equals(encoder)&&line.contains("[h264_amf @")&&
                line.endsWith("SageTV AMF rate properties target="+(requested*1000L)+" peak="+(requested*1000L))){
            reset=true;resetProgress=progress;
        }
        if(mutation&&"h264_vaapi".equals(encoder)&&line.contains("[h264_vaapi @")&&
                line.endsWith("SageTV VAAPI rate submitted target="+(requested*1000L))){
            reset=true;resetProgress=progress;
        }
        if(mutation&&line.contains("[h264_qsv @")&&line.contains("Reset ")){
            Matcher m=TARGET.matcher(line);
            Matcher multiplier=Pattern.compile("BRCParamMultiplier: (\\d+)").matcher(line);
            if(m.find()&&Long.parseLong(m.group(1))*(multiplier.find()?Math.max(1,Long.parseLong(multiplier.group(1))):1)==requested){
                reset=true;resetProgress=progress;
            }
        }
    }
    public synchronized String request(long id,int target,long now)throws IOException{
        update(progress,now);
        if(id<1||id>9007199254740991L||target<250||target>ceiling)
            throw new IllegalArgumentException("invalid_runtime_rate_request");
        if(id==lastId){if(target!=requested)throw new IllegalArgumentException("runtime_rate_id_conflict");return json();}
        if(id<lastId)throw new IllegalStateException("stale_runtime_rate_request");
        if(!ready||!process.isAlive()||"pending".equals(state)||"unconfirmed".equals(state))
            throw new IllegalStateException("runtime_rate_unavailable_or_pending");
        if(target==current)throw new IllegalArgumentException("runtime_rate_unchanged");
        if(target>current&&target>current*5/4)throw new IllegalArgumentException("runtime_rate_recovery_step");
        if(lastChange>0&&now-lastChange<15000)throw new IllegalStateException("runtime_rate_cooldown");
        lastId=id;requested=target;requestAt=now;lastChange=now;reset=mutation=nvencAverage=false;state="pending";
        try{
            process.getOutputStream().write(("videorateadapt "+(target-current)+"\n").getBytes(StandardCharsets.US_ASCII));
            process.getOutputStream().flush();
        }catch(IOException failed){ready=false;state="unconfirmed";throw failed;}
        return json();
    }
    public synchronized String snapshot(long producedVideoMs,long now){update(producedVideoMs,now);return json();}
    private void update(long producedVideoMs,long now){
        progress=Math.max(progress,producedVideoMs);
        if("pending".equals(state)){
            if(!process.isAlive()||now-requestAt>15000){ready=false;state="unconfirmed";}
            else if(reset&&progress>resetProgress+2000){current=requested;state="applied";}
        }
    }
    public synchronized int currentKbps(){return current;}
    public static long progress(java.nio.file.Path path){
        try(java.io.RandomAccessFile f=new java.io.RandomAccessFile(path.toFile(),"r")){
            f.seek(Math.max(0,f.length()-16384));long value=0;String line;
            while((line=f.readLine())!=null)if(line.startsWith("out_time_us="))
                try{value=Math.max(value,Long.parseLong(line.substring(12))/1000);}catch(NumberFormatException ignored){}
            return value;
        }catch(IOException unavailable){return 0;}
    }
    public synchronized boolean available(){return ready&&process.isAlive()&&!"unconfirmed".equals(state);}
    private String json(){return "{\"revision\":1,\"available\":"+available()+",\"state\":\""+state+
        "\",\"requestId\":"+lastId+",\"requestedKbps\":"+requested+",\"appliedKbps\":"+current+
        ",\"ceilingKbps\":"+ceiling+",\"sameProcess\":true}";}
}
