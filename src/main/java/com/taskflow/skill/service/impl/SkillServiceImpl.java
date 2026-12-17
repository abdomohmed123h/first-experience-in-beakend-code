package com.taskflow.skill.service.impl;

import com.taskflow.authorization.AccessPolicy;
import com.taskflow.common.exception.DuplicateResourceException;
import com.taskflow.common.exception.ResourceNotFoundException;
import com.taskflow.common.response.PageResponse;
import com.taskflow.skill.dto.request.CreateSkillRequest;
import com.taskflow.skill.dto.request.SetUserSkillRequest;
import com.taskflow.skill.dto.request.UpdateSkillRequest;
import com.taskflow.skill.dto.response.SkillResponse;
import com.taskflow.skill.dto.response.UserSkillResponse;
import com.taskflow.skill.entity.Skill;
import com.taskflow.skill.entity.UserSkill;
import com.taskflow.skill.mapper.SkillMapper;
import com.taskflow.skill.mapper.UserSkillMapper;
import com.taskflow.skill.repository.SkillRepository;
import com.taskflow.skill.repository.UserSkillRepository;
import com.taskflow.skill.service.SkillService;
import com.taskflow.user.entity.User;
import com.taskflow.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillMapper skillMapper;
    private final UserSkillMapper userSkillMapper;
    private final AccessPolicy accessPolicy;

    public SkillServiceImpl(
            SkillRepository skillRepository,
            UserSkillRepository userSkillRepository,
            UserRepository userRepository,
            SkillMapper skillMapper,
            UserSkillMapper userSkillMapper,
            AccessPolicy accessPolicy
    ) {
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.skillMapper = skillMapper;
        this.userSkillMapper = userSkillMapper;
        this.accessPolicy = accessPolicy;
    }

    @Override
    @Transactional
    public SkillResponse createSkill(CreateSkillRequest request, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "create", "skills");
        if (skillRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Skill already exists.");
        }
        Skill skill = new Skill(request.name(), request.description());
        return skillMapper.toResponse(skillRepository.saveAndFlush(skill));
    }

    @Override
    @Transactional
    public SkillResponse updateSkill(Long skillId, UpdateSkillRequest request, Long actingUserId) {
        accessPolicy.requireSystemAdmin(actingUserId, "update", "skills");
        Skill skill = findSkill(skillId);
        checkVersion(skillId, request.version(), skill.getVersion());

        skillRepository.findByName(request.name())
                .filter(existing -> !Objects.equals(existing.getId(), skill.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Skill already exists.");
                });

        skill.rename(request.name());
        skill.changeDescription(request.description());
        return skillMapper.toResponse(skillRepository.saveAndFlush(skill));
    }

    @Override
    public SkillResponse getSkill(Long skillId, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "view", "skills");
        return skillMapper.toResponse(findSkill(skillId));
    }

    @Override
    public PageResponse<SkillResponse> listSkills(Pageable pageable, Long actingUserId) {
        accessPolicy.requireEnabledActor(actingUserId, "list", "skills");
        return PageResponse.from(skillRepository.findAll(pageable).map(skillMapper::toResponse));
    }

    @Override
    @Transactional
    public UserSkillResponse setUserSkill(
            Long userId,
            Long skillId,
            SetUserSkillRequest request,
            Long actingUserId
    ) {
        accessPolicy.requireSelf(actingUserId, userId, "manage", "your own skills");
        User user = findUser(userId);
        Skill skill = findSkill(skillId);
        UserSkill userSkill = userSkillRepository.findByUser_IdAndSkill_Id(userId, skillId)
                .map(existing -> {
                    existing.changeProficiency(request.proficiency());
                    return existing;
                })
                .orElseGet(() -> new UserSkill(user, skill, request.proficiency()));
        return userSkillMapper.toResponse(userSkillRepository.saveAndFlush(userSkill));
    }

    @Override
    @Transactional
    public void removeUserSkill(Long userId, Long skillId, Long actingUserId) {
        accessPolicy.requireSelf(actingUserId, userId, "remove", "your own skills");
        UserSkill userSkill = userSkillRepository.findByUser_IdAndSkill_Id(userId, skillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User skill not found: userId=" + userId + ", skillId=" + skillId
                ));
        userSkillRepository.delete(userSkill);
        userSkillRepository.flush();
    }

    @Override
    public PageResponse<UserSkillResponse> listUserSkills(
            Long userId,
            Pageable pageable,
            Long actingUserId
    ) {
        accessPolicy.requireSelfOrSystemAdmin(actingUserId, userId, "view", "user skills");
        findUser(userId);
        return PageResponse.from(
                userSkillRepository.findAllByUser_Id(userId, pageable).map(userSkillMapper::toResponse)
        );
    }

    private Skill findSkill(Long skillId) {
        return skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found: id=" + skillId));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));
    }

    private static void checkVersion(Long skillId, Long requestedVersion, Long currentVersion) {
        if (!Objects.equals(requestedVersion, currentVersion)) {
            throw new ObjectOptimisticLockingFailureException(Skill.class, skillId);
        }
    }
}
