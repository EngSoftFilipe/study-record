package br.com.projects.studyrecord.service;

import br.com.projects.studyrecord.controller.dto.UserRequest;
import br.com.projects.studyrecord.exceptions.UserAlreadyExistsException;
import br.com.projects.studyrecord.model.User;
import br.com.projects.studyrecord.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User create(UserRequest request){
        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        return saveOrThrowIfDuplicate(user);
    }

    private User saveOrThrowIfDuplicate(User user){
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e){
            throw new UserAlreadyExistsException("Não foi possível concluir o cadastro com esses dados.");
        }
    }
}
