package br.com.projects.studyrecord.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @PastOrPresent(message = "Não pode ser uma data futura")
    private LocalDate date;

    @NotNull
    @PositiveOrZero(message = "Os minutos não podem ser negativos")
    @Max(value = 1440, message = "Não é possível adicionar tempo maior que 24h")
    private Integer minutes;

    @Size(max = 500, message = "Limite de 500 caracteres atingido")
    private String note;
}
