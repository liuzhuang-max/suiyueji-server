package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.config.AsrProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@Service
public class AudioConverter {

    private static final Logger log = LoggerFactory.getLogger(AudioConverter.class);

    // DeepSeek accepts at most 120 seconds of audio per request.
    private static final int MAX_SECONDS = 120;

    private final AsrProperties asrProperties;

    public AudioConverter(AsrProperties asrProperties) {
        this.asrProperties = asrProperties;
    }

    /** Converts WebM, Ogg, MP4/M4A or WAV audio to 16 kHz, mono, 16-bit PCM WAV. */
    public byte[] toWav16kMono(byte[] input) {
        if (input == null || input.length == 0) {
            throw new BusinessException(1011, "没有收到录音，请重新录音");
        }
        if (!looksLikeAudio(input)) {
            throw new BusinessException(1012, "不支持这种录音格式");
        }

        Path dir = null;
        try {
            dir = Files.createTempDirectory("asr-");
            Path in = dir.resolve("input.audio");
            Path out = dir.resolve("output.wav");
            Path ffmpegLog = dir.resolve("ffmpeg.log");
            Files.write(in, input);

            List<String> command = List.of(
                    asrProperties.getFfmpegPath(),
                    "-nostdin", "-y", "-hide_banner", "-loglevel", "error",
                    "-protocol_whitelist", "file",
                    "-i", in.toString(),
                    "-vn", "-t", String.valueOf(MAX_SECONDS),
                    "-ar", "16000", "-ac", "1", "-c:a", "pcm_s16le",
                    out.toString());

            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(ffmpegLog.toFile())
                    .start();

            boolean finished = process.waitFor(asrProperties.getTimeoutSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                log.warn("ffmpeg timed out after {} seconds", asrProperties.getTimeoutSeconds());
                throw new BusinessException(1010, "录音处理失败，请重新录音");
            }
            if (process.exitValue() != 0 || !Files.exists(out)) {
                String details = new String(Files.readAllBytes(ffmpegLog), StandardCharsets.UTF_8);
                log.warn("ffmpeg failed with exit code {}: {}", process.exitValue(), details);
                throw new BusinessException(1010, "录音处理失败，请重新录音");
            }
            return Files.readAllBytes(out);
        } catch (IOException e) {
            throw new IllegalStateException("Could not run ffmpeg (is it installed and on the PATH?)", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Audio conversion was interrupted", e);
        } finally {
            deleteQuietly(dir);
        }
    }

    private static boolean looksLikeAudio(byte[] b) {
        if (b.length < 12) {
            return false;
        }
        boolean webm = (b[0] & 0xFF) == 0x1A && (b[1] & 0xFF) == 0x45
                && (b[2] & 0xFF) == 0xDF && (b[3] & 0xFF) == 0xA3;
        boolean ogg = startsWith(b, 0, "OggS");
        boolean mp4 = startsWith(b, 4, "ftyp");
        boolean wav = startsWith(b, 0, "RIFF") && startsWith(b, 8, "WAVE");
        return webm || ogg || mp4 || wav;
    }

    private static boolean startsWith(byte[] b, int offset, String text) {
        byte[] expected = text.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i < expected.length; i++) {
            if (b[offset + i] != expected[i]) {
                return false;
            }
        }
        return true;
    }

    private void deleteQuietly(Path dir) {
        if (dir == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException e) {
            log.warn("Could not delete temporary folder {}", dir);
        }
    }
}