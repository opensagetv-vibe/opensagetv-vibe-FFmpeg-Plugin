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
    private final RuntimePaths paths;
    LauncherRepair(RuntimePaths paths) { this.paths = paths; }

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
            String preservation = preserveWindowsOriginal();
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

    private String preserveWindowsOriginal() throws Exception {
        if (!paths.windows || !Files.exists(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS)) return null;
        if (!Files.isRegularFile(paths.rootLauncher, LinkOption.NOFOLLOW_LINKS))
            return "root transcoder is not a regular file";
        if (sha256(paths.rootLauncher).equals(sha256(paths.canonicalLauncher)) || isVibeLauncher(paths.rootLauncher))
            return null;
        Path original = paths.originalWindowsTranscoder;
        if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS))
                return "preserved transcoder is not a regular file";
            if (!sha256(original).equals(sha256(paths.rootLauncher)))
                return "a different original transcoder is already preserved; refusing to overwrite it";
            return null;
        }
        Files.createDirectories(original.getParent());
        Files.copy(paths.rootLauncher, original, StandardCopyOption.COPY_ATTRIBUTES);
        if (!sha256(original).equals(sha256(paths.rootLauncher)))
            return "original transcoder copy did not verify";
        return null;
    }

    private static boolean isVibeLauncher(Path file) throws IOException {
        if (Files.size(file) > 64L * 1024L * 1024L) return false;
        return new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1)
                .contains("SageTV FFmpeg Plugin launcher:");
    }

    String fallbackStatus() {
        if (!paths.windows) return Files.isRegularFile(paths.sageHome.resolve("ffmpeg")) ? "stock FFmpeg" : "unavailable";
        try {
            if (Files.isRegularFile(paths.originalWindowsTranscoder, LinkOption.NOFOLLOW_LINKS)
                    && !isVibeLauncher(paths.originalWindowsTranscoder)) return "preserved SageTVTranscoder";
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
