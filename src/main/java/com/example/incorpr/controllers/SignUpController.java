package com.example.incorpr.controllers;

import com.example.incorpr.service.SignUpRequest;
import com.example.incorpr.models.enums.Role;
import com.example.incorpr.models.User;
import com.example.incorpr.repositories.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class SignUpController {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/sign-up")
    public ResponseEntity<Map<String, String>> signUpPost(
            @RequestPart("data") SignUpRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        Map<String, String> response = new HashMap<>();

        if (!Objects.equals(request.getPassword(), request.getConfirmPassword())) {
            response.put("message", "Пароли не совпадают");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        if (usersRepository.findByUsername(request.getUsername()) != null) {
            response.put("message", "Пользователь с таким именем уже существует");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Определяем URL аватара:
        String avatarUrl;
        if (avatar != null && !avatar.isEmpty()) {
            avatarUrl = saveAvatar(avatar);
            if (avatarUrl == null) {
                response.put("message", "Ошибка сохранения изображения аватара");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } else {
            avatarUrl = "/uploads/avatars/default_avatar.jpg";
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword().trim());
        User user = new User(request.getUsername().trim(), encodedPassword, request.getPosition().trim(), avatarUrl, Role.USER);
        usersRepository.save(user);

        response.put("message", "Пользователь успешно зарегистрирован");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    public static String saveAvatar(MultipartFile avatar) {
        String uploadDir = "src/main/resources/static/uploads/avatars/";
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String fileName = System.currentTimeMillis() + "_" + avatar.getOriginalFilename();
        Path filePath = Paths.get(uploadDir + fileName);
        try {
            Files.write(filePath, avatar.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return "/uploads/avatars/" + fileName;
    }
}
