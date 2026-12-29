# 0006: User creation lives in UserService

- Status: accepted

## Context

Registration logic (uniqueness checks, password hashing, role rules such as "ADMIN cannot be created",
the initial status of teachers) was in `AuthService`. The domain rules were split from the user
domain.

## Decision

- `UserService.register(NewUser)` performs all checks, hashing, creation and saving. It is
  `@Transactional`.
- `NewUser` is a record in `features.user.dto` with raw password and role. `auth` maps
  `RegisterRequest` to `NewUser`. `features.user` does not import `auth` types.
- A race on the unique constraint (check passed, insert failed) is mapped to
  `UserAlreadyExistsException` (409).
- `AuthService` only handles login, logout and cookies, and delegates registration.

## Consequences

- Domain rules sit next to the entity and the service that owns it.
- `AuthService` no longer depends on `User`, `UserRepository` or `PasswordEncoder`.
- Anything that creates users (admin tools, seeders) must go through `UserService.register`.
