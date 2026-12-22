package taskflow.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import taskflow.infrastructure.exception.EmailAlreadyExistsException;
import taskflow.infrastructure.exception.UserNotFoundException;
import taskflow.infrastructure.exception.UsernameAlreadyExistsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class UserServiceTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldCreateUser() {
        CreateUserRequest request = new CreateUserRequest("test1@example.com", "testuser", "password123");
        userService.create(request);

        assertThat(userRepository.existsByEmail("test1@example.com")).isTrue();
    }

    @Test
    void shouldThrowExceptionIfDuplicateEmail() {
        CreateUserRequest request = new CreateUserRequest("test1@example.com", "testuser", "password123");
        CreateUserRequest dup = new CreateUserRequest("test1@example.com", "testuserNew", "password123");
        userService.create(request);

        EmailAlreadyExistsException ex = assertThrows(EmailAlreadyExistsException.class, () -> userService.create(dup));
        assertThat(ex.getMessage()).isEqualTo("Email already exists");
    }

    @Test
    void shouldThrowExceptionIfDuplicateUsername() {
        CreateUserRequest request = new CreateUserRequest("test1@example.com", "testuser", "password123");
        CreateUserRequest dup = new CreateUserRequest("testNew@example.com", "testuser", "password123");
        userService.create(request);

        UsernameAlreadyExistsException ex = assertThrows(UsernameAlreadyExistsException.class, () -> userService.create(dup));
        assertThat(ex.getMessage()).isEqualTo("Username taken");
    }

    @Test
    void findByIdShouldReturnUserIfUserExists() {
        User expectedUser = userService.create(new CreateUserRequest("test1@example.com", "testuser", "password123"));

        User receivedUser = userService.findById(expectedUser.getId(), expectedUser);

        assertThat(expectedUser.getEmail()).isEqualTo(receivedUser.getEmail());
        assertThat(passwordEncoder.matches("password123", receivedUser.getPasswordHash())).isTrue();
    }

    @Test
    void findByIdShouldThrowUserNotFoundExceptionIfUserNotExists() {
        User user = new User("test1@example.com", "testuser", "password123", Role.ADMIN);
        UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> userService.findById(123L, user));
        assertThat(ex.getMessage()).isEqualTo("User not found with id: " + 123L);
    }

    @Test
    void shouldSaveInStoreHashNotText() {
        User user = userService.create(new CreateUserRequest("test1@example.com", "testuser", "password123"));

        assertThat(user.getPasswordHash()).isNotEqualTo("password123");
        assertThat(user.getPasswordHash()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("password123", user.getPasswordHash())).isTrue();
    }
}
