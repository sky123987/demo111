package org.example.demo111.Config.JWT;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.example.demo111.Pojo.Login.LoginPojo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Configuration
public class JWTUtil {
    public final static String SECRET_KEY="mySecretKey";
    public final static long EXPIRATION_TIME=864_000_000;

    public static String createToken(LoginPojo loginPojo){
        SecretKey secretKey = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

        Date now =new Date();
        Date expiration=new Date(now.getTime()+EXPIRATION_TIME);
        return Jwts.builder()
                .claim("username", loginPojo.getUsername())
                .setSubject(String.valueOf(loginPojo.getId()))
                .setId(UUID.randomUUID().toString())//jti就是jwt的id强制登出或黑名单仅需对jti操作
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    public static Claims parseToken(String token){
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }
        catch (ExpiredJwtException e) {
            throw new RuntimeException("登录已过期，请重新登录");
        }catch (SignatureException e){
            throw new RuntimeException("非法 Token，拒绝访问");
        }
        catch (Exception e) {
            throw new RuntimeException("Token 解析失败");
        }

    }

}
