# Business Rules

## Access and Users

- **AC-1:** Self-registration is not allowed.
- **AC-2:** Only a SYSTEM_ADMIN can create users.
- **AC-3:** The first SYSTEM_ADMIN is created at startup from environment variables in Phase 8. TODO.
- **AC-4:** SYSTEM_ADMIN can administer users, system-role assignments, and the skill catalog.
- **AC-5:** SYSTEM_ADMIN may create projects.
- **AC-6:** SYSTEM_ADMIN has no automatic access to project, team, or task data.
- **AC-7:** Global, project, and team roles are separate concepts.
- **AC-8:** System roles are seeded by migrations.
- **AC-9:** Services may list system roles and assign or remove them for users.
- **AC-10:** Services do not create or delete system roles.
- **AC-11:** The last enabled SYSTEM_ADMIN cannot be disabled or lose the SYSTEM_ADMIN role.
- **AC-12:** Every service call checks that the acting user exists and is enabled.
- **AC-13:** Disabled users cannot act, join memberships, or be assigned tasks.
- **AC-14:** Disabling a user does not remove existing memberships or task assignments.
- **AC-15:** Every project member, regardless of role, can read all data in that project.
- **AC-16:** A `UserResponse`, including email, is visible only to that user and SYSTEM_ADMIN.
- **AC-17:** Other responses show a user's display name only.
- **AC-18:** SYSTEM_ADMIN manages the skill catalog.
- **AC-19:** Any enabled user may read the skill catalog.
- **AC-20:** A user may manage their own skills.
- **AC-21:** SYSTEM_ADMIN may read any user's skills.

## Projects and Teams

- **PR-1:** Project status transitions are PLANNING to ACTIVE or CANCELLED.
- **PR-2:** Project status transitions are ACTIVE to ON_HOLD, COMPLETED, or CANCELLED.
- **PR-3:** Project status transitions are ON_HOLD to ACTIVE or CANCELLED.
- **PR-4:** Only a Project Manager may change project status.
- **PR-5:** COMPLETED and CANCELLED projects are terminal and read-only.
- **PR-6:** A terminal project does not allow changes to members, teams, tasks, or comments.
- **PR-7:** A project may become COMPLETED only when it has no open tasks.
- **PR-8:** Open task statuses are TODO, IN_PROGRESS, and IN_REVIEW.
- **PR-9:** Cancelling a project does not change its tasks.
- **PR-10:** Teams and tasks may be created only while the project is PLANNING or ACTIVE.
- **PR-11:** Every project always has at least one PROJECT_MANAGER.
- **PR-12:** A VIEWER cannot join a team.
- **PR-13:** A project member in a team cannot be changed to VIEWER.
- **PR-14:** Only a Project Manager may create a team.
- **PR-15:** A new team starts in DRAFT.
- **PR-16:** Only a Project Manager may add the first Team Leader.
- **PR-17:** A Project Manager or that team's Team Leader may activate a team.
- **PR-18:** A team may be activated only when it has exactly one TEAM_LEADER.
- **PR-19:** Replacing a team leader is one `replaceTeamLeader` operation.
- **PR-20:** Leader replacement flushes after demoting the old leader and before promoting the new leader.
- **PR-21:** A Team Leader manages only teams that they lead.

## Tasks

- **TK-1:** A task may be created only in an ACTIVE team.
- **TK-2:** A task may be created by that team's Team Leader or a Project Manager.
- **TK-3:** Only a Project Manager or that task's Team Leader may assign it.
- **TK-4:** An assigned user must be a member of the task's team.
- **TK-5:** A Project Manager or that task's Team Leader may make every allowed task status transition.
- **TK-6:** The assigned member may make only transitions marked `(M)` below.
- **TK-7:** TODO may transition to IN_PROGRESS only with an assignee `(M)`.
- **TK-8:** TODO may transition to CANCELLED.
- **TK-9:** IN_PROGRESS may transition to TODO `(M)`.
- **TK-10:** IN_PROGRESS may transition to IN_REVIEW `(M)`.
- **TK-11:** IN_PROGRESS may transition to CANCELLED.
- **TK-12:** IN_REVIEW may transition to IN_PROGRESS `(M)`.
- **TK-13:** IN_REVIEW may transition to DONE.
- **TK-14:** IN_REVIEW may transition to CANCELLED.
- **TK-15:** DONE and CANCELLED tasks are terminal.
- **TK-16:** A terminal task cannot be updated, assigned, transitioned, or have required skills changed.
