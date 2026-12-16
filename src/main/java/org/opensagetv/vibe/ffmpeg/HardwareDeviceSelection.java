package org.opensagetv.vibe.ffmpeg;

/** Optional read-only shared hardware configuration; never probes or starts media. */
public final class HardwareDeviceSelection {
    private HardwareDeviceSelection() { }
    public static int protocolVersion() { return 1; }
    public static boolean ownedStreamHardwareDecode() {
        try {
            return !"false".equalsIgnoreCase(IniDocument.load(RuntimePaths.detect().ini)
                    .get("hardware","direct_hardware_decode","true"));
        } catch(Exception unavailable) { return true; }
    }
    public static String linuxRenderDevice() {
        try {
            String value=IniDocument.load(RuntimePaths.detect().ini).get("hardware","linux_render_device","/dev/dri/renderD128");
            if(value.matches("/dev/dri/renderD(?:12[89]|1[3-9][0-9]|2[0-4][0-9]|25[0-5])")) return value;
        } catch(Exception unavailable) { }
        return "/dev/dri/renderD128";
    }
}
