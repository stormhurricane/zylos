# 0005: Fixed English locale, no JVM-wide default

- Status: accepted

## Context

`BackendApplication` called `Locale.setDefault(Locale.ENGLISH)` in a `@PostConstruct`. That changes
the default locale of the whole JVM, including libraries and tests, and runs only after the bean
context has started.

## Decision

- Remove `Locale.setDefault`.
- `spring.web.locale: en` with `spring.web.locale-resolver: fixed`. The request locale is always
  English, regardless of `Accept-Language`.
- Code that formats numbers, dates or case-converts passes an explicit `Locale`.

## Consequences

- No hidden global state.
- API messages are always English.
- Spring's own messages (e.g. Bean Validation defaults without a custom `message`) are English.

## Revisit when

- Translations are needed. Then switch to `ACCEPT_HEADER` (the Spring default), add
  `messages_xx.properties` and use `MessageSource`.
