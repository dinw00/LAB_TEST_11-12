# Заметки — мобильное приложение (Android, Kotlin)

Проект в рамках лабораторной работы №11 курса «Методы тестирования ПО».
Простое Android-приложение для хранения заметок с локальной БД,
модульными тестами (JUnit) и UI-тестами (Espresso).

## Функциональность

- создание заметки (заголовок + текст);
- редактирование существующей заметки;
- удаление заметки;
- просмотр списка всех заметок (сортировка по дате изменения);
- локальное хранение в Room (SQLite).

## Архитектура

MVVM + Repository + Room:

```
UI (MainActivity + NoteEditActivity)
        │
        ▼
 NotesViewModel ──► NotesRepository ──► NoteDao ──► Room DB (SQLite)
```

- Kotlin 1.9, Android Gradle Plugin 8.x, minSdk 24, targetSdk 34
- Room 2.6, AndroidX Lifecycle (LiveData + ViewModel), Coroutines
- RecyclerView для списка заметок
- JUnit 4 — модульные тесты
- Espresso — UI-тесты
- AndroidX Test + Room InMemoryDatabaseBuilder — интеграционные тесты DAO

## Структура

```
app/
├── build.gradle.kts
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/example/notes/
│   │   │   ├── MainActivity.kt
│   │   │   ├── NoteEditActivity.kt
│   │   │   ├── data/
│   │   │   │   ├── Note.kt
│   │   │   │   ├── NoteDao.kt
│   │   │   │   ├── NoteDatabase.kt
│   │   │   │   └── NotesRepository.kt
│   │   │   └── ui/
│   │   │       ├── NotesAdapter.kt
│   │   │       └── NotesViewModel.kt
│   │   └── res/layout/… + values/strings.xml
│   ├── test/java/com/example/notes/
│   │   └── NotesRepositoryTest.kt      # JUnit + fake DAO
│   └── androidTest/java/com/example/notes/
│       ├── NoteDaoTest.kt              # Room in-memory
│       └── NotesUiTest.kt              # Espresso
build.gradle.kts
settings.gradle.kts
```

## Сборка и запуск

1. Открыть папку `LAB11_NotesApp` в Android Studio (Hedgehog и новее).
2. Дождаться синхронизации Gradle.
3. Подключить устройство (или запустить эмулятор API 24+).
4. Нажать **Run** (`Shift+F10`).

## Тесты

| Вид                 | Команда                                      | Где результат |
|---------------------|----------------------------------------------|---------------|
| Модульные (JUnit)   | `./gradlew test`                             | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Инструментальные    | `./gradlew connectedAndroidTest`             | `app/build/reports/androidTests/connected/index.html` |
| UI (Espresso)       | `./gradlew connectedAndroidTest`             | там же |

## Android Profiler

Снятые замеры (см. отчёт, раздел «Потребление ресурсов»):
потребление CPU, памяти, сетевой активности, батареи в ключевых
сценариях (старт, создание / редактирование / удаление заметки).

## Репозиторий

Локально: `C:\Users\pakdi\Desktop\Методы тестирования ПО\LAB11_NotesApp`.
При публикации — вставить ссылку на GitHub в текст отчёта.
