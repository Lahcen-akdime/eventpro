package com.eventPro.api.Config.security.jwt;

import com.eventPro.api.Entity.User;
import com.eventPro.api.Entity.jwt.RefreshToken;
import com.eventPro.api.Exception.InvalidCredantialsException;
import com.eventPro.api.Repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository ;
    private final JwtProperties jwtProperties ;
    private final SecureRandom secureRandom = new SecureRandom() ;

    public String create(User user){
        byte[] bytes = new byte[32] ; // pour 256 bits
        secureRandom.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes) ;
        Instant now = Instant.now() ;
        RefreshToken refreshToken = RefreshToken.builder().token(hash(raw))
                                                .user(user).createdAt(now)
                                                .expiredAt(now.plusMillis(jwtProperties.refreshExpirationMs()))
                                                //.revoked(false)
                                                .build() ;
        refreshTokenRepository.save(refreshToken) ;
        return raw ;
    }

    private String hash(String raw){
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8))) ;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e) ;
        }
    }

    public RefreshToken consume(String raw){
        RefreshToken reTo = refreshTokenRepository.findByToken(hash(raw))
                                                    .orElseThrow(()->new InvalidCredantialsException("le token n'existe pas")) ;

        if(reTo.getRevoked().equals(true) || reTo.getExpiredAt().isBefore(Instant.now())){
            throw new InvalidCredantialsException("le token est invalide") ;
        }
        reTo.setRevoked(true);
        return reTo ;
    }

    public void revoke(String raw){
        refreshTokenRepository.findByToken(hash(raw)).ifPresent(reTo->reTo.setRevoked(true));
    }

}
