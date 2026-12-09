package org.opensagetv.vibe.ffmpeg;
import java.io.*;
public final class RuntimeBitrateControlTest {
    static final class Child extends Process {
        final ByteArrayOutputStream commands=new ByteArrayOutputStream();boolean alive=true;
        public OutputStream getOutputStream(){return commands;}
        public InputStream getInputStream(){return new ByteArrayInputStream(new byte[0]);}
        public InputStream getErrorStream(){return getInputStream();}
        public int waitFor(){alive=false;return 0;}public int exitValue(){return 0;}
        public void destroy(){alive=false;}public boolean isAlive(){return alive;}
    }
    static void check(boolean pass){if(!pass)throw new AssertionError();}
    static void reject(Runnable action){try{action.run();throw new AssertionError("accepted invalid request");}catch(IllegalArgumentException|IllegalStateException expected){}}
    static void ask(RuntimeBitrateControl c,long id,int target,long now){try{c.request(id,target,now);}catch(IOException e){throw new AssertionError(e);}}
    public static void main(String[] args)throws Exception{
        Child p=new Child();RuntimeBitrateControl c=new RuntimeBitrateControl(p,6000,6000);
        reject(()->ask(c,1,2000,1000));
        c.observe("VIBE_RATE_CONTROL revision=1 encoder=h264_qsv");
        c.snapshot(20000,1000);ask(c,1,2000,1000);ask(c,1,2000,1001);
        check(p.commands.toString("US-ASCII").equals("videorateadapt -4000\n"));
        reject(()->ask(c,1,2500,1002));reject(()->ask(c,2,1500,1002));
        c.observe("[h264_qsv @ 1] SageTV videorateadapt encoder=h264_qsv old=6000000 delta=-4000000 new=2000000");
        check(c.snapshot(25000,1003).contains("\"pending\""));
        c.observe("[h264_qsv @ 1] Reset BufferSizeInKB: 750; TargetKbps: 2000; MaxKbps: 2000; BRCParamMultiplier: 1");
        check(c.snapshot(26000,1004).contains("\"pending\""));
        check(c.snapshot(28001,1005).contains("\"applied\""));check(c.currentKbps()==2000);
        reject(()->ask(c,2,2500,1006));reject(()->ask(c,2,6001,20000));reject(()->ask(c,2,4000,20000));
        ask(c,2,2500,20000);reject(()->ask(c,1,2000,20001));
        check(c.snapshot(40000,36000).contains("\"unconfirmed\""));
        check(!c.available());check(p.alive);
        Child failed=new Child();RuntimeBitrateControl d=new RuntimeBitrateControl(failed,6000,6000);
        d.observe("VIBE_RATE_CONTROL revision=1 encoder=h264_qsv");ask(d,1,2000,1000);
        d.observe("Error during resetting: -9");check(d.snapshot(10000,2000).contains("unconfirmed"));
        check(failed.alive);
        Child np=new Child();RuntimeBitrateControl n=new RuntimeBitrateControl(np,6000,6000);
        n.observe("VIBE_RATE_CONTROL revision=1 encoder=h264_nvenc");n.snapshot(20000,1000);ask(n,1,2000,1000);
        n.observe("[h264_nvenc @ 1] avg bitrate change: 6000000 -> 2000000");
        n.observe("[h264_nvenc @ 1] max bitrate change: 6000000 -> 2000000");
        check(n.snapshot(23000,1100).contains("pending")); // no mutation witness
        n.observe("[h264_nvenc @ 1] SageTV videorateadapt encoder=h264_nvenc old=6000000 delta=-4000000 new=2000000");
        n.observe("[h264_nvenc @ 1] avg bitrate change: 6000000 -> 2000000");
        check(n.snapshot(26000,1200).contains("pending")); // average alone is not ACK
        n.observe("[h264_nvenc @ 1] max bitrate change: 6000000 -> 2000000");
        check(n.snapshot(28001,1300).contains("applied"));check(n.currentKbps()==2000);
        ask(n,2,2500,20000);
        n.observe("[h264_nvenc @ 1] SageTV videorateadapt encoder=h264_nvenc old=2000000 delta=500000 new=2500000");
        n.observe("[h264_nvenc @ 1] avg bitrate change: 2000000 -> 2500000");
        n.observe("[h264_nvenc @ 1] max bitrate change: 2000000 -> 2500000");
        n.observe("[h264_nvenc @ 1] failed to reconfigure nvenc: unsupported param");
        check(n.snapshot(40000,21000).contains("unconfirmed"));check(!n.available()&&np.alive);
        Child ap=new Child();RuntimeBitrateControl a=new RuntimeBitrateControl(ap,6000,6000);
        a.observe("VIBE_RATE_CONTROL revision=1 encoder=h264_amf");a.snapshot(20000,1000);ask(a,1,2000,1000);
        a.observe("[h264_amf @ 1] SageTV AMF rate properties target=2000000 peak=2000000");
        check(a.snapshot(23000,1100).contains("pending")); // native receipt alone is insufficient
        a.observe("[h264_amf @ 1] SageTV videorateadapt encoder=h264_amf old=6000000 new=2000000");
        a.observe("[h264_amf @ 1] SageTV AMF rate properties target=2000000 peak=6000000");
        check(a.snapshot(26000,1200).contains("pending")); // wrong peak is not ACK
        a.observe("[h264_amf @ 1] SageTV AMF rate properties target=2000000 peak=2000000");
        check(a.snapshot(28001,1300).contains("applied"));check(a.currentKbps()==2000);
        ask(a,2,2500,20000);a.observe("[h264_amf @ 1] SageTV AMF bitrate property update failed");
        check(a.snapshot(40000,21000).contains("unconfirmed"));check(!a.available()&&ap.alive);
        Child vp=new Child();RuntimeBitrateControl v=new RuntimeBitrateControl(vp,6000,6000);
        v.observe("VIBE_RATE_CONTROL revision=1 encoder=h264_vaapi");v.snapshot(20000,1000);ask(v,1,2000,1000);
        v.observe("[h264_vaapi @ 1] SageTV VAAPI rate submitted target=2000000");
        check(v.snapshot(23000,1100).contains("pending"));
        v.observe("[h264_vaapi @ 1] SageTV videorateadapt encoder=h264_vaapi old=6000000 new=2000000");
        v.observe("[h264_vaapi @ 1] SageTV VAAPI rate submitted target=20000000");
        check(v.snapshot(26000,1200).contains("pending"));
        v.observe("[h264_vaapi @ 1] SageTV VAAPI rate submitted target=2000000");
        check(v.snapshot(28001,1300).contains("applied"));
        ask(v,2,2500,20000);v.observe("[h264_vaapi @ 1] Failed to render parameter buffer");
        check(v.snapshot(40000,21000).contains("unconfirmed")&&!v.available()&&vp.alive);
        System.out.println("PASS QSV/NVENC/AMF/qualified-VAAPI exact native/progress/failure/idempotence/retained-process guards");
    }
}
