# Автотесты Wikipedia

Проект проверяет сайт Wikipedia и Android-приложение Wikipedia.

Веб-тесты на Selenium открывают https://www.wikipedia.org, переходят на английскую Wikipedia, ищут статьи и проверяют заголовок и текст. Мобильные тесты на Appium открывают приложение, ищут статью Selenium (software), сверяют заголовок и прокручивают страницу до раздела References.

## Окружение

Проверено на:

- JDK 17
- Google Chrome (в этом прогоне - Chrome for Testing 159.0.8154.59, headless)
- Node.js и npm, они нужны для Appium
- Android SDK: platform-tools, emulator, platforms;android-34, build-tools;34.0.0, system-images;android-34;google_apis;arm64-v8a
- эмулятор `wiki_api34`, устройство `emulator-5554`
- Appium 2.19.0 и драйвер uiautomator2 4.2.9
- APK Wikipedia `50625-r-2026-12-14`, пакет `org.wikipedia`, activity `org.wikipedia.main.MainActivity`
- ChromeDriver 113.0.5672.63 для WebView эмулятора API 34 (версия WebView 113.0.5672.136)

Зависимости подтягивает Gradle, отдельно ставить их не нужно:

- Selenium Java 4.55.0
- WebDriverManager 5.9.2
- TestNG 7.10.2
- Appium Java Client 10.1.1

Сборка - Gradle 8.11.1 через Wrapper.

## Параметры

Файл `src/test/resources/config.properties`:

- `web.baseUrl` - адрес сайта, по умолчанию https://www.wikipedia.org
- `web.headless` - `true` запускает Chrome без окна. Чтобы видеть браузер, поставьте `false`
- `web.chromeBinary` - путь к Chrome, если он не установлен в системе. Пустое значение значит системный Chrome
- `appium.serverUrl` - адрес Appium, по умолчанию http://127.0.0.1:4723
- `android.deviceName` - имя устройства, для эмулятора `emulator-5554`
- `android.appPackage` и `android.appActivity` - пакет и activity Wikipedia
- `android.app` - путь к APK. Если приложение уже стоит на устройстве, оставьте пустым
- `android.chromedriver` - путь к ChromeDriver, который подходит к WebView эмулятора

Те же пути можно передать переменными окружения `CHROME_BINARY` и `ANDROID_CHROMEDRIVER`. Они важнее значений из файла.

## Веб-тесты

Нужны JDK 17 и Chrome.

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew test
```

На машине с Homebrew OpenJDK 17:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
./gradlew test
```

Отчет: `build/reports/tests/test/index.html`.

Сценарии:

1. Главная страница открывается, в заголовке есть Wikipedia, поле поиска видно.
2. Ссылка English открывает https://en.wikipedia.org, на странице есть содержимое.
3. Поиск статей `Selenium (software)` и `Java (programming language)`. Заголовок статьи совпадает с запросом. Набор данных задан через TestNG DataProvider.
4. У открытой статьи виден основной текст.

Язык поиска на портале явно ставится в English: иначе сайт может увести запрос в локальную Wikipedia.

## Мобильные тесты

### 1. Android SDK и эмулятор

Поставьте command-line tools и примите лицензии:

```bash
yes | sdkmanager --licenses
sdkmanager "platform-tools" "emulator" "platforms;android-34" "build-tools;34.0.0" "system-images;android-34;google_apis;arm64-v8a"
```

Создайте эмулятор и запустите его:

```bash
echo no | avdmanager create avd -n wiki_api34 -k "system-images;android-34;google_apis;arm64-v8a" -d pixel_6
emulator -avd wiki_api34
```

Дождитесь загрузки:

```bash
adb wait-for-device
adb shell getprop sys.boot_completed
```

Команда должна напечатать `1`.

### 2. APK Wikipedia

Скачайте стабильную сборку с официального каталога Wikimedia:

https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk

Установите ее на эмулятор:

```bash
adb install -r wikipedia-50625-r-2026-12-14.apk
```

Пакет: `org.wikipedia`. Стартовая activity: `org.wikipedia.main.MainActivity`.

### 3. ChromeDriver для WebView

Образ API 34 содержит Android System WebView 113. Проверьте версию:

```bash
adb shell dumpsys package com.google.android.webview | grep versionName
```

Для 113.0.5672.x подходит ChromeDriver 113.0.5672.63:

https://chromedriver.storage.googleapis.com/113.0.5672.63/chromedriver_mac_arm64.zip

На Linux скачайте `chromedriver_linux64.zip` той же версии, на Windows - `chromedriver_win32.zip`. Распакуйте архив и укажите путь к файлу `chromedriver` в `android.chromedriver` или в `ANDROID_CHROMEDRIVER`.

Заголовок статьи и раздел References находятся внутри WebView. Без подходящего ChromeDriver эти две проверки не запустятся.

### 4. Appium

```bash
npm install -g appium@2
appium driver install uiautomator2@4.2.9
appium --address 127.0.0.1 --port 4723
```

Драйвер новее 4.2.9 требует Appium 3 или 4. Для Appium 2 нужна именно ветка 4.2.x.

### 5. Запуск

Эмулятор загружен, приложение установлено, Appium слушает порт 4723.

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_CHROMEDRIVER=/path/to/chromedriver
./gradlew mobileTest
```

Отчет: `build/reports/tests/mobileTest/index.html`.

Сценарии:

1. После стартовых экранов виден главный экран: вкладки Home и Search.
2. Поиск `Selenium (software)` открывает статью с тем же заголовком.
3. Страница статьи прокручивается до раздела References, заголовок раздела виден.

Команда `./gradlew test` мобильные тесты не запускает. Для них есть отдельная задача `mobileTest`, потому что без эмулятора и Appium они не могут пройти.

## Структура

- `base` - чтение настроек, запуск Chrome и Appium
- `pages.web` - страницы сайта
- `pages.mobile` - экраны приложения
- `tests.web` и `tests.mobile` - сценарии TestNG

Локаторы и действия лежат в классах страниц. В тестах остаются вызовы этих действий и проверки.
