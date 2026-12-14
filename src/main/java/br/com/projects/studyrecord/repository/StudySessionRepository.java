package br.com.projects.studyrecord.repository;

import br.com.projects.studyrecord.model.StudySession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface StudySessionRepository extends JpaRepository<StudySession,UUID> {
    Page<StudySession> findByDate(LocalDate date, Pageable pageable);
}
