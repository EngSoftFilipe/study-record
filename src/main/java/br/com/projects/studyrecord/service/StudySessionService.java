package br.com.projects.studyrecord.service;

import br.com.projects.studyrecord.controller.dto.StudySessionRequest;
import br.com.projects.studyrecord.controller.dto.StudySessionResponse;
import br.com.projects.studyrecord.exceptions.StudySessionAlreadyExistsException;
import br.com.projects.studyrecord.exceptions.StudySessionNotFoundException;
import br.com.projects.studyrecord.model.StudySession;
import br.com.projects.studyrecord.repository.StudySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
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
        return saveOrThrowIfDuplicate(session);
    }

    public Page<StudySessionResponse> getAll(LocalDate date, Pageable pageable){
        if(date != null){
            return getByDate(date, pageable);
        }
        return repository.findAll(pageable)
                .map(StudySessionResponse::fromEntity);
    }

    public StudySessionResponse getById(UUID id){
        return StudySessionResponse.fromEntity(findSessionOrThrow(id));
    }

    public StudySessionResponse update(UUID id, StudySessionRequest request){
        StudySession session = findSessionOrThrow(id);
        session.setDate(request.date());
        session.setMinutes(request.minutes());
        session.setNote(request.note());
        return StudySessionResponse.fromEntity(saveOrThrowIfDuplicate(session));
    }

    public void delete(UUID id){
        repository.delete(findSessionOrThrow(id));
    }

    private Page<StudySessionResponse> getByDate(LocalDate date, Pageable pageable){
        return repository.findByDate(date, pageable)
                .map(StudySessionResponse::fromEntity);
    }

    private StudySession findSessionOrThrow(UUID id){
        return repository.findById(id)
                .orElseThrow(() -> new StudySessionNotFoundException("Sessão de estudos não encontrada."));
    }

    private StudySession saveOrThrowIfDuplicate(StudySession session){
        try {
            return repository.save(session);
        } catch (DataIntegrityViolationException e) {
            throw new StudySessionAlreadyExistsException("Já existe uma sessão registrada nesta data.");
        }
    }
}
