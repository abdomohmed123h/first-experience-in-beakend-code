package com.taskflow.task.service.impl;

import com.taskflow.activity.entity.TaskActivity;
import com.taskflow.activity.enums.ActivityType;
import com.taskflow.activity.repository.TaskActivityRepository;
import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.BusinessRuleException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.common.util.VersionChecker;
import com.taskflow.project.entity.Project;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.skill.entity.Skill;
import com.taskflow.skill.repository.SkillRepository;
import com.taskflow.task.dto.request.AssignTaskRequest;
import com.taskflow.task.dto.request.ChangeTaskStatusRequest;
import com.taskflow.task.dto.request.CreateTaskRequest;
import com.taskflow.task.dto.request.SetTaskRequiredSkillRequest;
import com.taskflow.task.dto.request.UnassignTaskRequest;
import com.taskflow.task.dto.request.UpdateTaskRequest;
import com.taskflow.task.dto.response.TaskRequiredSkillResponse;
import com.taskflow.task.dto.response.TaskResponse;
import com.taskflow.task.entity.Task;
import com.taskflow.task.entity.TaskRequiredSkill;
import com.taskflow.task.enums.TaskStatus;
import com.taskflow.task.mapper.TaskMapper;
import com.taskflow.task.mapper.TaskRequiredSkillMapper;
import com.taskflow.task.repository.TaskRepository;
import com.taskflow.task.repository.TaskRequiredSkillRepository;
import com.taskflow.task.service.TaskService;
import com.taskflow.team.entity.Team;
import com.taskflow.team.enums.TeamStatus;
import com.taskflow.team.repository.TeamMemberRepository;
import com.taskflow.team.repository.TeamRepository;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskRequiredSkillRepository taskRequiredSkillRepository;
    private final TaskActivityRepository taskActivityRepository;
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final TaskMapper taskMapper;
    private final TaskRequiredSkillMapper taskRequiredSkillMapper;
    private final AccessPolicy accessPolicy;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            TaskRequiredSkillRepository taskRequiredSkillRepository,
            TaskActivityRepository taskActivityRepository,
            ProjectRepository projectRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            UserRepository userRepository,
            SkillRepository skillRepository,
            TaskMapper taskMapper,
            TaskRequiredSkillMapper taskRequiredSkillMapper,
            AccessPolicy accessPolicy
    ) {
        this.taskRepository = taskRepository;
        this.taskRequiredSkillRepository = taskRequiredSkillRepository;
        this.taskActivityRepository = taskActivityRepository;
        this.projectRepository = projectRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.taskMapper = taskMapper;
        this.taskRequiredSkillMapper = taskRequiredSkillMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    @Transactional
    public TaskResponse createTask(
            Long projectId,
            Long teamId,
            CreateTaskRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "create", "tasks");
        Project project = findProject(projectId);
        Team team = findTeam(teamId);
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, team, "create", "tasks"
        );
        if (!projectId.equals(team.getProject().getId())) {
            throw new BusinessRuleException("Team does not belong to the requested project.");
        }
        accessPolicy.requireProjectOpenForWork(project, "create task");
        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessRuleException("Cannot create task: team is not ACTIVE.");
        }

        User actor = accessPolicy.requireEnabledActor(actingUserId, "create", "tasks");
        Task task = new Task(project, team, actor, request.title(), request.priority());
        task.changeDescription(request.description());
        task.reschedule(request.plannedStartDate(), request.deadline());
        task = taskRepository.saveAndFlush(task);
        recordActivity(task, actor, ActivityType.TASK_CREATED, "Task created.");
        return taskMapper.toResponse(task);
    }

    @Override
    public TaskResponse getTask(Long taskId, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "task");
        Task task = findTask(taskId);
        accessPolicy.requireProjectMember(actingUserId, task.getProject(), "read", "task");
        return taskMapper.toResponse(task);
    }

    @Override
    public PageResponse<TaskResponse> listProjectTasks(
            Long projectId,
            TaskStatus status,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "project tasks");
        Project project = findProject(projectId);
        accessPolicy.requireProjectMember(actingUserId, project, "read", "project tasks");
        return PageResponse.from(
                taskRepository.findAllByProject_IdAndStatus(projectId, status, pageable)
                        .map(taskMapper::toResponse)
        );
    }

    @Override
    public PageResponse<TaskResponse> listTeamTasks(
            Long teamId,
            TaskStatus status,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "team tasks");
        Team team = findTeam(teamId);
        accessPolicy.requireProjectMember(actingUserId, team.getProject(), "read", "team tasks");
        return PageResponse.from(
                taskRepository.findAllByTeam_IdAndStatus(teamId, status, pageable)
                        .map(taskMapper::toResponse)
        );
    }

    @Override
    public PageResponse<TaskResponse> listAssignedTasks(Pageable pageable, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "assigned tasks");
        return PageResponse.from(
                taskRepository.findAllByAssignedUser_Id(actingUserId, pageable)
                        .map(taskMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "update", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "update");
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, task.getTeam(), "update", "task"
        );
        VersionChecker.check(Task.class, taskId, request.version(), task.getVersion());

        task.rename(request.title());
        task.changeDescription(request.description());
        task.changePriority(request.priority());
        task.reschedule(request.plannedStartDate(), request.deadline());
        task = taskRepository.saveAndFlush(task);
        recordActivity(task, requireActor(actingUserId, "update", "task"), ActivityType.TASK_UPDATED,
                "Task updated.");
        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse changeTaskStatus(
            Long taskId,
            ChangeTaskStatusRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "change status of", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "change status of");
        boolean managerOrLeader = accessPolicy.requireTaskStatusActor(
                actingUserId, task, "change status of"
        );
        VersionChecker.check(Task.class, taskId, request.version(), task.getVersion());
        validateStatusTransition(task, request.status(), managerOrLeader);

        TaskStatus previousStatus = task.getStatus();
        task.changeStatus(request.status());
        task = taskRepository.saveAndFlush(task);
        recordActivity(
                task,
                requireActor(actingUserId, "change status of", "task"),
                ActivityType.STATUS_CHANGED,
                "Status changed from " + previousStatus + " to " + request.status() + "."
        );
        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse assignTask(Long taskId, AssignTaskRequest request, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "assign", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "assign");
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, task.getTeam(), "assign", "task"
        );
        VersionChecker.check(Task.class, taskId, request.version(), task.getVersion());

        User assignee = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: id=" + request.userId()
                ));
        if (!assignee.isEnabled()) {
            throw new BusinessRuleException("Cannot assign task to a disabled user.");
        }
        if (!teamMemberRepository.existsByTeam_IdAndUser_Id(task.getTeam().getId(), assignee.getId())) {
            throw new BusinessRuleException("Assignee must be a member of the task's team.");
        }

        Long previousAssigneeId = task.getAssignedUser() == null ? null : task.getAssignedUser().getId();
        if (!assignee.getId().equals(previousAssigneeId)) {
            task.assignTo(assignee);
            task = taskRepository.saveAndFlush(task);
            recordActivity(
                    task,
                    requireActor(actingUserId, "assign", "task"),
                    ActivityType.ASSIGNEE_CHANGED,
                    "Task assigned to user " + assignee.getId() + "."
            );
        }
        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse unassignTask(
            Long taskId,
            UnassignTaskRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "unassign", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "unassign");
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, task.getTeam(), "unassign", "task"
        );
        VersionChecker.check(Task.class, taskId, request.version(), task.getVersion());

        if (task.getAssignedUser() != null) {
            task.unassign();
            task = taskRepository.saveAndFlush(task);
            recordActivity(
                    task,
                    requireActor(actingUserId, "unassign", "task"),
                    ActivityType.ASSIGNEE_CHANGED,
                    "Task unassigned."
            );
        }
        return taskMapper.toResponse(task);
    }

    @Override
    public PageResponse<TaskRequiredSkillResponse> listRequiredSkills(
            Long taskId,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "read", "task skills");
        Task task = findTask(taskId);
        accessPolicy.requireProjectMember(actingUserId, task.getProject(), "read", "task skills");
        return PageResponse.from(
                taskRequiredSkillRepository.findAllByTask_Id(taskId, pageable)
                        .map(taskRequiredSkillMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public TaskRequiredSkillResponse setRequiredSkill(
            Long taskId,
            Long skillId,
            SetTaskRequiredSkillRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireEnabledActor(actingUserId, "change required skills of", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "change required skills of");
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, task.getTeam(), "change required skills of", "task"
        );
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found: id=" + skillId));
        Optional<TaskRequiredSkill> existing =
                taskRequiredSkillRepository.findByTask_IdAndSkill_Id(taskId, skillId);
        TaskRequiredSkill requirement = existing.orElseGet(
                () -> new TaskRequiredSkill(task, skill, request.minimumProficiency())
        );
        if (existing.isPresent()) {
            requirement.changeMinimumProficiency(request.minimumProficiency());
        }
        return taskRequiredSkillMapper.toResponse(
                taskRequiredSkillRepository.saveAndFlush(requirement)
        );
    }

    @Override
    @Transactional
    public void removeRequiredSkill(Long taskId, Long skillId, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "change required skills of", "task");
        Task task = findTask(taskId);
        requireMutableTask(task, "change required skills of");
        accessPolicy.requireProjectManagerOrTeamLeader(
                actingUserId, task.getTeam(), "change required skills of", "task"
        );
        TaskRequiredSkill requirement = taskRequiredSkillRepository.findByTask_IdAndSkill_Id(taskId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Required skill not found: taskId=" + taskId + ", skillId=" + skillId
                ));
        taskRequiredSkillRepository.delete(requirement);
        taskRequiredSkillRepository.flush();
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found: id=" + projectId
                ));
    }

    private Team findTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found: id=" + teamId));
    }

    private Task findTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: id=" + taskId));
    }

    private User requireActor(Long actingUserId, String action, String resource) {
        return accessPolicy.requireEnabledActor(actingUserId, action, resource);
    }

    private void requireMutableTask(Task task, String action) {
        accessPolicy.requireProjectNotTerminal(task.getProject(), action + " task");
        if (task.getStatus() == TaskStatus.DONE || task.getStatus() == TaskStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot " + action + " task: task is " + task.getStatus() + ".");
        }
    }

    private static void validateStatusTransition(
            Task task,
            TaskStatus target,
            boolean managerOrLeader
    ) {
        TaskStatus current = task.getStatus();
        boolean memberTransition = switch (current) {
            case TODO -> target == TaskStatus.IN_PROGRESS;
            case IN_PROGRESS -> target == TaskStatus.TODO || target == TaskStatus.IN_REVIEW;
            case IN_REVIEW -> target == TaskStatus.IN_PROGRESS;
            case DONE, CANCELLED -> false;
        };
        boolean allowed = switch (current) {
            case TODO -> target == TaskStatus.IN_PROGRESS || target == TaskStatus.CANCELLED;
            case IN_PROGRESS -> target == TaskStatus.TODO
                    || target == TaskStatus.IN_REVIEW
                    || target == TaskStatus.CANCELLED;
            case IN_REVIEW -> target == TaskStatus.IN_PROGRESS
                    || target == TaskStatus.DONE
                    || target == TaskStatus.CANCELLED;
            case DONE, CANCELLED -> false;
        };
        if (!allowed || (!managerOrLeader && !memberTransition)) {
            throw new BusinessRuleException(
                    "Cannot change task status from " + current + " to " + target + "."
            );
        }
        if (current == TaskStatus.TODO
                && target == TaskStatus.IN_PROGRESS
                && task.getAssignedUser() == null) {
            throw new BusinessRuleException(
                    "Cannot move task to IN_PROGRESS without an assignee."
            );
        }
    }

    private void recordActivity(Task task, User actor, ActivityType type, String description) {
        taskActivityRepository.saveAndFlush(new TaskActivity(task, actor, type, description));
    }
}
