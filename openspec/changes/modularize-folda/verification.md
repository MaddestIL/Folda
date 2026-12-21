# Проверка модульной миграции Folda

## Исходный проект и каталог версий

- JBR/JDK 21.0.10, Gradle Wrapper 9.5.0, AGP 9.2.1, Kotlin/Compose plugin 2.3.21, compileSdk/targetSdk 36, minSdk 26, applicationId `com.folda.app`, version `0.2.0`.
- Исходная проверка 1.1: `--offline --rerun-tasks projects :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` завершилась `BUILD SUCCESSFUL`, 52 задачи, 9 тестов (3 + 6), без пропусков. Отчёт исходного прогона сохранён координатором рядом с baseline.
- Пункт 1.3 проверен отдельно на чистой копии исходного 0.2.0 с сохранёнными исходниками и ресурсами. Команды `--offline projects :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --rerun-tasks` завершились `BUILD SUCCESSFUL`, 52 задачи, 9 тестов (3 + 6), пропусков нет. Эта проверка шла параллельно с пробной Hilt-интеграцией.
- В version catalog сохранены исходные версии. Hilt 2.60.1, KSP2 2.3.10, AndroidX Hilt 1.3.0 добавлены после проверки кешированной связки с AGP/Kotlin.

## Внедрение Hilt и перенос модулей

- Hilt/KSP сгенерировали приложение в `:app`; Application зарегистрирован, Activity использует Hilt. Владельцем `HomeViewModel` остаётся `MainActivity`, прежний FQCN и восемь ключей `SavedStateHandle` сохранены.
- Эмулятор подтвердил один экземпляр MainActivity и один `com.folda.app.ui.home.HomeViewModel` после переходов и снимка heap dump. Подборка и системный диалог восстанавливались через перезапуск процесса.
- `:data:files`, `:core:designsystem`, `:feature:home` собираются как Android libraries. Публичный API главного экрана — `HomeRoute(appName: String)`. App-owned `app_name`, launcher icon и тема запуска остаются в `:app`.

## Gradle и автоматические проверки

Последний итоговый прогон координатора: `--offline --console=plain --rerun-tasks projects checkModuleGraph :app:assembleDebug :data:files:testDebugUnitTest :feature:home:testDebugUnitTest :app:lintDebug :core:designsystem:lintDebug :data:files:lintDebug :feature:home:lintDebug` — `BUILD SUCCESSFUL`, 199 задач.

- Выполнены все 9 тестов: `ReadProviderOrNullTest` (3) и `FileCategoryRulesTest` (6), без пропусков и ошибок. Имена совпали с исходными XML.
- Lint всех четырёх модулей завершился без ошибок. Остались 11 предупреждений: 10 `GradleDependency`, одно `OldTargetApi`; версии зависимостей намеренно не обновлялись.
- `checkModuleGraph` подтвердил четыре требуемых ребра и отсутствие других. Проверка с `--configuration-cache` прошла дважды, второй раз использовала кеш. Отрицательные проверки координатора с дополнительным ребром (включая `debugRuntimeOnly`, `testImplementation` и унаследованный `sharedFiles`) возвращали код 1 с ребром/циклом; удаление обязательного `:app → :data:files` также возвращало код 1.
- `gradlew.bat` завершает процесс кодом Gradle, включая ошибочные задачи.

## Эмуляторная приёмка

Координатор проверил APK на API 37.2 emulator-5570. Исходная версия 0.2.0 была отдельно проверена на компактной ширине 320dp, масштабе шрифта 1.4, отключённых анимациях, дереве доступности и обеих темах. На ней проверены `Pho` в категории «Архивы», возврат к категории после закрытия поиска, восстановление `AlP` через «Недавние», отмена и повторный выбор `Breeze.txt`.

Модульный APK, проверенный на эмуляторе (SHA-256 `2A82DA841AAD6C67F2947330C21A5DC6C6949F438A21550EA586809D8B33F3FD`) проверен на холодный запуск, обе темы, ширину 320dp, масштаб шрифта 1.4, вкладки, поиск, отмену и частичный отказ SAF.

- Выбор `Photo` и `Alpine.zip` с завершением процесса при открытом picker восстановил оба документа и корректные категории.
- Поиск `Pho` в «Архивах», закрытие поиска вернуло активную категорию, кнопка Back показала полный список. Поиск `AlP` с главной и из «Файлов» восстановился после `HOME` и завершения процесса; через «Недавние» вернулись вкладка «Файлы», запрос и `Alpine.zip`.
- Отмена выбора оставила подборку без изменений. «Избранное» → «Файлы» сохранило состояние. Повторный выбор `Breeze.txt` проверен на исходной версии 0.2.0.
- Тестовый DocumentsProvider с длинным именем и `Denied.txt` сохранил доступные файлы и показал предупреждение о частичном отказе. После отключения провайдера имена остались в состоянии вместе с предупреждением. Этот дополнительный отказ проверен только на исходной версии 0.2.0.
- Проверка heap dump подтвердила 1 `MainActivity` и 1 `com.folda.app.ui.home.HomeViewModel`.
- Телефон и TalkBack отдельно не проверялись.

После форматирования дополнительно повторно прошли Gradle, все 9 тестов и lint. Эту пересборку на эмуляторе не запускали; сравнение dexdump показало совпадение инструкций во всех трёх изменившихся DEX.

APK `app/build/outputs/apk/debug/app-debug.apk` SHA-256: `9583A4163D2B574C6CDBA764E99DB11E8CC6B3C156047756EB10EAD7E646D4F1`.
