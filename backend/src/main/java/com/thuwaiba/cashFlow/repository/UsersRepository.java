package com.thuwaiba.cashFlow.repository;

import com.thuwaiba.cashFlow.model.Users;
import com.thuwaiba.cashFlow.other.UserDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Long>, JpaSpecificationExecutor<Users> {
    Optional<Users> findByUsernameOrEmailOrPhone(String username, String email, String phone);
    Optional<Users> findByTokenDataToken(String token);

    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    Boolean existsByPhone(String phone);

    Boolean existsByUsernameAndIdNot(String username, Long userId);
    Boolean existsByEmailAndIdNot(String email, Long userId);
    Boolean existsByPhoneAndIdNot(String phone, Long userId);

    @Query("SELECT " +
            "COUNT(u) AS total, " +
            "SUM(CASE WHEN u.status = 'active' THEN 1 ELSE 0 END) AS active, " +
            "SUM(CASE WHEN u.status = 'inactive' THEN 1 ELSE 0 END) AS inactive, " +
            "SUM(CASE WHEN u.status = 'block' THEN 1 ELSE 0 END) AS blocked, " +
            "SUM(CASE WHEN u.gender = 'male' THEN 1 ELSE 0 END) AS male, " +
            "SUM(CASE WHEN u.gender = 'female' THEN 1 ELSE 0 END) AS female, " +
            "SUM(CASE WHEN u.role = 'manager' THEN 1 ELSE 0 END) AS admin, " +
            "SUM(CASE WHEN u.role = 'stockKeeper' THEN 1 ELSE 0 END) AS user " +
            "FROM Users u")
    UserDashboard getDashboardStats();
}
