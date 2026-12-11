package br.com.projects.studyrecord.controller.dto;

import br.com.projects.studyrecord.model.StudySession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StudySessionRequestTest {

    @Test
    @DisplayName("Deve converter o request em entidade sem preencher o id")
    void shouldConvertRequestToEntity() {
        StudySessionRequest request = new StudySessionRequest(
                LocalDate.of(2026, 12, 9), 120, "Controller do cadastro");

        StudySession session = request.toEntity();

        assertEquals(LocalDate.of(2026, 12, 9), session.getDate());
        assertEquals(120, session.getMinutes());
        assertEquals("Controller do cadastro", session.getNote());
        assertNull(session.getId());
    }
}
