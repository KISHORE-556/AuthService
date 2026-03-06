package dev.kishore.authservice.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OAuthLoginRequestDto {
    private String idToken;
}
