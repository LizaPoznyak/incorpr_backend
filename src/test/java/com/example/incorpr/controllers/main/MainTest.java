package com.example.incorpr.controllers.main;

import com.example.incorpr.models.User;
import com.example.incorpr.models.enums.Role;
import com.example.incorpr.repositories.EventsRepository;
import com.example.incorpr.repositories.UsersRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class MainTest {

    @InjectMocks
    private Main main;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private EventsRepository eventsRepository;

    @Mock
    private Model model;

    @Test
    public void testGetUser_authenticated() {
        String username = "testuser";
        User user = new User();
        user.setId(123L);
        user.setUsername(username);
        user.setRole(Role.valueOf("USER"));
        given(usersRepository.findByUsername(username)).willReturn(user);
        UserDetails userDetails = new UserDetails() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return AuthorityUtils.createAuthorityList("USER");
            }
            @Override
            public String getPassword() {
                return "password";
            }
            @Override
            public String getUsername() {
                return username;
            }
            @Override
            public boolean isAccountNonExpired() {
                return true;
            }
            @Override
            public boolean isAccountNonLocked() {
                return true;
            }
            @Override
            public boolean isCredentialsNonExpired() {
                return true;
            }
            @Override
            public boolean isEnabled() {
                return true;
            }
        };
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, "password", userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        User result = main.getUser();
        assertNotNull(result, "Пользователь должен быть получен");
        assertEquals(username, result.getUsername());
    }

    @Test
    public void testGetUser_anonymous() {
        AnonymousAuthenticationToken anonymous =
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        AuthorityUtils.createAuthorityList("ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        assertNull(main.getUser(), "Для анонимного пользователя getUser() должен вернуть null");
    }

    @Test
    public void testGetRole_authenticated() {
        String username = "adminUser";
        User user = new User();
        user.setId(456L);
        user.setUsername(username);
        user.setRole(Role.valueOf("ADMIN"));
        given(usersRepository.findByUsername(username)).willReturn(user);
        UserDetails userDetails = new UserDetails() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return AuthorityUtils.createAuthorityList("ADMIN");
            }
            @Override
            public String getPassword() {
                return "password";
            }
            @Override
            public String getUsername() {
                return username;
            }
            @Override
            public boolean isAccountNonExpired() {
                return true;
            }
            @Override
            public boolean isAccountNonLocked() {
                return true;
            }
            @Override
            public boolean isCredentialsNonExpired() {
                return true;
            }
            @Override
            public boolean isEnabled() {
                return true;
            }
        };
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, "password", userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        String role = main.getRole();
        assertEquals("ADMIN", role, "Роль должна быть 'ADMIN'");
    }

    @Test
    public void testGetRole_anonymous() {
        AnonymousAuthenticationToken anonymous =
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        AuthorityUtils.createAuthorityList("ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        String role = main.getRole();
        assertEquals("NOT", role, "Роль для анонимного пользователя должна быть 'NOT'");
    }

    @Test
    public void testGetUserId_authenticated() {
        String username = "myuser";
        User user = new User();
        user.setId(789L);
        user.setUsername(username);
        given(usersRepository.findByUsername(username)).willReturn(user);
        UserDetails userDetails = new UserDetails() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return AuthorityUtils.createAuthorityList("USER");
            }

            @Override
            public String getPassword() {
                return "password";
            }

            @Override
            public String getUsername() {
                return username;
            }

            @Override
            public boolean isAccountNonExpired() {
                return true;
            }

            @Override
            public boolean isAccountNonLocked() {
                return true;
            }

            @Override
            public boolean isCredentialsNonExpired() {
                return true;
            }

            @Override
            public boolean isEnabled() {
                return true;
            }
        };
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, "password", userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        String userId = main.getUserId();
        assertEquals("789", userId, "Идентификатор пользователя должен соответствовать значению 789");
    }

    @Test
    public void testGetUserId_anonymous() {
        AnonymousAuthenticationToken anonymous =
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        AuthorityUtils.createAuthorityList("ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        String userId = main.getUserId();
        assertEquals("NOT", userId, "Для анонимного пользователя идентификатор должен быть 'NOT'");
    }

    @Test
    public void testAddAttributes_authenticated() {
        String username = "testuser";
        User user = new User();
        user.setId(101L);
        user.setUsername(username);
        user.setRole(Role.valueOf("USER"));
        given(usersRepository.findByUsername(username)).willReturn(user);
        UserDetails userDetails = new UserDetails() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return AuthorityUtils.createAuthorityList("USER");
            }
            @Override
            public String getPassword() {
                return "password";
            }
            @Override
            public String getUsername() {
                return username;
            }
            @Override
            public boolean isAccountNonExpired() {
                return true;
            }
            @Override
            public boolean isAccountNonLocked() {
                return true;
            }
            @Override
            public boolean isCredentialsNonExpired() {
                return true;
            }
            @Override
            public boolean isEnabled() {
                return true;
            }
        };
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userDetails, "password", userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        main.AddAttributes(model);
        assertNotNull(main.getUser(), "Пользователь не должен быть null");
        assertEquals("USER", main.getRole(), "Роль должна быть 'USER'");
        verify(model).addAttribute("role", main.getRole());
        verify(model).addAttribute("user", main.getUser());
    }

    @Test
    public void testAddAttributes_anonymous() {
        AnonymousAuthenticationToken anonymous =
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        AuthorityUtils.createAuthorityList("ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        main.AddAttributes(model);
        verify(model).addAttribute("role", "NOT");
        verify(model).addAttribute("user", null);
    }


    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }
    @AfterEach
    public void cleanUp() {
        SecurityContextHolder.clearContext();
    }
}
