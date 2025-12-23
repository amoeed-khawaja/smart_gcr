package com.smartgrc.backend.app.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserDto {
    private String username;
    private String email;
    private Set<String> roles;
}
