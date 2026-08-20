package com.thuwaiba.cashFlow.controller;

import com.thuwaiba.cashFlow.dto.EntryDto;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.other.TransactionType;
import com.thuwaiba.cashFlow.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<ApiResponse> saveOrUpdate(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody EntryDto dto) {
        ApiResponse response = transactionService.saveOrUpdateCategory(userId, dto);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Long id) {
        ApiResponse response = transactionService.getTransactionById(id);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse> getTransactionsForUser(
            @RequestHeader("X-User-Id") Long userId) {
        ApiResponse response = transactionService.getTransactionByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/type")
    public ResponseEntity<ApiResponse> getTransactionsByUserAndType(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam TransactionType type) {
        ApiResponse response = transactionService.getByUserIdAndType(userId, type);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAll() {
        ApiResponse response = transactionService.getAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getTransactionSummary(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String dateRange,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        ApiResponse response = transactionService.getTransactionSummary(
                userId, name, id, dateRange, startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getFiltered(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String dateRange,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        ApiResponse response = transactionService.getFilteredTransactions(
                userId, name, minAmount, maxAmount, type,
                dateRange, startDate, endDate, page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(
            @PathVariable Long id,
            @RequestParam Long catId) {
        ApiResponse response = transactionService.deleteCategory(catId, id);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }
}