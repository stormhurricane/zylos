# Backend Architecture

Overview of structure and dependency rules. Decisions and their reasons are in [docs/adr/](docs/adr/).

## Layers

```
Controller  →  Service  →  Repository
   (HTTP)      (logic)      (JPA)
```

- Controllers are thin: map HTTP to service calls.
- Services return DTOs (records), never entities.
- The `User` entity has no setters. State changes go through domain methods.
- Dependencies are injected through constructors (`@RequiredArgsConstructor`).

## Packages

- `auth`: login, logout, registration endpoints and orchestration.
- `features.user`: user domain. `UserService` is the only entry point to user data.
- `core`: cross-cutting infrastructure (security, config, exception handling).

## Dependency rules

- `features` may use `core` for infrastructure (exceptions, config).
- `auth` uses `features.user` through `UserService` and DTOs. It does not touch repositories or entities.
- `core.security` uses `features.user` (`UserService`, `UserCredentials`, `SystemRole`, `UserStatus`).
  This is an accepted coupling, see [ADR 0003](docs/adr/0003-core-security-depends-on-user-service.md).
- `features.user` uses `core.security.CustomUserDetails` for the authenticated principal.
- The `User` entity is not visible outside `features.user`.

## Request flow

- **Register:** `AuthController` → `AuthService` → `UserService.register(NewUser)`. The service checks
  uniqueness, hashes the password, creates and saves the user.
- **Login:** `AuthService` → `AuthenticationManager` → `CustomUserDetailsService` →
  `UserService.findCredentials`. On success a JWT cookie is set and the user profile is returned.
- **Authenticated request:** `JwtAuthenticationFilter` reads the cookie, verifies the token, loads the
  user and sets the `SecurityContext`.

## Known limitations

Tracked as issues, not described here in detail: account status is not enforced yet, logout does not
revoke tokens server-side, schema is managed by `ddl-auto: update`.
