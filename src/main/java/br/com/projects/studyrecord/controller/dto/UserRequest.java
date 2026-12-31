package br.com.projects.studyrecord.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "O E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 255, message = "O E-mail deve ter no máximo 255 caracteres")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
        String password) {

    @Override
    public String toString() {
        return "UserRequest[email=" + email + "]";
    }
}
