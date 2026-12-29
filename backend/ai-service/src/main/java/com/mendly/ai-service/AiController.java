package com.mendly.ai;

import io.micrometer.tracing.Tracer;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/ai")
public class AiController {
    private final ChatClient chat;
    private final RepairClient client;
    private final Tracer tracer;
    private final JwtDecoder decoder;
    private final String model;

    public AiController(ChatClient.Builder builder, RepairClient client, Tracer tracer,
                        @Value("${mendly.jwt.secret}") String secret,
                        @Value("${spring.ai.ollama.chat.model}") String model) {
        this.chat = builder.build();
        this.client = client;
        this.tracer = tracer;
        this.model = model;
        this.decoder = NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA384"))
                .macAlgorithm(MacAlgorithm.HS384).build();
    }

    record Question(String message) {}

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "model", model);
    }

    @PostMapping("/ask")
    public ResponseEntity<Object> ask(@RequestHeader(value = "Authorization", required = false) String header,
                                      @RequestBody Question question) {
        Jwt jwt;
        try {
            jwt = decoder.decode(header.substring("Bearer ".length()));
        } catch (RuntimeException e) {
            return error(HttpStatus.UNAUTHORIZED, "Please log in again.");
        }
        Number id = jwt.getClaim("uid");
        if (id == null) return error(HttpStatus.UNAUTHORIZED, "Please log in again.");
        var tools = new RepairTools(client, id.longValue(), "TECHNICIAN".equals(jwt.getClaimAsString("role")));
        long start = System.currentTimeMillis();
        try {
            String answer = chat.prompt()
                    .system("You are Mendly's repair assistant. Always use the tools for repair facts. "
                            + "Call getEstimate when asked about cost or a waiting estimate. Never invent data. "
                            + "Reply in short plain sentences without tables.")
                    .user(question.message()).tools(tools).call().content();
            var span = tracer.currentSpan();
            return ResponseEntity.ok(Map.of(
                    "answer", answer == null ? "I have no answer." : answer,
                    "repairs", tools.seen.values(),
                    "calls", tools.calls,
                    "model", model,
                    "totalMs", System.currentTimeMillis() - start,
                    "traceId", span == null ? "" : span.context().traceId()));
        } catch (RuntimeException e) {
            LoggerFactory.getLogger(AiController.class).error("Assistant failed", e);
            return error(HttpStatus.SERVICE_UNAVAILABLE,
                    "The assistant is slow or unavailable. Check Ollama and repair-service, then try again.");
        }
    }

    private ResponseEntity<Object> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
