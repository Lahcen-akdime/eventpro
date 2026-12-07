package com.eventPro.api.Entity.jwt;

import com.eventPro.api.Entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id ;

    @Column(nullable = false,unique = true)
    private String token ;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    private User user ;

    @Column(nullable = false)
    private Instant expiredAt ;

    @Column(nullable = false)
    private Boolean revoked ;

    @Column(nullable = false)
    private Instant createdAt ;


}
