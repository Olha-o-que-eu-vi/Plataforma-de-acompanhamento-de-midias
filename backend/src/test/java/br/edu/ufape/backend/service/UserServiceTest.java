package br.edu.ufape.backend.service;

import br.edu.ufape.backend.dto.RegisterDTO;
import br.edu.ufape.backend.exception.EmailAlreadyExistsException;
import br.edu.ufape.backend.model.Role;
import br.edu.ufape.backend.model.User;
import br.edu.ufape.backend.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterDTO register = new RegisterDTO();
        register.setName("João");
        register.setEmail("joao@email.com");
        register.setPassword("Senha123!");

        when(userRepository.existsByEmail("joao@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Senha123!"))
                .thenReturn("hash_da_senha");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(register);

        assertNotNull(result);
        assertEquals("João", result.getName());
        assertEquals("joao@email.com", result.getEmail());
        assertEquals("hash_da_senha", result.getPassword());
        assertEquals(Role.USER, result.getRole());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("Senha123!");
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterDTO register = new RegisterDTO();
        register.setName("João");
        register.setEmail("joao@email.com");
        register.setPassword("Senha123!");

        when(userRepository.existsByEmail("joao@email.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.register(register)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldEncodePasswordBeforeSavingUser() {

        RegisterDTO register = new RegisterDTO();
        register.setName("Maria");
        register.setEmail("maria@email.com");
        register.setPassword("Senha123!");

        when(userRepository.existsByEmail("maria@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Senha123!"))
                .thenReturn("hash_da_senha");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userService.register(register);

        verify(passwordEncoder).encode("Senha123!");

        verify(userRepository).save(argThat(user ->
                user.getPassword().equals("hash_da_senha")
        ));
    }

    @Test
    void shouldRegisterUserWithDefaultRole() {

        RegisterDTO register = new RegisterDTO();
        register.setName("Carlos");
        register.setEmail("carlos@email.com");
        register.setPassword("Senha123!");

        when(userRepository.existsByEmail("carlos@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Senha123!"))
                .thenReturn("hash_da_senha");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(register);

        assertEquals(Role.USER, result.getRole());
    }

}