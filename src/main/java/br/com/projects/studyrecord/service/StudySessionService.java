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

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository repository;

    public StudySession create(StudySessionRequest request){
        StudySession session = request.toEntity();
        return repository.save(session);
    }

    public Page<StudySessionResponse> getAll(Pageable pageable){
        return repository.findAll(pageable)
                .map(StudySessionResponse::fromEntity);
    }

    public StudySessionResponse getById(UUID id){
        return repository.findById(id)
                .map(StudySessionResponse::fromEntity)
                .orElseThrow(() -> new StudySessionNotFoundException("Sessão de estudos não encontrada."));
    }
}
