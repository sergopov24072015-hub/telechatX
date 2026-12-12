# telechatX 0.4 — Appwrite edition

Это исходный Android-проект, не готовый APK. Сборка ещё не проверена в этой среде.

## Что уже заложено
- Тёмный интерфейс на Jetpack Compose.
- Регистрация и вход по email/паролю через Appwrite Android SDK.
- Выход из аккаунта.
- GitHub Actions для сборки debug APK.

## Настройка Appwrite
1. Открой https://cloud.appwrite.io/ и создай проект.
2. Выбери регион Frankfurt (если он доступен в твоём аккаунте).
3. В Appwrite Console добавь Android platform с package name: `com.telechatx.app`.
4. Скопируй Project ID из Settings.
5. В файле `app/src/main/java/com/telechatx/app/AppwriteConfig.kt` замени `PASTE_YOUR_PROJECT_ID_HERE` на свой Project ID.
6. В Auth включи Email/Password.

Endpoint для Frankfurt в этом проекте: `https://fra.cloud.appwrite.io/v1`.
Если Appwrite Console показывает другой endpoint, используй именно его.

## Сборка через GitHub
Загрузи файлы этого проекта в репозиторий `telechatX`. После push открой вкладку Actions, выбери `Build telechatX APK` и запусти workflow. APK появится в Artifacts.

## Важно
- Не публикуй Project ID вместе с секретами; Project ID сам по себе не является паролем.
- Никогда не добавляй Appwrite API key в Android-приложение или GitHub-репозиторий.
- SMS-коды, пароли и приватные ключи никому не отправляй.
- В этой версии настоящие чаты, поиск пользователей, загрузка фото, push-уведомления и телефонная авторизация ещё не реализованы. Это следующий этап после настройки Appwrite Database и правил доступа.
- Не используй приложение с реальными личными данными, пока не настроены и не проверены права доступа к базе.
