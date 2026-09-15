package com.andreemeilioc.eunoia_e_comm.core.utils;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Role;
import com.andreemeilioc.eunoia_e_comm.accounts.models.enums.RoleNameEnum;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.JwtTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.*;

@Component
public class JwtUtils {
    @Value("${spring.app.jwtKeys}")
    private String jwtKeys;
    @Value("${spring.app.jwtExpirationTime}")
    private Long jwtExpirationTime;

    public String getTokenFromCookies(HttpServletRequest request) throws JwtTokenException {
        Cookie cookie = WebUtils.getCookie(request, "token");

        if (cookie != null && !cookie.getValue().isEmpty()){
            return cookie.getValue();
        }

        return null;
    }

    public String generateTokenForAuth(String accountId, String username, Set<? extends GrantedAuthority> roles){
        String role = new ObjectMapper().writeValueAsString(roles.stream().map(GrantedAuthority::getAuthority).toList());

        return Jwts.builder()
                .subject(username)
                .claim("roles", role)
                .claim("accountId", accountId)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + jwtExpirationTime))
                .signWith(generateKey())
                .compact();
    }

    public String generateTokenForData(String subject, Map<String, String> dataToClaim){
        return Jwts.builder()
                .subject(subject)
                .claims(dataToClaim)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + jwtExpirationTime))
                .signWith(generateKey())
                .compact();
    }

    public Account validateAndGetAccountForAuth(String token) {
        try {
            final Claims claim = Jwts.parser()
                    .verifyWith((SecretKey) generateKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String accountId = claim.get("accountId", String.class);
            String roles = claim.get("roles", String.class);
            List<String> roleList = new ObjectMapper().readValue(roles, List.class);
            System.out.println(roleList);

            List<Role> rolesEnum = roleList.stream().map(role -> new Role(RoleNameEnum.valueOf(role))).toList();
            System.out.println(rolesEnum);


            return new Account(accountId, claim.getSubject(), new HashSet<>(rolesEnum));
        } catch (IllegalArgumentException exception){
            throw new JwtTokenException("Token is null or empty");
        } catch (UnsupportedJwtException exception){
            throw new JwtTokenException("Token is not a valid Signed Claims JWT");
        } catch (JwtException exception) {
            throw new JwtTokenException("Token cannot be parsed or validated");
        } catch (Exception exception){
            throw new JwtTokenException("Token validation has failed " + exception.getMessage());
        }
    }

    public Claims validateAndGetData(String token) {
        try {

            return Jwts.parser()
                    .verifyWith((SecretKey) generateKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (IllegalArgumentException exception){
            throw new JwtTokenException("Token is null or empty");
        } catch (UnsupportedJwtException exception){
            throw new JwtTokenException("Token is not a valid Signed Claims JWT");
        } catch (JwtException exception) {
            throw new JwtTokenException("Token cannot be parsed or validated");
        } catch (Exception exception){
            throw new JwtTokenException("Token validation has failed " + exception.getMessage());
        }
    }

    private Key generateKey(){
        return Keys.hmacShaKeyFor(jwtKeys.getBytes());
    }
}
