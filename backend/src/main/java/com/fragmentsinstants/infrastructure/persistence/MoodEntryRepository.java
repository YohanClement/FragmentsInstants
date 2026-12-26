package com.fragmentsinstants.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MoodEntryRepository extends JpaRepository<MoodEntryEntity, Long> {
    Optional<MoodEntryEntity> findByDate(LocalDate date);

    List<MoodEntryEntity> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);
}
