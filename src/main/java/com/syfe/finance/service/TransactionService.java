package com.syfe.finance.service;

import com.syfe.finance.dto.TransactionRequest;
import com.syfe.finance.dto.TransactionResponse;
import com.syfe.finance.entity.Transaction;
import com.syfe.finance.entity.User;
import com.syfe.finance.enums.TransactionType;
import com.syfe.finance.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository txnRepo;

    public TransactionService(TransactionRepository txnRepo) {
        this.txnRepo = txnRepo;
    }

    public TransactionResponse create(User user, TransactionRequest req) {
        Transaction txn = new Transaction();
        txn.setUser(user);
        txn.setAmount(req.amount());
        txn.setType(req.type());
        txn.setCategory(req.category());
        txn.setDescription(req.description());
        txn.setDate(req.date());

        Transaction saved = txnRepo.save(txn);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAll(User user, TransactionType type,
                                            String category,
                                            LocalDate startDate, LocalDate endDate) {
        // use sensible defaults if no date range given
        LocalDate start = (startDate != null) ? startDate : LocalDate.of(2000, 1, 1);
        LocalDate end = (endDate != null) ? endDate : LocalDate.of(2100, 12, 31);

        List<Transaction> results;
        if (type == null && category == null) {
            results = txnRepo.findByUserAndDateBetween(user, start, end);
        } else {
            results = txnRepo.findFiltered(user, type, category, start, end);
        }

        return results.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TransactionResponse getById(User user, Long id) {
        Transaction txn = txnRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        checkOwnership(txn, user);
        return toResponse(txn);
    }

    public TransactionResponse update(User user, Long id, TransactionRequest req) {
        Transaction txn = txnRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        checkOwnership(txn, user);

        txn.setAmount(req.amount());
        txn.setType(req.type());
        txn.setCategory(req.category());
        txn.setDescription(req.description());
        txn.setDate(req.date());

        return toResponse(txnRepo.save(txn));
    }

    public void delete(User user, Long id) {
        Transaction txn = txnRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        checkOwnership(txn, user);
        txnRepo.delete(txn);
    }

    private void checkOwnership(Transaction txn, User user) {
        if (!txn.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You don't have access to this transaction");
        }
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(), t.getAmount(), t.getType(),
                t.getCategory(), t.getDescription(),
                t.getDate(), t.getCreatedAt()
        );
    }
}
