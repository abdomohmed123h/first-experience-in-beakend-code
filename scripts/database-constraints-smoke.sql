-- Run against an empty, migrated PostgreSQL database:
-- psql -v ON_ERROR_STOP=1 -d <temporary-database> -f scripts/database-constraints-smoke.sql
-- All fixture rows are rolled back when the script finishes.

BEGIN;

INSERT INTO users (id, email, password_hash, display_name, enabled, created_at, updated_at, version)
VALUES
    (910001, 'smoke-creator@example.test', 'not-a-real-password-hash', 'Smoke Creator', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (910002, 'smoke-member@example.test', 'not-a-real-password-hash', 'Smoke Member', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (910003, 'smoke-outsider@example.test', 'not-a-real-password-hash', 'Smoke Outsider', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (910004, 'smoke-new-member@example.test', 'not-a-real-password-hash', 'Smoke New Member', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (910005, 'smoke-second-leader@example.test', 'not-a-real-password-hash', 'Smoke Second Leader', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO projects (id, name, status, created_at, updated_at, version)
VALUES
    (920001, 'Smoke Project One', 'PLANNING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (920002, 'Smoke Project Two', 'PLANNING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO project_members (id, project_id, user_id, role, created_at)
VALUES
    (925001, 920001, 910001, 'PROJECT_MANAGER', CURRENT_TIMESTAMP),
    (925002, 920001, 910002, 'MEMBER', CURRENT_TIMESTAMP),
    (925003, 920002, 910003, 'MEMBER', CURRENT_TIMESTAMP),
    (925004, 920001, 910004, 'MEMBER', CURRENT_TIMESTAMP),
    (925005, 920001, 910005, 'MEMBER', CURRENT_TIMESTAMP);

INSERT INTO teams (id, project_id, name, status, created_at, updated_at, version)
VALUES
    (930001, 920001, 'Smoke Team One', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (930002, 920002, 'Smoke Team Two', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO team_members (id, team_id, project_id, user_id, role, created_at)
VALUES
    (935001, 930001, 920001, 910001, 'TEAM_LEADER', CURRENT_TIMESTAMP),
    (935002, 930001, 920001, 910002, 'TEAM_MEMBER', CURRENT_TIMESTAMP),
    (935003, 930002, 920002, 910003, 'TEAM_LEADER', CURRENT_TIMESTAMP);

INSERT INTO skills (id, name, created_at, updated_at, version)
VALUES (950001, 'Smoke Skill', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

DO $$
DECLARE
    actual_constraint TEXT;
BEGIN
    INSERT INTO teams (id, project_id, name, status, created_at, updated_at, version)
    VALUES (930003, 920001, 'Smoke Composite Target Team', 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
    RAISE NOTICE 'PASS: teams (id, project_id) unique target accepts a valid team';

    INSERT INTO tasks (
        id, project_id, team_id, created_by_user_id, title, status, priority,
        created_at, updated_at, version
    )
    VALUES (940001, 920001, 930001, 910001, 'Valid team/project task', 'TODO', 'MEDIUM',
            CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
    RAISE NOTICE 'PASS: task team/project composite foreign key accepts a matching pair';

    INSERT INTO tasks (
        id, project_id, team_id, created_by_user_id, assigned_user_id, title, status, priority,
        created_at, updated_at, version
    )
    VALUES (940002, 920001, 930001, 910001, 910002, 'Valid team assignee', 'TODO', 'MEDIUM',
            CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
    RAISE NOTICE 'PASS: task team/assignee composite foreign key accepts a team member';

    INSERT INTO team_members (id, team_id, project_id, user_id, role, created_at)
    VALUES (935004, 930001, 920001, 910004, 'TEAM_MEMBER', CURRENT_TIMESTAMP);
    RAISE NOTICE 'PASS: team/project and project-member composite foreign keys accept a valid membership';

    BEGIN
        INSERT INTO users (id, email, password_hash, display_name, enabled, created_at, updated_at, version)
        VALUES (910006, 'smoke-creator@example.test', 'not-a-real-password-hash', 'Duplicate Email',
                TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected duplicate email to fail';
    EXCEPTION
        WHEN unique_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'uk_users_email' THEN
                RAISE EXCEPTION 'Expected uk_users_email, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: duplicate email rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO tasks (
            id, project_id, team_id, created_by_user_id, title, status, priority,
            created_at, updated_at, version
        )
        VALUES (940003, 920002, 930001, 910003, 'Wrong project team', 'TODO', 'MEDIUM',
                CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected task team/project mismatch to fail';
    EXCEPTION
        WHEN foreign_key_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'fk_tasks_team_id_project_id' THEN
                RAISE EXCEPTION 'Expected fk_tasks_team_id_project_id, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: task team/project mismatch rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO tasks (
            id, project_id, team_id, created_by_user_id, assigned_user_id, title, status, priority,
            created_at, updated_at, version
        )
        VALUES (940004, 920001, 930001, 910001, 910003, 'Non-member assignee', 'TODO', 'MEDIUM',
                CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected non-member assignee to fail';
    EXCEPTION
        WHEN foreign_key_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'fk_tasks_team_id_assigned_user_id' THEN
                RAISE EXCEPTION 'Expected fk_tasks_team_id_assigned_user_id, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: non-member assignee rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO team_members (id, team_id, project_id, user_id, role, created_at)
        VALUES (935005, 930001, 920001, 910003, 'TEAM_MEMBER', CURRENT_TIMESTAMP);
        RAISE EXCEPTION 'Expected non-project member in team to fail';
    EXCEPTION
        WHEN foreign_key_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'fk_team_members_project_id_user_id' THEN
                RAISE EXCEPTION 'Expected fk_team_members_project_id_user_id, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: team member without project membership rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO team_members (id, team_id, project_id, user_id, role, created_at)
        VALUES (935005, 930001, 920001, 910005, 'TEAM_LEADER', CURRENT_TIMESTAMP);
        RAISE EXCEPTION 'Expected second team leader to fail';
    EXCEPTION
        WHEN unique_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'idx_team_members_team_id_team_leader' THEN
                RAISE EXCEPTION 'Expected idx_team_members_team_id_team_leader, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: second team leader rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO project_required_skills (
            id, project_id, skill_id, required_count, created_at
        )
        VALUES (960001, 920002, 950001, 0, CURRENT_TIMESTAMP);
        RAISE EXCEPTION 'Expected non-positive required_count to fail';
    EXCEPTION
        WHEN check_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'ck_project_required_skills_required_count_positive' THEN
                RAISE EXCEPTION 'Expected ck_project_required_skills_required_count_positive, received %',
                    actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: required_count = 0 rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO projects (
            id, name, status, planned_start_date, deadline, created_at, updated_at, version
        )
        VALUES (920003, 'Invalid Project Dates', 'PLANNING', DATE '2026-03-02', DATE '2026-03-01',
                CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected reversed project dates to fail';
    EXCEPTION
        WHEN check_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'ck_projects_deadline_after_planned_start_date' THEN
                RAISE EXCEPTION 'Expected ck_projects_deadline_after_planned_start_date, received %',
                    actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: project deadline before planned start rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO tasks (
            id, project_id, team_id, created_by_user_id, title, status, priority,
            planned_start_date, deadline, created_at, updated_at, version
        )
        VALUES (940005, 920001, 930001, 910001, 'Invalid Task Dates', 'TODO', 'MEDIUM',
                DATE '2026-03-02', DATE '2026-03-01', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected reversed task dates to fail';
    EXCEPTION
        WHEN check_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'ck_tasks_deadline_after_planned_start_date' THEN
                RAISE EXCEPTION 'Expected ck_tasks_deadline_after_planned_start_date, received %',
                    actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: task deadline before planned start rejected by %', actual_constraint;
    END;

    BEGIN
        INSERT INTO projects (id, name, status, created_at, updated_at, version)
        VALUES (920004, 'Invalid Enum', 'NOT_A_STATUS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
        RAISE EXCEPTION 'Expected invalid enum text to fail';
    EXCEPTION
        WHEN check_violation THEN
            GET STACKED DIAGNOSTICS actual_constraint = CONSTRAINT_NAME;
            IF actual_constraint <> 'ck_projects_status' THEN
                RAISE EXCEPTION 'Expected ck_projects_status, received %', actual_constraint;
            END IF;
            RAISE NOTICE 'PASS: invalid enum text rejected by %', actual_constraint;
    END;
END
$$;

ROLLBACK;
