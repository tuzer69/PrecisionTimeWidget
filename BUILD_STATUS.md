# Статус сборки

## Итог: сборка работает ✅

APK успешно собирается как локально (`./gradlew assembleDebug`), так и в GitHub Actions.

- **Репозиторий:** https://github.com/tuzer69/PrecisionTimeWidget
- **Workflow:** `.github/workflows/build.yml`
- **Артефакт:** `precision-time-widget-debug` (Actions → нужный run → Artifacts)

## Что было исправлено

Изначально проект не собирался. Причины и решения:

| Проблема | Решение |
|---|---|
| `@mipmap/ic_launcher` в манифесте, но папки `mipmap-*` пустые | Добавлены adaptive icons: `mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml`, векторный `drawable/ic_launcher_foreground.xml` |
| Код использует `kotlinx.coroutines`, но зависимости нет | Добавлена `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1` |
| `android.enableAapt2=false` в `gradle.properties` | Опция удалена (устарела в AGP 8) |
| AGP 8.1.0 не поддерживает `compileSdk 34` | AGP обновлён до **8.7.3**, Kotlin до **2.0.21**, Gradle до **8.14.3** |
| Устаревшие версии AndroidX | Обновлены до версий, совместимых с compileSdk 34 |
| `gradle-wrapper.jar` не проходил валидацию | Wrapper перегенерирован через `./gradlew wrapper` |
| Workflow использовал отключённые actions (`upload-artifact@v3`) | Обновлено на `checkout@v4`, `setup-java@v5`, `setup-gradle@v4`, `upload-artifact@v4` |
| `android-actions/setup-android@v3` падал на пакете `tools` | Шаг убран, используется предустановленный SDK раннера + прямой вызов `sdkmanager` |

## Как получить APK

### Через GitHub Actions

1. Откройте https://github.com/tuzer69/PrecisionTimeWidget/actions
2. Выберите последний успешный run «Build APK»
3. Скачайте артефакт `precision-time-widget-debug`

### Локально

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Требуется JDK 17+ и Android SDK (compileSdk 34). Путь к SDK указывается в `local.properties`.
