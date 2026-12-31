package br.com.projects.studyrecord.controller;

import br.com.projects.studyrecord.controller.dto.UserRequest;
import br.com.projects.studyrecord.exceptions.UserAlreadyExistsException;
import br.com.projects.studyrecord.model.User;
import br.com.projects.studyrecord.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserControllerTest {

    private static final String TAKEN_EMAIL = "repetido@exemplo.com";

    // Service falso: não usa banco nem BCrypt.
    // O TAKEN_EMAIL simula um e-mail que já tem conta.
    static class FakeUserService extends UserService {

        FakeUserService() {
            super(null, null);
        }

        @Override
        public User create(UserRequest request) {
            if (request.email().equals(TAKEN_EMAIL)) {
                throw new UserAlreadyExistsException("Não foi possível concluir o cadastro com esses dados.");
            }
            return new User();
        }
    }

    private final UserController controller = new UserController(new FakeUserService());

    @Test
    @DisplayName("POST: Deve retornar 201 sem corpo")
    void shouldReturnCreatedWithoutBody() {
        UserRequest body = new UserRequest("usuario@exemplo.com", "banana123");

        ResponseEntity<Void> response = controller.create(body);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    @DisplayName("POST: Deve deixar a exceção subir quando o e-mail já tiver conta")
    void shouldThrowWhenEmailIsTaken() {
        UserRequest body = new UserRequest(TAKEN_EMAIL, "banana123");

        assertThrows(UserAlreadyExistsException.class, () -> controller.create(body));
    }
}
