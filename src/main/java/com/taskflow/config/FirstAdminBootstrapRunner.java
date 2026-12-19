package com.taskflow.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        prefix = "taskflow.bootstrap-admin",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class FirstAdminBootstrapRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(FirstAdminBootstrapRunner.class);

    private final FirstAdminBootstrapService bootstrapService;
    private final String email;
    private final String password;
    private final String displayName;

    public FirstAdminBootstrapRunner(
            FirstAdminBootstrapService bootstrapService,
            @Value("${TASKFLOW_BOOTSTRAP_ADMIN_EMAIL:}") String email,
            @Value("${TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD:}") String password,
            @Value("${TASKFLOW_BOOTSTRAP_ADMIN_DISPLAY_NAME:TaskFlow Administrator}") String displayName
    ) {
        this.bootstrapService = bootstrapService;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (bootstrapService.createFirstAdmin(email, password, displayName)) {
            LOGGER.info("Created the initial SYSTEM_ADMIN from bootstrap environment variables.");
        }
    }
}
