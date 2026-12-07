# REST Assured и Allure в Jenkins

Мини-проект на Java, REST Assured, JUnit 5 и Maven. Тесты поднимают локальный HTTP-сервер на свободном порту. Один проверяет `GET /health` и JSON `{"status":"ok"}` с кодом 200. Второй проверяет обработку отсутствующего маршрута и JSON `{"error":"not found"}` с кодом 404. Оба теста должны пройти.

## Запустить локально

Нужны JDK 17 или новее, Maven 3.9 и Git. Для первого запуска Maven нужен доступ к Maven Central или корпоративному зеркалу.

```powershell
java -version
mvn -version
mvn -B clean test
Get-ChildItem target/allure-results
```

`allure-junit5` записывает результаты тестов в JSON. `AllureRestAssured` прикладывает HTTP-запросы и ответы. `target/surefire-reports` содержит отдельные отчёты Maven Surefire.

## Загрузить в Git и запустить в Jenkins

Из папки, куда скачан `rest-assured-allure-demo.bundle`, выполните:

```powershell
git clone -b main .\rest-assured-allure-demo.bundle rest-assured-allure-demo
cd rest-assured-allure-demo
git remote set-url origin <URL-пустого-репозитория>
git push -u origin main
```

Создайте пустой репозиторий без README в GitHub, GitLab или учебном Git-сервисе. Вместо `<URL-пустого-репозитория>` укажите его URL без угловых скобок.

1. На агенте Jenkins должны быть доступны Git, JDK и Maven. Проверьте `mvn -version` в окружении агента.
2. Создайте **New Item → Pipeline**. В разделе **Pipeline** выберите **Pipeline script from SCM**, затем **Git**.
3. Укажите URL репозитория, ветку `*/main` и **Script Path** `Jenkinsfile`. Для приватного репозитория выберите Jenkins Credentials.
4. Нажмите **Build Now**. В **Console Output** найдите `Tests run: 2` и `BUILD SUCCESS`.
5. Откройте страницу конкретного запуска и скачайте артефакты из **Build Artifacts**. В них лежат JSON-файлы результатов и HTTP-вложения из `target/allure-results`.

## Посмотреть HTML-отчёт

Если установлен Allure CLI 2, из корня проекта выполните:

```powershell
allure generate target/allure-results --clean -o allure-report
allure open allure-report
```

Чтобы в Jenkins появилась ссылка **Allure Report**, установите плагин **Allure**, настройте **Allure Commandline** в **Manage Jenkins → Tools** и добавьте следующий шаг после `archiveArtifacts` внутри `post { always { ... } }`. При необходимости сгенерируйте его через **Pipeline Syntax** с выбором Allure 2 и вашей установки CLI.

```groovy
allure results: [[path: 'target/allure-results']]
```

Документация: [Allure для Jenkins](https://allurereport.org/docs/integrations-jenkins/), [Allure для REST Assured](https://allurereport.org/docs/restassured/), [архивация в Jenkins](https://www.jenkins.io/doc/pipeline/steps/core/).

## Повторить перед экзаменом

- Объясните цепочку: Jenkins берёт коммит из Git, Maven запускает JUnit, REST Assured отправляет HTTP-запросы, адаптер Allure пишет результаты, Jenkins архивирует их, Allure CLI строит HTML.
- Измените ожидаемый статус в `healthReturnsOk` с 200 на 201, сделайте коммит и запустите Jenkins снова. Ожидайте красный билд и сохранённые результаты. В отчёте или JSON найдите фактический HTTP-статус и сообщение проверки. Верните 200 и убедитесь, что следующий прогон зелёный.
- Если артефактов нет, сначала откройте **Console Output** и проверьте checkout, доступность Maven, загрузку зависимостей и число запущенных тестов. Затем проверьте путь `target/allure-results` и наличие `allure.properties`.
