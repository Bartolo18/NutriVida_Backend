package cl.nutrivida.security;

import cl.nutrivida.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final String issuer;
    private final long accessMinutes;

    public TokenService(JwtEncoder encoder,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.access-minutes}") long accessMinutes) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.accessMinutes = accessMinutes;
    }

    // Genera el token de acceso (JWT) con el usuario y su rol
    public String generarAccessToken(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(accessMinutes, ChronoUnit.MINUTES))
                .subject(usuario.getUsername())
                .claim("revision", usuario.getRevision())
                .claim("roles", List.of(usuario.getRol().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build(); // debe coincidir con la clave HMAC
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
