package br.com.projects.studyrecord.service;

import br.com.projects.studyrecord.controller.dto.StudySessionRequest;
import br.com.projects.studyrecord.controller.dto.StudySessionResponse;
import br.com.projects.studyrecord.exceptions.StudySessionNotFoundException;
import br.com.projects.studyrecord.model.StudySession;
import br.com.projects.studyrecord.repository.StudySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository repository;

    public StudySession create(StudySessionRequest request){
        StudySession session = request.toEntity();
        return repository.save(session);
    }

    public Page<StudySessionResponse> getAll(LocalDate date, Pageable pageable){
        if(date != null){
            return getByDate(date, pageable);
        }
        return repository.findAll(pageable)
                .map(StudySessionResponse::fromEntity);
    }

    private Page<StudySessionResponse> getByDate(LocalDate date, Pageable pageable){
        return repository.findByDate(date, pageable)
                .map(StudySessionResponse::fromEntity);
    }

    public StudySessionResponse getById(UUID id){
        return repository.findById(id)
                .map(StudySessionResponse::fromEntity)
                .orElseThrow(() -> new StudySessionNotFoundException("Sessão de estudos não encontrada."));
    }

    public StudySessionResponse update(UUID id, StudySessionRequest request){
        StudySession session = repository.findById(id)
                .orElseThrow(() -> new StudySessionNotFoundException("Sessão de estudos não encontrada."));
        session.setDate(request.date());
        session.setMinutes(request.minutes());
        session.setNote(request.note());
        StudySession saved = repository.save(session);
        return StudySessionResponse.fromEntity(saved);
    }
}
