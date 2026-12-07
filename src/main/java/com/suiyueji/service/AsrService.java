package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.dto.TranscribeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class AsrService {

    private final AudioConverter audioConverter;

    public AsrService(AudioConverter audioConverter) {
        this.audioConverter = audioConverter;
    }

    public TranscribeResponse transcribe(MultipartFile file) {
        byte[] audio;
        try {
            audio = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException(1011, "没有收到录音，请重新录音");
        }

        byte[] wav = audioConverter.toWav16kMono(audio);

        // 16 kHz x 2 bytes = 32,000 bytes per second, after a header of about 44 bytes.
        double seconds = Math.round(Math.max(0, wav.length - 44) / 32000.0 * 10) / 10.0;

        // Step 4.3 will send the WAV to DeepSeek and fill in the text.
        return new TranscribeResponse(null, seconds, wav.length);
    }
}