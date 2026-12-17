package br.edu.ufape.backend.controller;

import br.edu.ufape.backend.dto.RegisterDTO;
import br.edu.ufape.backend.model.Role;
import br.edu.ufape.backend.model.User;
import br.edu.ufape.backend.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import br.edu.ufape.backend.exception.EmailAlreadyExistsException;

import br.edu.ufape.backend.config.SecurityConfig;
import br.edu.ufape.backend.exception.GlobalExceptionHandler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;


    @Test
    void shouldReturn201WhenRegisteringUserSuccessfully() throws Exception {

        User user = new User(
                "João",
                "joao@email.com",
                "hash_da_senha"
        );

        when(userService.register(any(RegisterDTO.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "João",
                                "email": "joao@email.com",
                                "password": "Senha123!"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("João"))
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldReturn409WhenEmailAlreadyExists() throws Exception {

        when(userService.register(any(RegisterDTO.class)))
                .thenThrow(new EmailAlreadyExistsException("E-mail já cadastrado!"));

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "João",
                        "email": "joao@email.com",
                        "password": "Senha123!"
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn400WhenPasswordIsInvalid() throws Exception {

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "João",
                        "email": "joao@email.com",
                        "password": "123"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreEmpty() throws Exception {

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "name": "",
                        "email": "",
                        "password": ""
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

}