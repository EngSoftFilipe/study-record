package br.com.projects.studyrecord.controller.common;

import br.com.projects.studyrecord.exceptions.StudySessionAlreadyExistsException;
import br.com.projects.studyrecord.exceptions.StudySessionNotFoundException;
import br.com.projects.studyrecord.exceptions.UserAlreadyExistsException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Deve transformar a sessão não encontrada em 404 com a mensagem da exceção")
    void shouldReturnNotFoundWithExceptionMessage() {
        StudySessionNotFoundException exception =
                new StudySessionNotFoundException("Sessão de estudos não encontrada.");

        ResponseEntity<ProblemDetail> response = handler.handleStudySessionNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Sessão de estudos não encontrada.", response.getBody().getDetail());
    }

    @Test
    @DisplayName("Deve transformar a sessão duplicada em 409 com a mensagem da exceção")
    void shouldReturnConflictWithExceptionMessage() {
        StudySessionAlreadyExistsException exception =
                new StudySessionAlreadyExistsException("Já existe uma sessão registrada nesta data.");

        ResponseEntity<ProblemDetail> response = handler.handleStudySessionAlreadyExists(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Já existe uma sessão registrada nesta data.", response.getBody().getDetail());
    }

    @Test
    @DisplayName("Deve transformar o usuário já existente em 409 com a mensagem da exceção")
    void shouldReturnConflictWhenUserAlreadyExists() {
        UserAlreadyExistsException exception =
                new UserAlreadyExistsException("Não foi possível concluir o cadastro com esses dados.");

        ResponseEntity<ProblemDetail> response = handler.handleUserAlreadyExists(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Não foi possível concluir o cadastro com esses dados.", response.getBody().getDetail());
    }
}
