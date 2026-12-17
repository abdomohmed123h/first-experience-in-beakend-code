ALTER TABLE users
    ADD CONSTRAINT uk_users_email UNIQUE (email);

ALTER TABLE system_roles
    ADD CONSTRAINT uk_system_roles_name UNIQUE (name);

ALTER TABLE user_system_roles
    ADD CONSTRAINT uk_user_system_roles_user_id_role_id UNIQUE (user_id, role_id);

ALTER TABLE project_members
    ADD CONSTRAINT uk_project_members_project_id_user_id UNIQUE (project_id, user_id);

ALTER TABLE teams
    ADD CONSTRAINT uk_teams_project_id_name UNIQUE (project_id, name),
    ADD CONSTRAINT uk_teams_id_project_id UNIQUE (id, project_id);

ALTER TABLE team_members
    ADD CONSTRAINT uk_team_members_team_id_user_id UNIQUE (team_id, user_id);

ALTER TABLE skills
    ADD CONSTRAINT uk_skills_name UNIQUE (name);

ALTER TABLE user_skills
    ADD CONSTRAINT uk_user_skills_user_id_skill_id UNIQUE (user_id, skill_id);

ALTER TABLE task_required_skills
    ADD CONSTRAINT uk_task_required_skills_task_id_skill_id UNIQUE (task_id, skill_id);

ALTER TABLE project_required_skills
    ADD CONSTRAINT uk_project_required_skills_project_id_skill_id UNIQUE (project_id, skill_id);

ALTER TABLE projects
    ADD CONSTRAINT ck_projects_deadline_after_planned_start_date
        CHECK (planned_start_date IS NULL OR deadline IS NULL OR deadline >= planned_start_date),
    ADD CONSTRAINT ck_projects_status
        CHECK (status IN ('PLANNING', 'ACTIVE', 'ON_HOLD', 'COMPLETED', 'CANCELLED'));

ALTER TABLE teams
    ADD CONSTRAINT ck_teams_status
        CHECK (status IN ('DRAFT', 'ACTIVE'));

ALTER TABLE tasks
    ADD CONSTRAINT ck_tasks_deadline_after_planned_start_date
        CHECK (planned_start_date IS NULL OR deadline IS NULL OR deadline >= planned_start_date),
    ADD CONSTRAINT ck_tasks_status
        CHECK (status IN ('TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE', 'CANCELLED')),
    ADD CONSTRAINT ck_tasks_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT'));

ALTER TABLE project_members
    ADD CONSTRAINT ck_project_members_role
        CHECK (role IN ('PROJECT_MANAGER', 'MEMBER', 'VIEWER'));

ALTER TABLE team_members
    ADD CONSTRAINT ck_team_members_role
        CHECK (role IN ('TEAM_LEADER', 'TEAM_MEMBER'));

ALTER TABLE task_activities
    ADD CONSTRAINT ck_task_activities_activity_type
        CHECK (activity_type IN ('TASK_CREATED', 'TASK_UPDATED', 'STATUS_CHANGED', 'ASSIGNEE_CHANGED', 'COMMENT_ADDED'));

ALTER TABLE user_skills
    ADD CONSTRAINT ck_user_skills_proficiency
        CHECK (proficiency IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'));

ALTER TABLE task_required_skills
    ADD CONSTRAINT ck_task_required_skills_minimum_proficiency
        CHECK (minimum_proficiency IS NULL OR minimum_proficiency IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'));

ALTER TABLE project_required_skills
    ADD CONSTRAINT ck_project_required_skills_minimum_proficiency
        CHECK (minimum_proficiency IS NULL OR minimum_proficiency IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT')),
    ADD CONSTRAINT ck_project_required_skills_required_count_positive
        CHECK (required_count > 0);

ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_team_id_project_id
        FOREIGN KEY (team_id, project_id)
        REFERENCES teams (id, project_id)
        ON DELETE RESTRICT,
    ADD CONSTRAINT fk_tasks_team_id_assigned_user_id
        FOREIGN KEY (team_id, assigned_user_id)
        REFERENCES team_members (team_id, user_id)
        MATCH SIMPLE
        ON DELETE RESTRICT;

ALTER TABLE team_members
    ADD CONSTRAINT fk_team_members_team_id_project_id
        FOREIGN KEY (team_id, project_id)
        REFERENCES teams (id, project_id)
        ON DELETE RESTRICT,
    ADD CONSTRAINT fk_team_members_project_id_user_id
        FOREIGN KEY (project_id, user_id)
        REFERENCES project_members (project_id, user_id)
        ON DELETE RESTRICT;

CREATE UNIQUE INDEX idx_team_members_team_id_team_leader
    ON team_members (team_id)
    WHERE role = 'TEAM_LEADER';

CREATE INDEX idx_user_system_roles_role_id
    ON user_system_roles (role_id);

CREATE INDEX idx_project_members_user_id_project_id
    ON project_members (user_id, project_id);

CREATE INDEX idx_team_members_user_id
    ON team_members (user_id);

CREATE INDEX idx_team_members_project_id_user_id
    ON team_members (project_id, user_id);

CREATE INDEX idx_team_members_user_id_team_id_team_leader
    ON team_members (user_id, team_id)
    WHERE role = 'TEAM_LEADER';

CREATE INDEX idx_tasks_project_id_status
    ON tasks (project_id, status);

CREATE INDEX idx_tasks_team_id_status
    ON tasks (team_id, status);

CREATE INDEX idx_tasks_created_by_user_id
    ON tasks (created_by_user_id);

CREATE INDEX idx_tasks_assigned_user_id
    ON tasks (assigned_user_id);

CREATE INDEX idx_tasks_team_id_project_id
    ON tasks (team_id, project_id);

CREATE INDEX idx_tasks_team_id_assigned_user_id
    ON tasks (team_id, assigned_user_id);

CREATE INDEX idx_comments_task_id
    ON comments (task_id);

CREATE INDEX idx_comments_author_user_id
    ON comments (author_user_id);

CREATE INDEX idx_task_activities_task_id_created_at
    ON task_activities (task_id, created_at);

CREATE INDEX idx_task_activities_actor_user_id
    ON task_activities (actor_user_id);

CREATE INDEX idx_user_skills_skill_id
    ON user_skills (skill_id);

CREATE INDEX idx_task_required_skills_skill_id
    ON task_required_skills (skill_id);

CREATE INDEX idx_project_required_skills_skill_id
    ON project_required_skills (skill_id);
