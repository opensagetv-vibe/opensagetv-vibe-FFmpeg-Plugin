package org.opensagetv.vibe.ffmpeg;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/** No Windows process is launched: this checks the pre-replacement file contract. */
public final class WindowsLauncherPreservationTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Path home = Paths.get(args[0]);
        Path launcherDir = home.resolve("plugins/SageTVFFmpegPlugin/launcher");
        Files.createDirectories(launcherDir);
        byte[] stock = "original-sagetv-transcoder".getBytes(StandardCharsets.UTF_8);
        byte[] bridge = "SageTV FFmpeg Plugin launcher: new bridge".getBytes(StandardCharsets.UTF_8);
        Path root = home.resolve("SageTVTranscoder.exe");
        Path canonical = launcherDir.resolve("SageTVTranscoder.exe");
        Path original = launcherDir.resolve("SageTVTranscoder.original.exe");
        Files.write(root, stock);
        Files.write(canonical, bridge);
        LauncherRepair repair = new LauncherRepair(new RuntimePaths(home, true));
        check("OK".equals(repair.repair()), "fresh install did not preserve original");
        check(Arrays.equals(stock, Files.readAllBytes(original)), "original bytes changed");
        check(Arrays.equals(bridge, Files.readAllBytes(root)), "bridge was not installed");
        check("preserved SageTVTranscoder".equals(repair.fallbackStatus()), "wrong fallback selected");
        check("OK".equals(repair.repair()), "idempotent repair failed");
        check(Arrays.equals(stock, Files.readAllBytes(original)), "idempotent repair overwrote original");

        byte[] different = "new-sagetv-release-transcoder".getBytes(StandardCharsets.UTF_8);
        Files.write(root, different);
        check(repair.repair().contains("refusing to overwrite"), "different original silently replaced");
        check(Arrays.equals(different, Files.readAllBytes(root)), "conflicting root changed");
        check(Arrays.equals(stock, Files.readAllBytes(original)), "preserved original changed");

        Path upgrade = home.resolve("old-plugin-upgrade");
        Path upgradeLauncher = upgrade.resolve("plugins/SageTVFFmpegPlugin/launcher");
        Path upgradeRuntime = upgrade.resolve("plugins/SageTVFFmpegPlugin/runtime");
        Files.createDirectories(upgradeLauncher);
        Files.createDirectories(upgradeRuntime);
        Files.write(upgrade.resolve("SageTVTranscoder.exe"),
                "SageTV FFmpeg Plugin launcher: old bridge".getBytes(StandardCharsets.UTF_8));
        Files.write(upgradeLauncher.resolve("SageTVTranscoder.exe"), bridge);
        Files.write(upgradeRuntime.resolve("ffmpeg_MIM.exe"), "mim-stub".getBytes(StandardCharsets.UTF_8));
        Files.write(upgradeRuntime.resolve("ffmpeg.real.exe"), "compatibility-engine".getBytes(StandardCharsets.UTF_8));
        LauncherRepair migrated = new LauncherRepair(new RuntimePaths(upgrade, true));
        check("OK".equals(migrated.repair()), "0.1.43 upgrade repair failed");
        check(!Files.exists(upgradeLauncher.resolve("SageTVTranscoder.original.exe")),
                "old Vibe bridge was incorrectly saved as stock");
        check("plugin FFmpeg (original unavailable)".equals(migrated.fallbackStatus()),
                "missing-original fallback not reported honestly");

        Files.delete(upgradeRuntime.resolve("ffmpeg.real.exe"));
        check(migrated.repair().contains("fallback runtime missing"),
                "disabled MIM with no fallback was accepted");
        System.out.println("WindowsLauncherPreservationTest PASS");
    }
}
