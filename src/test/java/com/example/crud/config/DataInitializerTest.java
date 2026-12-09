
package com.example.crud.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.Mockito;

import static org.mockito.Mockito.mock;
import com.example.crud.repository.SysUserRepository;
import com.example.crud.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DataInitializerTest {

    private DataInitializer createInitializer(
            String userAPassword,
            String userBPassword,
            String adminPassword) {

        DataInitializer initializer = new DataInitializer(
                mock(SysUserRepository.class),
                mock(UserRepository.class),
                mock(PasswordEncoder.class)
        );

        ReflectionTestUtils.setField(
                initializer, "userAPassword", userAPassword);
        ReflectionTestUtils.setField(
                initializer, "userBPassword", userBPassword);
        ReflectionTestUtils.setField(
                initializer, "adminPassword", adminPassword);

        return initializer;
    }

    @Test
    void validPasswords_shouldPassValidation() {
        DataInitializer initializer = createInitializer(
                "UserA123456!",
                "UserB123456!",
                "Admin123456!"
        );

        assertDoesNotThrow(
                () -> ReflectionTestUtils.invokeMethod(
                        initializer, "validateSeedPasswords")
        );
    }

    @Test
    void shortUserAPassword_shouldFailValidation() {
        DataInitializer initializer = createInitializer(
                "short",
                "UserB123456!",
                "Admin123456!"
        );

        assertThrows(
                IllegalStateException.class,
                () -> ReflectionTestUtils.invokeMethod(
                        initializer, "validateSeedPasswords")
        );
    }

    @Test
    void blankUserBPassword_shouldFailValidation() {
        DataInitializer initializer = createInitializer(
                "UserA123456!",
                "",
                "Admin123456!"
        );

        assertThrows(
                IllegalStateException.class,
                () -> ReflectionTestUtils.invokeMethod(
                        initializer, "validateSeedPasswords")
        );
    }

    @Test
    void shortAdminPassword_shouldFailValidation() {
        DataInitializer initializer = createInitializer(
                "UserA123456!",
                "UserB123456!",
                "short"
        );

        assertThrows(
                IllegalStateException.class,
                () -> ReflectionTestUtils.invokeMethod(
                        initializer, "validateSeedPasswords")
        );
    }
}
