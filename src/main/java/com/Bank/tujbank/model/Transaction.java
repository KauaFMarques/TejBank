package com.Bank.tujbank.model;

import com.Bank.tujbank.enums.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import com.Bank.tujbank.enums.TransactionStatus;


@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50) // <-- ADICIONE O length AQUI
    private TransactionStatus status;

    // REMOVIDO O @Id DUPLICADO E TIPO CORRIGIDO PARA LONG
    @Column(nullable = true, updatable = false)
    private Long reversesTransactionId;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LedgerEntry> entries = new ArrayList<>();

    // ... getters e setters ...

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }


    // REMOVIDO O @PrePersist DAQUI
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<LedgerEntry> getEntries() { return entries; }
    public void setEntries(List<LedgerEntry> entries) { this.entries = entries; }
    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    public Long getReversesTransactionId() { return reversesTransactionId; }
    public void setReversesTransactionId(Long reversesTransactionId) { this.reversesTransactionId = reversesTransactionId; }
}