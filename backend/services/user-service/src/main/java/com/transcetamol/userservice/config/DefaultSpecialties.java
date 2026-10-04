package com.transcetamol.userservice.config;

import com.transcetamol.userservice.models.Specialty;
import com.transcetamol.userservice.repository.SpecialtyRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DefaultSpecialties implements ApplicationRunner {

    public static final List<String> NAMES = List.of(
            "General Medicine",
            "Cardiology",
            "Dermatology",
            "Endocrinology",
            "Gastroenterology",
            "Gynecology and Obstetrics",
            "Internal Medicine",
            "Nephrology",
            "Neurology",
            "Ophthalmology",
            "Orthopedics",
            "Otolaryngology",
            "Pediatrics",
            "Psychiatry",
            "Pulmonology",
            "Rheumatology",
            "Urology"
    );

    private final SpecialtyRepository repository;

    public DefaultSpecialties(SpecialtyRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (int index = 0; index < NAMES.size(); index++) {
            String name = NAMES.get(index);
            if (!repository.existsByName(name)) {
                repository.save(new Specialty(name, null, index + 1, true));
            }
        }
    }
}
