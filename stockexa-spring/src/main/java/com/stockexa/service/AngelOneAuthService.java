package com.stockexa.service;


import com.stockexa.config.AngelOneConfig;
import com.stockexa.dto.AngelOneLoginResponse;
import com.stockexa.entity.AngelOneSession;
import com.stockexa.repository.AngelOneSessionRepository;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AngelOneAuthService {

    private final WebClient webClient;
    private final AngelOneConfig config;
    private final AngelOneSessionRepository sessionRepository;
    private final GoogleAuthenticator googleAuthenticator;

    public AngelOneAuthService(WebClient angelOneWebClient,
                                AngelOneConfig config,
                                AngelOneSessionRepository sessionRepository) {
        this.webClient = angelOneWebClient;
        this.config = config;
        this.sessionRepository = sessionRepository;
        this.googleAuthenticator = new GoogleAuthenticator();
    }

    /** Generates the current 6-digit TOTP code from your Angel One TOTP secret. */
    private String generateTotp() {
        int code = googleAuthenticator.getTotpPassword(config.getTotpSecret());
        return String.format("%06d", code);
    }

    /** Logs in to Angel One SmartAPI and persists the session tokens. */
    public AngelOneSession login() {
        AngelOneSession session = sessionRepository.findById(1)
                .orElse(new AngelOneSession());
        session.setId(1);

        try {
            String totp = generateTotp();

            Map<String, String> body = new HashMap<>();
            body.put("clientcode", config.getClientId());
            body.put("password", config.getClientPin());
            body.put("totp", totp);

            AngelOneLoginResponse response = webClient.post()
                    .uri("/rest/auth/angelbroking/user/v1/loginByPassword")
                    .header("X-PrivateKey", config.getApiKey())
                    .header("X-UserType", "USER")
                    .header("X-SourceID", "WEB")
                    .header("X-ClientLocalIP", "127.0.0.1")
                    .header("X-ClientPublicIP", "127.0.0.1")
                    .header("X-MACAddress", "00:00:00:00:00:00")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(AngelOneLoginResponse.class)
                    .block();

            if (response != null && response.isStatus() && response.getData() != null) {
                session.setClientId(config.getClientId());
                session.setJwtToken(response.getData().getJwtToken());
                session.setRefreshToken(response.getData().getRefreshToken());
                session.setFeedToken(response.getData().getFeedToken());
                session.setLoginTime(LocalDateTime.now());
                session.setExpiryTime(LocalDateTime.now().plusHours(8)); // Angel One tokens are typically valid ~8hrs, tighten if their docs specify otherwise
                session.setStatus("CONNECTED");
                session.setLastError(null);
            } else {
                session.setStatus("ERROR");
                session.setLastError(response != null ? response.getMessage() : "No response from Angel One");
            }

        } catch (Exception e) {
            session.setStatus("ERROR");
            session.setLastError(e.getMessage());
        }

        return sessionRepository.save(session);
    }

    public AngelOneSession getCurrentSession() {
        return sessionRepository.findById(1).orElse(null);
    }
}
