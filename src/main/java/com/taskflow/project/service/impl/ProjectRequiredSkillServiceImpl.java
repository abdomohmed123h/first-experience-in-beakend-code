package com.taskflow.project.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.project.dto.request.SetProjectRequiredSkillRequest;
import com.taskflow.project.dto.response.ProjectRequiredSkillResponse;
import com.taskflow.project.entity.Project;
import com.taskflow.project.entity.ProjectRequiredSkill;
import com.taskflow.project.mapper.ProjectRequiredSkillMapper;
import com.taskflow.project.repository.ProjectRepository;
import com.taskflow.project.repository.ProjectRequiredSkillRepository;
import com.taskflow.project.service.ProjectRequiredSkillService;
import com.taskflow.skill.entity.Skill;
import com.taskflow.skill.repository.SkillRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectRequiredSkillServiceImpl implements ProjectRequiredSkillService {

    private final ProjectRepository projectRepository;
    private final ProjectRequiredSkillRepository requiredSkillRepository;
    private final SkillRepository skillRepository;
    private final ProjectRequiredSkillMapper requiredSkillMapper;
    private final AccessPolicy accessPolicy;

    public ProjectRequiredSkillServiceImpl(
            ProjectRepository projectRepository,
            ProjectRequiredSkillRepository requiredSkillRepository,
            SkillRepository skillRepository,
            ProjectRequiredSkillMapper requiredSkillMapper,
            AccessPolicy accessPolicy
    ) {
        this.projectRepository = projectRepository;
        this.requiredSkillRepository = requiredSkillRepository;
        this.skillRepository = skillRepository;
        this.requiredSkillMapper = requiredSkillMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PageResponse<ProjectRequiredSkillResponse> listRequiredSkills(
            Long projectId,
            Pageable pageable,
            Long actingUserId
    ) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectMember(actingUserId, project, "read", "project required skills");
        return PageResponse.from(
                requiredSkillRepository.findAllByProject_Id(projectId, pageable)
                        .map(requiredSkillMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public ProjectRequiredSkillResponse setRequiredSkill(
            Long projectId,
            Long skillId,
            SetProjectRequiredSkillRequest request,
            Long actingUserId
    ) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "manage", "project required skills");
        accessPolicy.requireProjectNotTerminal(project, "change project required skills");
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found: id=" + skillId));

        ProjectRequiredSkill requiredSkill = requiredSkillRepository
                .findByProject_IdAndSkill_Id(projectId, skillId)
                .map(existing -> {
                    existing.changeRequiredCount(request.requiredCount());
                    existing.changeMinimumProficiency(request.minimumProficiency());
                    return existing;
                })
                .orElseGet(() -> new ProjectRequiredSkill(
                        project, skill, request.requiredCount(), request.minimumProficiency()
                ));
        return requiredSkillMapper.toResponse(requiredSkillRepository.saveAndFlush(requiredSkill));
    }

    @Override
    @Transactional
    public void removeRequiredSkill(Long projectId, Long skillId, Long actingUserId) {
        Project project = findProject(projectId);
        accessPolicy.requireProjectManager(actingUserId, project, "remove", "project required skills");
        accessPolicy.requireProjectNotTerminal(project, "remove project required skill");
        ProjectRequiredSkill requiredSkill = requiredSkillRepository
                .findByProject_IdAndSkill_Id(projectId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project required skill not found: projectId=" + projectId + ", skillId=" + skillId
                ));
        requiredSkillRepository.delete(requiredSkill);
        requiredSkillRepository.flush();
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: id=" + projectId));
    }
}
