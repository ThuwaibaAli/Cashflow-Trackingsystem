package com.thuwaiba.cashFlow.service;

import com.thuwaiba.cashFlow.dto.EntryDto;
import com.thuwaiba.cashFlow.model.TransactionEntry;
import com.thuwaiba.cashFlow.model.Users;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.other.TimeUtil;
import com.thuwaiba.cashFlow.other.TransactionSummary;
import com.thuwaiba.cashFlow.other.TransactionType;
import com.thuwaiba.cashFlow.repository.TransactionRepository;
import com.thuwaiba.cashFlow.repository.UsersRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionService {
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UsersRepository usersRepository;

    public ApiResponse saveOrUpdateCategory(Long userId, EntryDto dto) {
        try {
            Users user = usersRepository.findById(userId).orElse(null);
            if (user == null)
                return new ApiResponse(false, "User not found");

            TransactionEntry entry = transactionRepository.findById(dto.getId()).orElse(new TransactionEntry());
            if (entry.getId() == null){
                entry.setAmount(dto.getAmount());
                entry.setName(dto.getName());
                entry.setUsers(user);
                entry.setType(dto.getType());
                entry.setCreateAt(TimeUtil.now());
                TransactionEntry saved = transactionRepository.save(entry);
                return new ApiResponse(true, "Transaction saved successfully", saved, saved.getId());
            }
            else {
                if (!userId.equals(entry.getUsers().getId()))
                    return new ApiResponse(false, "You can't do it because is not your transaction");

                entry.setAmount(dto.getAmount());
                entry.setName(dto.getName());
                entry.setType(dto.getType());
                entry.setUpdateAt(TimeUtil.now());
                TransactionEntry saved = transactionRepository.save(entry);
                return new ApiResponse(true, "Transaction updated successfully", saved, saved.getId());
            }
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to save Transaction: " + e.getMessage());
        }
    }

    public ApiResponse getTransactionById(Long id) {
        try {
            TransactionEntry entry = transactionRepository.findById(id).orElse(null);
            if (entry == null) {
                return new ApiResponse(false, "Transaction not found");
            }
            return new ApiResponse(true, "Successful get transaction", entry);
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get transaction: " + e.getMessage());
        }
    }

    public ApiResponse getTransactionByUserId(Long userId) {
        try {
            return new ApiResponse(true, "Successful get transaction", transactionRepository.findByUsersId(userId));
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get transaction: " + e.getMessage());
        }
    }

    public ApiResponse getByUserIdAndType(Long userId, TransactionType type) {
        try {
            return new ApiResponse(true, "Successful get transaction", transactionRepository.findByTypeAndUsersId(type, userId));
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get transaction: " + e.getMessage());
        }
    }

    public ApiResponse getAll() {
        try {
            return new ApiResponse(true, "Successful get all transaction", transactionRepository.findAll());
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get transaction: " + e.getMessage());
        }
    }

    public ApiResponse getFilteredTransactions(
            Long userId,
            String name,
            Double minAmount,
            Double maxAmount,
            TransactionType type,
            String dateRange,
            LocalDateTime startDate,
            LocalDateTime endDate,
            int page,
            int size,
            String sortBy,
            String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<TransactionEntry> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();

                if (userId != null) {
                    predicates.add(criteriaBuilder.equal(root.get("users").get("id"), userId));
                }

                if (name != null && !name.trim().isEmpty()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("name")),
                            "%" + name.toLowerCase() + "%"
                    ));
                }

                if (minAmount != null) {
                    predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("amount"), minAmount));
                }
                if (maxAmount != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("amount"), maxAmount));
                }

                if (type != null) {
                    predicates.add(criteriaBuilder.equal(root.get("type"), type));
                }

                if (dateRange != null && !dateRange.trim().isEmpty()) {
                    LocalDateTime start = null;
                    LocalDateTime end = null;
                    LocalDate today = LocalDate.now();

                    switch (dateRange.toLowerCase()) {
                        case "today":
                            start = today.atStartOfDay();
                            end = today.plusDays(1).atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        case "yesterday":
                            LocalDate yesterday = today.minusDays(1);
                            start = yesterday.atStartOfDay();
                            end = yesterday.plusDays(1).atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        case "this-week":
                            LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                            LocalDate endOfWeek = startOfWeek.plusDays(7);
                            start = startOfWeek.atStartOfDay();
                            end = endOfWeek.atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        case "this-month":
                            LocalDate firstOfMonth = today.withDayOfMonth(1);
                            LocalDate firstOfNextMonth = firstOfMonth.plusMonths(1);
                            start = firstOfMonth.atStartOfDay();
                            end = firstOfNextMonth.atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        case "this-year":
                            LocalDate firstOfYear = today.withDayOfYear(1);
                            LocalDate firstOfNextYear = firstOfYear.plusYears(1);
                            start = firstOfYear.atStartOfDay();
                            end = firstOfNextYear.atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        case "custom-day":
                            start = (startDate != null) ? startDate : LocalDateTime.of(2026, 1, 1, 0, 0);
                            end = (endDate != null) ? endDate : today.plusDays(1).atStartOfDay();
                            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createAt"), start));
                            predicates.add(criteriaBuilder.lessThan(root.get("createAt"), end));
                            break;
                        default:
                            break;
                    }
                }

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            };

            Page<TransactionEntry> transactionPage = transactionRepository.findAll(spec, pageable);
            return new ApiResponse(true, "Successful get filtered transactions history", transactionPage);

        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get Transaction records: " + e.getMessage());
        }
    }

    public ApiResponse getTransactionSummary(
            Long userId,
            String name,
            Long id,
            String dateRange,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        try {
            LocalDateTime start = null;
            LocalDateTime end = null;
            LocalDate today = LocalDate.now();

            if (dateRange != null && !dateRange.trim().isEmpty()) {
                switch (dateRange.toLowerCase()) {
                    case "today":
                        start = today.atStartOfDay();
                        end = today.plusDays(1).atStartOfDay();
                        break;
                    case "yesterday":
                        LocalDate yesterday = today.minusDays(1);
                        start = yesterday.atStartOfDay();
                        end = yesterday.plusDays(1).atStartOfDay();
                        break;
                    case "this-week":
                        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                        LocalDate endOfWeek = startOfWeek.plusDays(7);
                        start = startOfWeek.atStartOfDay();
                        end = endOfWeek.atStartOfDay();
                        break;
                    case "this-month":
                        LocalDate firstOfMonth = today.withDayOfMonth(1);
                        LocalDate firstOfNextMonth = firstOfMonth.plusMonths(1);
                        start = firstOfMonth.atStartOfDay();
                        end = firstOfNextMonth.atStartOfDay();
                        break;
                    case "this-year":
                        LocalDate firstOfYear = today.withDayOfYear(1);
                        LocalDate firstOfNextYear = firstOfYear.plusYears(1);
                        start = firstOfYear.atStartOfDay();
                        end = firstOfNextYear.atStartOfDay();
                        break;
                    case "custom-day":
                        start = (startDate != null) ? startDate : LocalDateTime.of(2026, 1, 1, 0, 0);
                        end = (endDate != null) ? endDate : today.plusDays(1).atStartOfDay();
                        break;
                    default:
                        start = today.atStartOfDay();
                        end = today.plusDays(1).atStartOfDay();
                        break;
                }
            } else {
                start = LocalDateTime.of(2026, 1, 1, 0, 0);
                end = today.plusDays(1).atStartOfDay();
            }

            TransactionSummary summary = transactionRepository.getTransactionSummary(start, end, userId, name, id);

            if (summary == null) {
                summary = new TransactionSummary(0.0, 0.0, 0.0, 0.0, 0);
            }

            return new ApiResponse(true, "Summary retrieved successfully", summary);
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to get summary: " + e.getMessage());
        }
    }

    public ApiResponse deleteCategory(Long userId, Long id) {
        try {
            Users user = usersRepository.findById(userId).orElse(null);
            if (user == null)
                return new ApiResponse(false, "User not found");

            TransactionEntry entry = transactionRepository.findById(id).orElse(null);
            if (entry == null)
                return new ApiResponse(false, "Transaction not found");

            if (!userId.equals(entry.getUsers().getId()))
                return new ApiResponse(false, "You can't do it because is not your transaction");

            transactionRepository.deleteById(id);
            return new ApiResponse(true, "Transaction deleted successfully");
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to delete transaction: " + e.getMessage());
        }
    }
}
