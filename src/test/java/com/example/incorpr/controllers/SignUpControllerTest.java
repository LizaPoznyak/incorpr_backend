package com.example.incorpr.controllers;

import com.example.incorpr.models.User;
import com.example.incorpr.models.enums.Role;
import com.example.incorpr.repositories.UsersRepository;
import com.example.incorpr.service.SignUpRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SignUpController.class)
@AutoConfigureMockMvc(addFilters = false)
public class SignUpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // для преобразования объектов в JSON

    @MockBean
    private UsersRepository usersRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Test
    public void testSignUpPasswordsNotMatch() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("newuser");
        request.setPassword("123456");
        request.setConfirmPassword("654321");
        request.setPosition("Developer");
        String jsonData = objectMapper.writeValueAsString(request);
        MockMultipartFile dataPart = new MockMultipartFile("data", "", "application/json", jsonData.getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(MockMvcRequestBuilders.multipart("/auth/sign-up")
                        .file(dataPart))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Пароли не совпадают"));
    }

    @Test
    public void testSignUpUserAlreadyExists() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("existinguser");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        request.setPosition("Manager");
        String jsonData = objectMapper.writeValueAsString(request);
        MockMultipartFile dataPart = new MockMultipartFile("data", "", "application/json", jsonData.getBytes(StandardCharsets.UTF_8));
        given(usersRepository.findByUsername("existinguser")).willReturn(new User());
        mockMvc.perform(MockMvcRequestBuilders.multipart("/auth/sign-up")
                        .file(dataPart))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Пользователь с таким именем уже существует"));
    }

    @Test
    public void testSignUpSuccessNoAvatar() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("newuser");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        request.setPosition("Developer");
        String jsonData = objectMapper.writeValueAsString(request);
        MockMultipartFile dataPart = new MockMultipartFile("data", "", "application/json", jsonData.getBytes(StandardCharsets.UTF_8));
        given(usersRepository.findByUsername("newuser")).willReturn(null);
        given(passwordEncoder.encode("123456")).willReturn("encodedPassword");
        User savedUser = new User("newuser", "encodedPassword", "Developer", "/uploads/avatars/default_avatar.jpg", Role.USER);
        savedUser.setId(1L);
        given(usersRepository.save(ArgumentMatchers.any(User.class))).willReturn(savedUser);
        mockMvc.perform(MockMvcRequestBuilders.multipart("/auth/sign-up")
                        .file(dataPart))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Пользователь успешно зарегистрирован"));
        verify(usersRepository).save(ArgumentMatchers.any(User.class));
    }

    @Test
    public void testSignUpAvatarSaveFailure() throws Exception {
        SignUpRequest request = new SignUpRequest();
        request.setUsername("newuser");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        request.setPosition("Developer");
        String jsonData = objectMapper.writeValueAsString(request);
        MockMultipartFile dataPart = new MockMultipartFile(
                "data",
                "",
                "application/json",
                jsonData.getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile failingAvatar = new MockMultipartFile(
                "avatar",
                "avatar.png",
                "image/png",
                "nonempty".getBytes(StandardCharsets.UTF_8)
        ) {
            @Override
            public byte[] getBytes() throws IOException {
                throw new IOException("Simulated IOException");
            }
        };
        given(usersRepository.findByUsername("newuser")).willReturn(null);
        mockMvc.perform(MockMvcRequestBuilders.multipart("/auth/sign-up")
                        .file(dataPart)
                        .file(failingAvatar))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Ошибка сохранения изображения аватара"));
    }
}
