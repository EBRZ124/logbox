package com.logbox.logbox.service.user;

import com.logbox.logbox.dto.auth.RegisterRequestDTO;
import com.logbox.logbox.dto.auth.UpdateUserRequestDTO;
import com.logbox.logbox.dto.auth.UserResponseDTO;
import com.logbox.logbox.entity.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO getUserById(Long id);
    UserResponseDTO getUserByUsername(String username);
    List<UserResponseDTO> getUsersByRole(UserRole role);
    UserResponseDTO createUser(RegisterRequestDTO request);
    UserResponseDTO updateUser(Long id, UpdateUserRequestDTO request);
    void deleteUser(Long id);
}
