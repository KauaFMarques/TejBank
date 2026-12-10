package com.Bank.tujbank.service;

import com.Bank.tujbank.model.IdempotencyRecord;
import com.Bank.tujbank.repository.IdempotencyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;

    public IdempotencyService(IdempotencyRepository repository) {
        this.repository = repository;
    }

    public Optional<IdempotencyRecord> findExisting(String key) {
        return repository.findByIdempotencyKey(key);
    }

    public void save(String key, String requestHash, String responseBody, String statusCode) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(key);
        record.setRequestHash(requestHash);
        record.setResponseBody(responseBody);
        record.setStatusCode(statusCode);
        repository.save(record);
    }

    public String hashRequest(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar hash", e);
        }
    }
}