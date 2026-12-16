package br.com.projects.studyrecord.controller;

import br.com.projects.studyrecord.controller.dto.StudySessionRequest;
import br.com.projects.studyrecord.controller.dto.StudySessionResponse;
import br.com.projects.studyrecord.model.StudySession;
import br.com.projects.studyrecord.service.StudySessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/study-sessions")
@RequiredArgsConstructor
public class StudySessionController {

    private final StudySessionService service;

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid StudySessionRequest request){
        StudySession session = service.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(session.getId())
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping
    public ResponseEntity<PagedModel<StudySessionResponse>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PageableDefault(size = 10, sort = "date", direction = Sort.Direction.DESC) Pageable pageable){
        Page<StudySessionResponse> page = service.getAll(date, pageable);
        return ResponseEntity.ok(new PagedModel<>(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudySessionResponse> getById(@PathVariable UUID id){
        StudySessionResponse session = service.getById(id);
        return ResponseEntity.ok(session);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudySessionResponse> update(@PathVariable UUID id, @RequestBody @Valid StudySessionRequest request){
        StudySessionResponse session = service.update(id, request);
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
