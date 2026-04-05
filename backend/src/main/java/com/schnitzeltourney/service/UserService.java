package com.schnitzeltourney.service;

import com.schnitzeltourney.dto.UserCreateRequest;
import com.schnitzeltourney.dto.UserResponse;
import com.schnitzeltourney.dto.UserUpdateRequest;
import com.schnitzeltourney.entity.User;
import com.schnitzeltourney.mapper.UserMapper;
import com.schnitzeltourney.repository.UserRepository;
import com.schnitzeltourney.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final FileStorageService fileStorageService;

    public List<UserResponse> findAll(String search) {
        List<User> users;
        if (search == null || search.isBlank()) {
            users = userRepository.findAll();
        } else {
            users = userRepository.findByNameContainingIgnoreCase(search);
        }
        return users.stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return userMapper.toResponse(user);
    }

    public UserResponse create(UserCreateRequest request, MultipartFile picture) {
        User user = userMapper.toEntity(request);

        if (picture != null && !picture.isEmpty()) {
            try {
                String filename = fileStorageService.store(picture);
                user.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store picture");
            }
        }

        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    public UserResponse update(Long id, UserUpdateRequest request, MultipartFile picture) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (picture != null && !picture.isEmpty()) {
            try {
                fileStorageService.delete(user.getPicturePath());
                String filename = fileStorageService.store(picture);
                user.setPicturePath(filename);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update picture");
            }
        }

        userMapper.updateEntity(request, user);
        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }

    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        try {
            fileStorageService.delete(user.getPicturePath());
        } catch (IOException e) {
            // Log but don't fail deletion if picture cleanup fails
        }

        userRepository.delete(user);
    }
}
