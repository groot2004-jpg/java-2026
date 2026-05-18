# Meeting Room Booking System

## Описание проекта
Комадная Домашка в университете. Система бронирования переговорных комнат для использования в офисе. Пользователи могут просматривать доступные комнаты, бронировать их на определенное время, добавлять оборудование и управлять своими бронированиями.

## Технологический стек
- **Java 17** или **21**
- **Spring Boot 3.2.x**
- **Spring MVC** - контроллеры и REST API
- **Spring Data JPA** + **Hibernate** - работа с БД
- **Spring Security** - аутентификация и авторизация
- **PostgreSQL** / **MySQL** - реляционная СУБД
- **Thymeleaf** - шаблонизатор для HTML
- **Bootstrap 5** + **CSS3** - фронтенд
- **JavaScript** + **jQuery** + **AJAX** - динамические запросы
- **Maven** - сборка проекта

## Структура пакетов (по фичам)
com.meetingroom.booking_system/
├── room/ # Комнаты (вся логика комнат)
│ ├── entity/
│ ├── repository/
│ ├── service/
│ └── controller/
├── equipment/ # Оборудование
│ ├── entity/
│ ├── repository/
│ └── service/
├── booking/ # Бронирования
│ ├── entity/
│ ├── repository/
│ ├── service/
│ └── controller/
├── user/ # Пользователи (делает участник B)
│ ├── entity/
│ ├── repository/
│ ├── service/
│ └── controller/
├── config/ # Конфигурации (Security и др.)
└── exception/ # Глобальная обработка ошибок


## Сущности JPA

| Сущность | Связи | Ответственный |
|----------|-------|---------------|
| `Room` | M2M → Equipment, O2M → Booking | Участник A |
| `Equipment` | M2M → Room | Участник A |
| `Booking` | M2O → Room, M2O → User | Участник A |
| `User` | O2M → Booking | Участник B |
| `Review` | O2O/M2O → Room, O2M → User | Участник B |

## Распределение задач по участникам

### Участник A (Backend & Core Business Logic)
**Задачи:**
- [x] Сущности Room, Booking, Equipment
- [x] Связи: O2M, M2M, M2O
- [ ] Репозитории: Spring Data JPA + JPQL запросы
- [ ] CriteriaBuilder для фильтрации комнат
- [ ] CRUD для Room
- [ ] Бизнес-логика бронирования (проверка пересечений времени)
- [ ] Пагинация для списка бронирований
- [ ] Сложный SQL запрос с подзапросом (бонус +5)

### Участник B (Security, User Management & Integration)
**Задачи:**
- [ ] Сущности User, Review
- [ ] Spring Security (регистрация, логин, роли)
- [ ] Стороннее API (курсы валют)
- [ ] REST API для отзывов
- [ ] Логирование (SLF4J)
- [ ] Глобальная обработка ошибок (@ControllerAdvice)

### Участник C (Frontend, AJAX & Client-Side Logic)
**Задачи:**
- [ ] Верстка всех страниц (HTML5, CSS3, Bootstrap)
- [ ] Thymeleaf шаблоны
- [ ] AJAX проверка доступности комнаты
- [ ] JavaScript для динамического добавления оборудования
- [ ] Валидация форм + защита от повторной отправки (PRG)
- [ ] Клиент для REST API отзывов
- [ ] Календарь/выбор даты

## API Endpoints

### Room (делает участник A)
| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/rooms` | Список всех комнат |
| GET | `/rooms/{id}` | Детали комнаты |
| POST | `/rooms` | Создать комнату (CRUD) |
| PUT | `/rooms/{id}` | Обновить комнату (CRUD) |
| DELETE | `/rooms/{id}` | Удалить комнату (CRUD) |
| GET | `/api/rooms/{id}/available` | Проверить доступность (для AJAX) |

### Booking (делает участник A)
| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/bookings` | Создать бронирование |
| GET | `/bookings/my` | Мои бронирования (с пагинацией) |
| DELETE | `/bookings/{id}` | Отменить бронирование |

### User & Security (делает участник B)
| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/login` | Страница входа |
| GET | `/register` | Страница регистрации |
| POST | `/register` | Регистрация пользователя |
| GET | `/api/reviews/room/{id}` | Получить отзывы (REST) |
| POST | `/api/reviews` | Добавить отзыв (REST) |

## Требования к проверке

### Обязательные (50 баллов)
- [ ] Spring MVC + Spring Boot
- [ ] MVC архитектура с разделением по пакетам
- [ ] HTML5 + CSS3 + шаблонизатор (Thymeleaf)
- [ ] Аутентификация, авторизация, регистрация
- [ ] Реляционная СУБД (PostgreSQL/MySQL)
- [ ] Spring Data JPA + ручные JPQL запросы
- [ ] Минимум 5 JPA сущностей
- [ ] Связи O2M, O2O, M2M
- [ ] Пагинация
- [ ] Полный CRUD для одной сущности
- [ ] JavaScript + jQuery + AJAX
- [ ] Обработка ошибок (без дефолтных страниц)
- [ ] Стороннее API
- [ ] Spring Security
- [ ] REST API для одной сущности
- [ ] Логирование

### Бонусные баллы
- [ ] Стороннее API через okhttp (без библиотек-оберток) - +5
- [ ] Войти через соцсети - +10
- [ ] Сложный SQL запрос с подзапросом - +5
- [ ] Использование Jira/Яндекс Трекер - +5

## Запуск проекта

```bash
# Клонировать репозиторий
git clone <your-repo-url>

# Перейти в папку проекта
cd booking-system

# Запустить приложение
./mvnw spring-boot:run

## Rules

- Never launch the application (neither backend nor frontend)
- Build the application (frontend and backend) to verify that the code compiles; review the result and fix the code if needed
- Don't push and don't commit anything by yourself
- always use team agent for tasks
- always use context7 for getting actual knowledges