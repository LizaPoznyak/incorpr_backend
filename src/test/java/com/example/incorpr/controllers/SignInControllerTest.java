package com.example.incorpr.controllers;

import com.example.incorpr.models.User;
import com.example.incorpr.models.enums.Role;
import com.example.incorpr.repositories.UsersRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SignInController.class)
@AutoConfigureMockMvc(addFilters = false)
public class SignInControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsersRepository usersRepository;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Test
    public void testSignInSuccess() throws Exception {
        String username = "testuser";
        String password = "correctpassword";
        User userFromRepo = new User();
        userFromRepo.setId(1L);
        userFromRepo.setUsername(username);
        userFromRepo.setPassword("encodedPassword");
        userFromRepo.setRole(Role.USER);
        given(usersRepository.findByUsername(username)).willReturn(userFromRepo);
        given(passwordEncoder.matches(password, "encodedPassword")).willReturn(true);
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, password, null);
        when(authenticationManager.authenticate(ArgumentMatchers.any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authToken);
        String json = "{\"username\":\"" + username + "\", \"password\":\"" + password + "\"}";
        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Пользователь успешно вошел"))
                .andExpect(jsonPath("$.userId").value("1"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    public void testSignInWrongPassword() throws Exception {
        String username = "testuser";
        String providedPassword = "wrongpassword";
        User userFromRepo = new User();
        userFromRepo.setId(2L);
        userFromRepo.setUsername(username);
        userFromRepo.setPassword("encodedPassword");
        userFromRepo.setRole(Role.USER);
        given(usersRepository.findByUsername(username)).willReturn(userFromRepo);
        given(passwordEncoder.matches(providedPassword, "encodedPassword")).willReturn(false);
        String json = "{\"username\":\"" + username + "\", \"password\":\"" + providedPassword + "\"}";
        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Неправильный логин или пароль"));
    }

    @Test
    public void testSignInUserNotFound() throws Exception {
        String username = "nonexistentuser";
        String providedPassword = "somePassword";
        given(usersRepository.findByUsername(username)).willReturn(null);
        String json = "{\"username\":\"" + username + "\", \"password\":\"" + providedPassword + "\"}";
        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Неправильный логин или пароль"));
    }

    @Test
    public void testSignInBadCredentialsException() throws Exception {
        String username = "testuser";
        String password = "correctpassword";
        User userFromRepo = new User();
        userFromRepo.setId(3L);
        userFromRepo.setUsername(username);
        userFromRepo.setPassword("encodedPassword");
        userFromRepo.setRole(Role.USER);
        given(usersRepository.findByUsername(username)).willReturn(userFromRepo);
        given(passwordEncoder.matches(password, "encodedPassword")).willReturn(true);
        given(authenticationManager.authenticate(ArgumentMatchers.any(UsernamePasswordAuthenticationToken.class)))
                .willThrow(new BadCredentialsException("Bad credentials"));
        String json = "{\"username\":\"" + username + "\", \"password\":\"" + password + "\"}";
        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Неправильный логин или пароль"));
    }

    @Test
    public void testSignInGenericException() throws Exception {
        String username = "testuser";
        String password = "correctpassword";
        User userFromRepo = new User();
        userFromRepo.setId(4L);
        userFromRepo.setUsername(username);
        userFromRepo.setPassword("encodedPassword");
        userFromRepo.setRole(Role.USER);
        given(usersRepository.findByUsername(username)).willReturn(userFromRepo);
        given(passwordEncoder.matches(password, "encodedPassword")).willReturn(true);
        given(authenticationManager.authenticate(ArgumentMatchers.any(UsernamePasswordAuthenticationToken.class)))
                .willThrow(new RuntimeException("Unexpected error"));
        String json = "{\"username\":\"" + username + "\", \"password\":\"" + password + "\"}";
        mockMvc.perform(post("/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Ошибка входа"));
    }
}
