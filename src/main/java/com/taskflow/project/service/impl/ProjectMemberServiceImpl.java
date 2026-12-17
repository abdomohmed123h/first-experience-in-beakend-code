package com.taskflow.project.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.project.dto.request.AddProjectMemberRequest;
import com.taskflow.project.dto.request.ChangeProjectMemberRoleRequest;
import com.taskflow.project.dto.response.ProjectMemberResponse;
import com.taskflow.project.entity.Project;
import com.taskflow.project.entity.ProjectMember;
import com.taskflow.project.enums.ProjectMemberRole;
import com.taskflow.project.mapper.ProjectMemberMapper;
import com.taskflow.project.repository.ProjectMemberRepository;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.project.service.ProjectMemberService;
import com.taskflow.task.repository.TaskRepository;
import com.taskflow.team.repository.TeamMemberRepository;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectMemberMapper projectMemberMapper;
    private final AccessPolicy accessPolicy;

    public ProjectMemberServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TeamMemberRepository teamMemberRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            ProjectMemberMapper projectMemberMapper,
            AccessPolicy accessPolicy
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectMemberMapper = projectMemberMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<ProjectMemberResponse> listMembers(
            Long projectId,
            Pageable pageable,
            Long actingUserId
    ) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectMember(actingUserId, project, "read", "project members");
        return PageResponse.from(
                projectMemberRepository.findAllByProject_Id(projectId, pageable)
                        .map(projectMemberMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request,
            Long actingUserId
    ) {
        Project project = lockProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "add", "project members");
        accessPolicy.requireProjectNotTerminal(project, "add project member");
        User user = findUser(request.userId());
        if (!user.isEnabled()) {
            throw new BusinessRuleException("Cannot add member: user is disabled.");
        }
        if (projectMemberRepository.existsByProject_IdAndUser_Id(projectId, request.userId())) {
            throw new DuplicateResourceException("Project member already exists.");
        }

        ProjectMember member = new ProjectMember(project, user, request.role());
        return projectMemberMapper.toResponse(projectMemberRepository.saveAndFlush(member));
    }

    @Override
    @Transactional
    public ProjectMemberResponse changeMemberRole(
            Long projectId,
            Long userId,
            ChangeProjectMemberRoleRequest request,
            Long actingUserId
    ) {
        Project project = lockProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "change role of", "project members");
        accessPolicy.requireProjectNotTerminal(project, "change project member role");
        ProjectMember member = findMember(projectId, userId);

        if (member.getRole() == ProjectMemberRole.PROJECT_MANAGER
                && request.role() != ProjectMemberRole.PROJECT_MANAGER
                && projectMemberRepository.countByProject_IdAndRole(
                        projectId, ProjectMemberRole.PROJECT_MANAGER
                ) <= 1) {
            throw new BusinessRuleException("Cannot remove the last PROJECT_MANAGER from a project.");
        }
        if (request.role() == ProjectMemberRole.VIEWER
                && teamMemberRepository.existsByProject_IdAndUser_Id(projectId, userId)) {
            throw new BusinessRuleException("Cannot make a project member VIEWER while they are in a team.");
        }

        member.changeRole(request.role());
        return projectMemberMapper.toResponse(projectMemberRepository.saveAndFlush(member));
    }

    @Override
    @Transactional
    public void removeMember(Long projectId, Long userId, Long actingUserId) {
        Project project = lockProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "remove", "project members");
        accessPolicy.requireProjectNotTerminal(project, "remove project member");
        ProjectMember member = findMember(projectId, userId);

        if (member.getRole() == ProjectMemberRole.PROJECT_MANAGER
                && projectMemberRepository.countByProject_IdAndRole(
                        projectId, ProjectMemberRole.PROJECT_MANAGER
                ) <= 1) {
            throw new BusinessRuleException("Cannot remove the last PROJECT_MANAGER from a project.");
        }
        if (teamMemberRepository.existsByProject_IdAndUser_Id(projectId, userId)) {
            throw new BusinessRuleException("Cannot remove project member: user is still in a team.");
        }
        if (taskRepository.existsByProject_IdAndAssignedUser_Id(projectId, userId)) {
            throw new BusinessRuleException("Cannot remove project member: user has assigned tasks.");
        }

        projectMemberRepository.delete(member);
        projectMemberRepository.flush();
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }

    private Project lockProject(Long projectId) {
        return projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }

    private ProjectMember findMember(Long projectId, Long userId) {
        return projectMemberRepository.findByProject_IdAndUser_Id(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project member not found: projectId=" + projectId + ", userId=" + userId
                ));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));
    }
}
