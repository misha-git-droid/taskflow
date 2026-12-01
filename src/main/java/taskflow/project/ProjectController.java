package taskflow.project;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import taskflow.project.dao.CreateProjectRequest;
import taskflow.project.dao.ProjectResponse;
import taskflow.project.dao.UpdateProjectRequest;
import taskflow.user.UserPrincipal;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal UserPrincipal principal) {
        return projectService.create(request, principal.getUser());
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectResponse> findAllByUser(@AuthenticationPrincipal UserPrincipal principal) {
        return projectService.findAllForCurrentUser(principal.getUser());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse findById(@PathVariable (value = "id") Long projectId, @AuthenticationPrincipal UserPrincipal principal) throws AccessDeniedException {
        return projectService.findById(projectId,principal.getUser());
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProjectResponse update(@PathVariable (value = "id") Long projectId, @Valid @RequestBody UpdateProjectRequest request, @AuthenticationPrincipal UserPrincipal principal) throws AccessDeniedException {
        return projectService.update(projectId, request, principal.getUser());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable (value = "id") Long projectId, @AuthenticationPrincipal UserPrincipal principal) throws AccessDeniedException {
        projectService.delete(projectId, principal.getUser());
    }
}
