package com.clothingstore.controllers.auth;

import com.clothingstore.dtos.auth.LoginRequest;
import com.clothingstore.dtos.auth.RegisterRequest;
import com.clothingstore.middlewares.security.LoginAttemptLimiter;
import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.services.auth.GetCurrentUserUseCase;
import com.clothingstore.services.auth.RegisterUserUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    private final RegisterUserUseCase registerUser = mock(RegisterUserUseCase.class);
    private final GetCurrentUserUseCase getCurrentUser = mock(GetCurrentUserUseCase.class);
    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final LoginAttemptLimiter loginAttempts = mock(LoginAttemptLimiter.class);
    private final AuthController controller = new AuthController(registerUser, getCurrentUser, authenticationManager, loginAttempts);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registerReturnsBadRequestWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("user@example.com", "secret", "User");
        when(registerUser.execute("user@example.com", "secret", "User"))
                .thenThrow(new IllegalArgumentException("Email already exists"));

        ResponseEntity<?> response = controller.register(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Email already exists");
    }

    @Test
    void loginReturnsForbiddenWhenSpringSecurityReportsDisabledAccount() {
        LoginRequest request = new LoginRequest("USER@EXAMPLE.COM", "secret");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new DisabledException("disabled"));

        ResponseEntity<?> response = controller.login(request, new MockHttpServletRequest(), new MockHttpServletResponse());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isEqualTo("Tài khoản chưa được kích hoạt");
    }

    @Test
    void loginStoresSecurityContextInSessionForActiveUser() {
        LoginRequest request = new LoginRequest("USER@EXAMPLE.COM", "secret");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user@example.com", "secret");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(getCurrentUser.execute("user@example.com")).thenReturn(Optional.of(activeUser()));
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();

        ResponseEntity<?> response = controller.login(request, servletRequest, new MockHttpServletResponse());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(servletRequest.getSession(false)).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(authentication);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void loginReturnsUnauthorizedAndCountsTheFailureOnWrongPassword() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        ResponseEntity<?> response = controller.login(new LoginRequest(" User@Example.com ", "wrong"), new MockHttpServletRequest(), new MockHttpServletResponse());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        verify(loginAttempts).recordFailure("user@example.com", "127.0.0.1");
    }

    @Test
    void loginRefusesBlockedClientBeforeCheckingThePassword() {
        when(loginAttempts.isBlocked("user@example.com", "127.0.0.1")).thenReturn(true);

        ResponseEntity<?> response = controller.login(new LoginRequest("user@example.com", "secret"), new MockHttpServletRequest(), new MockHttpServletResponse());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().getFirst("Retry-After")).isEqualTo("900");
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void loginRejectsMissingFields() {
        ResponseEntity<?> response = controller.login(new LoginRequest(null, null), new MockHttpServletRequest(), new MockHttpServletResponse());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void loginChangesTheSessionIdThatExistedBefore() {
        Authentication authentication = new UsernamePasswordAuthenticationToken("user@example.com", "secret");
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(getCurrentUser.execute("user@example.com")).thenReturn(Optional.of(activeUser()));
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        String before = servletRequest.getSession(true).getId();

        controller.login(new LoginRequest("user@example.com", "secret"), servletRequest, new MockHttpServletResponse());

        assertThat(servletRequest.getSession(false).getId()).isNotEqualTo(before);
    }

    @Test
    void logoutWithoutSessionIsHarmless() {
        assertThat(controller.logout(new MockHttpServletRequest()).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    private User activeUser() {
        return new User(1L, "user@example.com", "hash", "User", UserRole.USER, "ACTIVE");
    }
}
