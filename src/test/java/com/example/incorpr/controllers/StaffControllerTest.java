package com.example.incorpr.controllers;

import com.example.incorpr.models.EventRegistration;
import com.example.incorpr.models.User;
import com.example.incorpr.models.enums.Role;
import com.example.incorpr.repositories.EventRegistrationRepository;
import com.example.incorpr.repositories.EventsRepository;
import com.example.incorpr.repositories.UsersRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StaffController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StaffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsersRepository usersRepository;

    @MockBean
    private EventsRepository eventsRepository;

    @MockBean
    private EventRegistrationRepository eventRegistrationRepository;

    @Test
    public void testGetUserDetails_authenticated() throws Exception {
        User user = new User();
        user.setId(100L);
        user.setUsername("staffuser");
        user.setRole(Role.USER);
        given(usersRepository.findByUsername("staffuser")).willReturn(user);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                "staffuser", "password",
                AuthorityUtils.createAuthorityList("ROLE_USER")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        mockMvc.perform(get("/staff/getUserDetails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("USER")))
                .andExpect(jsonPath("$.id", is("100")));
    }

    @Test
    public void testGetUserDetails_notAuthenticated() throws Exception {
        SecurityContextHolder.clearContext();
        mockMvc.perform(get("/staff/getUserDetails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("NOT")))
                .andExpect(jsonPath("$.id", is("0")));
    }

    @Test
    public void testGetStaff() throws Exception {
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("userOne");
        user1.setPosition("Developer");
        user1.setAvatarUrl("avatar1.jpg");
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("userTwo");
        user2.setPosition("Manager");
        user2.setAvatarUrl("avatar2.jpg");
        List<User> users = Arrays.asList(user1, user2);
        given(usersRepository.findAll()).willReturn(users);
        mockMvc.perform(get("/staff/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].username", is("userOne")))
                .andExpect(jsonPath("$[0].position", is("Developer")))
                .andExpect(jsonPath("$[0].avatarUrl", is("avatar1.jpg")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].username", is("userTwo")))
                .andExpect(jsonPath("$[1].position", is("Manager")))
                .andExpect(jsonPath("$[1].avatarUrl", is("avatar2.jpg")));
    }

    @Test
    public void testProfileFound() throws Exception {
        User user = new User();
        user.setId(10L);
        user.setUsername("profileuser");
        given(usersRepository.existsById(10L)).willReturn(true);
        given(usersRepository.findById(10L)).willReturn(Optional.of(user));
        mockMvc.perform(get("/staff/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.username", is("profileuser")));
    }

    @Test
    public void testProfileNotFound() throws Exception {
        given(usersRepository.existsById(11L)).willReturn(false);
        mockMvc.perform(get("/staff/11"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testEditProfileFound() throws Exception {
        User user = new User();
        user.setId(20L);
        user.setUsername("edituser");
        given(usersRepository.existsById(20L)).willReturn(true);
        given(usersRepository.findById(20L)).willReturn(Optional.of(user));
        mockMvc.perform(get("/staff/20/edit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(20)))
                .andExpect(jsonPath("$.username", is("edituser")));
    }

    @Test
    public void testEditProfileNotFound() throws Exception {
        given(usersRepository.existsById(21L)).willReturn(false);
        mockMvc.perform(get("/staff/21/edit"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testEditProfilePost_Success_NoAvatar() throws Exception {
        User existingUser = new User();
        existingUser.setId(30L);
        existingUser.setUsername("olduser");
        existingUser.setPosition("Old Position");
        existingUser.setAvatarUrl("old_avatar.jpg");
        User updatedUser = new User();
        updatedUser.setUsername("olduser");
        updatedUser.setPosition("New Position");
        given(usersRepository.findById(30L)).willReturn(Optional.of(existingUser));
        given(usersRepository.save(existingUser)).willReturn(existingUser);
        String userJson = objectMapper.writeValueAsString(updatedUser);
        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                "application/json",
                userJson.getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(MockMvcRequestBuilders.multipart("/staff/30/edit")
                        .file(userPart)
                        .with(request -> {
                            request.setMethod("POST");
                            request.setCharacterEncoding("UTF-8");
                            return request;
                        })
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь обновлен"));
    }

    @Test
    public void testEditProfilePost_Conflict() throws Exception {
        User existingUser = new User();
        existingUser.setId(40L);
        existingUser.setUsername("originalUser");
        existingUser.setPosition("Position A");
        existingUser.setAvatarUrl("avatar.jpg");
        User updatedUser = new User();
        updatedUser.setUsername("conflictUser");
        updatedUser.setPosition("Position B");
        User conflictUser = new User();
        conflictUser.setId(99L);
        conflictUser.setUsername("conflictUser");
        given(usersRepository.findById(40L)).willReturn(Optional.of(existingUser));
        given(usersRepository.findByUsername("conflictUser")).willReturn(conflictUser);
        String userJson = objectMapper.writeValueAsString(updatedUser);
        MockMultipartFile userPart = new MockMultipartFile(
                "user",
                "user.json",
                "application/json",
                userJson.getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(MockMvcRequestBuilders.multipart("/staff/40/edit")
                        .file(userPart)
                        .with(request -> {
                            request.setMethod("POST");
                            request.setCharacterEncoding("UTF-8");
                            return request;
                        })
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isConflict())
                .andExpect(content().string("Введите уникальный логин"));
    }

    @Test
    public void testDeleteUserPost_Success() throws Exception {
        User user = new User();
        user.setId(50L);
        user.setUsername("deleteuser");
        given(usersRepository.findById(50L)).willReturn(Optional.of(user));
        EventRegistration registration = new EventRegistration();
        List<EventRegistration> registrations = Collections.singletonList(registration);
        given(eventRegistrationRepository.findByUser(user)).willReturn(registrations);
        mockMvc.perform(MockMvcRequestBuilders.post("/staff/50/delete"))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь удален"));
        verify(eventRegistrationRepository).deleteAll(registrations);
        verify(usersRepository).delete(user);
    }

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }
}
