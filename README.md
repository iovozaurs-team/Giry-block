# Giry Anti-Theft v0.1.0

Прототип из Android APK-проекта и Python ADB-клиента.

## Возможности
- Локальный экран приложения с собственным кодом (это НЕ системная блокировка Android).
- Хеш кода хранится локально с солью и PBKDF2-HMAC-SHA256.
- События записываются в `files/events.jsonl`; введённые коды не сохраняются.
- После трёх неверных попыток в активном приложении запускается короткая звуковая тревога.
- Экспорт журнала через системный Storage Access Framework.
- Python CLI проверяет локальный токен и состояние ADB; debug-сборка позволяет прочитать журнал через `run-as`.

## Ограничения и безопасность
- APK не может заменить системный lock screen, получить системный PIN или незаметно блокировать устройство.
- Нет скрытого включения ADB/TCP, камеры или геолокации.
- Wireless Debugging и сопряжение выполняются вручную владельцем телефона.
- Тревога работает в активном приложении; это не гарантированная фоновая сирена.
- `run-as` доступен только в debug-сборке. Для release используйте экспорт внутри приложения.
- CLI-токен защищает от случайного запуска на том же ПК, но не заменяет ADB RSA-аутентификацию.

## Сборка APK

Требования:
- Android Studio или Android SDK
- JDK 17
- Gradle 8.9+ (Android Gradle Plugin 8.7.3)

Откройте папку проекта в Android Studio и дождитесь Gradle Sync, затем:
`Build > Build Bundle(s) / APK(s) > Build APK(s)`

Либо из корня проекта при установленном Gradle:
`gradle assembleDebug`

APK появится здесь:
`app/build/outputs/apk/debug/app-debug.apk`

Переименуйте его в `Giry-Mobile-debug.apk`, если хотите использовать имя из комплекта.

## Установка и ADB
1. Установите debug APK на свой телефон.
2. Включите Developer options и Wireless debugging вручную.
3. Сопрягите ПК через показанный Android pairing port:
   `adb pair IP:PAIRING_PORT`
4. Подключитесь через показанный Android debugging port:
   `adb connect IP:ADB_PORT`
5. Проверьте:
   `adb devices -l`

Не публикуйте pairing code, ADB-порт или приватные ADB-ключи.

## Python CLI
Нужен Python 3.10+ и Android Platform Tools (`adb` в PATH).

Windows:
`Desktop\\giry.bat status`
`Desktop\\giry.bat logs`

Или:
`python Desktop/giry.py status`
`python Desktop/giry.py logs`

При первом запуске генерируется токен в `~/.giry/token`. CLI попросит ввести его; токен не печатается в терминал.
