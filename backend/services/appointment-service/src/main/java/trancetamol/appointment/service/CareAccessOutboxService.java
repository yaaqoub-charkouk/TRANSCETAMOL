package trancetamol.appointment.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import trancetamol.appointment.entity.Appointments;
import trancetamol.appointment.entity.CareAccessOutbox;
import trancetamol.appointment.repositories.CareAccessOutboxRepository;

@Service
@RequiredArgsConstructor
public class CareAccessOutboxService {

    private final CareAccessOutboxRepository repository;
    private final EntityManager entityManager;

    //ADTODO: Propagation??
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordAccessChange(
            Appointments appointment,
            boolean grantsAccess
    ) {
        entityManager.flush();

        CareAccessOutbox event =
                new CareAccessOutbox(appointment, grantsAccess);

        repository.save(event);
    }
}