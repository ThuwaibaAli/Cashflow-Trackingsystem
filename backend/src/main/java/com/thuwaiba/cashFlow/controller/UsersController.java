package com.thuwaiba.cashFlow.controller;

import com.thuwaiba.cashFlow.dto.*;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.other.Role;
import com.thuwaiba.cashFlow.other.UserStatus;
import com.thuwaiba.cashFlow.service.UsersService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    @Autowired
    private UsersService usersService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody UserRegisterDto dto) {
        ApiResponse response = usersService.registerUser(dto);
        return statusResponse(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginDto dto) {
        ApiResponse response = usersService.login(dto);
        if (!response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ApiResponse> registerOrUpdateByAdmin(
            @RequestParam(required = false) Long userId,
            @Valid @RequestBody UserRegisterByAdminDto dto) {
        ApiResponse response = usersService.registerOrUpdateUserByAdmin(userId, dto);
        return statusResponse(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserDto dto) {
        // Note: in a real app, you'd check that the authenticated user's ID equals 'id' or has admin role.
        ApiResponse response = usersService.updateUser(id, dto);
        return statusResponse(response);
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@Valid @RequestBody PwdUpdateDto dto) {
        ApiResponse response = usersService.updatePassword(dto);
        if (!response.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return statusResponse(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        ApiResponse response = usersService.getUserById(id);
        return statusResponse(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getFilteredUsers(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        ApiResponse response = usersService.getFilteredUsers(
                userId, fullName, email, role, status, page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboard() {
        ApiResponse response = usersService.userDashboard();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ApiResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam UserStatus newStatus) {
        ApiResponse response = usersService.changeUserStatus(id, newStatus);
        return statusResponse(response);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ApiResponse> changeRole(
            @PathVariable Long id,
            @RequestParam Role role) {
        ApiResponse response = usersService.changeUserRole(id, role);
        return statusResponse(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        ApiResponse response = usersService.deleteUser(id);
        return statusResponse(response);
    }

    private ResponseEntity<ApiResponse> statusResponse(ApiResponse response) {
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}