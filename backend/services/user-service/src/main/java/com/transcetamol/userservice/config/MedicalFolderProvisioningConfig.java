package com.transcetamol.userservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "medical-folder.provisioning-enabled", havingValue = "true", matchIfMissing = true)
public class MedicalFolderProvisioningConfig {}
