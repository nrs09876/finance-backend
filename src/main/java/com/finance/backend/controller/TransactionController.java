package com.finance.backend.controller;

import com.finance.backend.dto.ApiResponse;
import com.finance.backend.dto.TransactionDto;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * GET /api/transactions
     * Query params: type, category, startDate, endDate, page, size, sort
     * Roles: VIEWER, ANALYST, ADMIN
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionDto.Response>>> getAll(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date,desc") String[] sort) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.fromString(sort.length > 1 ? sort[1] : "desc"),
                        sort[0]));
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getAll(type, category, startDate, endDate, pageable)));
    }

    /**
     * GET /api/transactions/{id}
     * Roles: VIEWER, ANALYST, ADMIN
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getById(id)));
    }

    /**
     * POST /api/transactions
     * Roles: ADMIN only
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TransactionDto.Response>> create(
            @Valid @RequestBody TransactionDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction created", transactionService.create(request)));
    }

    /**
     * PUT /api/transactions/{id}
     * Roles: ADMIN only
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionDto.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody TransactionDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Transaction updated", transactionService.update(id, request)));
    }

    /**
     * DELETE /api/transactions/{id}
     * Roles: ADMIN only  (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Transaction deleted", null));
    }
}
