package com.qadam.config;

import com.qadam.engine.Model.EducationLevel;
import com.qadam.entity.Role;
import com.qadam.entity.User;
import com.qadam.repository.UserRepository;
import com.qadam.security.PasswordPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first administrator at startup, but ONLY when QADAM_ADMIN_EMAIL and QADAM_ADMIN_PASSWORD are set
 * and no administrator exists yet. There is no built-in default password.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AppProperties props;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder, AppProperties props) {
        this.users = users;
        this.encoder = encoder;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        String email = props.admin().email();
        String password = props.admin().password();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            log.info("No admin configured (set QADAM_ADMIN_EMAIL and QADAM_ADMIN_PASSWORD to create one).");
            return;
        }
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        if (PasswordPolicy.problem(password) != null) {
            log.warn("QADAM_ADMIN_PASSWORD is too weak (8-72 characters, upper+lower case and a digit): admin NOT created.");
            return;
        }
        if (users.existsByEmailIgnoreCase(email)) {
            log.warn("The admin e-mail is already registered as a normal user: admin NOT created.");
            return;
        }
        User admin = new User("Admin", "QADAM", email.trim().toLowerCase(), encoder.encode(password), EducationLevel.WORKING);
        admin.setRole(Role.ADMIN);
        users.save(admin);
        log.info("Administrator account created.");
    }
}
