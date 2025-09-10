package com.example.incorpr.controllers;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.incorpr.models.Event;
import com.example.incorpr.models.User;
import com.example.incorpr.repositories.EventsRepository;
import com.example.incorpr.repositories.UsersRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

@WebMvcTest(MainController.class)
@AutoConfigureMockMvc(addFilters = false)
public class MainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventsRepository eventsRepository;

    @MockBean
    private UsersRepository usersRepository;

    @Test
    public void testMainPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Главная страница загружена"));
    }

    @Test
    public void testGetWebinars() throws Exception {
        Event event1 = new Event();
        event1.setId(1L);
        event1.setType("Вебинар");
        Event event2 = new Event();
        event2.setId(2L);
        event2.setType("ВЕБИНАР");
        Event event3 = new Event();
        event3.setId(3L);
        event3.setType("Вебинар");
        Event event4 = new Event();
        event4.setId(4L);
        event4.setType("Хакатон");
        List<Event> events = Arrays.asList(event1, event2, event3, event4);
        Mockito.when(eventsRepository.findAll()).thenReturn(events);
        mockMvc.perform(get("/webinars"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(3)))
                .andExpect(jsonPath("$[0].id", is(3)))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[2].id", is(1)));
    }

    @Test
    public void testGetHackathons() throws Exception {
        Event event1 = new Event();
        event1.setId(10L);
        event1.setType("хакатон");
        Event event2 = new Event();
        event2.setId(20L);
        event2.setType("Хакатон");
        Event event3 = new Event();
        event3.setId(30L);
        event3.setType("Хакатон");
        Event event4 = new Event();
        event4.setId(40L);
        event4.setType("Вебинар");
        List<Event> events = Arrays.asList(event1, event2, event3, event4);
        Mockito.when(eventsRepository.findAll()).thenReturn(events);
        mockMvc.perform(get("/hackathons"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(3)))
                .andExpect(jsonPath("$[0].id", is(30)))
                .andExpect(jsonPath("$[1].id", is(20)))
                .andExpect(jsonPath("$[2].id", is(10)));
    }

    @Test
    public void testGetConferences() throws Exception {
        Event event1 = new Event();
        event1.setId(5L);
        event1.setType("Конференция");
        Event event2 = new Event();
        event2.setId(15L);
        event2.setType("конференция");
        Event event3 = new Event();
        event3.setId(25L);
        event3.setType("Конференция");
        Event event4 = new Event();
        event4.setId(35L);
        event4.setType("Вебинар");
        List<Event> events = Arrays.asList(event1, event2, event3, event4);
        Mockito.when(eventsRepository.findAll()).thenReturn(events);
        mockMvc.perform(get("/conferences"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(3)))
                .andExpect(jsonPath("$[0].id", is(25)))
                .andExpect(jsonPath("$[1].id", is(15)))
                .andExpect(jsonPath("$[2].id", is(5)));
    }

    @Test
    public void testGetStaff() throws Exception {
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("user1");
        user1.setPosition("Position1");
        user1.setAvatarUrl("avatar1.jpg");
        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        user2.setPosition("Position2");
        user2.setAvatarUrl("avatar2.jpg");
        List<User> users = Arrays.asList(user1, user2);
        Mockito.when(usersRepository.findAll()).thenReturn(users);
        mockMvc.perform(get("/staff"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0].id", is(2)))
                .andExpect(jsonPath("$[0].username", is("user2")))
                .andExpect(jsonPath("$[0].position", is("Position2")))
                .andExpect(jsonPath("$[0].avatarUrl", is("avatar2.jpg")))
                .andExpect(jsonPath("$[1].id", is(1)))
                .andExpect(jsonPath("$[1].username", is("user1")))
                .andExpect(jsonPath("$[1].position", is("Position1")))
                .andExpect(jsonPath("$[1].avatarUrl", is("avatar1.jpg")));
    }
}
