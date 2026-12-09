package org.opensagetv.vibe.ffmpeg;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Real child output larger than an OS pipe; no GPU or SageTV fixture. */
public final class MimRuntimeQueryOutputTest {
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    static void text(Path path,String value)throws Exception{
        Files.createDirectories(path.getParent());Files.write(path,value.getBytes(StandardCharsets.UTF_8));
    }
    static void wrapper(RuntimePaths paths,String body)throws Exception{
        text(paths.mimExecutable,"#!/bin/sh\n"+body+"\n");
        check(paths.mimExecutable.toFile().setExecutable(true),"executable fixture");
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("vibe.ffmpeg.sageHome",Paths.get(args[0]).toAbsolutePath().toString());
        RuntimePaths paths=RuntimePaths.detect();
        text(paths.ini,"[general]\nenabled=true\n");text(paths.ffmpegExecutable,"engine");text(paths.ffprobeExecutable,"probe");
        MimRuntime runtime=new MimRuntime(paths);
        wrapper(paths,"printf '{\"padding\":\"'; head -c 180000 /dev/zero | tr '\\000' x; printf '\",\"state\":\"complete\"}'");
        long started=System.nanoTime();MimRuntime.Snapshot hardware=runtime.runHardwareTest();
        check(hardware.ok()&&"complete".equals(hardware.json.get("state")),"pipe-sized report was lost: "+hardware.error);
        check(hardware.raw.length()>180000,"report truncated");
        check((System.nanoTime()-started)/1000000<7000,"reader waited for process timeout");
        check(runtime.capabilities(true).ok(),"capability pipe drain");
        wrapper(paths,"head -c 400000 /dev/zero | tr '\\000' x");
        check(!runtime.capabilities(true).ok(),"oversized output accepted");
        wrapper(paths,"printf '{\"state\":\"complete\"}'; exit 9");
        check(!runtime.capabilities(true).ok(),"nonzero child accepted");
        wrapper(paths,"exec sleep 12");
        check(!runtime.capabilities(true).ok(),"hung child accepted");
        wrapper(paths,"printf '{\"state\":\"complete\"}'");
        check(runtime.capabilities(true).ok(),"failed query poisoned next query");
        System.out.println("MimRuntimeQueryOutputTest PASS: concurrent bounded pipe drain, size/exit/timeout, recovery");
    }
}
