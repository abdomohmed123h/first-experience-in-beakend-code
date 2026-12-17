package com.taskflow.team.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.project.entity.Project;
import com.taskflow.project.entity.ProjectMember;
import com.taskflow.project.enums.ProjectMemberRole;
import com.taskflow.project.repository.ProjectMemberRepository;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.team.dto.request.AddTeamMemberRequest;
import com.taskflow.team.dto.request.ChangeTeamMemberRoleRequest;
import com.taskflow.team.dto.response.TeamMemberResponse;
import com.taskflow.team.entity.Team;
import com.taskflow.team.entity.TeamMember;
import com.taskflow.team.enums.TeamMemberRole;
import com.taskflow.team.enums.TeamStatus;
import com.taskflow.team.mapper.TeamMemberMapper;
import com.taskflow.team.repository.TeamMemberRepository;
import com.taskflow.team.repository.TeamRepository;
import com.taskflow.team.service.TeamMemberService;
import com.taskflow.task.repository.TaskRepository;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TeamMemberServiceImpl implements TeamMemberService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TeamMemberMapper teamMemberMapper;
    private final AccessPolicy accessPolicy;

    public TeamMemberServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            TeamMemberMapper teamMemberMapper,
            AccessPolicy accessPolicy
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.teamMemberMapper = teamMemberMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<TeamMemberResponse> listMembers(
            Long teamId,
            Pageable pageable,
            Long actingUserId
    ) {
        Team team = findTeam(teamId);
        accessPolicy.requireProjectMember(actingUserId, team.getProject(), "read", "team members");
        return PageResponse.from(
                teamMemberRepository.findAllByTeam_Id(teamId, pageable)
                        .map(teamMemberMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public TeamMemberResponse addMember(
            Long teamId,
            AddTeamMemberRequest request,
            Long actingUserId
    ) {
        LockedTeam locked = lockProjectThenTeam(teamId);
        Team team = locked.team();
        accessPolicy.requireProjectManagerOrTeamLeader(actingUserId, team, "add", "team members");
        accessPolicy.requireProjectNotTerminal(locked.project(), "add team member");
        User user = findUser(request.userId());
        requireEligibleMember(user, team.getProject().getId());
        if (teamMemberRepository.existsByTeam_IdAndUser_Id(teamId, user.getId())) {
            throw new DuplicateResourceException("Team member already exists.");
        }
        if (request.role() == TeamMemberRole.TEAM_LEADER) {
            accessPolicy.requireProjectManager(actingUserId, locked.project(), "add", "first team leader");
            if (teamMemberRepository.countByTeam_IdAndRole(teamId, TeamMemberRole.TEAM_LEADER) != 0) {
                throw new BusinessRuleException("Cannot add a second TEAM_LEADER; use replaceTeamLeader.");
            }
        }

        TeamMember member = new TeamMember(team, user, request.role());
        return teamMemberMapper.toResponse(teamMemberRepository.saveAndFlush(member));
    }

    @Override
    @Transactional
    public TeamMemberResponse changeMemberRole(
            Long teamId,
            Long userId,
            ChangeTeamMemberRoleRequest request,
            Long actingUserId
    ) {
        LockedTeam locked = lockProjectThenTeam(teamId);
        Team team = locked.team();
        accessPolicy.requireProjectManagerOrTeamLeader(actingUserId, team, "change role of", "team members");
        accessPolicy.requireProjectNotTerminal(locked.project(), "change team member role");
        TeamMember member = findMember(teamId, userId);

        if (request.role() == TeamMemberRole.TEAM_LEADER
                && member.getRole() != TeamMemberRole.TEAM_LEADER) {
            accessPolicy.requireProjectManager(actingUserId, locked.project(), "promote", "first team leader");
            if (teamMemberRepository.countByTeam_IdAndRole(teamId, TeamMemberRole.TEAM_LEADER) != 0) {
                throw new BusinessRuleException("Cannot add a second TEAM_LEADER; use replaceTeamLeader.");
            }
        }
        if (request.role() == TeamMemberRole.TEAM_MEMBER
                && member.getRole() == TeamMemberRole.TEAM_LEADER
                && team.getStatus() == TeamStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Cannot demote the only leader of an ACTIVE team; use replaceTeamLeader."
            );
        }

        member.changeRole(request.role());
        return teamMemberMapper.toResponse(teamMemberRepository.saveAndFlush(member));
    }

    @Override
    @Transactional
    public TeamMemberResponse replaceTeamLeader(
            Long teamId,
            Long newLeaderUserId,
            Long actingUserId
    ) {
        LockedTeam locked = lockProjectThenTeam(teamId);
        Team team = locked.team();
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, team, "replace", "team leader"
        );
        accessPolicy.requireProjectNotTerminal(locked.project(), "replace team leader");

        TeamMember oldLeader = teamMemberRepository.findByTeam_IdAndRole(
                        teamId, TeamMemberRole.TEAM_LEADER
                )
                .orElseThrow(() -> new BusinessRuleException(
                        "Cannot replace team leader: team has no TEAM_LEADER."
                ));
        if (oldLeader.getUser().getId().equals(newLeaderUserId)) {
            return teamMemberMapper.toResponse(oldLeader);
        }

        User newLeaderUser = findUser(newLeaderUserId);
        requireEligibleMember(newLeaderUser, team.getProject().getId());
        TeamMember existingMember = teamMemberRepository.findByTeam_IdAndUser_Id(teamId, newLeaderUserId)
                .orElse(null);

        oldLeader.changeRole(TeamMemberRole.TEAM_MEMBER);
        teamMemberRepository.saveAndFlush(oldLeader);

        TeamMember replacement;
        if (existingMember == null) {
            replacement = new TeamMember(team, newLeaderUser, TeamMemberRole.TEAM_LEADER);
        } else {
            existingMember.changeRole(TeamMemberRole.TEAM_LEADER);
            replacement = existingMember;
        }
        return teamMemberMapper.toResponse(teamMemberRepository.saveAndFlush(replacement));
    }

    @Override
    @Transactional
    public void removeMember(Long teamId, Long userId, Long actingUserId) {
        LockedTeam locked = lockProjectThenTeam(teamId);
        Team team = locked.team();
        accessPolicy.requireProjectManagerOrTeamLeader(actingUserId, team, "remove", "team members");
        accessPolicy.requireProjectNotTerminal(locked.project(), "remove team member");
        TeamMember member = findMember(teamId, userId);

        if (member.getRole() == TeamMemberRole.TEAM_LEADER && team.getStatus() == TeamStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Cannot remove the only leader of an ACTIVE team; use replaceTeamLeader."
            );
        }
        if (taskRepository.existsByTeam_IdAndAssignedUser_Id(teamId, userId)) {
            throw new BusinessRuleException("Cannot remove team member: user has assigned tasks in this team.");
        }

        teamMemberRepository.delete(member);
        teamMemberRepository.flush();
    }

    private LockedTeam lockProjectThenTeam(Long teamId) {
        Team snapshot = findTeam(teamId);
        Long projectId = snapshot.getProject().getId();
        Project project = projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
        Team lockedTeam = teamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: id=" + teamId));
        return new LockedTeam(project, lockedTeam);
    }

    private void requireEligibleMember(User user, Long projectId) {
        if (!user.isEnabled()) {
            throw new BusinessRuleException("Cannot add team member: user is disabled.");
        }
        ProjectMember projectMember = projectMemberRepository
                .findByProject_IdAndUser_Id(projectId, user.getId())
                .orElseThrow(() -> new BusinessRuleException(
                        "Cannot add team member: user is not a member of the project."
                ));
        if (projectMember.getRole() == ProjectMemberRole.VIEWER) {
            throw new BusinessRuleException("Cannot add team member: VIEWER project members cannot join teams.");
        }
    }

    private Team findTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: id=" + teamId));
    }

    private TeamMember findMember(Long teamId, Long userId) {
        return teamMemberRepository.findByTeam_IdAndUser_Id(teamId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team member not found: teamId=" + teamId + ", userId=" + userId
                ));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));
    }

    private record LockedTeam(Project project, Team team) {
    }
}
