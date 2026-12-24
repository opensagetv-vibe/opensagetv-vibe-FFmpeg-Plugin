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

    private static Path versioned(Path home, String version) {
        return home.resolve("SageTVTranscoder." + version + ".exe");
    }

    public static void main(String[] args) throws Exception {
        check("10.0.26100.8115".equals(LauncherRepair.numericWindowsVersion(
                "10.0.26100.8115 (WinBuild.160101.0800)")), "Windows PE version suffix was not trimmed");
        Path home = Paths.get(args[0]);
        Path launcherDir = home.resolve("plugins/SageTVFFmpegPlugin/launcher");
        Files.createDirectories(launcherDir);
        byte[] stock = "original-sagetv-transcoder".getBytes(StandardCharsets.UTF_8);
        byte[] bridge = "SageTV FFmpeg Plugin launcher: new bridge".getBytes(StandardCharsets.UTF_8);
        Path root = home.resolve("SageTVTranscoder.exe");
        Path canonical = launcherDir.resolve("SageTVTranscoder.exe");
        Path original = home.resolve("SageTVTranscoder.original.exe");
        Files.write(root, stock);
        Files.write(canonical, bridge);
        LauncherRepair repair = new LauncherRepair(new RuntimePaths(home, true), executable ->
                new String(Files.readAllBytes(executable), StandardCharsets.UTF_8)
                        .startsWith("new-") ? "9.2.20" : "9.2.19");
        check("OK".equals(repair.repair()), "fresh install did not preserve original");
        check(Arrays.equals(stock, Files.readAllBytes(original)), "original bytes changed");
        check(Arrays.equals(stock, Files.readAllBytes(versioned(home, "9.2.19"))), "versioned stock backup missing");
        check(Arrays.equals(bridge, Files.readAllBytes(root)), "bridge was not installed");
        check("preserved SageTVTranscoder".equals(repair.fallbackStatus()), "wrong fallback selected");
        check("OK".equals(repair.repair()), "idempotent repair failed");
        check(Arrays.equals(stock, Files.readAllBytes(original)), "idempotent repair overwrote original");
        check("OK".equals(repair.restoreWindowsOriginal()), "disable/uninstall did not restore stock");
        check(Arrays.equals(stock, Files.readAllBytes(root)), "root stock bytes not restored");
        check("OK".equals(repair.restoreWindowsOriginal()), "repeated restore failed");
        check("OK".equals(repair.repair()), "re-enable did not reinstall bridge");

        byte[] different = "new-sagetv-release-transcoder".getBytes(StandardCharsets.UTF_8);
        Files.write(root, different);
        check("OK".equals(repair.repair()), "SageTV update was not preserved before bridge repair");
        check(Arrays.equals(bridge, Files.readAllBytes(root)), "bridge was not restored after SageTV update");
        check(Arrays.equals(different, Files.readAllBytes(original)), "latest original was not updated");
        check(Arrays.equals(stock, Files.readAllBytes(versioned(home, "9.2.19"))), "earlier stock backup changed");
        check(Arrays.equals(different, Files.readAllBytes(versioned(home, "9.2.20"))), "updated stock version missing");
        check("OK".equals(repair.restoreWindowsOriginal()), "updated original was not restored");
        check(Arrays.equals(different, Files.readAllBytes(root)), "uninstall restored the wrong stock version");

        byte[] sameVersionDifferentBytes = "new-sagetv-release-transcoder-hotfix".getBytes(StandardCharsets.UTF_8);
        Files.write(root, sameVersionDifferentBytes);
        check("OK".equals(repair.repair()), "same-version hotfix was not preserved");
        check(Arrays.equals(different, Files.readAllBytes(versioned(home, "9.2.20"))),
                "same-version hotfix overwrote the earlier backup");
        check(Arrays.equals(sameVersionDifferentBytes, Files.readAllBytes(original)),
                "latest same-version hotfix was not retained");
        try (java.util.stream.Stream<Path> versions = Files.list(home)) {
            check(versions.anyMatch(path -> path.getFileName().toString().startsWith("SageTVTranscoder.9.2.20.sha256-")),
                    "same-version hotfix did not receive a disambiguated backup");
        }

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
        check(migrated.restoreWindowsOriginal().contains("preserved original transcoder unavailable"),
                "unrecoverable old install claimed a stock restore");

        Path legacy = home.resolve("legacy-plugin-upgrade");
        Path legacyLauncher = legacy.resolve("plugins/SageTVFFmpegPlugin/launcher");
        Files.createDirectories(legacyLauncher);
        Files.write(legacy.resolve("SageTVTranscoder.exe"), bridge);
        Files.write(legacyLauncher.resolve("SageTVTranscoder.exe"), bridge);
        Files.write(legacyLauncher.resolve("SageTVTranscoder.original.exe"), stock);
        LauncherRepair legacyRepair = new LauncherRepair(new RuntimePaths(legacy, true), executable -> "9.2.19");
        check("OK".equals(legacyRepair.repair()), "legacy backup migration failed");
        check(Arrays.equals(stock, Files.readAllBytes(legacy.resolve("SageTVTranscoder.original.exe"))),
                "legacy backup was not moved beside the root transcoder");
        check(Arrays.equals(stock, Files.readAllBytes(versioned(legacy, "9.2.19"))),
                "legacy backup did not receive a versioned copy");
        check("OK".equals(legacyRepair.restoreWindowsOriginal()), "legacy uninstall restore failed");
        check(Arrays.equals(stock, Files.readAllBytes(legacy.resolve("SageTVTranscoder.exe"))),
                "legacy uninstall did not restore stock bytes");

        Files.delete(upgradeRuntime.resolve("ffmpeg.real.exe"));
        check(migrated.repair().contains("fallback runtime missing"),
                "disabled MIM with no fallback was accepted");

        Path linux = home.resolve("linux-stock-update");
        Path linuxLauncher = linux.resolve("plugins/SageTVFFmpegPlugin/launcher");
        Files.createDirectories(linuxLauncher);
        Path linuxRoot = linux.resolve("ffmpeg");
        Path linuxOriginal = linux.resolve("ffmpeg.original");
        Files.write(linuxRoot, stock);
        Files.write(linuxLauncher.resolve("SageTVTranscoder"), bridge);
        LauncherRepair linuxRepair = new LauncherRepair(new RuntimePaths(linux, false), executable ->
                new String(Files.readAllBytes(executable), StandardCharsets.UTF_8)
                        .startsWith("new-") ? "7.1" : "6.1");
        check("OK".equals(linuxRepair.repair()), "Linux original ffmpeg was not preserved");
        check(Arrays.equals(stock, Files.readAllBytes(linuxOriginal)), "Linux original copy changed");
        check(Arrays.equals(stock, Files.readAllBytes(linux.resolve("ffmpeg.6.1"))),
                "Linux versioned ffmpeg missing");
        Files.write(linuxRoot, different);
        check(linuxRepair.preserveStockRuntime() == null, "Linux updated ffmpeg was not preserved");
        check(Arrays.equals(different, Files.readAllBytes(linuxRoot)), "Linux stock ffmpeg was modified");
        check(Arrays.equals(different, Files.readAllBytes(linux.resolve("ffmpeg.7.1"))),
                "Linux newer version missing");
        Files.delete(linuxRoot);
        check("preserved stock FFmpeg".equals(linuxRepair.fallbackStatus()),
                "Linux preserved fallback was not selected");
        check("OK".equals(linuxRepair.repair()),
                "Linux bridge repair could not use preserved stock FFmpeg");

        if (System.getProperty("os.name", "").toLowerCase().contains("windows")) {
            Path source = Paths.get(System.getenv("SystemRoot"), "System32", "whoami.exe");
            if (Files.isRegularFile(source)) {
                Path peHome = home.resolve("windows-pe-version");
                Path peLauncher = peHome.resolve("plugins/SageTVFFmpegPlugin/launcher");
                Files.createDirectories(peLauncher);
                Files.copy(source, peHome.resolve("SageTVTranscoder.exe"));
                Files.write(peLauncher.resolve("SageTVTranscoder.exe"), bridge);
                LauncherRepair peRepair = new LauncherRepair(new RuntimePaths(peHome, true));
                check("OK".equals(peRepair.repair()), "real PE file-version backup failed");
                try (java.util.stream.Stream<Path> versions = Files.list(peHome)) {
                    check(versions.anyMatch(path -> path.getFileName().toString()
                                    .matches("SageTVTranscoder\\.[0-9]+(?:\\.[0-9]+){1,4}\\.exe")),
                            "real PE version did not produce SageTVTranscoder.VERSION.exe");
                }
            }
        } else {
            Path versionHome = home.resolve("linux-version-probe");
            Path versionLauncher = versionHome.resolve("plugins/SageTVFFmpegPlugin/launcher");
            Files.createDirectories(versionLauncher);
            Files.write(versionHome.resolve("ffmpeg"),
                    "#!/bin/sh\necho 'ffmpeg version n7.1.3 Copyright test'\n".getBytes(StandardCharsets.UTF_8));
            check(versionHome.resolve("ffmpeg").toFile().setExecutable(true, false),
                    "Linux version fixture could not be made executable");
            Files.write(versionLauncher.resolve("SageTVTranscoder"), bridge);
            LauncherRepair realLinuxProbe = new LauncherRepair(new RuntimePaths(versionHome, false));
            check("OK".equals(realLinuxProbe.repair()), "Linux real version probe failed");
            check(Files.isRegularFile(versionHome.resolve("ffmpeg.n7.1.3")),
                    "Linux ffmpeg version backup was not named from -version");
            Path stockGitHome = home.resolve("linux-stock-git-version");
            Path stockGitLauncher = stockGitHome.resolve("plugins/SageTVFFmpegPlugin/launcher");
            Files.createDirectories(stockGitLauncher);
            Files.write(stockGitHome.resolve("ffmpeg"),
                    "#!/bin/sh\necho 'FFmpeg version git-2e5a8927, Copyright test'\n".getBytes(StandardCharsets.UTF_8));
            check(stockGitHome.resolve("ffmpeg").toFile().setExecutable(true, false),
                    "Linux stock Git fixture could not be made executable");
            Files.write(stockGitLauncher.resolve("SageTVTranscoder"), bridge);
            check("OK".equals(new LauncherRepair(new RuntimePaths(stockGitHome, false)).repair()),
                    "Linux stock Git version probe failed");
            check(Files.isRegularFile(stockGitHome.resolve("ffmpeg.git-2e5a8927")),
                    "Stock FFmpeg Git version did not produce ffmpeg.VERSION");
        }
        System.out.println("WindowsLauncherPreservationTest PASS");
    }
}
