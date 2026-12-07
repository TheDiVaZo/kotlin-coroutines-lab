# Kotlin Coroutines Lab

За восемь занятий ты напишешь конкурентную загрузку профиля чата, научишься отменять её при выходе игрока и подключишь к Paper команду `/chatprofile`. План рассчитан на две недели по четыре занятия, примерно по 2,5 часа каждое.

## Первый запуск в IntelliJ IDEA

1. Открой корневую папку, в которой лежит `settings.gradle.kts`, и импортируй проект как Gradle.
2. Для всех восьми уроков выбери JDK 25 в настройке **Gradle JVM**. С JDK 21 можно пройти уроки 1–7, запуская задачи модулей `coroutines-lab` и `chat-profile` отдельно.
3. Открой [задание первого урока](coroutines-lab/src/main/kotlin/lab/lesson01/Warmup.kt) и [WarmupTest](coroutines-lab/src/test/kotlin/lab/lesson01/WarmupTest.kt). Прочитай условия и предскажи порядок событий. Запусти тест кнопкой рядом с именем класса или из PowerShell в корне проекта.

```powershell
.\gradlew.bat :coroutines-lab:test --tests "lab.lesson01.WarmupTest"
```

Первый запуск скачает Gradle и зависимости. В заготовке тест доходит до `TODO()` и завершается с `NotImplementedError`. Реализуй функцию и повтори запуск. В Linux и macOS используй `./gradlew`.

## Маршрут

| Урок | Что будешь делать | Где открыть задание |
|---|---|---|
| 1 | Предсказывать порядок приостановки и возобновления корутин | [Приостановка](coroutines-lab/src/main/kotlin/lab/lesson01/Warmup.kt) |
| 2 | Последовательно и конкурентно получать данные профиля | [Композиция запросов](coroutines-lab/src/main/kotlin/lab/lesson02/ProfileLoader.kt) |
| 3 | Останавливать загрузку при выходе игрока и по тайм-ауту | [Отмена](coroutines-lab/src/main/kotlin/lab/lesson03/ProfileSession.kt) |
| 4 | Сохранять обязательные данные при сбое загрузки стиля | [Обработка ошибок](coroutines-lab/src/main/kotlin/lab/lesson04/FailurePolicy.kt) |
| 5 | Публиковать прогресс загрузки нескольких профилей | [Flow](coroutines-lab/src/main/kotlin/lab/lesson05/ProfileProgress.kt) |
| 6 | Распределять запросы между обработчиками и ждать два канала | [Channel и select](coroutines-lab/src/main/kotlin/lab/lesson06/ProfileQueue.kt) |
| 7 | Ограничивать конкурентные загрузки, читать YAML и сохранять снимки в CBOR | [Синхронизация и сериализация](chat-profile/README.md) |
| 8 | Реализовать команду Paper и связать загрузку с игровой сессией | [Плагин на MCCoroutine](paper-plugin/README.md) |

[Вопросы, эксперименты и материалы к урокам 1–6](coroutines-lab/README.md). Уроки в проекте дополняют [официальный практикум Kotlin](https://kotlinlang.org/docs/coroutines-and-flows-tutorial.html). Шаги официального практикума выполняются в [его собственном проекте](https://github.com/kotlin-hands-on/intro-coroutines-flows).

## Что запускать

| Цель | Команда для PowerShell |
|---|---|
| Проверить компиляцию всех заготовок и тестов на JDK 25 | `.\gradlew.bat testClasses` |
| Проверить урок 7 | `.\gradlew.bat :chat-profile:test` |
| Проверить урок 8 после выполнения урока 7 | `.\gradlew.bat :paper-plugin:test` |
| Собрать JAR для тестового сервера Paper 26.3 | `.\gradlew.bat :paper-plugin:assemble` |
| Проверить весь курс после заполнения заготовок | `.\gradlew.bat test` |

Собранный плагин появится в `paper-plugin/build/libs/ChatProfileLab.jar`. Инструкции для проверки выхода и повторного входа игрока находятся в [уроке 8](paper-plugin/README.md).
