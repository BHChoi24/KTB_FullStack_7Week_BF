package kr.adapterz.Artifact.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** JWT를 생성하고, 서명과 만료 시간을 검증하는 클래스입니다. */
@Component
public class JwtTokenProvider {
    //비밀키, 만료시간 설정
    private final SecretKey secretKey;
    private final long expirationMillis;


    // 비밀키, 만료시간 있는 곳 application.properties
    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-millis}") long expirationMillis
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    /** 로그인에 성공한 사용자 ID를 subject로 넣어 토큰을 발급 */
    public String createToken(Long userId) {
        // 현재 시간
        Date now = new Date();
        // 현재시간 + 발급 시간
        Date expiration = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    /** 서명과 만료 시간이 정상인 토큰에서 사용자 ID를 꺼내기 */
    // 토큰을 해석해서 Payload를 꺼내는 과정 자체에서 검증이 함께 진행 -> 다르면 에외나옴
    public Long getUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return Long.valueOf(claims.getSubject());
    }
}
