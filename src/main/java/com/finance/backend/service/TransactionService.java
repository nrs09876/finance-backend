package com.finance.backend.service;

import com.finance.backend.dto.TransactionDto;
import com.finance.backend.entity.Transaction;
import com.finance.backend.entity.User;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.TransactionRepository;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public Page<TransactionDto.Response> getAll(TransactionType type, String category,
                                                 LocalDate startDate, LocalDate endDate,
                                                 Pageable pageable) {
        return transactionRepository
                .findWithFilters(type, category, startDate, endDate, pageable)
                .map(this::toResponse);
    }

    public TransactionDto.Response getById(Long id) {
        return toResponse(findActiveById(id));
    }

    @Transactional
    public TransactionDto.Response create(TransactionDto.CreateRequest request) {
        User currentUser = getCurrentUser();
        Transaction tx = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .notes(request.getNotes())
                .deleted(false)
                .createdBy(currentUser)
                .build();
        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionDto.Response update(Long id, TransactionDto.UpdateRequest request) {
        Transaction tx = findActiveById(id);
        if (request.getAmount() != null) tx.setAmount(request.getAmount());
        if (request.getType() != null) tx.setType(request.getType());
        if (request.getCategory() != null) tx.setCategory(request.getCategory());
        if (request.getDate() != null) tx.setDate(request.getDate());
        if (request.getNotes() != null) tx.setNotes(request.getNotes());
        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public void delete(Long id) {
        Transaction tx = findActiveById(id);
        tx.setDeleted(true);   // soft delete
        transactionRepository.save(tx);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Transaction findActiveById(Long id) {
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        if (tx.isDeleted()) throw new ResourceNotFoundException("Transaction not found: " + id);
        return tx;
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    private TransactionDto.Response toResponse(Transaction tx) {
        TransactionDto.Response r = new TransactionDto.Response();
        r.setId(tx.getId());
        r.setAmount(tx.getAmount());
        r.setType(tx.getType());
        r.setCategory(tx.getCategory());
        r.setDate(tx.getDate());
        r.setNotes(tx.getNotes());
        r.setCreatedBy(tx.getCreatedBy().getUsername());
        r.setCreatedAt(tx.getCreatedAt());
        r.setUpdatedAt(tx.getUpdatedAt());
        return r;
    }
}
