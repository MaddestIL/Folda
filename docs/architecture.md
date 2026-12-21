# Архитектура Folda

## Модули

Folda собирается в четырёх Android-модулях. [MainActivity](../app/src/main/java/com/folda/app/MainActivity.kt) остаётся владельцем [HomeViewModel](../feature/home/src/main/java/com/folda/app/ui/home/HomeViewModel.kt). [HomeViewModel](../feature/home/src/main/java/com/folda/app/ui/home/HomeViewModel.kt) владеет состоянием [HomeUiState](../feature/home/src/main/java/com/folda/app/ui/home/HomeUiState.kt). Activity применяет тему один раз и передаёт `app_name` в публичный [HomeRoute(appName: String)](../feature/home/src/main/java/com/folda/app/ui/home/HomeScreen.kt).

```mermaid
graph LR
  app[":app"] --> home[":feature:home"]
  app --> theme[":core:designsystem"]
  app --> files[":data:files"]
  home --> files
```

- `:app` содержит Application, Activity, корень Hilt, манифест, `app_name`, стартовую XML-тему, значок и ресурсы запуска.
- `:feature:home` содержит вкладки, поиск, системный выбор документов, ViewModel, состояние, экранные строки, иллюстрацию и иконки.
- `:core:designsystem` предоставляет публичную [FoldaTheme](../core/designsystem/src/main/java/com/folda/app/ui/theme/FoldaTheme.kt), палитру и формы Material 3.
- `:data:files` предоставляет [FileRepository](../data/files/src/main/java/com/folda/app/data/files/FileRepository.kt), `SelectedFile`, `FileSelection` и `StorageStats`. Внутри находятся [AndroidFileRepository](../data/files/src/main/java/com/folda/app/data/files/AndroidFileRepository.kt), обработка ошибок и Hilt-привязки. Блокирующее чтение работает на внедрённом IO-диспетчере.

`checkModuleGraph` сверяет производственные project dependencies с графом выше, запрещает project dependencies в тестовых конфигурациях и ищет циклы. Задача подключена к общему `check` и поддерживает configuration cache.

## Как документ попадает в список

1. `HomeRoute` запускает системный диалог `OpenMultipleDocuments`; отмена не меняет подборку.
2. `HomeViewModel` получает URI от `HomeRoute` и вызывает `FileRepository`.
3. Репозиторий читает имя и MIME через `ContentResolver` на IO-диспетчере. После чтения успешно полученные документы объединяются по URI и сохраняются через `SavedStateHandle`; при частичном отказе ViewModel сохраняет доступные результаты и показывает предупреждение.
4. ViewModel публикует неизменяемое состояние через `StateFlow`; Compose собирает его через `collectAsStateWithLifecycle`.

В версии 0.2.0 Folda не запрашивает постоянное разрешение. При восстановлении доступ проверяется повторным чтением.

Подробные правила проектирования приведены в [переносимых Android-правилах](android-architecture-rules.md), продуктовые требования — в OpenSpec.
