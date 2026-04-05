package com.schnitzeltourney.controller;

import com.schnitzeltourney.dto.UserCreateRequest;
import com.schnitzeltourney.dto.UserResponse;
import com.schnitzeltourney.dto.UserUpdateRequest;
import com.schnitzeltourney.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> findAll(@RequestParam(required = false) String search) {
        return userService.findAll(search);
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<UserResponse> create(
            @Valid @RequestPart("user") UserCreateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        UserResponse response = userService.create(request, picture);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestPart("user") UserUpdateRequest request,
            @RequestPart(value = "picture", required = false) MultipartFile picture) {
        return userService.update(id, request, picture);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
