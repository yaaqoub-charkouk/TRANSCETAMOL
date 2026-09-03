package com.transcetamol.doctorverificationservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.rules")
public class VerificationRulesProperties {

    private String declarationVersion = "1";
    private int maxDocumentsPerApplication = 20;
    private int maxSubmittedDocuments = 20;
    private List<String> allowedEvidenceMimeTypes = new ArrayList<>();
    private List<String> allowedEvidenceFileCategories = new ArrayList<>();
}