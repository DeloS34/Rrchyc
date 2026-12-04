# Scriptly — Scriptable для Android

Пишите JavaScript прямо на телефоне и превращайте его в виджеты домашнего экрана.
Стиль — iOS-минимализм (светлая/тёмная тема), API — близкий к [Scriptable](https://scriptable.app).

## Стек
- Kotlin + Jetpack Compose (Material3, но с iOS-палитрой и скруглениями)
- JS-движок: **QuickJS** (`app.cash.quickjs`, ES2020, async/await)
- Виджеты: **Jetpack Glance** (`GlanceAppWidget`) + WorkManager (обновление каждые 15 мин)
- Архитектура: MVVM + разделение `domain` / `data` / `engine` / `widget` / `ui`

## Структура
```
app/src/main
├── AndroidManifest.xml
├── assets/
│   ├── runtime/scriptable.js     # JS-API (ListWidget, Request, Device, Color, Font, ...)
│   └── examples/HelloWidget.js   # пример рабочего виджета
├── res/xml/script_widget_info.xml
└── kotlin/app/scriptly
    ├── ScriptlyApp.kt
    ├── domain/Script.kt          # модель + интерфейс репозитория
    ├── data/FileScriptRepository.kt   # скрипты = файлы .js, экспорт в zip
    ├── engine/                   # NativeBridge (интерфейс), AndroidBridge (Android API), ScriptRunner
    ├── widget/                   # ScriptWidget (Glance), Receiver, Updater/Worker, ConfigActivity, WidgetModel
    └── ui/                       # MainActivity, theme, ScriptListScreen, EditorScreen, подсветка/автодополнение
```

## Сборка
1. Откройте папку в Android Studio (Koala+ / JDK 17). Gradle wrapper не включён — Studio предложит
   его создать, либо выполните `gradle wrapper --gradle-version 8.9`.
2. `./gradlew installDebug` (minSdk 26).

## Как добавить скрипт
- «+» на главном экране → редактор. Автосохранение на каждое изменение.
- «Import» — загрузить `.js`; «Export» — zip со всеми скриптами; «Share» в редакторе — отправить код.
- Модули: скрипт `Lib` с `module.exports = {...}` подключается через `const lib = importModule("Lib")`.

## Как создать виджет
1. Напишите скрипт, который строит `ListWidget` и вызывает `Script.setWidget(w)` (см. `HelloWidget`).
2. Нажмите ▶ Run — увидите консоль и ошибки.
3. Долгий тап по домашнему экрану → Виджеты → **Scriptly** → выберите скрипт.

## Реализованное JS-API
`ListWidget` (`addText/addSpacer/addStack`), `Color`, `Font`, `Script.setWidget`, `Request` (`loadString/loadJSON`),
`Device`, `Pasteboard`/`Clipboard`, `Notification`, `Location.current()`, `CalendarEvent.today()/between()`,
`FileManager.local()`, `Safari.open()`, `importModule()`, `console`.

## Roadmap
- Виджетные элементы: `addImage`, `addDate`, `DrawContext`, ширина/высота стеков, градиенты
- Reminders, Contacts, Photos, Keychain, `WebView`, `UITable`, `Alert`, `QuickLook`
- Запрос runtime-разрешений из приложения (сейчас — только проверка)
- Триггеры: расписание (WorkManager), Intent/URL-схема `scriptly://run/<name>`, Tasker
- Превью виджета в редакторе, отладчик (breakpoints), поиск/замена, Tree-sitter подсветка
- Галерея и шеринг виджетов по ссылке, облачная синхронизация
- Свой фон/иконка приложения, тесты

> Заметка: QuickJS выполняет микрозадачи (Promise) после `evaluate`; все нативные вызовы синхронные,
> поэтому `await` работает без event loop. Для таймеров (`Timer`) понадобится свой loop.
