# CreditScheduleBot

Telegram-бот @CreditScheduleBot на Java для расчета графика погашения кредита.

Бот умеет:
- рассчитывать аннуитетные и дифференцированные платежи;
- сохранять запросы пользователей в PostgreSQL;
- показывать историю запросов;
- показывать базовую аналитику для менеджера.

## Стек

- Java 21+
- Gradle
- TelegramBots
- PostgreSQL
- Docker Compose

## Команды бота

- `/start` - приветствие и список команд
- `/calculate` - новый расчет кредита
- `/history` - история запросов пользователя
- `/manager` - вход менеджера
- `/analytics` - аналитика для менеджера

## Структура проекта

- `src/main/java/org/example/bot` - логика Telegram-бота и состояние диалога
- `src/main/java/org/example/calculator` - калькуляторы платежей
- `src/main/java/org/example/db` - подключение к базе данных
- `src/main/java/org/example/db/dao` - работа с запросами к БД
- `src/main/java/org/example/db/model` - модели данных
- `src/main/java/org/example/util` - форматирование вывода
- `scripts/init.sql` - создание таблиц в PostgreSQL
- `pg-docker-compose.yaml` - запуск PostgreSQL в Docker

## Настройка

Создай файл `.env` в корне проекта:

```env
BOT_USERNAME=your_bot_username
BOT_TOKEN=your_bot_token
```

## Запуск PostgreSQL

```bash
docker compose -f pg-docker-compose.yaml up -d
```

Если база уже была создана раньше и нужно полностью пересоздать ее с новой схемой:

```bash
docker compose -f pg-docker-compose.yaml down
rm -rf data/postgres-data
docker compose -f pg-docker-compose.yaml up -d
```

## Запуск приложения

```bash
./gradlew run
```

Для проверки компиляции:

```bash
./gradlew compileJava
```

## Данные для менеджера

- логин: `admin`
- пароль: `admin`

## Как работает бот

1. Пользователь вводит сумму кредита.
2. Затем вводит срок в месяцах.
3. Затем процентную ставку.
4. Затем выбирает тип платежа.
5. Бот рассчитывает график и сохраняет запрос в базу.

