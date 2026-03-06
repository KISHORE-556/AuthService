package dev.kishore.authservice.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
public class RefreshToken extends BaseModel {

    @Column(nullable = false, unique = true)
    private String token;

    @OneToOne(optional = false)
    private User user;

    @Column(nullable = false)
    private Instant expiryDate;
}
