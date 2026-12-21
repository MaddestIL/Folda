# Folda

Файловый менеджер для Android на Kotlin и Jetpack Compose. В версии 0.1.0 можно выбрать несколько документов через системный диалог и найти нужный по части имени.

[План до версии 1.0](docs/roadmap.md) · [Архитектура](docs/architecture.md) · [Дизайн-система](docs/design-system.md)

## Как продолжить разработку

1. Сверь задачу с [дорожной картой](docs/roadmap.md) и [действующими спецификациями](openspec/specs/).
2. Найди подходящее изменение в [OpenSpec](openspec/changes/). Статус документов показывает `openspec status`, а прогресс реализации — флажки в `tasks.md`.
3. В Codex используй [Folda Pipeline](.agents/skills/folda-pipeline/SKILL.md). Порядок работы и проверки описаны в [AGENTS.md](AGENTS.md).

В проекте используется OpenSpec CLI 1.13.2. Команды для проверки плана из корня проекта доступны после установки `@fission-ai/openspec`.

```sh
openspec list
openspec list --specs
openspec validate --all --strict --no-interactive
```

## Сборка

Открой корень проекта в Android Studio. Для сборки нужны JDK 21 и Android SDK из [конфигурации приложения](app/build.gradle.kts). На Windows выполни команды в PowerShell.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

На macOS и Linux используй `./gradlew` с теми же задачами.
