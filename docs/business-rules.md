# Business Rules

## Access and Users

- Self-registration is not allowed.
- Only a SYSTEM_ADMIN can create users.
- The first SYSTEM_ADMIN is created at startup from environment variables in Phase 8. TODO.
- SYSTEM_ADMIN can administer users, system-role assignments, and the skill catalog.
- SYSTEM_ADMIN may create projects.
- SYSTEM_ADMIN has no automatic access to project, team, or task data.
- Global, project, and team roles are separate concepts.
- System roles are seeded by migrations.
- Services may list system roles and assign or remove them for users.
- Services do not create or delete system roles.
- The last enabled SYSTEM_ADMIN cannot be disabled or lose the SYSTEM_ADMIN role.
- Every service call checks that the acting user exists and is enabled.
- Disabled users cannot act, join memberships, or be assigned tasks.
- Disabling a user does not remove existing memberships or task assignments.
- Every project member, regardless of role, can read all data in that project.
- A `UserResponse`, including email, is visible only to that user and SYSTEM_ADMIN.
- Other responses show a user's display name only.
- SYSTEM_ADMIN manages the skill catalog.
- Any enabled user may read the skill catalog.
- A user may manage their own skills.
- SYSTEM_ADMIN may read any user's skills.

## Projects and Teams

- Project status transitions are PLANNING to ACTIVE or CANCELLED.
- Project status transitions are ACTIVE to ON_HOLD, COMPLETED, or CANCELLED.
- Project status transitions are ON_HOLD to ACTIVE or CANCELLED.
- Only a Project Manager may change project status.
- COMPLETED and CANCELLED projects are terminal and read-only.
- A terminal project does not allow changes to members, teams, tasks, or comments.
- A project may become COMPLETED only when it has no open tasks.
- Open task statuses are TODO, IN_PROGRESS, and IN_REVIEW.
- Cancelling a project does not change its tasks.
- Teams and tasks may be created only while the project is PLANNING or ACTIVE.
- Every project always has at least one PROJECT_MANAGER.
- A VIEWER cannot join a team.
- A project member in a team cannot be changed to VIEWER.
- Only a Project Manager may create a team.
- A new team starts in DRAFT.
- Only a Project Manager may add the first Team Leader.
- A Project Manager or that team's Team Leader may activate a team.
- A team may be activated only when it has exactly one TEAM_LEADER.
- Replacing a team leader is one `replaceTeamLeader` operation.
- Leader replacement flushes after demoting the old leader and before promoting the new leader.
- A Team Leader manages only teams that they lead.

## Tasks

- A task may be created only in an ACTIVE team.
- A task may be created by that team's Team Leader or a Project Manager.
- Only a Project Manager or that task's Team Leader may assign it.
- An assigned user must be a member of the task's team.
- A Project Manager or that task's Team Leader may make every allowed task status transition.
- The assigned member may make only transitions marked `(M)` below.
- TODO may transition to IN_PROGRESS only with an assignee `(M)`.
- TODO may transition to CANCELLED.
- IN_PROGRESS may transition to TODO `(M)`.
- IN_PROGRESS may transition to IN_REVIEW `(M)`.
- IN_PROGRESS may transition to CANCELLED.
- IN_REVIEW may transition to IN_PROGRESS `(M)`.
- IN_REVIEW may transition to DONE.
- IN_REVIEW may transition to CANCELLED.
- DONE and CANCELLED tasks are terminal.
- A terminal task cannot be updated, assigned, transitioned, or have required skills changed.
