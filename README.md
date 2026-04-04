# Spring RSS Reader

Простая RSS-читалка на `Spring MVC` без `Spring Boot`.

Стек:
- `Spring MVC`
- `Thymeleaf`
- `Spring JDBC`
- `Liquibase`
- `PostgreSQL`
- `Docker`

## Требования

- `Java 17`
- `Maven 3.9+`
- `Docker` и `docker-compose` для контейнерного запуска
- `Tomcat 10.1+` для локального деплоя `WAR`

## Запуск через Docker Compose

Из корня проекта:

```bash
docker-compose up --build
```

После запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

База данных PostgreSQL:

- `host`: `localhost`
- `port`: `5432`
- `database`: `rss_reader`
- `username`: `rss_user`
- `password`: `rss_password`

Остановка:

```bash
docker-compose down
```

Остановка с удалением volume базы:

```bash
docker-compose down -v
```

## Локальная сборка

Собрать проект:

```bash
mvn clean package
```

Готовый артефакт:

```text
target/spring-rss-reader.war
```

## Локальный запуск через Tomcat

1. Поднимите PostgreSQL любым удобным способом.
2. Создайте базу `rss_reader`.
3. Передайте приложению параметры подключения через переменные окружения:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/rss_reader
export DB_USERNAME=rss_user
export DB_PASSWORD=rss_password
```

4. Скопируйте `target/spring-rss-reader.war` в каталог `webapps` вашего `Tomcat 10.1+`.
5. Запустите Tomcat.

Приложение будет доступно по адресу:

```text
http://localhost:8080/spring-rss-reader
```

Если переименовать `WAR` в `ROOT.war`, приложение откроется на:

```text
http://localhost:8080
```

## Полезные команды

Тесты:

```bash
mvn test
```

Сборка без тестов:

```bash
mvn -DskipTests package
```

## Что умеет приложение

- регистрация и вход пользователя
- хеширование пароля с солью
- защита URL через `Servlet Filter`
- добавление и удаление RSS-источников
- автоматическая подгрузка новых постов при открытии ленты
- просмотр общей ленты с пагинацией
- отдельная страница поста
- централизованная обработка ошибок
