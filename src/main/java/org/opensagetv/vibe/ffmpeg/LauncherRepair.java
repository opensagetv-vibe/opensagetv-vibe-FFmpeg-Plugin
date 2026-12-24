package org.opensagetv.vibe.ffmpeg;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.LinkOption;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

final class LauncherRepair {
    interface ExecutableVersionReader { String read(Path executable) throws Exception; }
    private final RuntimePaths paths;
    private final ExecutableVersionReader versionReader;
    LauncherRepair(RuntimePaths paths) {
        this(paths, executable -> paths.windows ? windowsFileVersion(executable) : linuxFfmpegVersion(executable));
    }
    LauncherRepair(RuntimePaths paths, ExecutableVersionReader versionReader) {
        this.paths = paths;
        this.versionReader = versionReader;
    }

    String health() {
        try {
            if (!Files.isRegularFile(paths.canonicalLauncher)) return "canonical launcher missing";
            if (!Files.isRegularFile(paths.rootLauncher)) return "root launcher missing";
            if (!sha256(paths.canonicalLauncher).equals(sha256(paths.rootLauncher))) return "root launcher differs";
            if (!paths.windows && !Files.isExecutable(paths.canonicalLauncher)) return "canonical launcher is not executable";
            if (!paths.windows && !Files.isExecutable(paths.rootLauncher)) return "root launcher is not executable";
            String execution = executionHealth();
            if (!"healthy".equals(execution)) return execution;
            return "healthy";
        } catch (Exception e) {
            return "error: " + e.getMessage();
        }
    }

    synchronized String repair() {
        try {
            if (!Files.isRegularFile(paths.canonicalLauncher)) return "FAILED: canonical launcher missing: " + paths.canonicalLauncher;
            String preservation = preserveStockRuntime();
            if (preservation != null) return "FAILED: " + preservation;
            if (paths.windows && (!mimEnabled() || !Files.isRegularFile(paths.mimExecutable))
                    && "unavailable".equals(fallbackStatus()))
                return "FAILED: fallback runtime missing; root transcoder left unchanged";
            if (!paths.windows && !paths.canonicalLauncher.toFile().setExecutable(true, false))
                return "FAILED: unable to make canonical launcher executable: " + paths.canonicalLauncher;
            Path temporary = paths.rootLauncher.resolveSibling(paths.rootLauncher.getFileName().toString() + ".vibe-plugin.tmp");
            Files.copy(paths.canonicalLauncher, temporary, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            if (!paths.windows && !temporary.toFile().setExecutable(true, false))
                return "FAILED: unable to make temporary launcher executable: " + temporary;
            try {
                Files.move(temporary, paths.rootLauncher, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, paths.rootLauncher, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!paths.windows && !paths.rootLauncher.toFile().setExecutable(true, false))
                return "FAILED: unable to make root launcher executable: " + paths.rootLauncher;
            String execution = executionHealth();
            return "healthy".equals(execution) ? "OK" : "FAILED: " + execution;
        } catch (Exception e) {
            return "FAILED: " + e;
        }
    }

    synchronized String preserveStockRuntime() {
        try {
            return paths.windows ? preserveWindowsOriginal() : preserveLinuxFfmpeg();
        } catch (Exception e) {
            return "stock runtime preservation failed: " + e;
        }
    }

    private String preserveWindowsOriginal() throws Exception {
        if (!paths.windows) return null;
        String migration = migrateLegacyOriginal();
        if (migration != null) return migration;
        if (!Files.exists(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS)) return null;
        if (!Files.isRegularFile(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS))
            return "root transcoder is not a regular file";
        if (sha256(paths.rootLauncher).equals(sha256(paths.canonicalLauncher)) || isVibeLauncher(paths.rootLauncher))
            return null;
        Path original = paths.originalWindowsTranscoder;
        if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) || isVibeLauncher(original))
                return "preserved transcoder is not a regular file";
            String versioned = preserveVersionedOriginal(original, "SageTVTranscoder", ".exe");
            if (versioned != null) return versioned;
            if (!sha256(original).equals(sha256(paths.rootLauncher)))
                return preserveUpdatedWindowsOriginal(original);
            return null;
        }
        Files.createDirectories(original.getParent());
        Files.copy(paths.rootLauncher, original, StandardCopyOption.COPY_ATTRIBUTES);
        if (!sha256(original).equals(sha256(paths.rootLauncher)))
            return "original transcoder copy did not verify";
        return preserveVersionedOriginal(original, "SageTVTranscoder", ".exe");
    }

    private String preserveUpdatedWindowsOriginal(Path original) throws Exception {
        Path temporary = paths.sageHome.resolve("SageTVTranscoder.original.update.tmp");
        Files.copy(paths.rootLauncher, temporary, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
        String newHash = sha256(paths.rootLauncher);
        if (!newHash.equals(sha256(temporary))) return "updated original copy did not verify";
        try {
            Files.move(temporary, original, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, original, StandardCopyOption.REPLACE_EXISTING);
        }
        if (!newHash.equals(sha256(original))) return "updated original backup did not verify";
        return preserveVersionedOriginal(original, "SageTVTranscoder", ".exe");
    }

    private String preserveLinuxFfmpeg() throws Exception {
        Path current = paths.sageHome.resolve("ffmpeg");
        Path original = paths.originalLinuxFfmpeg;
        if (!Files.exists(current)) return null;
        if (!Files.isRegularFile(current)) return "stock ffmpeg is not a regular file";
        if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS))
                return "preserved ffmpeg is not a regular file";
            if (!original.toFile().setExecutable(true, false)) return "preserved ffmpeg is not executable";
            String previous = preserveVersionedOriginal(original, "ffmpeg", "");
            if (previous != null) return previous;
            if (sha256(original).equals(sha256(current))) return null;
            Path temporary = paths.sageHome.resolve("ffmpeg.original.update.tmp");
            Files.copy(current, temporary, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            String updatedHash = sha256(current);
            if (!updatedHash.equals(sha256(temporary))) return "updated ffmpeg copy did not verify";
            try {
                Files.move(temporary, original, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, original, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!updatedHash.equals(sha256(original))) return "updated ffmpeg backup did not verify";
        } else {
            Files.copy(current, original, StandardCopyOption.COPY_ATTRIBUTES);
            if (!sha256(current).equals(sha256(original))) return "original ffmpeg copy did not verify";
        }
        if (!original.toFile().setExecutable(true, false)) return "preserved ffmpeg is not executable";
        return preserveVersionedOriginal(original, "ffmpeg", "");
    }

    private String preserveVersionedOriginal(Path original, String baseName, String extension) throws Exception {
        String hash = sha256(original);
        String fileVersion;
        try {
            fileVersion = versionReader.read(original);
        } catch (Exception unavailable) {
            fileVersion = null;
        }
        if (paths.windows) fileVersion = numericWindowsVersion(fileVersion);
        if (fileVersion == null || !fileVersion.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}"))
            fileVersion = "sha256-" + hash;
        Path version = paths.sageHome.resolve(baseName + "." + fileVersion + extension);
        if (Files.exists(version, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(version, LinkOption.NOFOLLOW_LINKS))
                return "versioned original backup path is not a regular file";
            if (hash.equals(sha256(version))) {
                if (!paths.windows && !version.toFile().setExecutable(true, false))
                    return "versioned ffmpeg backup is not executable";
                return null;
            }
            // A vendor may ship different bytes with an unchanged file version.
            version = paths.sageHome.resolve(baseName + "." + fileVersion + ".sha256-" + hash + extension);
            if (Files.exists(version, LinkOption.NOFOLLOW_LINKS)) {
                if (!Files.isRegularFile(version, LinkOption.NOFOLLOW_LINKS) || !hash.equals(sha256(version)))
                    return "versioned original backup conflicts; refusing to overwrite it";
                if (!paths.windows && !version.toFile().setExecutable(true, false))
                    return "versioned ffmpeg backup is not executable";
                return null;
            }
        }
        Files.copy(original, version, StandardCopyOption.COPY_ATTRIBUTES);
        if (!paths.windows && !version.toFile().setExecutable(true, false))
            return "versioned ffmpeg backup is not executable";
        return hash.equals(sha256(version)) ? null : "versioned original backup did not verify";
    }

    static String numericWindowsVersion(String raw) {
        if (raw == null) return null;
        java.util.regex.Matcher match = java.util.regex.Pattern.compile("^\\s*([0-9]+(?:\\.[0-9]+){1,4})(?:\\s|$)").matcher(raw);
        return match.find() ? match.group(1) : null;
    }

    private static String windowsFileVersion(Path executable) throws Exception {
        if (!System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("windows")) return null;
        String quoted = executable.toAbsolutePath().toString().replace("'", "''");
        Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command",
                "$v=(Get-Item -LiteralPath '" + quoted + "').VersionInfo.FileVersion; if ($v) { [Console]::Out.Write($v) }")
                .redirectErrorStream(true).start();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return null;
            }
            return process.exitValue() == 0 ? readLimited(process.getInputStream(), 256).trim() : null;
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private static String linuxFfmpegVersion(Path executable) throws Exception {
        Process process = new ProcessBuilder(executable.toString(), "-version").redirectErrorStream(true).start();
        try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return null;
            }
            if (process.exitValue() != 0) return null;
            String output = readLimited(process.getInputStream(), 512).trim();
            // Official stock SageTV FFmpeg can identify itself as
            // "FFmpeg git-<commit>" rather than modern "ffmpeg version <id>".
            java.util.regex.Matcher match = java.util.regex.Pattern.compile(
                    "(?im)^ffmpeg(?:\\s+version)?\\s+([^\\s,]+)").matcher(output);
            return match.find() ? match.group(1) : null;
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    private String migrateLegacyOriginal() throws Exception {
        Path legacy = paths.legacyOriginalWindowsTranscoder;
        if (!Files.exists(legacy, LinkOption.NOFOLLOW_LINKS)) return null;
        if (!Files.isRegularFile(legacy, LinkOption.NOFOLLOW_LINKS) || isVibeLauncher(legacy))
            return "legacy preserved transcoder is invalid";
        Path original = paths.originalWindowsTranscoder;
        if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) || isVibeLauncher(original))
                return "adjacent preserved original is invalid";
            String legacyVersion = preserveVersionedOriginal(legacy, "SageTVTranscoder", ".exe");
            if (legacyVersion != null) return legacyVersion;
            return preserveVersionedOriginal(original, "SageTVTranscoder", ".exe");
        }
        Files.copy(legacy, original, StandardCopyOption.COPY_ATTRIBUTES);
        if (!sha256(original).equals(sha256(legacy))) return "legacy original migration did not verify";
        return preserveVersionedOriginal(original, "SageTVTranscoder", ".exe");
    }

    synchronized String restoreWindowsOriginal() {
        if (!paths.windows) return "OK";
        try {
            String migration = migrateLegacyOriginal();
            if (migration != null) return "FAILED: " + migration;
            Path original = paths.originalWindowsTranscoder;
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS)
                    || isVibeLauncher(original)) return "FAILED: preserved original transcoder unavailable";
            if (Files.exists(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS)) {
                if (!Files.isRegularFile(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS))
                    return "FAILED: root transcoder is not a regular file";
                if (sha256(paths.rootLauncher).equals(sha256(original))) return "OK";
                if (!isVibeLauncher(paths.rootLauncher))
                    return "FAILED: root transcoder is neither the Vibe bridge nor the preserved original";
            }
            Path temporary = paths.rootLauncher.resolveSibling("SageTVTranscoder.restore.tmp");
            Files.copy(original, temporary, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            if (!sha256(temporary).equals(sha256(original)))
                return "FAILED: restore copy did not verify";
            try {
                Files.move(temporary, paths.rootLauncher, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, paths.rootLauncher, StandardCopyOption.REPLACE_EXISTING);
            }
            return sha256(paths.rootLauncher).equals(sha256(original)) ? "OK" : "FAILED: restored root did not verify";
        } catch (Exception e) {
            return "FAILED: " + e;
        }
    }

    private static boolean isVibeLauncher(Path file) throws IOException {
        if (Files.size(file) > 64L * 1024L * 1024L) return false;
        return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1)
                .contains("SageTV FFmpeg Plugin launcher:");
    }

    String fallbackStatus() {
        if (!paths.windows) {
            Path stock = paths.sageHome.resolve("ffmpeg");
            if (Files.isRegularFile(stock) && Files.isExecutable(stock)) return "stock FFmpeg";
            if (Files.isRegularFile(paths.originalLinuxFfmpeg, LinkOption.NOFOLLOW_LINKS)
                    && Files.isExecutable(paths.originalLinuxFfmpeg)) return "preserved stock FFmpeg";
            return Files.isRegularFile(paths.ffmpegExecutable) && Files.isExecutable(paths.ffmpegExecutable)
                    ? "plugin FFmpeg (original unavailable)" : "unavailable";
        }
        try {
            if (Files.isRegularFile(paths.originalWindowsTranscoder, LinkOption.NOFOLLOW_LINKS)
                    && !isVibeLauncher(paths.originalWindowsTranscoder)) return "preserved SageTVTranscoder";
            if (Files.isRegularFile(paths.legacyOriginalWindowsTranscoder, LinkOption.NOFOLLOW_LINKS)
                    && !isVibeLauncher(paths.legacyOriginalWindowsTranscoder)) return "legacy preserved SageTVTranscoder";
        } catch (IOException unreadable) { /* Try the next available runtime. */ }
        if (Files.isRegularFile(paths.sageHome.resolve("ffmpeg.exe"))) return "stock ffmpeg.exe";
        if (Files.isRegularFile(paths.ffmpegExecutable)) return "plugin FFmpeg (original unavailable)";
        return "unavailable";
    }

    private String executionHealth() {
        if (!mimEnabled() || !Files.isRegularFile(paths.mimExecutable))
            return "unavailable".equals(fallbackStatus()) ? "fallback runtime missing" : "healthy";
        Process process = null;
        try {
            process = new ProcessBuilder(paths.rootLauncher.toString(), "--mim-version")
                    .redirectErrorStream(true).start();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return "launcher execution timed out";
            }
            String output = readLimited(process.getInputStream(), 4096);
            if (process.exitValue() != 0)
                return "launcher execution failed (exit " + process.exitValue() + "): " + output.trim();
            if (!output.contains("SageTV FFmpeg MIM"))
                return "launcher reached an unexpected runtime: " + output.trim();
            return "healthy";
        } catch (Exception e) {
            return "launcher execution failed: " + e.getMessage();
        } finally {
            if (process != null && process.isAlive()) process.destroyForcibly();
        }
    }

    private boolean mimEnabled() {
        try {
            if (!Files.isRegularFile(paths.ini) || !Files.isReadable(paths.ini)) return false;
            String value = IniDocument.load(paths.ini).get("general", "enabled", "true").trim().toLowerCase(java.util.Locale.ROOT);
            return !("false".equals(value) || "0".equals(value) || "no".equals(value) || "off".equals(value));
        } catch (Exception unavailable) {
            return false;
        }
    }

    private static String readLimited(InputStream in, int maximumBytes) throws IOException {
        byte[] buffer = new byte[512];
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        int count;
        while (out.size() < maximumBytes && (count = in.read(buffer, 0,
                Math.min(buffer.length, maximumBytes - out.size()))) >= 0) {
            out.write(buffer, 0, count);
        }
        return new String(out.toByteArray(), "UTF-8");
    }

    private static String sha256(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        InputStream in = Files.newInputStream(path);
        try {
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) >= 0) digest.update(buf, 0, n);
        } finally { in.close(); }
        byte[] hash = digest.digest(); StringBuilder s = new StringBuilder();
        for (byte b : hash) s.append(String.format("%02x", b & 0xff));
        return s.toString();
    }
}
