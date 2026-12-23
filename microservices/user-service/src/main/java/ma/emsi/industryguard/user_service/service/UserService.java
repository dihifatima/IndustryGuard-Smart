package ma.emsi.industryguard.user_service.service;

import ma.emsi.industryguard.user_service.dto.CreateUserRequest;
import ma.emsi.industryguard.user_service.dto.TechnicianDTO;
import ma.emsi.industryguard.user_service.dto.UpdateUserRequest;
import ma.emsi.industryguard.user_service.dto.UserResponse;
import ma.emsi.industryguard.user_service.enumeration.Role;

import java.util.List;

public interface UserService {

    List<UserResponse> findAll();

    List<TechnicianDTO> findTechnicians();

    UserResponse getById(String id);

    UserResponse create(CreateUserRequest request);

    UserResponse update(String id, UpdateUserRequest request);

    UserResponse changeRole(String id, Role role, String currentUserId);

    UserResponse changeStatus(String id, boolean enabled, String currentUserId);

    void resetPassword(String id, String temporaryPassword);
}