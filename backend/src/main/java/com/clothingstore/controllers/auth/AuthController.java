package com.clothingstore.controllers.auth;


import com.clothingstore.dtos.auth.AuthResponse;
import com.clothingstore.dtos.auth.LoginRequest;
import com.clothingstore.dtos.auth.RegisterRequest;
import com.clothingstore.services.auth.GetCurrentUserUseCase;
import com.clothingstore.services.auth.RegisterUserUseCase;
import com.clothingstore.middlewares.security.LoginAttemptLimiter;
import com.clothingstore.models.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final RegisterUserUseCase registerUser;
    private final GetCurrentUserUseCase getCurrentUser;
    private final AuthenticationManager authenticationManager;
    private final LoginAttemptLimiter loginAttempts;

    public AuthController(
            RegisterUserUseCase registerUser,
            GetCurrentUserUseCase getCurrentUser,
            AuthenticationManager authenticationManager,
            LoginAttemptLimiter loginAttempts
    ) {
        this.registerUser = registerUser;
        this.getCurrentUser = getCurrentUser;
        this.authenticationManager = authenticationManager;
        this.loginAttempts = loginAttempts;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = registerUser.execute(request.email(), request.password(), request.fullName());
            return ResponseEntity.ok(AuthResponse.from(user));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest servletRequest, HttpServletResponse response) {
        if (request.email() == null || request.password() == null) {
            return ResponseEntity.badRequest().body("Thiếu email hoặc mật khẩu");
        }
        String email = request.email().trim().toLowerCase();
        String address = servletRequest.getRemoteAddr();
        if (loginAttempts.isBlocked(email, address)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(LoginAttemptLimiter.WINDOW.toSeconds()))
                    .body("Đăng nhập sai quá nhiều lần, vui lòng thử lại sau");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password())
            );
        } catch (DisabledException exception) {
            return ResponseEntity.status(403).body("Tài khoản chưa được kích hoạt");
        } catch (AuthenticationException exception) {
            loginAttempts.recordFailure(email, address);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email hoặc mật khẩu không đúng");
        }
        loginAttempts.recordSuccess(email, address);

        User user = getCurrentUser.execute(authentication.getName()).orElseThrow();
        if (!ACTIVE_STATUS.equals(user.status())) {
            SecurityContextHolder.clearContext();
            return ResponseEntity.status(403).body("Tài khoản chưa được kích hoạt");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        if (servletRequest.getSession(false) != null) {
            servletRequest.changeSessionId();
        }
        servletRequest.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return ResponseEntity.ok(AuthResponse.from(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(Authentication authentication) {
        return getCurrentUser.execute(authentication.getName())
                .map(AuthResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
