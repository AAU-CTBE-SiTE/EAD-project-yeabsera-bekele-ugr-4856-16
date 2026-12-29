package com.mendly.repair_service.assistant;

import com.mendly.repair_service.repository.RepairRequestRepository;
import com.mendly.repair_service.service.RepairRequestService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
public class AssistantController {
    private final ChatClient chat;
    private final RepairRequestRepository repository;
    private final RepairRequestService service;
    private final JwtDecoder decoder;

    public AssistantController(ChatClient.Builder builder, RepairRequestRepository repository,
                               RepairRequestService service, @Value("${mendly.jwt.secret}") String secret) {
        this.chat = builder.build();
        this.repository = repository;
        this.service = service;
        this.decoder = NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA384"))
                .macAlgorithm(MacAlgorithm.HS384)
                .build();
    }

    record Question(String message) {}

    @PostMapping("/api/assistant")
    public Map<String, String> ask(@RequestHeader(value = "Authorization", required = false) String header,
                                   @RequestBody Question question) {
        Jwt jwt = verify(header);
        Number id = jwt.getClaim("uid");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Log in again");
        var tools = new RepairTools(repository, service, id.longValue(),
                "TECHNICIAN".equals(jwt.getClaimAsString("role")));
        String answer = chat.prompt()
                .system("You are Mendly's repair assistant. Use the tools for any repair fact. "
                        + "Only discuss the repairs they return. If something is not there, say you cannot find it. "
                        + "Never invent data.")
                .user(question.message())
                .tools(tools)
                .call()
                .content();
        return Map.of("answer", answer == null ? "I have no answer." : answer);
    }

    private Jwt verify(String header) {
        try {
            if (header != null && header.startsWith("Bearer ")) return decoder.decode(header.substring(7));
        } catch (JwtException ignored) {
            // falls through to 401
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in");
    }
}
