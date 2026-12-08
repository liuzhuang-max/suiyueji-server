package com.suiyueji.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.suiyueji.common.BusinessException;
import com.suiyueji.config.AsrProperties;
import com.suiyueji.config.DeepseekProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class DeepseekAsrClient {

    private static final Logger log = LoggerFactory.getLogger(DeepseekAsrClient.class);
    private static final String PLACEHOLDER_KEY = "YOUR_DEEPSEEK_API_KEY_HERE";

    private final AsrProperties asrProperties;
    private final DeepseekProperties deepseekProperties;
    private final RestClient restClient;

    public DeepseekAsrClient(AsrProperties asrProperties, DeepseekProperties deepseekProperties) {
        this.asrProperties = asrProperties;
        this.deepseekProperties = deepseekProperties;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(asrProperties.getDeepseekTimeoutSeconds() * 1000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    /** Sends a 16-bit PCM WAV to DeepSeek and returns the transcript. */
    public String transcribe(byte[] wav) {
        String apiKey = deepseekProperties.getApiKey();
        if (apiKey == null || apiKey.isBlank() || PLACEHOLDER_KEY.equals(apiKey)) {
            log.error("deepseek.api-key is not configured in application-local.yml");
            throw new IllegalStateException("deepseek.api-key is not configured");
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(wav) {
            @Override
            public String getFilename() {
                return "speech.wav";
            }
        });

        AsrResult result;
        try {
            result = restClient.post()
                    .uri(asrProperties.getDeepseekUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(AsrResult.class);
        } catch (RestClientResponseException e) {
            throw mapError(e);
        } catch (ResourceAccessException e) {
            log.warn("Could not reach DeepSeek: {}", e.getMessage());
            throw new BusinessException(1018, "网络不太好，请再试一次");
        }

        if (result == null || result.text() == null || result.text().isBlank()) {
            throw new BusinessException(1019, "没听到声音，请靠近麦克风再说一次");
        }
        return result.text().trim();
    }

    private BusinessException mapError(RestClientResponseException e) {
        int status = e.getStatusCode().value();
        log.warn("DeepSeek ASR returned HTTP {}: {}", status, abbreviate(e.getResponseBodyAsString()));
        return switch (status) {
            case 400 -> new BusinessException(1013, "没有听清，请再录一次");
            case 413 -> new BusinessException(1014, "录音太长，请控制在两分钟以内");
            case 408, 504 -> new BusinessException(1015, "语音识别超时，请再试一次");
            case 429, 503 -> new BusinessException(1016, "现在说话的人太多，请稍等再试");
            default -> new BusinessException(1017, "语音识别暂时不可用");
        };
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        String oneLine = text.replace('\n', ' ').replace('\r', ' ');
        return oneLine.length() <= 200 ? oneLine : oneLine.substring(0, 200) + "...";
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record AsrResult(@JsonProperty("request_id") String requestId,
                     String text,
                     @JsonProperty("duration_ms") Long durationMs) {
    }
}