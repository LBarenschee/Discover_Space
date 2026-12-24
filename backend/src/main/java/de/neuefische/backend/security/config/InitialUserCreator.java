package de.neuefische.backend.security.config;

import de.neuefische.backend.security.model.AppUser;
import de.neuefische.backend.security.repository.AppUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the user from INITIAL_USERNAME and INITIAL_PASSWORD at startup, as there
 * is no registration yet. An existing user is never changed.
 */
@Slf4j
@Component
public class InitialUserCreator implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public InitialUserCreator(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder,
                              @Value("${INITIAL_USERNAME:}") String username,
                              @Value("${INITIAL_PASSWORD:}") String password){
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args){
        if(username.isBlank() || password.isBlank() || appUserRepository.findByUsername(username).isPresent()){
            return;
        }
        appUserRepository.save(AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .build());
        log.info("Initial user created.");
    }
}
