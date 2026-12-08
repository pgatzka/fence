# Structured logging

Write every log statement with the SLF4J fluent API: `log.atInfo()`,
`log.atDebug()` and so on, never `log.info(...)`, `log.debug(...)` or
the other classic methods.

- Set a constant message with `setMessage`. Do not put values into the
  message, neither with `{}` placeholders nor by concatenation.
- Pass every value with `addKeyValue`, using a camelCase key.
- Attach an exception with `setCause(e)`. Do not put `e.getMessage()`
  into the message or into a key-value.

This applies to all Java code in all modules, including test code, and
to every log level.

Why: constant messages with separate key-values keep log statements
uniform, make logs searchable and aggregatable by field, and are
emitted as separate fields by structured (JSON) log encoders.

```java
// Right
log.atError()
        .setMessage("Download failed")
        .setCause(e)
        .addKeyValue("uri", uri)
        .addKeyValue("targetPath", path)
        .log();

// Wrong
log.error("Download of {} to {} failed: {}", uri, path, e.getMessage());
```
