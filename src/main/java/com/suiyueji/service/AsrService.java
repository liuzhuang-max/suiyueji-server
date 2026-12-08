package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import com.suiyueji.dto.TranscribeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class AsrService {

    private final AudioConverter audioConverter;
    private final DeepseekAsrClient deepseekAsrClient;

    public AsrService(AudioConverter audioConverter, DeepseekAsrClient deepseekAsrClient) {
        this.audioConverter = audioConverter;
        this.deepseekAsrClient = deepseekAsrClient;
    }

    public TranscribeResponse transcribe(MultipartFile file) {
        byte[] audio;
        try {
            audio = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException(1011, "没有收到录音，请重新录音");
        }

        byte[] wav = audioConverter.toWav16kMono(audio);
        String text = deepseekAsrClient.transcribe(wav);

        // 16 kHz x 2 bytes = 32,000 bytes per second, after a header of about 44 bytes.
        double seconds = Math.round(Math.max(0, wav.length - 44) / 32000.0 * 10) / 10.0;

        return new TranscribeResponse(text, seconds, wav.length);
    }
}