package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.config.AsrProperties;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AudioConverterTest {

    private final AudioConverter converter = new AudioConverter(new AsrProperties());

    @Test
    void convertsStereoWavTo16kMonoWav() {
        byte[] input = sineWav(44100, 2, 1.0);

        byte[] output = converter.toWav16kMono(input);

        assertEquals("RIFF", new String(output, 0, 4, StandardCharsets.US_ASCII));
        assertEquals("WAVE", new String(output, 8, 4, StandardCharsets.US_ASCII));
        // 1 second at 16 kHz, mono, 16-bit is about 32,000 bytes plus a small header
        assertTrue(output.length > 31_000 && output.length < 33_000, "unexpected size: " + output.length);
    }

    @Test
    void rejectsEmptyUpload() {
        BusinessException e = assertThrows(BusinessException.class, () -> converter.toWav16kMono(new byte[0]));
        assertEquals(1011, e.getCode());
    }

    @Test
    void rejectsFilesThatAreNotAudio() {
        byte[] text = "hello, this is not audio at all".getBytes(StandardCharsets.UTF_8);
        BusinessException e1 = assertThrows(BusinessException.class, () -> converter.toWav16kMono(text));
        assertEquals(1012, e1.getCode());

        byte[] playlist = "#EXTM3U\n#EXT-X-VERSION:3\nfile:///etc/passwd\n".getBytes(StandardCharsets.UTF_8);
        BusinessException e2 = assertThrows(BusinessException.class, () -> converter.toWav16kMono(playlist));
        assertEquals(1012, e2.getCode());
    }

    private static byte[] sineWav(int sampleRate, int channels, double seconds) {
        int frames = (int) (sampleRate * seconds);
        int dataBytes = frames * channels * 2;
        ByteBuffer buf = ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN);
        buf.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + dataBytes);
        buf.put("WAVE".getBytes(StandardCharsets.US_ASCII));
        buf.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16)
                .putShort((short) 1).putShort((short) channels)
                .putInt(sampleRate).putInt(sampleRate * channels * 2)
                .putShort((short) (channels * 2)).putShort((short) 16);
        buf.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(dataBytes);
        for (int i = 0; i < frames; i++) {
            short sample = (short) (Math.sin(2 * Math.PI * 440 * i / sampleRate) * 8000);
            for (int c = 0; c < channels; c++) {
                buf.putShort(sample);
            }
        }
        return buf.array();
    }
}