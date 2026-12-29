# 0001: Stateless JWT in httpOnly cookie

- Status: accepted

## Context

The frontend and the API need an authenticated session. Options: server-side sessions, or a
stateless JWT in a header or cookie.

## Decision

Stateless JWT (HS256, `jjwt`) stored in the cookie `jwt`:
`httpOnly`, `sameSite=lax`, `path=/`, `secure` set from config (`JWT_COOKIE_SECURE`, default `true`).

## Consequences

- No server-side session state, horizontal scaling is simple.
- JavaScript cannot read the token (`httpOnly`), which limits token theft via XSS.
- A token cannot be revoked before expiry. Logout only clears the cookie. A copied token stays valid
  until `JWT_EXPIRATION_MS` (default 24 h).
- `secure` must be `true` in production. Local HTTP requires `JWT_COOKIE_SECURE=false` (profile `local`).

## Revisit when

- Immediate revocation is needed (password change, account block). Options: a token version on the
  user checked in the filter, or a denylist. Either adds a DB read per request.
