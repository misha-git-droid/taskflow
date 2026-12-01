package taskflow.project;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import taskflow.infrastructure.exception.ProjectNotFoundException;
import taskflow.project.dao.CreateProjectRequest;
import taskflow.project.dao.ProjectResponse;
import taskflow.project.dao.UpdateProjectRequest;
import taskflow.user.Role;
import taskflow.user.User;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public ProjectResponse create(CreateProjectRequest request, User currentUser) {
        Project project = projectRepository.save(new Project(request.name(), request.description(), currentUser));
        return new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getCreatedAt(), project.getUpdatedAt());
    }

    public List<ProjectResponse> findAllForCurrentUser(User currentUser) {
        List<Project> projects = projectRepository.findAllByOwnerId(currentUser.getId());

        return projects.stream().map(project -> new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getCreatedAt(), project.getUpdatedAt())).toList();

    }

    public ProjectResponse findById(Long projectId, User currentUser) throws AccessDeniedException {
        Project project = projectRepository.findById(projectId).
                orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));

        if (currentUser.getRole().equals(Role.USER)) {
            if (!(project.getOwner().getId().equals(currentUser.getId())))
                throw new AccessDeniedException("Access denied!");
        }

        return new ProjectResponse(project.getId(), project.getName(), project.getDescription(), project.getCreatedAt(), project.getUpdatedAt());
    }

    public ProjectResponse update(Long projectId, UpdateProjectRequest request, User currentUser) throws AccessDeniedException {
        Project project = projectRepository.findById(projectId).
                orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));

        if (currentUser.getRole().equals(Role.USER)) {
            if (!(project.getOwner().getId().equals(currentUser.getId())))
                throw new AccessDeniedException("Access denied!");
        }

        project.setName(request.name());
        project.setDescription(request.description());
        Project updatedProject = projectRepository.save(project);
        return new ProjectResponse(updatedProject.getId(), updatedProject.getName(), updatedProject.getDescription(), updatedProject.getCreatedAt(), updatedProject.getUpdatedAt());
    }

    public void delete(Long projectId, User currentUser) throws AccessDeniedException {
        Project project = projectRepository.findById(projectId).
                orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + projectId));

        if (currentUser.getRole().equals(Role.USER)) {
            if (!(project.getOwner().getId().equals(currentUser.getId())))
                throw new AccessDeniedException("Access denied!");
        }

        projectRepository.delete(project);
    }
}
