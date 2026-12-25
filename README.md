# Лабораторная работа 6

## Цель работы

Нужно сделать простое веб-приложение «Справочник клиентов» на Jakarta Servlet API и встроенном Jetty. Приложение показывает список клиентов на HTML-странице и даёт REST API для работы с клиентами в формате JSON.

## Алгоритм работы, описание методов

Программа запускается из класса `Main`. Там создаётся сервер Jetty на порту 8080, регистрируются фильтр и сервлеты, после чего сервер начинает принимать запросы.

Данные клиента хранятся в классе `Client`: поля `id`, `name` и `email`. Доступ к данным идёт через интерфейс `ClientDao`. Сервлеты не работают с DAO напрямую, они вызывают `ClientService`.

Все запросы сначала проходят через `LoggingFilter`. Потом `ClientPageServlet` отдаёт HTML-страницу, а `ClientApiServlet` обрабатывает REST-запросы и возвращает JSON.

## Структура проекта

- `Main` — запускает Jetty, создаёт сервис и регистрирует фильтр и сервлеты.
- `Client` — модель клиента.
- `ClientDao` — интерфейс доступа к данным.
- `InMemoryClientDao` — хранит клиентов в памяти.
- `ClientService` — интерфейс бизнес-операций.
- `ClientServiceImpl` — реализация сервиса, внутри вызывает DAO.
- `ClientPageServlet` — страница `/clients`.
- `ClientApiServlet` — REST API `/api/clients`.
- `LoggingFilter` — пишет в консоль информацию о каждом запросе.
- `templates/clients.html` — шаблон Thymeleaf.

## Реализация DAO

Я выбрал `InMemoryClientDao`. Клиенты лежат в `ConcurrentHashMap`, поэтому несколько потоков могут одновременно читать и менять список. Новый id выдаётся через `AtomicLong`.

- `findAll()` возвращает всех клиентов, если никого нет — пустой список;
- `findById(id)` ищет клиента по id;
- `save(client)` сохраняет нового клиента или обновляет существующего;
- `deleteById(id)` удаляет клиента и возвращает `true`, если запись была.

JDBC в этой работе не использовался.

## HTML-страница

`GET /clients` открывает страницу со списком клиентов.

![Список клиентов](report/clients.png)

## HTTP-запросы и ответы CRUD

Получить всех клиентов:

```
GET /api/clients
HTTP/1.1 200 OK
[{"id":1,"name":"Иван","email":"ivan@mail.ru"},{"id":2,"name":"Анна","email":"anna@mail.ru"},{"id":3,"name":"Петр","email":"petr@mail.ru"}]
```

Получить клиента по id:

```
GET /api/clients/1
HTTP/1.1 200 OK
{"id":1,"name":"Иван","email":"ivan@mail.ru"}
```

Если клиента нет:

```
GET /api/clients/99
HTTP/1.1 404 Not Found
```

Создать клиента:

```
POST /api/clients
{"name":"Maria","email":"maria@mail.ru"}

HTTP/1.1 201 Created
{"id":4,"name":"Maria","email":"maria@mail.ru"}
```

Обновить клиента:

```
PUT /api/clients/1
{"name":"Ivan Petrov","email":"ivan.petrov@mail.ru"}

HTTP/1.1 200 OK
{"id":1,"name":"Ivan Petrov","email":"ivan.petrov@mail.ru"}
```

Удалить клиента:

```
DELETE /api/clients/3
HTTP/1.1 204 No Content
```

Если удалять несуществующего клиента:

```
DELETE /api/clients/99
HTTP/1.1 404 Not Found
```

## Примеры JSON-ответов

Список клиентов:

```json
[
  {"id":1,"name":"Иван","email":"ivan@mail.ru"},
  {"id":2,"name":"Анна","email":"anna@mail.ru"},
  {"id":3,"name":"Петр","email":"petr@mail.ru"}
]
```

Один клиент:

```json
{"id":1,"name":"Иван","email":"ivan@mail.ru"}
```

Созданный клиент:

```json
{"id":4,"name":"Maria","email":"maria@mail.ru"}
```

## Журнал LoggingFilter

Фильтр пишет метод, адрес, время начала, длительность, счётчик сессии и общий счётчик.

```
GET /clients start=1798207523593 duration=370ms session=1 total=1 thread=qtp1632392469-41
GET /api/clients start=1798207526527 duration=30ms session=1 total=2 thread=qtp1632392469-32
GET /api/clients/1 start=1798207526698 duration=2ms session=1 total=3 thread=qtp1632392469-33
POST /api/clients start=1798207526797 duration=23ms session=1 total=5 thread=qtp1632392469-35
PUT /api/clients/1 start=1798207526865 duration=1ms session=1 total=6 thread=qtp1632392469-36
DELETE /api/clients/3 start=1798207526910 duration=0ms session=1 total=7 thread=qtp1632392469-37
GET /clients start=1798207530449 duration=1ms session=1 total=13 thread=qtp1632392469-32
GET /clients start=1798207530475 duration=1ms session=2 total=14 thread=qtp1632392469-33
GET /clients start=1798207530500 duration=1ms session=1 total=15 thread=qtp1632392469-34
```

По логам видно, что у одной сессии счётчик стал 2, а у другой сессии снова 1. Общий счётчик при этом только растёт.

## Эксперимент с конкурентной обработкой

Я почти одновременно отправил три запроса на `GET /api/clients/analyze`. Каждый запрос занял около 3 секунд:

```
request code_time=200 3.004483 elapsed_ms=3029
request code_time=200 3.007009 elapsed_ms=3034
request code_time=200 3.005421 elapsed_ms=3030
```

В журнале видно, что запросы шли в разных потоках и пересекались по времени:

```
analyze start thread=qtp1632392469-40 time=2026-12-25T17:05:27.235112
analyze start thread=qtp1632392469-30 time=2026-12-25T17:05:27.324918500
analyze start thread=qtp1632392469-54 time=2026-12-25T17:05:27.404590300
analyze end thread=qtp1632392469-40 time=2026-12-25T17:05:30.236003200
GET /api/clients/analyze start=1798207527235 duration=3002ms session=1 total=10 thread=qtp1632392469-40
analyze end thread=qtp1632392469-30 time=2026-12-25T17:05:30.328337700
GET /api/clients/analyze start=1798207527324 duration=3005ms session=1 total=11 thread=qtp1632392469-30
analyze end thread=qtp1632392469-54 time=2026-12-25T17:05:30.406236900
GET /api/clients/analyze start=1798207527403 duration=3004ms session=1 total=12 thread=qtp1632392469-54
```

Если бы запросы шли строго по очереди, три вызова заняли бы около 9 секунд. Здесь все три закончились примерно за 3 секунды, значит Jetty обрабатывал их параллельно.

## Выводы

В работе получилось запустить веб-приложение на встроенном Jetty, сделать HTML-страницу и REST API. Сервлеты работают через сервисный слой, а данные хранятся в потокобезопасном DAO. Фильтр показал разницу между сессией пользователя и общим счётчиком приложения. Эксперимент подтвердил, что один сервлет может обслуживать несколько запросов сразу, поэтому общее состояние нужно хранить потокобезопасно.
