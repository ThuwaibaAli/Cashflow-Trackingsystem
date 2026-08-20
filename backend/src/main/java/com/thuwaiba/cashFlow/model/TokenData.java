package com.thuwaiba.cashFlow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.thuwaiba.cashFlow.other.TimeUtil;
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
public class TokenData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true,  nullable = false)
    private String token;
    @JsonIgnore
    @OneToOne
    private Users users;
    private LocalDateTime createAt = TimeUtil.now();
}
