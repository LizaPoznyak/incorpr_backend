package com.example.incorpr.controllers;

import com.example.incorpr.models.Event;
import com.example.incorpr.models.EventRegistration;
import com.example.incorpr.models.User;
import com.example.incorpr.models.enums.Type;
import com.example.incorpr.repositories.EventRegistrationRepository;
import com.example.incorpr.repositories.EventsRepository;
import com.example.incorpr.repositories.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventsController.class)
@AutoConfigureMockMvc(addFilters = false)
public class EventsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UsersRepository usersRepository;
    @MockBean
    private EventsRepository eventsRepository;
    @MockBean
    private EventRegistrationRepository eventRegistrationRepository;

    private Event sampleEvent;
    private User sampleUser;
    private EventRegistration sampleRegistration;

    @BeforeEach
    public void setup() {
        sampleEvent = new Event();
        sampleEvent.setId(1L);
        sampleEvent.setTitle("Sample Event");
        sampleEvent.setDescription("Test event");
        sampleEvent.setType(Type.Конференция.name());
        sampleEvent.setDateTime(LocalDateTime.now().plusDays(10));

        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("testuser");
        sampleUser.setPosition("Developer");
        sampleUser.setAvatarUrl("/uploads/avatars/default_avatar.jpg");
        sampleUser.setPassword("$2a$12$dummyHashForTesting");

        sampleRegistration = new EventRegistration();
        sampleRegistration.setId(1L);
        sampleRegistration.setUser(sampleUser);
        sampleRegistration.setEvent(sampleEvent);
        sampleRegistration.setRegistrationTime(LocalDateTime.now().minusHours(1));
    }

    @Test
    public void testGetEventTypes() throws Exception {
        mockMvc.perform(get("/events/types"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    public void testGetPopularEvents() throws Exception {
        Set<EventRegistration> reg1 = IntStream.range(0, 5)
                .mapToObj(i -> new EventRegistration())
                .collect(Collectors.toSet());
        Event event1 = new Event();
        event1.setId(1L);
        event1.setTitle("Event One");
        event1.setDateTime(LocalDateTime.now().plusDays(5));
        event1.setRegistrations(reg1);

        Set<EventRegistration> reg2 = IntStream.range(0, 3)
                .mapToObj(i -> new EventRegistration())
                .collect(Collectors.toSet());
        Event event2 = new Event();
        event2.setId(2L);
        event2.setTitle("Event Two");
        event2.setDateTime(LocalDateTime.now().plusDays(6));
        event2.setRegistrations(reg2);

        given(eventsRepository.findAll()).willReturn(Arrays.asList(event1, event2));
        mockMvc.perform(get("/events/popular"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].title").value("Event One"));
    }

    @Test
    public void testGetAllEvents() throws Exception {
        given(eventsRepository.findAll()).willReturn(Arrays.asList(sampleEvent));
        mockMvc.perform(get("/events/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].title").value("Sample Event"));
    }

    @Test
    public void testAddEventGet() throws Exception {
        mockMvc.perform(get("/events/add"))
                .andExpect(status().isOk())
                .andExpect(content().string("Страница добавления мероприятия загружена"));
    }

    @Test
    public void testAddEventPost_Success() throws Exception {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(10);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String formattedDate = futureDate.format(formatter);
        String json = String.format(
                "{\"title\":\"New Event\",\"description\":\"Event Description\",\"type\":\"CONFERENCE\",\"date_time\":\"%s\"}",
                formattedDate
        );
        given(eventsRepository.findByTitle("New Event")).willReturn(null);
        Event sampleEvent = new Event();
        sampleEvent.setId(1L);
        sampleEvent.setTitle("New Event");
        sampleEvent.setDescription("Event Description");
        sampleEvent.setType("CONFERENCE");
        sampleEvent.setDateTime(futureDate);
        given(eventsRepository.save(ArgumentMatchers.any(Event.class))).willReturn(sampleEvent);
        mockMvc.perform(post("/events/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().string("Мероприятие добавлено"));
    }

    @Test
    public void testAddEventPost_Conflict_TitleExists() throws Exception {
        given(eventsRepository.findByTitle("Sample Event")).willReturn(sampleEvent);
        LocalDateTime futureDate = LocalDateTime.now().plusDays(10);
        String json = String.format("{\"title\":\"Sample Event\",\"description\":\"Desc\",\"type\":\"CONFERENCE\",\"dateTime\":\"%s\"}", futureDate.toString());
        mockMvc.perform(post("/events/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().string("Введите уникальное название"));
    }

    @Test
    public void testAddEventPost_BadRequest_PastDate() throws Exception {
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String formattedDate = pastDate.format(formatter);
        String json = String.format(
                "{\"title\":\"Future Event\",\"description\":\"Desc\",\"type\":\"CONFERENCE\",\"date_time\":\"%s\"}",
                formattedDate
        );
        mockMvc.perform(post("/events/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Выберите будущую дату"));
    }

    @Test
    public void testGetEventDetails_Found() throws Exception {
        given(eventsRepository.existsById(1L)).willReturn(true);
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        mockMvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Sample Event"));
    }

    @Test
    public void testGetEventDetails_NotFound() throws Exception {
        given(eventsRepository.existsById(1L)).willReturn(false);
        mockMvc.perform(get("/events/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testEditEventGet_Found() throws Exception {
        given(eventsRepository.existsById(1L)).willReturn(true);
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        mockMvc.perform(get("/events/1/edit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Sample Event"));
    }

    @Test
    public void testEditEventPost_Success() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(eventsRepository.findByTitle("Updated Event")).willReturn(null);
        LocalDateTime futureDate = LocalDateTime.now().plusDays(5);
        String json = String.format("{\"title\":\"Updated Event\",\"description\":\"Updated Desc\",\"type\":\"WORKSHOP\",\"date_time\":\"%s\"}", futureDate.toString());
        mockMvc.perform(post("/events/1/edit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Мероприятие обновлено"));
    }

    @Test
    public void testDeleteEventPost_Success() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(eventRegistrationRepository.findByEvent(sampleEvent)).willReturn(Arrays.asList(sampleRegistration));
        mockMvc.perform(post("/events/1/delete"))
                .andExpect(status().isOk())
                .andExpect(content().string("Мероприятие удалено"));
        Mockito.verify(eventRegistrationRepository).deleteAll(ArgumentMatchers.anyList());
        Mockito.verify(eventsRepository).delete(sampleEvent);
    }

    @Test
    public void testRegisterUserForEvent_Success() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(usersRepository.findById(1L)).willReturn(Optional.of(sampleUser));
        given(eventRegistrationRepository.findByUserAndEvent(sampleUser, sampleEvent)).willReturn(null);
        mockMvc.perform(post("/events/1/register")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь зарегистрирован"));
    }

    @Test
    public void testGetRegistrationDynamics() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        EventRegistration reg1 = new EventRegistration();
        reg1.setRegistrationTime(LocalDateTime.of(2050, 5, 3, 10, 15));
        EventRegistration reg2 = new EventRegistration();
        reg2.setRegistrationTime(LocalDateTime.of(2050, 5, 3, 10, 45));
        given(eventRegistrationRepository.findByEvent(sampleEvent)).willReturn(Arrays.asList(reg1, reg2));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
        String expectedTime = LocalDateTime.of(2050, 5, 3, 10, 15).format(formatter);
        mockMvc.perform(get("/events/1/registration-dynamics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].time").value(expectedTime))
                .andExpect(jsonPath("$[0].count").value(2));
    }

    @Test
    public void testCancelEventRegistration() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(usersRepository.findById(1L)).willReturn(Optional.of(sampleUser));
        given(eventRegistrationRepository.findByUserAndEvent(sampleUser, sampleEvent)).willReturn(sampleRegistration);
        mockMvc.perform(post("/events/1/cancel-registration")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Регистрация пользователя отклонена"));
        Mockito.verify(eventRegistrationRepository).delete(sampleRegistration);
    }

    @Test
    public void testIsUserRegistered_True() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(usersRepository.findById(1L)).willReturn(Optional.of(sampleUser));
        given(eventRegistrationRepository.findByUserAndEvent(sampleUser, sampleEvent)).willReturn(sampleRegistration);
        mockMvc.perform(get("/events/1/isRegistered")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    public void testIsUserRegistered_False() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(usersRepository.findById(1L)).willReturn(Optional.of(sampleUser));
        given(eventRegistrationRepository.findByUserAndEvent(sampleUser, sampleEvent)).willReturn(null);
        mockMvc.perform(get("/events/1/isRegistered")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    public void testViewRegisteredUsers() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(eventRegistrationRepository.findByEvent(sampleEvent)).willReturn(Arrays.asList(sampleRegistration));
        mockMvc.perform(get("/events/1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Sample Event"))
                .andExpect(jsonPath("$.users").isArray());
    }

    @Test
    public void testGenerateAttendanceReport() throws Exception {
        given(eventsRepository.findById(1L)).willReturn(Optional.of(sampleEvent));
        given(eventRegistrationRepository.findByEvent(sampleEvent))
                .willReturn(Arrays.asList(sampleRegistration));
        MvcResult result = mockMvc.perform(get("/events/1/attendance-report"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"AttendanceReport.pdf\""))
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andReturn();
        byte[] contentBytes = result.getResponse().getContentAsByteArray();
        assertTrue(contentBytes.length > 0, "PDF-документ не должен быть пустым");
        String pdfHeader = new String(contentBytes, 0, 4);
        assertEquals("%PDF", pdfHeader, "PDF-документ должен начинаться с '%PDF'");
    }

}
