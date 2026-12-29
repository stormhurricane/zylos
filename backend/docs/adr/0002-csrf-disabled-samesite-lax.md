# 0002: CSRF protection disabled, rely on SameSite=Lax

- Status: accepted

## Context

Cookie-based authentication is exposed to cross-site request forgery: a foreign page can make the
browser send a state-changing request with the user's cookie. Spring Security enables CSRF tokens by
default.

## Decision

CSRF tokens are disabled (`csrf.disable()` in `SecurityConfig`). Protection relies on the JWT cookie
being `SameSite=Lax`: browsers do not send it on cross-site `POST`, `PUT`, `DELETE`.

## Consequences

- No token handling in the frontend, no extra header on requests.
- Blocked: cross-site POST from foreign origins.
- Not covered: requests from same-site origins (other subdomains, a compromised sibling app).
- Requests from top-level navigations with `GET` must not change state. They don't today.

## Revisit when

- Frontend and API are served from different sites (not just different ports).
- Subdomains host untrusted content.
- Before production with a shared parent domain.

Then: `CookieCsrfTokenRepository.withHttpOnlyFalse()` and the frontend sends `X-XSRF-TOKEN` on all
state-changing requests.
