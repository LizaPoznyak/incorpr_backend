package com.example.incorpr.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;
import javax.persistence.PrePersist;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
public class EventRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    User user;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    // Новое поле для хранения времени регистрации
    @Column(name = "registration_time")
    private LocalDateTime registrationTime;

    // Конструктор, в котором время регистрации задается автоматически
    public EventRegistration(User user, Event event) {
        this.user = user;
        this.event = event;
        this.registrationTime = LocalDateTime.now();
    }

    // Или можно использовать метод жизненного цикла для автоматической установки
    @PrePersist
    protected void onCreate() {
        if (registrationTime == null) {
            registrationTime = LocalDateTime.now();
        }
    }
}
