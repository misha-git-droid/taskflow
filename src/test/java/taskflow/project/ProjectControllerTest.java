package taskflow.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import taskflow.auth.AuthenticationService;
import taskflow.auth.LoginRequest;
import taskflow.auth.LoginResponse;
import taskflow.user.Role;
import taskflow.user.User;
import taskflow.user.UserRepository;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProjectControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AuthenticationService authenticationService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void create_shouldReturn403IfWithoutToken() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        userRepository.save(new User("test@test.ru", "test", passEn));
        mockMvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Project\",\"description\":\"Description\"}")).andExpect(status().isForbidden());
    }

    @Test
    void create_shouldReturn201IfProjectCreated() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        userRepository.save(new User("test@test.ru", "test", passEn));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        mockMvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token()).content("{\"name\":\"Project\",\"description\":\"Description\"}")).andExpect(status().isCreated());
    }

    @Test
    void findAllByUser_shouldReturn200IfProjectsExists() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User user = userRepository.save(new User("test@test.ru", "test", passEn));
        projectRepository.save(new Project("Project", "Description", user));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));

        mockMvc.perform(get("/api/v1/projects/users").contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isOk());
    }

    @Test
    void findAllByUser_shouldReturn403IfWithoutToken() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User user = userRepository.save(new User("test@test.ru", "test", passEn));
        projectRepository.save(new Project("Project", "Description", user));

        mockMvc.perform(get("/api/v1/projects/users").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());
    }

    @Test
    void findById_shouldReturn200IfProjectOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User user = userRepository.save(new User("test@test.ru", "test", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", user));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(get("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn403IfNotProjectOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        User user = userRepository.save(new User("user@test.ru", "user", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(get("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isForbidden());
    }

    @Test
    void findById_shouldReturn200IfNotProjectOwnerButAdmin() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        userRepository.save(new User("user@test.ru", "user", passEn, Role.ADMIN));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(get("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isOk());
    }

    @Test
    void findById_shouldReturn404IfProjectNotExists() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        userRepository.save(new User("test@test.ru", "test", passEn));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = 999L;

        mockMvc.perform(get("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isNotFound());
    }

    @Test
    void update_shouldReturn200IfProjectExistsAndOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User user = userRepository.save(new User("test@test.ru", "test", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", user));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(put("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token()).content("{\"name\":\"New name\",\"description\":\"New Description\"}")).andExpect(status().isOk());
    }

    @Test
    void update_shouldReturn403IfNotProjectOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        User user = userRepository.save(new User("user@test.ru", "user", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(put("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token()).content("{\"name\":\"New name\",\"description\":\"New Description\"}")).andExpect(status().isForbidden());
    }

    @Test
    void update_shouldReturn200IfNotProjectOwnerButAdmin() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        userRepository.save(new User("user@test.ru", "user", passEn, Role.ADMIN));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(put("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token()).content("{\"name\":\"New name\",\"description\":\"New Description\"}")).andExpect(status().isOk());
    }

    @Test
    void update_shouldReturn404IfProjectNotExists() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        userRepository.save(new User("test@test.ru", "test", passEn));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = 999L;

        mockMvc.perform(put("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token()).content("{\"name\":\"New name\",\"description\":\"New Description\"}")).andExpect(status().isNotFound());
    }

    @Test
    void delete_shouldReturn204IfProjectExistsAndOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User user = userRepository.save(new User("test@test.ru", "test", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", user));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(delete("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn403IfNotProjectOwner() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        User user = userRepository.save(new User("user@test.ru", "user", passEn));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(delete("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isForbidden());
    }

    @Test
    void delete_shouldReturn204IfNotProjectOwnerButAdmin() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        User owner = userRepository.save(new User("owner@test.ru", "owner", passEn));
        userRepository.save(new User("user@test.ru", "user", passEn, Role.ADMIN));
        Project project = projectRepository.save(new Project("Project", "Description", owner));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("user@test.ru", "password123"));
        Long projectId = project.getId();

        mockMvc.perform(delete("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404IfProjectNotExists() throws Exception {
        String passEn = passwordEncoder.encode("password123");
        userRepository.save(new User("test@test.ru", "test", passEn));
        LoginResponse loginResponse = authenticationService.login(new LoginRequest("test@test.ru", "password123"));
        Long projectId = 999L;

        mockMvc.perform(delete("/api/v1/projects/{id}", projectId).contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + loginResponse.token())).andExpect(status().isNotFound());
    }
}