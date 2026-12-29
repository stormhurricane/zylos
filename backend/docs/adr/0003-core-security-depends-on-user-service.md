# 0003: core.security depends on UserService and snapshot records

- Status: accepted

## Context

Spring Security needs user lookup and credentials for authentication. The user data lives in the
`features.user` package. Options: `core.security` uses the JPA entity directly, or a separate
abstraction layer with its own types and interfaces.

## Decision

- `core.security` depends on `UserService` (`findCredentials`) and on `UserCredentials`, an immutable
  snapshot record in `features.user.dto`.
- `CustomUserDetails` is built from `UserCredentials`. The entity is not visible to `core`.
- The enums `SystemRole` and `UserStatus` stay in `features.user` and are used by `core.security`.

## Consequences

- No JPA entity or lazy loading inside the security layer.
- `core` still imports from `features.user`, and `features.user.UserController` imports
  `core.security.CustomUserDetails`. The packages depend on each other in both directions.
- Changing `UserCredentials` affects `core.security`.

## Alternatives considered

- Interface in `core` (e.g. `CredentialsLookup`), implemented by `features.user`. Breaks the cycle,
  but needs its own types in `core`. Not done: the gain is small for the current size.

## Revisit when

- A second feature needs security data, or the packages need to be built or tested separately.
