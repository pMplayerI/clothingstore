package com.clothingstore.services.auth;

import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.persistence.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterUserUseCaseTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final RegisterUserUseCase useCase = new RegisterUserUseCase(userRepository, passwordEncoder);

    @Test
    void createsAnInactiveCustomerWithNormalizedEmail() {
        when(passwordEncoder.encode("long-enough")).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        User user = useCase.execute(" Buyer@Example.com ", "long-enough", " Buyer ");

        assertThat(user).isEqualTo(new User(null, "buyer@example.com", "hash", "Buyer", UserRole.USER, "INACTIVE"));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "null, long-enough, Buyer",
            "not-an-email, long-enough, Buyer",
            "a@b.vn, short, Buyer",
            "a@b.vn, null, Buyer",
            "a@b.vn, 0123456789012345678901234567890123456789012345678901234567890123456789012, Buyer",
            "a@b.vn, long-enough, null"
    })
    void rejectsInvalidInput(String email, String password, String fullName) {
        assertThatThrownBy(() -> useCase.execute(email, password, fullName)).isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void rejectsAnEmailAlreadyInUse() {
        when(userRepository.existsByEmail("a@b.vn")).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute("A@b.vn", "long-enough", "Buyer")).hasMessage("Email already exists");
    }
}
