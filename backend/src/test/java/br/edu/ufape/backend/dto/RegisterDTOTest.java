package br.edu.ufape.backend.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterDTOTest {

    @Test
    void deveRejeitarSenhaSemNumero() {
        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();

        RegisterDTO dto = new RegisterDTO();
        dto.setName("NomeTeste");
        dto.setEmail("teste@email.com");
        dto.setPassword("SenhaErradaTeste@");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarSenhaValida() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        RegisterDTO dto = new RegisterDTO();
        dto.setName("NomeTeste");
        dto.setEmail("teste@email.com");
        dto.setPassword("SenhaCertaTeste@123");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarEmailInvalido() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        RegisterDTO dto = new RegisterDTO();
        dto.setName("NomeTeste");
        dto.setEmail("teste.com");
        dto.setPassword("SenhaTeste@123");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarNomeVazio() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        RegisterDTO dto = new RegisterDTO();
        dto.setName("");
        dto.setEmail("gabriel@email.com");
        dto.setPassword("Gabriel@123");

        assertFalse(validator.validate(dto).isEmpty());
    }

}