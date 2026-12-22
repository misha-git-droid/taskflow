package taskflow.user;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import taskflow.infrastructure.exception.EmailAlreadyExistsException;
import taskflow.infrastructure.exception.UserNotFoundException;
import taskflow.infrastructure.exception.UsernameAlreadyExistsException;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
    PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User create(CreateUserRequest request) {
        String email = request.email();
        String username = request.username();
        String passwordHash = passwordEncoder.encode(request.password());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email already exists");
        }
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException("Username taken");
        }
        User user = new User(email, username, passwordHash);
        return userRepository.save(user);
    }

    public User findById(Long id, User currentUser) {
        if (!isAdmin(currentUser)) {
            if (!(currentUser.getId().equals(id))) {
                throw new AccessDeniedException("Access denied!");
            }
        }

        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    public void delete(Long id) {
        if (!(userRepository.existsById(id))) throw new UserNotFoundException("User not found with id: " + id);

        userRepository.deleteById(id);
    }

    public boolean isAdmin(User user) {
        return user.getRole().equals(Role.ADMIN);
    }
}
