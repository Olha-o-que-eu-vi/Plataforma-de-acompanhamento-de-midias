package br.edu.ufape.backend.service;

import br.edu.ufape.backend.exception.EmailAlreadyExistsException;
import br.edu.ufape.backend.dto.RegisterDTO;
import br.edu.ufape.backend.dto.LoginDTO;
import br.edu.ufape.backend.model.User;
import br.edu.ufape.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterDTO register) {

        if (userRepository.existsByEmail(register.getEmail())) {
            throw new EmailAlreadyExistsException("E-mail já cadastrado!");
        }

        String encodedPassword = passwordEncoder.encode(register.getPassword());

        User user = new User(
                register.getName(),
                register.getEmail(),
                encodedPassword
        );

        return userRepository.save(user);
    }

    public User validateCredentials(LoginDTO login) {

        User user = userRepository.findByEmail(login.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email ou senha inválidos"));

        if (!passwordEncoder.matches(login.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Email ou senha inválidos");
        }

        return user;
    }
}
