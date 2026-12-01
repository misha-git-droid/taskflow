package taskflow.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import taskflow.infrastructure.exception.ProjectNotFoundException;
import taskflow.project.dao.CreateProjectRequest;
import taskflow.project.dao.ProjectResponse;
import taskflow.project.dao.UpdateProjectRequest;
import taskflow.user.Role;
import taskflow.user.User;
import taskflow.user.UserRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ProjectServiceTest {
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private UserRepository userRepository;

    @Test
    void create_shouldCreateProjectAndReturnProjectResponse() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        CreateProjectRequest request = new CreateProjectRequest("Test Project", "Description");
        ProjectResponse projectResponse = projectService.create(request, user);

        assertThat(projectResponse.name()).isEqualTo("Test Project");
    }

    @Test
    void findAllByCurrentUser_shouldReturnListProjectResponseWithSpecifiedCountProjects() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        projectRepository.save(new Project("Project 1", "Description", user));
        projectRepository.save(new Project("Project 2", "Description", user));

        List<ProjectResponse> projectResponseList = projectService.findAllForCurrentUser(user);

        assertThat(projectResponseList)
                .hasSize(2);
    }

    @Test
    void findById_shouldReturnUsersProjectIfOwner() throws AccessDeniedException {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Project project = projectRepository.save(new Project("Project", "Description", user));

        assertThat(projectService.findById(project.getId(), user).name()).isEqualTo("Project");
    }

    @Test
    void findById_shouldThrowAccessDeniedExceptionIfNotOwner() throws AccessDeniedException {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User user = new User("user@user.ru", "user", "password123");
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        assertThrows(AccessDeniedException.class, () -> projectService.findById(project.getId(), user));
    }

    @Test
    void findById_shouldReturnProjectIfNotOwnerButAdmin() {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User admin = new User("admin@admin.ru", "admin", "password123", Role.ADMIN);
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        assertThat(projectService.findById(project.getId(), admin).name()).isEqualTo("Project");
    }

    @Test
    void findById_shouldThrowProjectNotFoundExceptionIfNotExists() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Long projectId = 999L;

        assertThrows(ProjectNotFoundException.class, () -> projectService.findById(projectId, user));
    }

    @Test
    void update_shouldUpdateProject() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Project project = projectRepository.save(new Project("Project", "Description", user));
        projectService.update(project.getId(), new UpdateProjectRequest("Project", "Changed description"), user);
        Project receivedProject = projectRepository.findById(project.getId()).get();

        assertThat(receivedProject.getDescription()).isEqualTo("Changed description");
    }

    @Test
    void update_shouldThrowProjectNotFoundExceptionIfNotExists() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Long projectId = 999L;

        assertThrows(ProjectNotFoundException.class, () -> projectService.update(projectId, new UpdateProjectRequest("Project", "Description"), user));
    }

    @Test
    void update_shouldThrowAccessDeniedExceptionIfNotOwner() {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User user = new User("user@user.ru", "user", "password123");
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        assertThrows(AccessDeniedException.class, () -> projectService.update(project.getId(), new UpdateProjectRequest("Project", "Changed description"), user));
    }

    @Test
    void update_shouldUpdateProjectIfNotOwnerButRoleAdmin() {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User user = new User("user@user.ru", "user", "password123", Role.ADMIN);
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        projectService.update(project.getId(), new UpdateProjectRequest("Project", "Changed description"), user);
        Project receivedProject = projectRepository.findById(project.getId()).get();

        assertThat(receivedProject.getDescription()).isEqualTo("Changed description");
    }

    @Test
    void delete_shouldDeleteProject() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Project project = projectRepository.save(new Project("Project", "Description", user));
        projectService.delete(project.getId(), user);

        assertThat(projectRepository.findById(project.getId())).isEmpty();
    }

    @Test
    void delete_shouldThrowProjectNotFoundExceptionIfNotExists() {
        User user = new User("test@test.ru", "test", "password123");
        userRepository.save(user);
        Long projectId = 999L;

        assertThrows(ProjectNotFoundException.class, () -> projectService.delete(projectId, user));
    }

    @Test
    void delete_shouldThrowAccessDeniedExceptionIfNotOwner() {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User user = new User("user@user.ru", "user", "password123");
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        assertThrows(AccessDeniedException.class, () -> projectService.delete(project.getId(), user));
    }

    @Test
    void delete_shouldDeleteProjectIfNotOwnerButRoleAdmin() {
        User owner = new User("test@test.ru", "test", "password123");
        userRepository.save(owner);
        User user = new User("user@user.ru", "user", "password123", Role.ADMIN);
        Project project = projectRepository.save(new Project("Project", "Description", owner));

        projectService.delete(project.getId(), user);

        assertThat(projectRepository.findById(project.getId())).isEmpty();
    }
}
