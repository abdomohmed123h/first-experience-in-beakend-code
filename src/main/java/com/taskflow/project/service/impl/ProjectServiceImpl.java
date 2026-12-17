package com.taskflow.project.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.common.util.VersionChecker;
import com.taskflow.project.dto.request.ChangeProjectStatusRequest;
import com.taskflow.project.dto.request.CreateProjectRequest;
import com.taskflow.project.dto.request.UpdateProjectRequest;
import com.taskflow.project.dto.response.ProjectResponse;
import com.taskflow.project.entity.Project;
import com.taskflow.project.entity.ProjectMember;
import com.taskflow.project.enums.ProjectMemberRole;
import com.taskflow.project.enums.ProjectStatus;
import com.taskflow.project.mapper.ProjectMapper;
import com.taskflow.project.repository.ProjectMemberRepository;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.project.service.ProjectService;
import com.taskflow.task.enums.TaskStatus;
import com.taskflow.task.repository.TaskRepository;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private static final EnumSet<TaskStatus> OPEN_TASK_STATUSES =
            EnumSet.of(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.IN_REVIEW);

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectMapper projectMapper;
    private final AccessPolicy accessPolicy;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            TaskRepository taskRepository,
            ProjectMapper projectMapper,
            AccessPolicy accessPolicy
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.projectMapper = projectMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, Long actingUserId) {
        User creator = accessPolicy.requireProjectCreator(actingUserId, "create", "projects");
        Project project = new Project(
                request.name(),
                request.description(),
                ProjectStatus.PLANNING,
                request.plannedStartDate(),
                request.deadline()
        );
        projectRepository.saveAndFlush(project);
        projectMemberRepository.saveAndFlush(
                new ProjectMember(project, creator, ProjectMemberRole.PROJECT_MANAGER)
        );
        return projectMapper.toResponse(project);
    }

    @Override
    public ProjectResponse getProject(Long projectId, Long actingUserId) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectMember(actingUserId, project, "read", "project");
        return projectMapper.toResponse(project);
    }

    @Override
    public PageResponse<ProjectResponse> listMyProjects(Pageable pageable, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "list", "projects");
        return PageResponse.from(
                projectRepository.findAllByMemberUserId(actingUserId, pageable)
                        .map(projectMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request,
            Long actingUserId
    ) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "update", "project");
        accessPolicy.requireProjectNotTerminal(project, "update project");
        VersionChecker.check(Project.class, projectId, request.version(), project.getVersion());

        project.rename(request.name());
        project.changeDescription(request.description());
        project.reschedule(request.plannedStartDate(), request.deadline());
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse changeProjectStatus(
            Long projectId,
            ChangeProjectStatusRequest request,
            Long actingUserId
    ) {
        Project project = lockProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "change status of", "project");
        accessPolicy.requireProjectNotTerminal(project, "change project status");
        VersionChecker.check(Project.class, projectId, request.version(), project.getVersion());
        validateStatusTransition(project.getStatus(), request.status());
        if (request.status() == ProjectStatus.COMPLETED
                && taskRepository.existsByProject_IdAndStatusIn(projectId, OPEN_TASK_STATUSES)) {
            throw new BusinessRuleException("Cannot complete project: it has open tasks.");
        }

        project.changeStatus(request.status());
        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }

    private Project lockProject(Long projectId) {
        return projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }

    private static void validateStatusTransition(ProjectStatus from, ProjectStatus to) {
        boolean allowed = switch (from) {
            case PLANNING -> to == ProjectStatus.ACTIVE || to == ProjectStatus.CANCELLED;
            case ACTIVE -> to == ProjectStatus.ON_HOLD
                    || to == ProjectStatus.COMPLETED
                    || to == ProjectStatus.CANCELLED;
            case ON_HOLD -> to == ProjectStatus.ACTIVE || to == ProjectStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException(
                    "Cannot change project status from " + from + " to " + to + "."
            );
        }
    }
}
