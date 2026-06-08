package ra.edu.IT211_Session20_Bai2.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessValidity;
    private final long refreshValidity;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access-token-validity}") long accessValidity,
                      @Value("${jwt.refresh-token-validity}") long refreshValidity) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessValidity = accessValidity;
        this.refreshValidity = refreshValidity;
    }

    public String generateAccessToken(String username, Long accountId, List<String> roles) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("accountId", accountId)
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + accessValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(String username, Long accountId) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("accountId", accountId)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + refreshValidity))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public Long extractAccountId(String token) {
        Object accountId = parseClaims(token).get("accountId");
        return accountId instanceof Integer integer ? integer.longValue() : Long.valueOf(accountId.toString());
    }

    public List<String> extractRoles(String token) {
        return parseClaims(token).get("roles", List.class);
    }
}
