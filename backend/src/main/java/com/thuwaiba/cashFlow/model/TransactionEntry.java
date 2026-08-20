package com.thuwaiba.cashFlow.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.thuwaiba.cashFlow.other.TimeUtil;
import com.thuwaiba.cashFlow.other.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TransactionEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private Users users;
    private Double amount;
    private String name;
    @Enumerated(EnumType.STRING)
    private TransactionType type;
    private LocalDateTime createAt = TimeUtil.now();
    private LocalDateTime updateAt;
}
