package de.neuefische.backend.security.config;

import de.neuefische.backend.security.model.AppUser;
import de.neuefische.backend.security.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InitialUserCreatorTest {

    private final AppUserRepository repository = mock(AppUserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    @Test
    void createsUserWithHashedPassword() {
        when(repository.findByUsername("astro")).thenReturn(Optional.empty());
        when(encoder.encode("plain")).thenReturn("hash");

        new InitialUserCreator(repository, encoder, "astro", "plain").run(null);

        verify(repository).save(AppUser.builder().username("astro").password("hash").build());
    }

    @Test
    void keepsExistingUser() {
        when(repository.findByUsername("astro")).thenReturn(Optional.of(new AppUser()));

        new InitialUserCreator(repository, encoder, "astro", "plain").run(null);

        verify(repository, never()).save(any());
    }

    @Test
    void doesNothingWithoutSettings() {
        new InitialUserCreator(repository, encoder, "", "").run(null);

        verifyNoInteractions(repository);
    }
}
