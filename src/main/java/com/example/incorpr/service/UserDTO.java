package com.example.incorpr.service;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDTO {

    private Long id;
    private String username;
    private String position;
    private String avatarUrl;

    public UserDTO(Long id, String username, String position, String avatarUrl) {
        this.id = id;
        this.username = username;
        this.position = position;
        this.avatarUrl = avatarUrl;
    }
}
