package com.poverty.dto;

import lombok.Data;

@Data
public class LoginResultDTO {

    private Long userId;
    private String username;
    private String realName;
    private String role;
    private String token;
}
