package com.fragmentsinstants.application;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryRepository;

@Service
@Transactional
public class MoodEntryService {
    private final MoodEntryRepository moodEntryRepository;
    
    public MoodEntryService(MoodEntryRepository moodEntryRepository){
        this.moodEntryRepository = moodEntryRepository;
    }


    public MoodEntryEntity saveToday(int moodScore, int physicalFatigueScore, int mentalFatigueScore){
        if(moodScore <= 0 || moodScore > 7) throw new BusinessRuleException("La valeur attendue est comprise entre 1 et 7");
        if(physicalFatigueScore <= 0 || physicalFatigueScore > 7) throw new BusinessRuleException("La valeur attendue est comprise entre 1 et 7");
        if(mentalFatigueScore <= 0 || mentalFatigueScore > 7) throw new BusinessRuleException("La valeur attendue est comprise entre 1 et 7");
        
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Paris"));
        Optional<MoodEntryEntity> alreadyPresent = moodEntryRepository.findByDate(today);

        if(alreadyPresent.isPresent()) {
            MoodEntryEntity moodEntry = alreadyPresent.orElseThrow();
            moodEntry.setMoodScore(moodScore);
            moodEntry.setMentalFatigueScore(mentalFatigueScore);
            moodEntry.setPhysicalFatigueScore(physicalFatigueScore);
            return moodEntryRepository.save(moodEntry);
        }
            
        MoodEntryEntity moodEntry = new MoodEntryEntity(today, moodScore, physicalFatigueScore, mentalFatigueScore);
        return moodEntryRepository.save(moodEntry);
          
    }

    @Transactional(readOnly = true)
    public Optional<MoodEntryEntity> getToday() {
        return moodEntryRepository.findByDate(LocalDate.now(ZoneId.of("Europe/Paris")));
    }

    @Transactional(readOnly = true)
    public List<MoodEntryEntity> getBetween(LocalDate from, LocalDate to) {
        return moodEntryRepository.findByDateBetweenOrderByDateAsc(from, to);
    }
}
