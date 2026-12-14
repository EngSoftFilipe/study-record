package br.com.projects.studyrecord.controller;

import br.com.projects.studyrecord.controller.dto.StudySessionRequest;
import br.com.projects.studyrecord.controller.dto.StudySessionResponse;
import br.com.projects.studyrecord.exceptions.StudySessionNotFoundException;
import br.com.projects.studyrecord.model.StudySession;
import br.com.projects.studyrecord.service.StudySessionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudySessionControllerTest {

    private static final UUID ID = UUID.fromString("a08ce84e-0361-4df2-8d28-f24242d75826");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);
    private static final StudySessionResponse RESPONSE =
            new StudySessionResponse(ID, DATE, 120, "Controller do cadastro");

    // Service falso: herda do service de verdade e sobrescreve os métodos.
    // Não usa banco: devolve sempre valores fixos e guarda a data que recebeu.
    static class FakeStudySessionService extends StudySessionService {

        LocalDate receivedDate;

        FakeStudySessionService() {
            super(null);
        }

        @Override
        public StudySession create(StudySessionRequest request) {
            StudySession session = request.toEntity();
            session.setId(ID);
            return session;
        }

        @Override
        public Page<StudySessionResponse> getAll(LocalDate date, Pageable pageable) {
            this.receivedDate = date;
            return new PageImpl<>(List.of(RESPONSE), pageable, 1);
        }

        @Override
        public StudySessionResponse getById(UUID id) {
            if (id.equals(ID)) {
                return RESPONSE;
            }
            throw new StudySessionNotFoundException("Sessão de estudos não encontrada.");
        }
    }

    private final FakeStudySessionService service = new FakeStudySessionService();
    private final StudySessionController controller = new StudySessionController(service);

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("POST: Deve retornar 201 com o Location apontando para a sessão criada")
    void shouldReturnCreatedWithLocation() {
        // O ServletUriComponentsBuilder precisa de uma requisicao atual.
        // Sem o Spring rodando, criamos uma requisicao falsa para o POST.
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/study-sessions");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        StudySessionRequest body = new StudySessionRequest(DATE, 120, "Controller do cadastro");

        ResponseEntity<Void> response = controller.create(body);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("http://localhost/study-sessions/" + ID, response.getHeaders().getLocation().toString());
        assertNull(response.getBody());
    }

    @Test
    @DisplayName("GET: Deve retornar 200 com a página de sessões quando date não for informada")
    void shouldReturnPageWhenDateIsNotInformed() {
        ResponseEntity<PagedModel<StudySessionResponse>> response =
                controller.getAll(null, PageRequest.of(0, 10));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getContent().size());
        assertEquals(RESPONSE, response.getBody().getContent().get(0));
        assertEquals(1, response.getBody().getMetadata().totalElements());
        assertNull(service.receivedDate);
    }

    @Test
    @DisplayName("GET: Deve repassar a data para o service quando date for informada")
    void shouldPassDateToServiceWhenDateIsInformed() {
        ResponseEntity<PagedModel<StudySessionResponse>> response =
                controller.getAll(DATE, PageRequest.of(0, 10));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(DATE, service.receivedDate);
    }

    @Test
    @DisplayName("GET por id: Deve retornar 200 com a sessão quando o id existir")
    void shouldReturnSessionWhenIdExists() {
        ResponseEntity<StudySessionResponse> response = controller.getById(ID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(RESPONSE, response.getBody());
    }

    @Test
    @DisplayName("GET por id: Deve deixar a exceção subir quando a sessão não existir")
    void shouldThrowWhenSessionDoesNotExist() {
        UUID otherId = UUID.fromString("a08ce84e-0361-4df2-8d28-f24242d75827");

        assertThrows(StudySessionNotFoundException.class, () -> controller.getById(otherId));
    }
}
