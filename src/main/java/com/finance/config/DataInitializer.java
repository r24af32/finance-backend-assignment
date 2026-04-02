package com.finance.config;

import com.finance.entity.Role;
import com.finance.repository.RoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeRoles();
    }

    private void initializeRoles() {
        try {
            // Check and create VIEWER role
            if (roleRepository.findByName(Role.RoleType.VIEWER).isEmpty()) {
                Role viewerRole = Role.builder()
                        .name(Role.RoleType.VIEWER)
                        .description(Role.RoleType.VIEWER.getDescription())
                        .build();
                roleRepository.save(viewerRole);
                log.info("VIEWER role created");
            }

            // Check and create ANALYST role
            if (roleRepository.findByName(Role.RoleType.ANALYST).isEmpty()) {
                Role analystRole = Role.builder()
                        .name(Role.RoleType.ANALYST)
                        .description(Role.RoleType.ANALYST.getDescription())
                        .build();
                roleRepository.save(analystRole);
                log.info("ANALYST role created");
            }

            // Check and create ADMIN role
            if (roleRepository.findByName(Role.RoleType.ADMIN).isEmpty()) {
                Role adminRole = Role.builder()
                        .name(Role.RoleType.ADMIN)
                        .description(Role.RoleType.ADMIN.getDescription())
                        .build();
                roleRepository.save(adminRole);
                log.info("ADMIN role created");
            }

            log.info("Roles initialization completed successfully");
        } catch (Exception ex) {
            log.error("Error initializing roles: ", ex);
        }
    }
}
