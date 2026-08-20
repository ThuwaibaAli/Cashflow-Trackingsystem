package com.thuwaiba.cashFlow.service;

import com.thuwaiba.cashFlow.dto.*;
import com.thuwaiba.cashFlow.model.TokenData;
import com.thuwaiba.cashFlow.model.Users;
import com.thuwaiba.cashFlow.other.*;
import com.thuwaiba.cashFlow.repository.TokenDataRepository;
import com.thuwaiba.cashFlow.repository.UsersRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UsersService {
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private TokenDataRepository tokenDataRepository;

    public ApiResponse registerUser(UserRegisterDto userDto) {
        try {
            if (usersRepository.existsByUsername(userDto.getUsername())) {
                return new ApiResponse(false, "Username is already taken");
            }
            if (usersRepository.existsByEmail(userDto.getEmail())) {
                return new ApiResponse(false, "Email is already registered");
            }
            if (usersRepository.existsByPhone(userDto.getPhone())) {
                return new ApiResponse(false, "Phone number is already registered");
            }

            Users user = new Users();
            user.setUsername(userDto.getUsername());
            user.setEmail(userDto.getEmail());
            user.setFullName(userDto.getFullName());
            user.setPhone(userDto.getPhone());
            user.setAddress(userDto.getAddress());
            user.setGender(userDto.getGender());
            user.setRole(Role.user);
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            Users saved = usersRepository.save(user);
            return new ApiResponse(true, "User registered successfully", saved, saved.getId());

        } catch (Exception e) {
            return new ApiResponse(false, "Registration failed: " + e.getMessage());
        }
    }

    public ApiResponse registerOrUpdateUserByAdmin(Long userId, UserRegisterByAdminDto userDto) {
        try {
            Users user = usersRepository.findById(userId).orElse(new Users());
            boolean newUser = user.getId() == null;

            if (newUser) {
                if (usersRepository.existsByUsername(userDto.getUsername())) {
                    return new ApiResponse(false, "Username is already taken");
                }
                if (usersRepository.existsByEmail(userDto.getEmail())) {
                    return new ApiResponse(false, "Email is already registered");
                }
                if (usersRepository.existsByPhone(userDto.getPhone())) {
                    return new ApiResponse(false, "Phone number is already registered");
                }
            }
            else {
                if (usersRepository.existsByUsernameAndIdNot(userDto.getUsername(), userId)) {
                    return new ApiResponse(false, "Username is already taken by another user");
                }
                if (usersRepository.existsByEmailAndIdNot(userDto.getEmail(), userId)) {
                    return new ApiResponse(false, "Email is already registered to another user");
                }
                if (usersRepository.existsByPhoneAndIdNot(userDto.getPhone(), userId)) {
                    return new ApiResponse(false, "Phone number is already registered to another user");
                }
                user.setUpdateAt(TimeUtil.now());
            }

            user.setUsername(userDto.getUsername());
            user.setEmail(userDto.getEmail());
            user.setFullName(userDto.getFullName());
            user.setPhone(userDto.getPhone());
            user.setAddress(userDto.getAddress());
            user.setGender(userDto.getGender());
            user.setRole(userDto.getRole());
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            Users saved = usersRepository.save(user);
            return new ApiResponse(true, newUser ? "User registered successfully" : "User update successfully", saved, saved.getId());

        } catch (Exception e) {
            return new ApiResponse(false, "This process failed: " + e.getMessage());
        }
    }

    public ApiResponse updateUser(Long userId, UpdateUserDto userDto) {
        try {
            Users user = usersRepository.findById(userId).orElse(null);
            if (user == null) {
                return new ApiResponse(false, "User not found");
            }

            if (usersRepository.existsByUsernameAndIdNot(userDto.getUsername(), userId)) {
                return new ApiResponse(false, "Username is already taken by another user");
            }
            if (usersRepository.existsByEmailAndIdNot(userDto.getEmail(), userId)) {
                return new ApiResponse(false, "Email is already registered to another user");
            }
            if (usersRepository.existsByPhoneAndIdNot(userDto.getPhone(), userId)) {
                return new ApiResponse(false, "Phone number is already registered to another user");
            }

            user.setFullName(userDto.getFullName());
            user.setUsername(userDto.getUsername());
            user.setEmail(userDto.getEmail());
            user.setPhone(userDto.getPhone());
            user.setAddress(userDto.getAddress());
            user.setGender(userDto.getGender());
            user.setUpdateAt(TimeUtil.now());

            Users updated = usersRepository.save(user);
            return new ApiResponse(true, "User updated successfully", updated, updated.getId());

        } catch (Exception e) {
            return new ApiResponse(false, "Update failed: " + e.getMessage());
        }
    }

    public ApiResponse login(LoginDto loginDto) {
        try {
            if (usersRepository.count() == 0){
                Users user1 = new Users();
                user1.setRole(Role.admin);
                user1.setEmail("thuwaiba@gmail.com");
                user1.setGender(Gender.male);
                user1.setAddress("Zanzibar Chwaka");
                user1.setPhone("0777561242");
                user1.setUsername("Thuwaiba");
                user1.setFullName("Thuwaiba Ali");
                user1.setPassword(passwordEncoder.encode("Thuwaiba*22"));
                usersRepository.save(user1);

            }
            Users user = usersRepository.findByUsernameOrEmailOrPhone(
                    loginDto.getIdentity(), loginDto.getIdentity(), loginDto.getIdentity()).orElse(null);

            if (user == null) {
                return new ApiResponse(false, "Invalid identity!");
            }
            if (user.getFailedTime() != null && user.getFailedTime().isAfter(TimeUtil.now())){
                return new ApiResponse(false, "You account is blocked for enter 5 time wrong password. Please wait after 2 minutes");
            }
            boolean isMatch = passwordEncoder.matches(loginDto.getPassword(), user.getPassword());

            if (isMatch) {
                if (user.getStatus().equals(UserStatus.block))
                    return new ApiResponse(false, "You account is blocked by Admin");
                if (user.getFailedAttempt() > 0) {
                    user.setFailedTime(TimeUtil.now().minusHours(1));
                    user.setFailedAttempt(0);
                    usersRepository.save(user);
                }
                String token = generateUserToken(user);
                return new ApiResponse(true, "Login Successful", user, user.getId(), token);
            } else {
                user.setFailedAttempt(user.getFailedAttempt() + 1);
                if (user.getFailedAttempt() > 5)
                    user.setFailedAttempt(1);
                int remain = 5 - user.getFailedAttempt();
                if (user.getFailedAttempt() == 5) {
                    user.setFailedTime(TimeUtil.now().plusMinutes(2));
                }
                usersRepository.save(user);
                return new ApiResponse(false, "Invalid password. remain "+ remain +" to try again.");
            }

        } catch (Exception e) {
            return new ApiResponse(false, "Login failed: " + e.getMessage());
        }
    }

    public ApiResponse updatePassword(PwdUpdateDto dto) {
        try {
            Users user = usersRepository.findById(dto.getUserId()).orElse(null);
            if (user == null) {
                return new ApiResponse(false, "User not found!");
            }
            boolean isMatch = passwordEncoder.matches(dto.getOldPassword(), user.getPassword());
            if (!isMatch) {
                return new ApiResponse(false, true, "Incorrect old password, please try again for");
            }
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
            user.setUpdateAt(TimeUtil.now());

            usersRepository.save(user);
            return new ApiResponse(true, "Password updated successfully!");
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to update password: " + e.getMessage());
        }
    }

    public ApiResponse getUserById(Long id) {
        try {
            Users users = usersRepository.findById(id).orElse(null);
            if (users == null)
                return new ApiResponse(false, "User not found");
            return new ApiResponse(true, "Successful get user", users);
        }
        catch (Exception e) {
            return new ApiResponse(false, "Fail to get user: " + e.getMessage());
        }

    }

    public ApiResponse getAll() {
        try {
            return new ApiResponse(true, "Successful get users", usersRepository.findAll());
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get users: " + e.getMessage());
        }
    }

    public ApiResponse userDashboard() {
        try {
            return new ApiResponse(true, "Successful get user dashboard", usersRepository.getDashboardStats());
        } catch (Exception e) {
            return new ApiResponse(false, "Fail to get dashboard: " + e.getMessage());
        }
    }

    public ApiResponse getFilteredUsers(Long userId, String fullName, String email, Role role, UserStatus status,
                                        int page, int size, String sortBy, String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                    Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<Users> spec = (root, query, criteriaBuilder) -> {
                List<Predicate> predicates = new ArrayList<>();

                if (fullName != null && !fullName.trim().isEmpty()) {
                    predicates.add(criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("fullName")), "%" + fullName.toLowerCase() + "%"
                    ));
                }
                if (email != null && !email.trim().isEmpty()) {
                    predicates.add(criteriaBuilder.equal(root.get("email"), email));
                }
                if (role != null) {
                    predicates.add(criteriaBuilder.equal(root.get("role"), role));
                }
                if (status != null) {
                    predicates.add(criteriaBuilder.equal(root.get("status"), status));
                }
                if (userId != null) {
                    predicates.add(criteriaBuilder.notEqual(root.get("id"), userId));
                }

                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            };

            Page<Users> usersPage = usersRepository.findAll(spec, pageable);

            return new ApiResponse(true, "Successful get users", usersPage);
        }
        catch (Exception e) {
            return new ApiResponse(false, "Fail to get users: " + e.getMessage());
        }
    }

    public ApiResponse changeUserStatus(Long id, UserStatus newStatus) {
        try {
            Users user = usersRepository.findById(id).orElse(null);
            if (user == null)
                return new ApiResponse(false, "User not found");
            user.setStatus(newStatus);
            user.setUpdateAt(TimeUtil.now());
            usersRepository.save(user);
            return new ApiResponse(true, "Success " + newStatus.toString() + "user: " + user.getFullName());
        }
        catch (Exception e) {
            return new ApiResponse(false, "Fail to change status: " + e.getMessage());
        }
    }

    public ApiResponse changeUserRole(Long id, Role role) {
        try {
            Users user = usersRepository.findById(id).orElse(null);
            if (user == null)
                return new ApiResponse(false, "User not found");
            user.setRole(role);
            user.setUpdateAt(TimeUtil.now());
            usersRepository.save(user);
            return new ApiResponse(true, "Success to be " + role.toString() + "user: " + user.getFullName());
        }
        catch (Exception e) {
            return new ApiResponse(false, "Fail to change status: " + e.getMessage());
        }
    }

    public ApiResponse deleteUser(Long id) {
        try {
            Users user = usersRepository.findById(id).orElse(null);
            if (user == null)
                return new ApiResponse(false, "User not found");

            if (user.getAttachment() != null)
                Files.deleteIfExists(Paths.get(user.getAttachment().getFilePath()));
            usersRepository.deleteById(id);
            return new ApiResponse(true, "Success deleted: ");
        }
        catch (Exception e) {
            return new ApiResponse(false, "Fail to delete: " + e.getMessage());
        }
    }

    @Transactional
    public String generateUserToken(Users user) {
        TokenData tokenData = tokenDataRepository.findByUsersId(user.getId()).orElse(new TokenData());
        tokenData.setToken(UUID.randomUUID().toString());
        tokenData.setUsers(user);
        tokenData.setCreateAt(TimeUtil.now());

        TokenData saved = tokenDataRepository.save(tokenData);
        return saved.getToken();
    }

}
