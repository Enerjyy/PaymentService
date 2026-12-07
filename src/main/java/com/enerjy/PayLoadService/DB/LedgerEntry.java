package com.enerjy.PayLoadService.DB;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "ledger_entries",
        indexes = {
                @Index(name = "idx_ledger_entries_payment_id", columnList = "payment_id"),
                @Index(name = "idx_ledger_entries_account_id", columnList = "account_id")
        }
)
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", length = 10, nullable = false)
    private EntryType entryType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected LedgerEntry() {
    }

    public LedgerEntry(UUID paymentId, Long accountId, Long amount, EntryType entryType) {
        this.paymentId = paymentId;
        this.accountId = accountId;
        this.amount = amount;
        this.entryType = entryType;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = OffsetDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public UUID getPayment() {
        return paymentId;
    }

    public Long getAccount() {
        return accountId;
    }

    public Long getAmount() {
        return amount;
    }

    public EntryType getEntryType() {
        return entryType;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
