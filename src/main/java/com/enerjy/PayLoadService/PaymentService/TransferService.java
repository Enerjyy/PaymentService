package com.enerjy.PayLoadService.PaymentService;

import com.enerjy.PayLoadService.DB.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final PaymentRepository paymentRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransferService (AccountRepository accountRepository,
                            PaymentRepository paymentRepository,
                            LedgerEntryRepository ledgerEntryRepository) {
        this.accountRepository=accountRepository;
        this.paymentRepository=paymentRepository;
        this.ledgerEntryRepository=ledgerEntryRepository;
    }

    @Transactional
    public Payment executeTransfer(
            String idempotencyKey,
            Long sourceAccountId,
            Long targetAccountId,
            Long amount,
            String currency
    ) {

        String requestHash = hasher(sourceAccountId, targetAccountId, amount, currency);

        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return handleExistingPayment(existing.get(), requestHash);
        }
        Long firstId = Math.min(sourceAccountId, targetAccountId);
        Long secondId = Math.max(sourceAccountId, targetAccountId);
        List<Account> lockedAccounts = accountRepository.findAllByIdInOrderAsc(List.of(firstId, secondId));
        if (lockedAccounts.size() != 2) {
            throw new IllegalArgumentException("One or both accounts not found");
        }
        Map<Long, Account> accountsById = lockedAccounts.stream().collect(Collectors.toMap(Account::getId, Function.identity()));
        Account source = accountsById.get(sourceAccountId);
        Account target = accountsById.get(targetAccountId);

        if (source == null || target == null) {
            throw new IllegalArgumentException("One or both accounts not found");
        }

        if (source.getStatus() != AccountStatus.ACTIVE || target.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Both accounts must be ACTIVE");
        }
        if (!Objects.equals(source.getCurrency(), currency) || !Objects.equals(target.getCurrency(), currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
        if (source.getBalance() < amount) {
            throw new IllegalStateException("Insufficient funds");
        }

        source.setBalance(source.getBalance() - amount);
        target.setBalance(target.getBalance() + amount);

        Payment payment = new Payment(
                UUID.randomUUID(),
                idempotencyKey,
                sourceAccountId,
                targetAccountId,
                amount,
                currency,
                PaymentStatus.SUCCEEDED,
                requestHash
        );
        Payment savedPayment = paymentRepository.save(payment);

        LedgerEntry debit = new LedgerEntry(savedPayment.getId(), sourceAccountId, amount, EntryType.DEBIT);
        LedgerEntry credit = new LedgerEntry(savedPayment.getId(), targetAccountId, amount, EntryType.CREDIT);
        ledgerEntryRepository.saveAll(List.of(debit, credit));

        return savedPayment;

    }

    public String hasher(Long sourceId, Long targetId, Long amount, String currency) {
        String payload = sourceId + "|" + targetId + "|" + amount + "|" + currency;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public Payment handleExistingPayment(Payment existing, String hash) {
        if (!Objects.equals(existing.getRequestHash(), hash)) {
            throw new IllegalArgumentException("Idempotency problem");
        }
        return existing;
    }

}
