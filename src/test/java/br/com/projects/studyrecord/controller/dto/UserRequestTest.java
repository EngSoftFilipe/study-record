package br.com.projects.studyrecord.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class UserRequestTest {

    @Test
    @DisplayName("Não deve mostrar a senha no toString")
    void shouldNotExposePasswordInToString() {
        UserRequest request = new UserRequest("usuario@exemplo.com", "banana123");

        String text = request.toString();

        assertFalse(text.contains("banana123"));
    }
}
