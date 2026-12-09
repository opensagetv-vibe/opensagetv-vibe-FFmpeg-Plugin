package org.opensagetv.vibe.ffmpeg;

import java.io.IOException;

/** Typed optional service for the public per-UI MiniPlayer plugin boundary.
 * No Core reflection, socket commands, process control or independent encode. */
public final class PushAudioBridge {
    public static final int CONTRACT_VERSION = 1;
    public static final int MENU_CONTRACT_VERSION = 1;
    private static volatile ContinuousPushService service;
    static void register(ContinuousPushService value) { service = value; }
    static void unregister(ContinuousPushService value) { if (service == value) service = null; }
    private PushAudioBridge() {}

    public static boolean bindMenu(String profile,String canonicalSource,
            java.util.function.Supplier<String[]> languages,
            java.util.function.Supplier<String> selected,
            java.util.function.IntConsumer change,
            java.util.function.BooleanSupplier valid)throws IOException {
        ContinuousPushService current=service;
        return current!=null&&current.bindAudioMenu(profile,canonicalSource,
                new PushAudioMenu(languages,selected,change,valid));
    }

    public static boolean select(String profile, String canonicalSource, int audioOrdinal)
            throws IOException {
        ContinuousPushService current = service;
        if(current==null){
            System.out.println("[SageTVFFmpegPlugin] Push audio selection refused: service_unavailable");
            return false;
        }
        return current.selectAudio(profile, canonicalSource, audioOrdinal);
    }
}
