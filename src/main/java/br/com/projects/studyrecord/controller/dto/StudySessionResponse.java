package br.com.projects.studyrecord.controller.dto;

import br.com.projects.studyrecord.model.StudySession;

import java.time.LocalDate;
import java.util.UUID;

public record StudySessionResponse(
        UUID id,
        LocalDate date,
        Integer minutes,
        String note){

    public static StudySessionResponse fromEntity(StudySession session){
        return new StudySessionResponse(
            session.getId(),
            session.getDate(),
            session.getMinutes(),
            session.getNote()
        );
    }
}
