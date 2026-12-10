package br.com.projects.studyrecord.controller.dto;

import br.com.projects.studyrecord.model.StudySession;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record StudySessionRequest(
        @NotNull
        @PastOrPresent(message = "Não pode ser uma data futura")
        LocalDate date,

        @PositiveOrZero(message = "Os minutos não podem ser negativos")
        @NotNull
        @Max(value = 1440, message = "Não é possível adicionar tempo maior que 24h")
        Integer minutes,

        @Size(max = 500, message = "Limite de 500 caracteres atingido")
        String note){

        public StudySession toEntity(){
            StudySession session = new StudySession();
            session.setDate(date);
            session.setMinutes(minutes);
            session.setNote(note);
            return session;
        }
}
