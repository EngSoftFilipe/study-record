package br.com.projects.studyrecord.service;

import br.com.projects.studyrecord.controller.dto.UserRequest;
import br.com.projects.studyrecord.exceptions.UserAlreadyExistsException;
import br.com.projects.studyrecord.model.User;
import br.com.projects.studyrecord.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Usa o banco de verdade, porque quem barra o e-mail repetido é a constraint.
@SpringBootTest
class UserServiceTest {

    private static final String PASSWORD = "banana123";

    @Autowired
    private UserService service;

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String email;
    private User user;

    @BeforeEach
    void createUser() {
        // E-mail aleatório, para nunca bater com um usuário que já exista no banco.
        email = "Teste-" + UUID.randomUUID() + "@Exemplo.com";
        user = service.create(new UserRequest(email, PASSWORD));
    }

    @AfterEach
    void deleteUser() {
        repository.deleteById(user.getId());
    }

    @Test
    @DisplayName("Deve salvar a senha como hash")
    void shouldSavePasswordAsHash() {
        User saved = repository.findById(user.getId()).orElseThrow();

        assertNotEquals(PASSWORD, saved.getPassword());
        assertTrue(passwordEncoder.matches(PASSWORD, saved.getPassword()));
    }

    @Test
    @DisplayName("Deve salvar o e-mail em letras minúsculas")
    void shouldSaveEmailInLowerCase() {
        User saved = repository.findById(user.getId()).orElseThrow();

        assertEquals(email.toLowerCase(), saved.getEmail());
    }

    @Test
    @DisplayName("Deve lançar exceção quando o e-mail repetir, mesmo com maiúsculas diferentes")
    void shouldThrowWhenEmailIsTaken() {
        UserRequest repeated = new UserRequest(email.toUpperCase(), PASSWORD);

        assertThrows(UserAlreadyExistsException.class, () -> service.create(repeated));
    }
}
