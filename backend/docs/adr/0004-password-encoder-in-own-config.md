# 0004: PasswordEncoder bean in its own configuration class

- Status: accepted

## Context

`UserService` needs a `PasswordEncoder` to hash passwords at registration. The bean was first defined
in `SecurityConfig`. That produced a cycle:

`UserService` → `PasswordEncoder` → `SecurityConfig` → `JwtAuthenticationFilter` →
`CustomUserDetailsService` → `UserService`

Spring failed at startup with "Requested bean is currently in creation".

## Decision

The `PasswordEncoder` bean is defined in `core.config.PasswordConfig`, not in `SecurityConfig`.

## Consequences

- The cycle is broken without changing the filter or the service.
- `SecurityConfig` no longer defines the encoder. Anyone looking for it must check `PasswordConfig`.

## Rule

Do not move the `PasswordEncoder` bean back into `SecurityConfig`, and do not make
`SecurityConfig` depend on services that depend on the encoder.
