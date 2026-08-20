package com.thuwaiba.cashFlow.repository;

import com.thuwaiba.cashFlow.model.TokenData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TokenDataRepository extends JpaRepository<TokenData, Long>, JpaSpecificationExecutor<TokenData> {
    Optional<TokenData> findByUsersId(Long userId);
    Optional<TokenData> findByTokenAndUsersId(String token, Long userId);
    Optional<TokenData> findByToken(String token);
}
