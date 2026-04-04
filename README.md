## Запуск через Docker Compose

```bash
docker-compose up --build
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
