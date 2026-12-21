# Архитектура Folda

Приложение собрано в одном модуле `:app`. [MainActivity](../app/src/main/java/com/folda/app/MainActivity.kt) создаёт зависимости через фабрику `ViewModel` и открывает Compose-интерфейс.

## Как документ попадает в список

1. [HomeRoute](../app/src/main/java/com/folda/app/ui/home/HomeScreen.kt) запускает системный диалог `OpenMultipleDocuments`. При отмене список сохраняется.
2. [HomeViewModel](../app/src/main/java/com/folda/app/ui/home/HomeViewModel.kt) получает URI, включает индикатор загрузки и обращается к [FileRepository](../app/src/main/java/com/folda/app/data/files/FileRepository.kt).
3. [AndroidFileRepository](../app/src/main/java/com/folda/app/data/files/AndroidFileRepository.kt) читает имена через `ContentResolver` на диспетчере ввода-вывода. Успешные результаты и признак ошибки возвращаются вместе.
4. Модель экрана объединяет записи по URI, применяет текущий запрос, сортирует имена и публикует [HomeUiState](../app/src/main/java/com/folda/app/ui/home/HomeUiState.kt) через `StateFlow`. Compose получает обновления через `collectAsStateWithLifecycle`.

`SavedStateHandle` помогает восстановить запрос, имена, URI и признак ошибки при пересоздании экрана. Для длительного доступа к документам требуется отдельная проверка разрешения от провайдера.

## Когда пересмотреть структуру

| Задача | Решение, которое стоит оценить |
| --- | --- |
| Навигация между разделами | Navigation 3 и область жизни общего состояния поиска |
| Избранное и история | Room для записей, DataStore для пользовательских настроек |
| Первая распаковка ZIP | Изолировать обработку архива от Android. Выделить `:core:archive`, если это упростит JVM-тесты и повторное использование. |
| Общая работа с папками | Выделить `:core:storage` для доступа через Storage Access Framework, когда он потребуется нескольким разделам. |
| Рост числа экранов и фоновых задач | Оценить Hilt и разделение на `:feature:files` и `:feature:archives` по фактическим зависимостям. |

Решение и причины выбора фиксируем в `design.md` соответствующего изменения. После реализации обновляем описание действующей архитектуры.
