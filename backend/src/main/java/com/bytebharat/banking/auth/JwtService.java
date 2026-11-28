package com.bytebharat.banking.auth;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.List;
@Service
public class JwtService {
 public static final String ISSUER="bytebharat-banking";
 public static final String AUDIENCE="bytebharat-banking-api";
 private final JwtEncoder encoder; public static final long TOKEN_TTL_SECONDS=1800;
 public JwtService(JwtEncoder encoder){this.encoder=encoder;}
 public AuthModels.LoginResponse issue(DigitalUser user){Instant now=Instant.now();String token=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),JwtClaimsSet.builder().issuer(ISSUER).audience(List.of(AUDIENCE)).subject(user.getUserId()).issuedAt(now).expiresAt(now.plusSeconds(TOKEN_TTL_SECONDS)).claim("name",user.getName()).build())).getTokenValue();return new AuthModels.LoginResponse(token,"Bearer",TOKEN_TTL_SECONDS,user.toUserDetails());}
}
