package org.opensagetv.vibe.ffmpeg;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
public final class MimRuntimeCapabilityIdentityTest {
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    static void text(Path p,String value)throws Exception{Files.createDirectories(p.getParent());Files.write(p,value.getBytes(StandardCharsets.UTF_8));}
    public static void main(String[] args)throws Exception{
        Path home=Paths.get(args[0]).toAbsolutePath();System.setProperty("vibe.ffmpeg.sageHome",home.toString());RuntimePaths paths=RuntimePaths.detect();
        text(paths.ini,"[general]\nenabled=true\n");text(paths.ffmpegExecutable,"engine");text(paths.ffprobeExecutable,"probe");
        text(paths.mimExecutable,"#!/bin/sh\ncd \"$(dirname \"$0\")\"\nprintf x >> queries\nif [ -f fail ]; then exit 1; fi\nif [ -f slow ]; then sleep 8; fi\nprintf '{\"ownedDirectStreams\":true}'\n");paths.mimExecutable.toFile().setExecutable(true);
        Path directory=paths.runtimeDir.resolve("cache/capabilities");Files.createDirectories(directory);
        MimRuntime runtime=new MimRuntime(paths);check(runtime.capabilities(false).ok(),"cold query");runtime.capabilities(false);
        Path count=paths.runtimeDir.resolve("queries");check(Files.size(count)==1,"warm identity relaunched wrapper");
        MimRuntime second=new MimRuntime(paths);second.capabilities(false);check(Files.size(count)==1,"new facade repeated startup capability probe");
        text(paths.ini,"[general]\nenabled=true\n[hardware]\nbackend=qsv\n");runtime.capabilities(false);check(Files.size(count)==2,"INI did not invalidate");
        Files.setLastModifiedTime(paths.ffmpegExecutable,FileTime.fromMillis(System.currentTimeMillis()+10000));runtime.capabilities(false);check(Files.size(count)==3,"engine did not invalidate");
        Path marker=directory.resolve("runtime-failure-test.bad");text(marker,"failed");Files.setLastModifiedTime(directory,FileTime.fromMillis(System.currentTimeMillis()+20000));runtime.capabilities(false);check(Files.size(count)==4,"runtime failure marker did not invalidate");
        Files.delete(marker);Files.setLastModifiedTime(directory,FileTime.fromMillis(System.currentTimeMillis()+30000));runtime.capabilities(false);check(Files.size(count)==5,"repaired marker did not invalidate");
        runtime.capabilities(true);check(Files.size(count)==6,"reload did not force");
        second.capabilities(false);check(Files.size(count)==6,"shared reload invisible to second facade");
        text(paths.runtimeDir.resolve("fail"),"1");check(!runtime.capabilities(true).ok(),"failed native query retained success");runtime.capabilities(false);check(Files.size(count)==7,"failure backoff missing");Files.delete(paths.runtimeDir.resolve("fail"));check(runtime.capabilities(true).ok(),"explicit failure recovery");check(Files.size(count)==8,"forced recovery duplicate/missing");
        text(paths.runtimeDir.resolve("slow"),"1");check(runtime.capabilities(true).ok(),"bounded cold capability query was killed before its response");
        check(Files.size(count)==9,"cold metadata query was replayed");Files.delete(paths.runtimeDir.resolve("slow"));
        second.capabilities(false);check(Files.size(count)==9,"warm facade repeated slow metadata query");
        System.out.println("MimRuntimeCapabilityIdentityTest PASS: exact warm reuse, INI/engine/marker/reload/failure/cold response recovery");
    }
}
