package com.thuwaiba.cashFlow.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.thuwaiba.cashFlow.other.Gender;
import com.thuwaiba.cashFlow.other.Role;
import com.thuwaiba.cashFlow.other.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String username;
    @Column(unique = true)
    private String email;
    @Column(unique = true)
    private String phone;
    private String fullName;
    private String address;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Enumerated(EnumType.STRING)
    private Role role;
    @JsonIgnore
    private String password;
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.active;
    private int failedAttempt = 0;
    private LocalDateTime failedTime;
    private LocalDateTime createAt = LocalDateTime.now();
    private LocalDateTime updateAt;
    @OneToOne(mappedBy = "users", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Attachment attachment;
    @JsonIgnore
    @OneToOne(mappedBy = "users", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TokenData tokenData;
    @JsonIgnore
    @OneToMany(mappedBy = "users", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TransactionEntry> entryList;

}
