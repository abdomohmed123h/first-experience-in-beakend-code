package com.taskflow.team.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.common.util.VersionChecker;
import com.taskflow.project.entity.Project;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.team.dto.request.CreateTeamRequest;
import com.taskflow.team.dto.request.UpdateTeamRequest;
import com.taskflow.team.dto.response.TeamResponse;
import com.taskflow.team.entity.Team;
import com.taskflow.team.enums.TeamMemberRole;
import com.taskflow.team.mapper.TeamMapper;
import com.taskflow.team.repository.TeamMemberRepository;
import com.taskflow.team.repository.TeamRepository;
import com.taskflow.team.service.TeamService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TeamServiceImpl implements TeamService {

    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamMapper teamMapper;
    private final AccessPolicy accessPolicy;

    public TeamServiceImpl(
            ProjectRepository projectRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TeamMapper teamMapper,
            AccessPolicy accessPolicy
    ) {
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.teamMapper = teamMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    @Transactional
    public TeamResponse createTeam(Long projectId, CreateTeamRequest request, Long actingUserId) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "create", "teams");
        accessPolicy.requireProjectOpenForWork(project, "create team");
        if (teamRepository.existsByProject_IdAndName(projectId, request.name())) {
            throw new DuplicateResourceException("Team already exists in this project.");
        }

        Team team = new Team(project, request.name());
        return teamMapper.toResponse(teamRepository.saveAndFlush(team));
    }

    @Override
    public TeamResponse getTeam(Long teamId, Long actingUserId) {
        Team team = findTeam(teamId);
        accessPolicy.requireProjectMember(actingUserId, team.getProject(), "read", "team");
        return teamMapper.toResponse(team);
    }

    @Override
    public PageResponse<TeamResponse> listProjectTeams(
            Long projectId,
            Pageable pageable,
            Long actingUserId
    ) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectMember(actingUserId, project, "read", "teams");
        return PageResponse.from(
                teamRepository.findAllByProject_Id(projectId, pageable).map(teamMapper::toResponse)
        );
    }

    @Override
    public PageResponse<TeamResponse> listMyLedTeams(Pageable pageable, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "list", "your led teams");
        return PageResponse.from(
                teamRepository.findAllByMemberUserIdAndMemberRole(
                        actingUserId, TeamMemberRole.TEAM_LEADER, pageable
                ).map(teamMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public TeamResponse updateTeam(Long teamId, UpdateTeamRequest request, Long actingUserId) {
        Team team = findTeam(teamId);
        accessPolicy.requireProjectManagerOrTeamLeader(actingUserId, team, "update", "team");
        accessPolicy.requireProjectNotTerminal(team.getProject(), "update team");
        VersionChecker.check(Team.class, teamId, request.version(), team.getVersion());
        if (!team.getName().equals(request.name())
                && teamRepository.existsByProject_IdAndNameAndIdNot(
                        team.getProject().getId(), request.name(), teamId
                )) {
            throw new DuplicateResourceException("Team already exists in this project.");
        }

        team.rename(request.name());
        return teamMapper.toResponse(teamRepository.saveAndFlush(team));
    }

    @Override
    @Transactional
    public TeamResponse activateTeam(Long teamId, Long actingUserId) {
        Team teamSnapshot = findTeam(teamId);
        Long projectId = teamSnapshot.getProject().getId();
        Project project = projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
        Team team = teamRepository.findByIdForUpdate(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: id=" + teamId));

        accessPolicy.requireProjectManagerOrTeamLeader(actingUserId, team, "activate", "team");
        accessPolicy.requireProjectNotTerminal(project, "activate team");
        long leaderCount = teamMemberRepository.countByTeam_IdAndRole(teamId, TeamMemberRole.TEAM_LEADER);
        if (leaderCount != 1) {
            throw new BusinessRuleException("Cannot activate team: it must have exactly one TEAM_LEADER.");
        }

        team.activate();
        return teamMapper.toResponse(teamRepository.saveAndFlush(team));
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }

    private Team findTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: id=" + teamId));
    }
}
