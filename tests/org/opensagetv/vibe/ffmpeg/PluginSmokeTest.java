package org.opensagetv.vibe.ffmpeg;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import sage.DVDStreamTransform;
import sage.DVDStreamTransformRequest;

public final class PluginSmokeTest {
  private static void bridgeRegistered(boolean expected) throws Exception {
    java.lang.reflect.Field service = PushAudioBridge.class.getDeclaredField("service");
    service.setAccessible(true); // Own plugin state only, never SageTV/Core reflection.
    if ((service.get(null) != null) != expected)
      throw new AssertionError("Push audio bridge registration expected=" + expected);
  }

  public static void main(String[] args) throws Exception {
    Path home=Paths.get(args[0]);
    System.setProperty("vibe.ffmpeg.sageHome",home.toString());
    Path runtime=home.resolve("plugins/SageTVFFmpegPlugin/runtime");
    Path launcher=home.resolve("plugins/SageTVFFmpegPlugin/launcher");
    Files.createDirectories(runtime); Files.createDirectories(launcher);
    String ini="; keep this comment\n[hardware]\n; backend note\nbackend=auto\nunknown_future_key=preserve-me\n\n[logging]\nlevel=info\n";
    Files.write(runtime.resolve("ffmpeg.real.ini.default"),ini.getBytes(StandardCharsets.UTF_8));
    Path mim=runtime.resolve("ffmpeg_MIM");
    String sh="#!/bin/sh\nif [ \"$1\" = \"--mim-version\" ]; then echo 'SageTV FFmpeg MIM 0.4.9 (test)'; exit 0; fi\nif [ \"$1\" = \"--mim-status\" ]; then echo '{\"mimVersion\":\"0.4.9\",\"platform\":\"linux-x64\",\"activeJobs\":[],\"lastTranscodeJob\":{\"state\":\"stopped\",\"backend\":\"vaapi\",\"encoder\":\"h264_vaapi\",\"hardwareDecode\":false}}'; exit 0; fi\nif [ \"$1\" = \"--mim-capabilities\" ]; then echo '{\"mimVersion\":\"0.4.9\",\"platform\":\"linux-x64\",\"ffmpegVersion\":\"ffmpeg version 9.0.1\",\"selectedBackend\":\"vaapi\",\"dvdStreamTransform\":true,\"backends\":{\"vaapi\":{\"usable\":true},\"qsv\":{\"usable\":false},\"software\":{\"usable\":true}}}'; exit 0; fi\nif [ \"$1\" = \"--mim-hardware-test\" ]; then echo '{\"schemaVersion\":1,\"state\":\"complete\",\"summary\":\"1 hardware pipeline passed\",\"selectedBackend\":\"vaapi\",\"backends\":{\"vaapi\":{\"decode\":\"pass\",\"filter\":\"pass\",\"encode\":\"pass\",\"pipeline\":\"pass\"},\"qsv\":{\"decode\":\"unsupported\",\"filter\":\"unsupported\",\"encode\":\"unsupported\",\"pipeline\":\"unsupported\",\"fallbackPipeline\":\"pass\"},\"software\":{\"decode\":\"pass\",\"filter\":\"pass\",\"encode\":\"pass\",\"pipeline\":\"pass\"}}}'; exit 0; fi\nif [ \"$1\" = \"-sagetvdiscstream\" ]; then printf '%s\\n' \"$@\" > \"$(dirname \"$0\")/dvd-transform-args.txt\"; cat; exit 0; fi\nexit 2\n";
    Files.write(mim,sh.getBytes(StandardCharsets.UTF_8)); mim.toFile().setExecutable(false,false);
    Path ffmpeg=runtime.resolve("ffmpeg.real"); Files.write(ffmpeg,"runtime".getBytes(StandardCharsets.UTF_8)); ffmpeg.toFile().setExecutable(false,false);
    Path ffprobe=runtime.resolve("ffprobe"); Files.write(ffprobe,"probe".getBytes(StandardCharsets.UTF_8)); ffprobe.toFile().setExecutable(false,false);
    Path canonical=launcher.resolve("SageTVTranscoder");
    String bridge="#!/bin/sh\nexec \"$(dirname \"$0\")/plugins/SageTVFFmpegPlugin/runtime/ffmpeg_MIM\" \"$@\"\n";
    Files.write(canonical,bridge.getBytes(StandardCharsets.UTF_8)); canonical.toFile().setExecutable(false,false);

    SageTVFFmpegPlugin p=new SageTVFFmpegPlugin(null,false); p.start();
    if(!Files.isExecutable(mim) || !Files.isExecutable(ffmpeg) || !Files.isExecutable(ffprobe) || !Files.isExecutable(canonical) || !Files.isExecutable(home.resolve("SageTVTranscoder")))
      throw new AssertionError("startup did not repair Linux executable permissions");
    if(!Arrays.asList(p.getConfigSettings()).contains("capabilities.software.usable")) throw new AssertionError("virtual settings missing");
    if(!"true".equals(p.getConfigValue("hardware.direct_hardware_decode"))) throw new AssertionError("Existing owned-decode default must remain true");
    p.setConfigValue("hardware.direct_hardware_decode","false");
    if(!"false".equals(p.getConfigValue("hardware.direct_hardware_decode"))) throw new AssertionError("Public owned-decode setting readback");
    p.setConfigValue("hardware.direct_hardware_decode","true");
    if(!"MIM Version (Read-Only)".equals(p.getConfigLabel("status.mimVersion"))) throw new AssertionError(p.getConfigLabel("status.mimVersion"));
    if(!"VAAPI (Read-Only)".equals(p.getConfigLabel("hardwareTest.vaapi.pipeline"))) throw new AssertionError(p.getConfigLabel("hardwareTest.vaapi.pipeline"));
    if(!"Backend (Read-Only)".equals(p.getConfigLabel("capabilities.selectedBackend"))) throw new AssertionError(p.getConfigLabel("capabilities.selectedBackend"));
    if(!"QSV Fallback (Read-Only)".equals(p.getConfigLabel("hardwareTest.qsv.fallbackPipeline"))) throw new AssertionError(p.getConfigLabel("hardwareTest.qsv.fallbackPipeline"));
    if(!"Backend (Read-Only)".equals(p.getConfigLabel("hardwareTest.selectedBackend"))) throw new AssertionError(p.getConfigLabel("hardwareTest.selectedBackend"));
    if(!"State (Read-Only)".equals(p.getConfigLabel("status.last.state"))) throw new AssertionError(p.getConfigLabel("status.last.state"));
    if(p.getConfigLabel("hardwareTest.vaapi.pipeline").startsWith("Hardware Test")) throw new AssertionError("redundant hardware test label");
    if(p.getConfigHelpText("hardware.backend").startsWith("Stored directly")) throw new AssertionError("obsolete INI help text");
    if(!"".equals(p.getConfigHelpText("status.mimVersion"))) throw new AssertionError("runtime status must remain compact");
    if(!"".equals(p.getConfigHelpText("hardwareTest.vaapi.pipeline"))) throw new AssertionError("hardware results must remain compact");
    if(!"".equals(p.getConfigHelpText("general.enabled"))) throw new AssertionError("categorized settings must not repeat generic help text");
    if(!"auto".equals(p.getConfigValue("hardware.backend"))) throw new AssertionError();
    if(!"healthy".equals(p.getConfigValue("health.runtime"))) throw new AssertionError(p.getConfigValue("health.runtime"));
    if(!"Not Run".equals(p.getConfigValue("hardwareTest.summary"))) throw new AssertionError(p.getConfigValue("hardwareTest.summary"));
    p.setConfigValue("hardware.backend","vaapi");
    if(!"/dev/dri/renderD128".equals(p.getConfigValue("hardware.linux_render_device"))) throw new AssertionError("render default changed");
    p.setConfigValue("hardware.linux_render_device","/dev/dri/renderD129");
    if(!"/dev/dri/renderD129".equals(p.getConfigValue("hardware.linux_render_device"))) throw new AssertionError("render selection not persisted");
    if(HardwareDeviceSelection.protocolVersion()!=1 || !"/dev/dri/renderD129".equals(HardwareDeviceSelection.linuxRenderDevice())) throw new AssertionError("shared read-only device contract");
    if(!HardwareDeviceSelection.ownedStreamHardwareDecode())throw new AssertionError("owned decode default changed");
    p.setConfigValue("hardware.direct_hardware_decode","false");
    if(HardwareDeviceSelection.ownedStreamHardwareDecode())throw new AssertionError("shared owned decode Off ignored");
    p.setConfigValue("hardware.direct_hardware_decode","true");
    if(!HardwareDeviceSelection.ownedStreamHardwareDecode())throw new AssertionError("owned decode restore failed");
    for(String invalid:new String[]{"/dev/sda","/dev/dri/../sda","/dev/dri/renderD127","/dev/dri/renderD256","/dev/dri/renderD129\n","/dev/dri/renderD129;id"}) {
      p.setConfigValue("hardware.linux_render_device",invalid);
      if(!"/dev/dri/renderD129".equals(p.getConfigValue("hardware.linux_render_device"))) throw new AssertionError("invalid render selection wrote INI");
    }
    p.setConfigValue("hardware.linux_render_device","/dev/dri/renderD128");
    String changed=new String(Files.readAllBytes(runtime.resolve("ffmpeg.real.ini")),StandardCharsets.UTF_8);
    if(!changed.contains("; keep this comment") || !changed.contains("unknown_future_key=preserve-me") || !changed.contains("backend=vaapi")) throw new AssertionError(changed);
    if(!Files.isRegularFile(runtime.resolve("ffmpeg.real.ini.bak"))) throw new AssertionError("backup missing");
    if(!"vaapi".equals(p.getConfigValue("status.last.backend"))) throw new AssertionError(p.getConfigValue("status.raw"));
    if(!"true".equals(p.getConfigValue("capabilities.vaapi.usable"))) throw new AssertionError(p.getConfigValue("capabilities.raw"));
    if(!"9.0.1".equals(p.getConfigValue("capabilities.ffmpegVersion"))) throw new AssertionError(p.getConfigValue("capabilities.ffmpegVersion"));
    if(!"unavailable".equals(p.getConfigValue("capabilities.vaapi.preflight"))) throw new AssertionError(p.getConfigValue("capabilities.vaapi.preflight"));
    if(!"healthy".equals(p.getConfigValue("health.launcher"))) throw new AssertionError(p.getConfigValue("health.launcher"));
    p.setConfigValue("action.runHardwareTest","1");
    if(!"PASS".equals(p.getConfigValue("hardwareTest.vaapi.pipeline"))) throw new AssertionError(p.getConfigValue("hardwareTest.raw"));
    if(!"Complete".equals(p.getConfigValue("hardwareTest.state"))) throw new AssertionError(p.getConfigValue("hardwareTest.state"));
    if(!"VAAPI".equals(p.getConfigValue("hardwareTest.selectedBackend"))) throw new AssertionError(p.getConfigValue("hardwareTest.selectedBackend"));
    if(!"1 HW PASS".equals(p.getConfigValue("hardwareTest.summary"))) throw new AssertionError(p.getConfigValue("hardwareTest.summary"));
    p.setConfigValue("action.exportHardwareReport","1");
    Path report=Paths.get(p.getConfigValue("hardwareTest.reportPath"));
    Path latest=home.resolve("plugins/SageTVFFmpegPlugin/reports/OpenSageTV-Vibe-Hardware-Test-latest.json");
    if(!Files.isRegularFile(report) || !Files.isRegularFile(latest)) throw new AssertionError("hardware report missing");
    String reportText=new String(Files.readAllBytes(report),StandardCharsets.UTF_8);
    if(!reportText.contains("\"pluginVersion\"") || !reportText.contains("\"hardwareTest\"") || !reportText.contains("\"pipeline\":\"pass\""))
      throw new AssertionError(reportText);
    MimDVDStreamTransformProvider dvdProvider=new MimDVDStreamTransformProvider();
    if(!MimDVDStreamTransformProvider.TRANSPORT_ID.equals(dvdProvider.getTransportId())) throw new AssertionError();
    if(!"mpegts".equals(dvdProvider.getOutputFormat())) throw new AssertionError();
    if(!dvdProvider.isAvailable()) throw new AssertionError("DVD transform capability not discovered");
    DVDStreamTransform session=dvdProvider.open(new DVDStreamTransformRequest(
            MimDVDStreamTransformProvider.TRANSPORT_ID,"7M"));
    byte[] input="provider-stream".getBytes(StandardCharsets.UTF_8);
    session.write(input,0,input.length); session.closeInput();
    byte[] output=null;
    for(int i=0;i<20 && output==null;i++) output=session.pollOutput(100);
    if(!Arrays.equals(input,output)) throw new AssertionError("DVD transform stream did not round trip");
    session.close();
    String transformArgs=new String(Files.readAllBytes(runtime.resolve("dvd-transform-args.txt")),StandardCharsets.UTF_8);
    if(!transformArgs.contains("-sagetvdiscstream") || !transformArgs.contains("7M")
            || !transformArgs.contains("mpegts")) throw new AssertionError(transformArgs);

    MimDVDCopyStreamTransformProvider copyProvider=
            new MimDVDCopyStreamTransformProvider();
    if(!MimDVDStreamTransformProvider.COPY_TRANSPORT_ID.equals(
            copyProvider.getTransportId())) throw new AssertionError();
    if(!"mpegps".equals(copyProvider.getOutputFormat())) throw new AssertionError();
    DVDStreamTransform copySession=copyProvider.open(new DVDStreamTransformRequest(
            MimDVDStreamTransformProvider.COPY_TRANSPORT_ID,"7M"));
    copySession.write(input,0,input.length); copySession.closeInput();
    output=null;
    for(int i=0;i<20 && output==null;i++) output=copySession.pollOutput(100);
    if(!Arrays.equals(input,output)) throw new AssertionError("DVD copy stream did not round trip");
    copySession.close();
    String copyArgs=new String(Files.readAllBytes(runtime.resolve("dvd-transform-args.txt")),StandardCharsets.UTF_8);
    if(!copyArgs.contains("-c:v\ncopy") || !copyArgs.contains("-c:a\ncopy")
            || !copyArgs.contains("-c:s\ncopy\n-f\nvob\n-\n"))
        throw new AssertionError(copyArgs);

    MimDVDTranscodeStreamTransformProvider transcodeProvider=
            new MimDVDTranscodeStreamTransformProvider();
    if(!MimDVDStreamTransformProvider.TRANSCODE_TRANSPORT_ID.equals(
            transcodeProvider.getTransportId())) throw new AssertionError();
    if(!"mpegts".equals(transcodeProvider.getOutputFormat())) throw new AssertionError();

    // A runtime/default upgrade must not overwrite the user-owned live INI.
    Files.write(runtime.resolve("ffmpeg.real.ini.default"),"[hardware]\nbackend=software\n".getBytes(StandardCharsets.UTF_8));
    SageTVFFmpegPlugin upgraded=new SageTVFFmpegPlugin(null,false); upgraded.start();
    String preserved=new String(Files.readAllBytes(runtime.resolve("ffmpeg.real.ini")),StandardCharsets.UTF_8);
    if(!preserved.contains("backend=vaapi") || preserved.contains("backend=software")) throw new AssertionError(preserved);

    // A missing/corrupt root bridge is repaired from the canonical copy.
    Files.write(home.resolve("SageTVTranscoder"),"corrupt".getBytes(StandardCharsets.UTF_8));
    upgraded.setConfigValue("action.repairLauncher","1");
    if(!"healthy".equals(upgraded.getConfigValue("health.launcher"))) throw new AssertionError(upgraded.getConfigValue("health.launcher"));

    // Restore is deliberately two-step and backs up the live file.
    upgraded.setConfigValue("action.restoreDefaultIni","1");
    if(!upgraded.getConfigValue("action.last").startsWith("confirmation required")) throw new AssertionError(upgraded.getConfigValue("action.last"));
    if(!preserved.equals(new String(Files.readAllBytes(runtime.resolve("ffmpeg.real.ini")),StandardCharsets.UTF_8))) throw new AssertionError("first press changed INI");
    upgraded.setConfigValue("action.restoreDefaultIni","1");
    String restored=new String(Files.readAllBytes(runtime.resolve("ffmpeg.real.ini")),StandardCharsets.UTF_8);
    if(!restored.contains("backend=software")) throw new AssertionError(restored);
    if(!Files.isRegularFile(runtime.resolve("ffmpeg.real.ini.bak"))) throw new AssertionError("restore backup missing");
    p.stop(); upgraded.stop();
    bridgeRegistered(false);
    // Initial start/refresh must register only after the owned HTTP service is
    // operational. Disabled, failed and stopped services must not stay visible.
    int udpPort;
    try (java.net.DatagramSocket free = new java.net.DatagramSocket(0)) {
      udpPort = free.getLocalPort();
    }
    int httpPort;
    try (java.net.ServerSocket free = new java.net.ServerSocket(0)) {
      httpPort = free.getLocalPort();
    }
    p.setConfigValue("caption_side_channel.bind_address", "127.0.0.1");
    p.setConfigValue("caption_side_channel.api_port", String.valueOf(httpPort));
    p.setConfigValue("caption_side_channel.port_base", String.valueOf(Math.min(udpPort, 65000)));
    p.setConfigValue("caption_side_channel.pool_size", "1");
    try {
      p.setConfigValue("caption_side_channel.enabled", "true");
      bridgeRegistered(true);
      p.stop(); bridgeRegistered(false);
      p.start(); bridgeRegistered(true);
      p.setConfigValue("caption_side_channel.mim_direct_enabled", "false");
      bridgeRegistered(true);
      p.setConfigValue("caption_side_channel.enabled", "false");
      bridgeRegistered(false);
      p.setConfigValue("caption_side_channel.enabled", "true");
      bridgeRegistered(true);
      try (java.net.ServerSocket occupied = new java.net.ServerSocket(0)) {
        p.setConfigValue("caption_side_channel.api_port", String.valueOf(occupied.getLocalPort()));
        bridgeRegistered(false);
      }
    } finally { p.stop(); }
    bridgeRegistered(false);
    System.out.println("PluginSmokeTest PASS");
  }
}
