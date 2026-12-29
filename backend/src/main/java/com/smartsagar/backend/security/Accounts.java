package com.smartsagar.backend.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class Accounts {
    private final JdbcClient db;
    private final BCryptPasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final SecureRandom random = new SecureRandom();

    public record Credentials(@Email @NotBlank @Size(max=254) String email,
                              @NotBlank @Size(min=12,max=72) String password) {
        public Credentials {
            if (email != null) email = email.strip().toLowerCase(Locale.ROOT);
            if (password != null && password.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new IllegalArgumentException("Password exceeds 72 bytes");
        }
    }
    public record Refresh(@NotBlank @Size(max=100) String refreshToken) {}
    public record Tokens(String accessToken, String refreshToken, String role, String email) {}
    record User(long id, String email, String passwordHash, String role) {}
    enum Role { FISHERMAN, RESEARCHER, OPERATOR, ADMIN }

    @Bean ApplicationRunner bootstrap(Environment env) {
        return args -> {
            String email = env.getProperty("ADMIN_EMAIL");
            String pass = env.getProperty("ADMIN_PASSWORD");
            if (email != null && !email.isBlank() && pass != null && pass.length() >= 16) {
                db.sql("insert into accounts(email,password_hash,role) values(?,?,'ADMIN') on conflict do nothing")
                        .params(email.strip().toLowerCase(Locale.ROOT), passwords.encode(pass)).update();
            }
        };
    }

    @PostMapping("/auth/register") @Transactional
    public Tokens register(@Valid @RequestBody Credentials input) {
        User user = db.sql("""
                insert into accounts(email,password_hash,role) values(?,?,'FISHERMAN')
                on conflict do nothing returning *
                """).params(input.email(),passwords.encode(input.password())).query(User.class)
                .optional().orElseThrow(() -> new ResponseStatusException(CONFLICT,"Unable to register account."));
        return issue(user, "REGISTER");
    }

    @PostMapping("/auth/login") @Transactional
    public Tokens login(@Valid @RequestBody Credentials input) {
        var user = db.sql("select * from accounts where email=?").param(input.email()).query(User.class)
                .optional().orElseThrow(Accounts::invalid);
        if (!passwords.matches(input.password(),user.passwordHash())) throw invalid();
        return issue(user,"LOGIN");
    }

    @PostMapping("/auth/refresh") @Transactional
    public Tokens refresh(@Valid @RequestBody Refresh input) {
        long id = db.sql("delete from sessions where token_hash=? and expires_at>now() returning account_id")
                .param(digest(input.refreshToken())).query(Long.class).optional().orElseThrow(Accounts::invalid);
        return issue(db.sql("select * from accounts where id=?").param(id).query(User.class).single(),"REFRESH");
    }

    @PostMapping("/auth/logout")
    public void logout(@Valid @RequestBody Refresh input) {
        db.sql("delete from sessions where token_hash=?").param(digest(input.refreshToken())).update();
    }

    @GetMapping("/admin/users")
    public List<Map<String,Object>> users() {
        return db.sql("select id,email,role from accounts order by id desc limit 100").query().listOfRows();
    }

    @PutMapping("/admin/users/{id}/role") @Transactional
    public void changeRole(@PathVariable long id,@RequestParam Role role, Authentication actor) {
        if (id == Long.parseLong(actor.getName())) throw new ResponseStatusException(CONFLICT,"Cannot change your own role.");
        if (db.sql("update accounts set role=? where id=?").params(role.name(),id).update()==0)
            throw new ResponseStatusException(NOT_FOUND,"Unknown user.");
        db.sql("delete from sessions where account_id=?").param(id).update();
        db.sql("insert into audit_log(actor,event) values(?,?)")
                .params(Long.parseLong(actor.getName()),"ROLE "+id+" "+role).update();
    }

    private Tokens issue(User user,String action) {
        var now = Instant.now();
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(random.generateSeed(32));
        String hash = digest(refresh);
        db.sql("insert into sessions values(?,?,now()+interval '7 days')").params(hash,user.id()).update();
        db.sql("insert into audit_log(actor,event) values(?,?)").params(user.id(),action).update();
        var claims = JwtClaimsSet.builder().issuer("smart-sagar").subject(Long.toString(user.id()))
                .issuedAt(now).expiresAt(now.plusSeconds(600)).claim("role",user.role()).id(hash).build();
        String access = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims))
                .getTokenValue();
        return new Tokens(access,refresh,user.role(),user.email());
    }

    private static String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(UNAUTHORIZED,"Invalid credentials or expired session.");
    }
}
