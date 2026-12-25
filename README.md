# Logger

A simple logger for Java with colored output, template-based line formatting and
Throwable rendering.

## Requirements

- JDK 25 or newer
- HighIq

## Build

```Bash
./gradlew build
```

## Usage

```Java
import dev.aide.logger.Log;
import dev.aide.logger.LogLevelEnum;
import dev.aide.logger.Logger;

private static Log LOG = new Log();
private static Logger LOGGER = LOG.getLogger("my-mod"); // or log.getLogger(MyClass.class)

logger.info("Started in {} ms", 42);
logger.warn("Retrying {}/{}", 3, 5);
logger.error("Failed to load file: {}", path, exception);
logger.debug("Loaded {} entries", count);
logger.trace("Cache hit for key {}", key);
logger.fatal("Unrecoverable state");
```

Levels: `INFO`, `WARN`, `ERROR`, `DEBUG`, `TRACE`, `FATAL`. By default `INFO`,
`WARN`, `ERROR` and `FATAL` are enabled, while `DEBUG` and `TRACE` are disabled.

### Configuration

System properties (read once when `Log` is initialized):

| Property     | Default | Description                     |
|--------------|---------|---------------------------------|
| `Log.color`  | `true`  | Enable ANSI color output        |
| `Log.info`   | `true`  | Enable `INFO` output            |
| `Log.warn`   | `true`  | Enable `WARN` output            |
| `Log.error`  | `true`  | Enable `ERROR` output           |
| `Log.debug`  | `false` | Enable `DEBUG` output           |
| `Log.trace`  | `false` | Enable `TRACE` output           |
| `Log.fatal`  | `true`  | Enable `FATAL` output           |

The same settings can be changed at runtime through `LogInterface`:

```Java
log.set(LogLevelEnum.DEBUG, true);
log.setColor(false);
boolean debugEnabled = log.isEnable(LogLevelEnum.DEBUG);
boolean colorEnabled = log.isEnableColor();
```

### Message formatting

Messages use `{}` placeholders. The value `{}` is printed as-is; a few number
formats are also supported:

| Placeholder | Example             | Output       |
|-------------|---------------------|--------------|
| `{}`        | `{}` with `3.14159` | `3.14159`    |
| `{.2f}`     | `{.2f}` with `3.14159` | `3.14`    |
| `{,.2f}`    | `{,.2f}` with `1234.5` | `1,234.50` |
| `{d}`       | `{d}` with `42.6`   | `43`         |
| `{,d}`      | `{,d}` with `1234567` | `1,234,567` |

Escape literal braces with `\{`, and literal backslashes with `\\`.

If the last argument is a `Throwable`, it is used as the exception to render
instead of being consumed by a placeholder:

```Java
logger.error("Request failed", exception);
```

### Templates

Line output is rendered from a template. Available expressions are
`${level}`, `${handle}`, `${message}`, `${thread}`, `${time:<pattern>}`,
`${color:<name>}`, `${color256:<0-255>}`, `${colorRgb:<r>,<g>,<b>}` and
`${style:<name>}`. `TemplateParse.render(template, vars, useColor)` can be used
for custom templates.

## License

MIT

## Import

```Groovy
// Jitpack
implementation "ci.pc.aide:Logger:1.0.0"
// or
implementation "com.github.AideTeam:Logger:1.0.0"
```
