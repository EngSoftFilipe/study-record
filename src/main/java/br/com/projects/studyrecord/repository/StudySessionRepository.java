package br.com.projects.studyrecord.repository;

import br.com.projects.studyrecord.model.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StudySessionRepository extends JpaRepository<StudySession,UUID> {
}
