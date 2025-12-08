package com.agriconnect.dto;

import com.agriconnect.entity.UserType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String phoneNumber;
    private String email;
    private String firstName;
    private String lastName;
    private UserType userType;
    private String location;
    private String bio;
    private Boolean active;
    private Boolean verified;
    private LocalDateTime createdAt;
    private String profileImageUrl;
}
