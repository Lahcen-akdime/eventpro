package com.eventPro.api.Config.security.jwt;

import com.eventPro.api.Config.security.AuthenticatedUser;
import com.eventPro.api.Entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key ;
    private final long accessExpirationMs ;

    public JwtService(JwtProperties props){
        byte[] bytes = Decoders.BASE64.decode(props.secret()) ;
        if (bytes.length < 32){
            throw new IllegalStateException("le longeur doit étre au minimum 32 pour que le hash hmacSha fonctionne");
        }
        this.key = Keys.hmacShaKeyFor(bytes) ;
        this.accessExpirationMs = props.accessExpirationMs() ;
    }

    public String generateAccessToken(AuthenticatedUser user){
        Date now = new Date() ;
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email",user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime()+accessExpirationMs))
                .signWith(key,Jwts.SIG.HS256)
                .compact() ;
    }

    public Claims parse(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload() ;
    }
}


