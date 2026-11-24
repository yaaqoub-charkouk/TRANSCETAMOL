package trancetamol.appointment.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trancetamol.appointment.config.AppointmentProperties;
import trancetamol.appointment.entity.AvailabilityExceptions;
import trancetamol.appointment.entity.DoctorSchedulePolicy;
import trancetamol.appointment.entity.Slots;
import trancetamol.appointment.entity.WeeklyAvailability;
import trancetamol.appointment.enums.AvailabilityExceptionType;
import trancetamol.appointment.repositories.AvailabilityExceptionsRepository;
import trancetamol.appointment.repositories.DoctorSchedulePolicyRepository;
import trancetamol.appointment.repositories.SlotsRepository;
import trancetamol.appointment.repositories.WeeklyAvailabilityRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotGenerationService {

    private final DoctorSchedulePolicyRepository policyRepository;
    private final WeeklyAvailabilityRepository weeklyRepository;
    private final AvailabilityExceptionsRepository exceptionRepository;
    private final SlotsRepository slotsRepository;
    private final AppointmentProperties properties;

    private List<TimePeriod> getWorkingPeriods(
            LocalDate date,
            List<WeeklyAvailability> weekly,
            List<AvailabilityExceptions> exceptions
    ) {
        List<TimePeriod> specialHours = exceptions.stream()
                .filter(e -> e.getExceptionDate().equals(date))
                .filter(e -> e.getType() == AvailabilityExceptionType.SPECIAL)
                .map(e -> new TimePeriod(e.getStartTime(), e.getEndTime()))
                .toList();

        if (!specialHours.isEmpty()) {
            return specialHours;
        }

        return weekly.stream()
                .filter(w -> w.getDayOfWeek() == date.getDayOfWeek())
                .map(w -> new TimePeriod(w.getStartTime(), w.getEndTime()))
                .toList();
    }

    private void generateForPeriod(
            UUID doctorId,
            LocalDate date,
            TimePeriod period,
            int durationMinutes,
            ZoneId zone,
            Instant now,
            Set<Instant> existingStarts,
            List<AvailabilityExceptions> exceptions,
            List<Slots> generated
    ) {
        LocalTime start = period.start();

        while (!start.plusMinutes(durationMinutes).isAfter(period.end())) {

            LocalTime end = start.plusMinutes(durationMinutes);

            LocalTime slotStart = start;

            boolean closed = exceptions.stream()
                    .filter(e -> e.getExceptionDate().equals(date))
                    .filter(e -> e.getType() == AvailabilityExceptionType.CLOSED)
                    .anyMatch(e ->
                            slotStart.isBefore(e.getEndTime())
                                    && end.isAfter(e.getStartTime())
                    );

            if (!closed) {
                Instant startsAt = date.atTime(start)
                        .atZone(zone).toInstant();

                Instant endsAt = date.atTime(end)
                        .atZone(zone).toInstant();
                if (startsAt.isAfter(now)
                        && endsAt.isAfter(startsAt)
                        && existingStarts.add(startsAt)) {

                    generated.add(new Slots(
                            doctorId,
                            startsAt,
                            endsAt
                    ));
                }
            }

            start = end;
        }
    }


    @Transactional
    public int generateSlots(UUID doctorId) {

        DoctorSchedulePolicy policy = policyRepository
                .findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Doctor schedule policy not found"
                ));

        List<WeeklyAvailability> weekly =
                weeklyRepository.findByDoctorId(doctorId);

        List<AvailabilityExceptions> exceptions =
                exceptionRepository.findByDoctorId(doctorId);

        ZoneId zone =   ZoneId.of(policy.getTimeZone());
        int duration =  policy.getSlotDurationMinutes();

        if (duration <= 0 || properties.bookingHorizonDays() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid slot duration or booking horizon"
            );
        }

        Instant         now = Instant.now();
        LocalDate       today = LocalDate.now(zone);

        LocalDate       endExclusive =
                today.plusDays(properties.bookingHorizonDays());

        Instant         rangeStart = today.atStartOfDay(zone).toInstant();
        Instant         rangeEnd = endExclusive.atStartOfDay(zone).toInstant();

        Set<Instant>    existingStarts = slotsRepository
                .findByDoctorIdAndStartTimeGreaterThanEqualAndStartTimeLessThan(
                        doctorId, rangeStart, rangeEnd
                )
                .stream()
                .map(Slots::getStartTime)
                .collect(Collectors.toSet());

        List<Slots>     generated = new ArrayList<>();

        for (LocalDate date = today; date.isBefore(endExclusive); date = date.plusDays(1)) {

            List<TimePeriod> periods =
                    getWorkingPeriods(date, weekly, exceptions);

            for (TimePeriod period : periods) {
                generateForPeriod(
                        doctorId,
                        date,
                        period,
                        duration,
                        zone,
                        now,
                        existingStarts,
                        exceptions,
                        generated
                );
            }
        }

        slotsRepository.saveAll(generated);

        return generated.size();
    }



    private record TimePeriod(LocalTime start, LocalTime end) {}
}