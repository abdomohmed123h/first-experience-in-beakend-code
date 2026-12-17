package com.taskflow.authorization;

import com.taskflow.common.exception.UnauthorizedOperationException;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.project.entity.Project;
import com.taskflow.project.enums.ProjectMemberRole;
import com.taskflow.project.enums.ProjectStatus;
import com.taskflow.project.repository.ProjectMemberRepository;
import com.taskflow.task.entity.Task;
import com.taskflow.team.entity.Team;
import com.taskflow.team.enums.TeamMemberRole;
import com.taskflow.team.repository.TeamMemberRepository;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import com.taskflow.user.repository.UserSystemRoleRepository;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class AccessPolicy {

    private static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";

    private final UserRepository userRepository;
    private final UserSystemRoleRepository userSystemRoleRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TeamMemberRepository teamMemberRepository;

    public AccessPolicy(
            UserRepository userRepository,
            UserSystemRoleRepository userSystemRoleRepository,
            ProjectMemberRepository projectMemberRepository,
            TeamMemberRepository teamMemberRepository
    ) {
        this.userRepository = userRepository;
        this.userSystemRoleRepository = userSystemRoleRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    public User requireEnabledActor(Long actingUserId, String action, String resource) {
        if (actingUserId == null) {
            deny(action, resource);
        }
        User actor = userRepository.findById(actingUserId)
                .orElseThrow(() -> new UnauthorizedOperationException(
                        "Not allowed to " + action + " on " + resource + "."
                ));
        if (!actor.isEnabled()) {
            deny(action, resource);
        }
        return actor;
    }

    public boolean isSystemAdmin(Long userId) {
        return hasSystemRole(userId, SYSTEM_ADMIN);
    }

    public boolean hasSystemRole(Long userId, String roleName) {
        return userSystemRoleRepository.existsByUser_IdAndRole_Name(userId, roleName);
    }

    public boolean isProjectManager(Long userId, Project project) {
        return projectMemberRepository.existsByProject_IdAndUser_IdAndRole(
                project.getId(), userId, ProjectMemberRole.PROJECT_MANAGER
        );
    }

    public boolean isProjectMember(Long userId, Project project) {
        return projectMemberRepository.existsByProject_IdAndUser_Id(project.getId(), userId);
    }

    public boolean isProjectViewer(Long userId, Project project) {
        return projectMemberRepository.existsByProject_IdAndUser_IdAndRole(
                project.getId(), userId, ProjectMemberRole.VIEWER
        );
    }

    public boolean isTeamLeader(Long userId, Team team) {
        return teamMemberRepository.existsByTeam_IdAndUser_IdAndRole(
                team.getId(), userId, TeamMemberRole.TEAM_LEADER
        );
    }

    public void requireProjectMember(Long actingUserId, Project project, String action, String resource) {
        requireEnabledActor(actingUserId, action, resource);
        if (!isProjectMember(actingUserId, project)) {
            deny(action, resource);
        }
    }

    public void requireProjectContributor(
            Long actingUserId,
            Project project,
            String action,
            String resource
    ) {
        requireProjectMember(actingUserId, project, action, resource);
        if (isProjectViewer(actingUserId, project)) {
            deny(action, resource);
        }
    }

    public void requireProjectManager(Long actingUserId, Project project, String action, String resource) {
        requireEnabledActor(actingUserId, action, resource);
        if (!isProjectManager(actingUserId, project)) {
            deny(action, resource);
        }
    }

    public void requireTeamLeader(Long actingUserId, Team team, String action, String resource) {
        requireEnabledActor(actingUserId, action, resource);
        if (!isTeamLeader(actingUserId, team)) {
            deny(action, resource);
        }
    }

    public void requireProjectManagerOrTeamLeader(
            Long actingUserId,
            Team team,
            String action,
            String resource
    ) {
        requireEnabledActor(actingUserId, action, resource);
        if (!isProjectManager(actingUserId, team.getProject())
                && !isTeamLeader(actingUserId, team)) {
            deny(action, resource);
        }
    }

    public boolean requireTaskStatusActor(Long actingUserId, Task task, String action) {
        requireEnabledActor(actingUserId, action, "task");
        if (isProjectManager(actingUserId, task.getProject())
                || isTeamLeader(actingUserId, task.getTeam())) {
            return true;
        }
        if (Objects.equals(actingUserId, task.getAssignedUser() == null
                ? null
                : task.getAssignedUser().getId())) {
            return false;
        }
        deny(action, "task");
        return false;
    }

    public User requireProjectCreator(Long actingUserId, String action, String resource) {
        User actor = requireEnabledActor(actingUserId, action, resource);
        if (!isSystemAdmin(actingUserId) && !hasSystemRole(actingUserId, "PROJECT_CREATOR")) {
            deny(action, resource);
        }
        return actor;
    }

    public void requireProjectNotTerminal(Project project, String action) {
        if (project.getStatus() == ProjectStatus.COMPLETED
                || project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "Cannot " + action + ": project is " + project.getStatus() + "."
            );
        }
    }

    public void requireProjectOpenForWork(Project project, String action) {
        requireProjectNotTerminal(project, action);
        if (project.getStatus() != ProjectStatus.PLANNING
                && project.getStatus() != ProjectStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Cannot " + action + ": project must be PLANNING or ACTIVE."
            );
        }
    }

    public void requireSystemAdmin(Long actingUserId, String action, String resource) {
        requireEnabledActor(actingUserId, action, resource);
        if (!isSystemAdmin(actingUserId)) {
            deny(action, resource);
        }
    }

    public void requireSelfOrSystemAdmin(
            Long actingUserId,
            Long subjectUserId,
            String action,
            String resource
    ) {
        requireEnabledActor(actingUserId, action, resource);
        if (!Objects.equals(actingUserId, subjectUserId) && !isSystemAdmin(actingUserId)) {
            deny(action, resource);
        }
    }

    public void requireSelf(
            Long actingUserId,
            Long subjectUserId,
            String action,
            String resource
    ) {
        requireEnabledActor(actingUserId, action, resource);
        if (!Objects.equals(actingUserId, subjectUserId)) {
            deny(action, resource);
        }
    }

    public void deny(String action, String resource) {
        throw new UnauthorizedOperationException(
                "Not allowed to " + action + " on " + resource + "."
        );
    }
}
