# Система бронирования переговорных комнат — BookRoom

## Описание проекта

BookRoom — веб-приложение для бронирования переговорных комнат в офисе. Пользователи могут просматривать доступные комнаты, фильтровать их по параметрам, бронировать на нужное время, выбирать дополнительное оборудование и оставлять отзывы. Администраторы управляют комнатами через CRUD-интерфейс.

**Тестовые аккаунты:**
- Администратор: `admin` / `admin123`
- Пользователь: `user` / `user123`

---

## Архитектура

### Технологический стек
- Java 17, Spring Boot 3.2, Spring MVC, Spring Security
- Spring Data JPA + Hibernate, PostgreSQL
- Thymeleaf, Bootstrap 5, JavaScript + jQuery + AJAX

### Структура пакетов (по фичам)

```
com.meetingroom.booking_system/
├── room/               # Комнаты
│   ├── entity/         # Room.java
│   ├── repository/     # RoomRepository.java
│   ├── service/        # RoomService.java
│   ├── controller/     # RoomController.java, AvailabilityController.java
│   ├── dto/            # RoomFilter.java
│   └── specification/  # RoomSpecification.java (CriteriaBuilder)
├── booking/            # Бронирования
│   ├── entity/         # Booking.java, BookingStatus.java
│   ├── repository/     # BookingRepository.java
│   ├── service/        # BookingService.java
│   ├── controller/     # BookingController.java
│   └── dto/            # BookingFormDto.java
├── equipment/          # Оборудование
│   ├── entity/         # Equipment.java
│   ├── repository/     # EquipmentRepository.java
│   └── controller/     # EquipmentController.java
├── user/               # Пользователи
│   ├── entity/         # User.java, UserProfile.java
│   ├── repository/     # UserRepository.java
│   ├── service/        # UserService.java
│   └── controller/     # AuthController.java
├── review/             # Отзывы
│   ├── entity/         # Review.java
│   ├── repository/     # ReviewRepository.java
│   ├── service/        # ReviewService.java
│   └── controller/     # ReviewController.java, ReviewPageController.java
├── currency/           # Курсы валют (стороннее API)
│   └── service/        # CurrencyService.java
├── config/             # SecurityConfig.java, CustomUserDetailsService.java, DataInitializer.java
└── exception/          # GlobalExceptionHandler.java, RestExceptionHandler.java, BookingConflictException.java
```

### Слои архитектуры (Controller → Service → Repository)

Каждая фича следует строгому разделению:
- **Controller** — принимает HTTP-запросы, вызывает Service, возвращает View или JSON
- **Service** — бизнес-логика (проверка пересечений бронирований, регистрация пользователей)
- **Repository** — работа с базой данных через Spring Data JPA

---

## Выполнение требований

### 1. Spring MVC + Spring Boot

Точка входа: `BookingSystemApplication.java`

Все контроллеры аннотированы `@Controller` или `@RestController` и находятся в пакетах `*/controller/`. Spring Boot автоматически настраивает встроенный Tomcat, диспетчер запросов и все компоненты MVC.

---

### 2. MVC архитектура с разделением на пакеты по фичам

Пакеты разделены по предметным областям: `room/`, `booking/`, `equipment/`, `user/`, `review/`, `currency/`. Внутри каждого пакета — разделение по слоям: `entity/`, `repository/`, `service/`, `controller/`. Такой подход называется **Feature Packages** и обеспечивает высокую связность внутри фичи и низкую связность между ними.

---

### 3. HTML5 + CSS3 + Thymeleaf

Все шаблоны находятся в `src/main/resources/templates/`. Используется общий макет через фрагмент:

**`templates/fragments/layout.html`** — базовый HTML-каркас с подключением Bootstrap 5, Bootstrap Icons, flatpickr. Все страницы подключают его через `th:replace="~{fragments/layout :: page(...)}"`

В шаблонах используется Thymeleaf — Java-код в видах полностью отсутствует. Данные передаются через `Model` из контроллера и отображаются через `th:text`, `th:each`, `th:if`, `th:href`.

Пример из `templates/rooms/detail.html`:
```html
<div class="display-6 fw-bold text-primary"
     th:text="${room.pricePerHour != null ? room.pricePerHour + ' ₽/час' : '—'}">
```

---

### 4. Работа с формами: валидация + защита от повторной отправки (PRG)

**Post-Redirect-Get паттерн** реализован во всех POST-контроллерах:

- `BookingController.java` — `POST /bookings` → `redirect:/bookings/my`
- `RoomController.java` — `POST /rooms` → `redirect:/rooms/{id}`
- `RoomController.java` — `PUT /rooms/{id}` → `redirect:/rooms/{id}`
- `RoomController.java` — `DELETE /rooms/{id}` → `redirect:/rooms`

Flash-сообщения передаются через `RedirectAttributes.addFlashAttribute()` — сообщение показывается один раз и исчезает при обновлении страницы.

**Валидация** в `AuthController.java`:
- Проверка совпадения паролей
- Минимальная длина пароля
- Проверка уникальности имени пользователя и email

**Bootstrap client-side валидация** в `templates/bookings/create.html`:
```html
<form class="needs-validation" novalidate id="bookingForm">
```

---

### 5. Аутентификация, авторизация, регистрация

**`config/SecurityConfig.java`** — конфигурация Spring Security:
```java
.requestMatchers("/login", "/register").permitAll()
.requestMatchers("/api/rooms/*/available").permitAll()
.anyRequest().authenticated()
```

Весь сайт закрыт, кроме страниц входа и регистрации. CRUD комнат доступен только роли `ROLE_ADMIN` (проверка через `sec:authorize="hasRole('ADMIN')"` в шаблонах).

**`config/CustomUserDetailsService.java`** — реализует `UserDetailsService`, загружает пользователя из БД по имени.

**`user/controller/AuthController.java`** — обрабатывает GET/POST `/register` и GET `/login`.

**`user/service/UserService.java`** — метод `registerUser()` хеширует пароль через BCrypt и автоматически создаёт `UserProfile` (O2O связь).

**`config/DataInitializer.java`** — создаёт тестовых пользователей при первом запуске.

---

### 6. Реляционная СУБД — PostgreSQL

Настройка в `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/booking_db
spring.jpa.hibernate.ddl-auto=update
```

Hibernate автоматически создаёт и обновляет таблицы на основе JPA-аннотаций. Начальные данные (оборудование) загружаются из `src/main/resources/data.sql` при старте.

---

### 7. Spring Data JPA + самостоятельные JPQL запросы + CriteriaBuilder

**Spring Data JPA** — все репозитории расширяют `JpaRepository<Entity, Long>`:
- `RoomRepository`, `BookingRepository`, `EquipmentRepository`, `UserRepository`, `ReviewRepository`

**Самостоятельные JPQL запросы** в `room/repository/RoomRepository.java`:
```java
@Query("SELECT r FROM Room r WHERE r.capacity >= :capacity")
List<Room> findByCapacityGreaterThanEqual(@Param("capacity") Integer capacity);

@Query("SELECT DISTINCT r FROM Room r JOIN r.equipmentList e WHERE e.type = :type")
List<Room> findByEquipmentType(@Param("type") String type);
```

В `booking/repository/BookingRepository.java`:
```java
@Query("""
    SELECT b FROM Booking b
    WHERE b.room.id = :roomId
      AND b.status = com.meetingroom.booking_system.booking.entity.BookingStatus.CONFIRMED
      AND b.startTime < :endTime AND b.endTime > :startTime
    """)
List<Booking> findOverlappingBookings(...);
```

**CriteriaBuilder** в `room/specification/RoomSpecification.java`:
```java
public static Specification<Room> build(RoomFilter filter) {
    return (root, query, cb) -> {
        List<Predicate> predicates = new ArrayList<>();
        if (filter.getMinCapacity() != null)
            predicates.add(cb.greaterThanOrEqualTo(root.get("capacity"), filter.getMinCapacity()));
        if (filter.getHasProjector() != null && filter.getHasProjector())
            predicates.add(cb.isTrue(root.get("hasProjector")));
        ...
    };
}
```

Используется в `RoomService.findAll(RoomFilter filter)` → вызывается при каждом запросе к `/rooms` с фильтрами.

---

### 8. Минимум 5 JPA сущностей + связи O2M, O2O, M2M

**Сущности (6 штук):**

| Сущность | Файл |
|----------|------|
| Room | `room/entity/Room.java` |
| Equipment | `equipment/entity/Equipment.java` |
| Booking | `booking/entity/Booking.java` |
| User | `user/entity/User.java` |
| UserProfile | `user/entity/UserProfile.java` |
| Review | `review/entity/Review.java` |

**Связи:**

**M2M** — `Room ↔ Equipment` (таблица `room_equipment`):
```java
// Room.java
@ManyToMany
@JoinTable(name = "room_equipment", ...)
private List<Equipment> equipmentList;

// Equipment.java
@ManyToMany(mappedBy = "equipmentList")
private List<Room> rooms;
```

**O2M** — `Room → Booking`, `Room → Review`:
```java
// Room.java
@OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
private List<Booking> bookings;

@OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Review> reviews;
```

**M2O** — `Booking → Room`, `Booking → User`, `Review → Room`, `Review → User`:
```java
// Booking.java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "room_id", nullable = false)
private Room room;
```

**O2O** — `UserProfile → User`:
```java
// UserProfile.java
@OneToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false, unique = true)
private User user;
```

---

### 9. Пагинация

Реализована в `booking/controller/BookingController.java`:
```java
@GetMapping("/my")
public String myBookings(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size, ...) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").descending());
    Page<Booking> bookingsPage = bookingService.getMyBookings(userId, pageable);
    model.addAttribute("bookingsPage", bookingsPage);
    ...
}
```

Репозиторий возвращает `Page<Booking>`, шаблон `templates/bookings/list.html` отображает навигацию по страницам с кнопками "вперёд/назад" и номерами страниц.

---

### 10. Полный CRUD для Room

Все операции в `room/controller/RoomController.java`, доступны под аккаунтом `admin`:

| Операция | HTTP метод | URL | Описание |
|----------|-----------|-----|----------|
| Read (список) | GET | `/rooms` | Список всех комнат с фильтрами |
| Read (детали) | GET | `/rooms/{id}` | Детальная страница комнаты |
| Create (форма) | GET | `/rooms/new` | Форма создания |
| Create | POST | `/rooms` | Сохранение новой комнаты |
| Update (форма) | GET | `/rooms/{id}/edit` | Форма редактирования |
| Update | PUT | `/rooms/{id}` | Сохранение изменений |
| Delete | DELETE | `/rooms/{id}` | Удаление комнаты |

---

### 11. JavaScript + jQuery + AJAX

**`static/js/availability.js`** — AJAX-проверка доступности комнаты:
- Срабатывает при выборе комнаты и времени в форме бронирования
- Отправляет GET-запрос к `/api/rooms/{id}/available?start=...&end=...`
- Показывает зелёный/красный индикатор без перезагрузки страницы
- Блокирует кнопку "Забронировать" пока комната не подтверждена как свободная

**`static/js/equipment.js`** — динамическое добавление оборудования:
- При нажатии "Добавить оборудование" делает `fetch('/api/equipment')` 
- Динамически создаёт строку с select-dropdown из полученных данных
- Проверяет дубли (одно оборудование нельзя выбрать дважды)
- Лимит — не более 5 позиций

**`static/js/calendar.js`** — датапикер на основе flatpickr:
- Инициализирует выбор даты и времени с 30-минутным шагом
- Связывает поля "начало" и "окончание" (конец не может быть раньше начала)

**`static/js/reviews.js`** — отзывы через AJAX:
- Загружает отзывы через GET `/api/reviews/room/{id}` при открытии страницы комнаты
- Отправляет новый отзыв через POST `/api/reviews` без перезагрузки страницы
- Интерактивный выбор рейтинга звёздами

jQuery подключается глобально через CDN в `templates/fragments/layout.html` и используется в `availability.js` для AJAX-запросов (`$.ajax`).

---

### 12. Обработка ошибок

**`exception/GlobalExceptionHandler.java`** (`@ControllerAdvice`) — перехватывает исключения в обычных контроллерах и возвращает кастомные HTML-страницы:
- `templates/error/403.html` — нет доступа
- `templates/error/404.html` — страница не найдена
- `templates/error/500.html` — внутренняя ошибка

**`exception/RestExceptionHandler.java`** (`@RestControllerAdvice`) — перехватывает исключения в REST-контроллерах и возвращает JSON:
```json
{
  "timestamp": "2024-06-15T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "End time must be after start time"
}
```

Дефолтных страниц ошибок от Spring Boot / Tomcat нет.

---

### 13. Стороннее API — курсы валют

**`currency/service/CurrencyService.java`** обращается к внешнему сервису `https://api.exchangerate-api.com/v4/latest/RUB` и получает актуальный курс рубля к доллару и евро.

Используется в `room/controller/RoomController.java`, метод `detail()`:
```java
double usdRate = currencyService.getUsdRate();
double priceUsd = Math.round(room.getPricePerHour().doubleValue() / usdRate * 100.0) / 100.0;
model.addAttribute("priceUsd", priceUsd);
```

На странице `/rooms/{id}` под ценой в рублях отображается эквивалент в долларах: **"≈ 17 $/час"**. Это органично вписывается в бизнес-логику — пользователь сразу видит стоимость аренды в двух валютах.

---

### 14. Spring Security

**`config/SecurityConfig.java`**:
- Открытые URL: `/login`, `/register`, `/css/**`, `/js/**`, `/api/rooms/*/available`
- Всё остальное требует аутентификации
- Form-based login с перенаправлением на `/rooms` после входа
- CSRF-защита включена (отключена только для `/api/**` для AJAX-запросов)
- Пароли хранятся в BCrypt-хеше

---

### 15. REST API

**`review/controller/ReviewController.java`**:
- `GET /api/reviews/room/{id}` — получить отзывы комнаты (JSON)
- `POST /api/reviews` — добавить отзыв (JSON)

**`room/controller/AvailabilityController.java`**:
- `GET /api/rooms/{id}/available?start=...&end=...` — проверить доступность комнаты

**`equipment/controller/EquipmentController.java`**:
- `GET /api/equipment` — список всего оборудования (используется в форме бронирования)

Все REST-эндпоинты возвращают JSON и обрабатывают ошибки через `RestExceptionHandler`.

---

### 16. Логирование

SLF4J используется во всех сервисах и контроллерах:

```java
private static final Logger log = LoggerFactory.getLogger(BookingService.class);

log.debug("Checking availability for roomId={} from {} to {}", roomId, start, end);
log.info("Booking created successfully with id: {}", saved.getId());
log.warn("Booking conflict detected for room id: {}", roomId);
log.error("Failed to create room", e);
```

Уровни: `DEBUG` — входящие запросы, `INFO` — успешные операции, `WARN` — бизнес-конфликты, `ERROR` — исключения.

---

## Бонусные требования

### Сложный SQL запрос с подзапросом (+5 баллов)

**`room/repository/RoomRepository.java`**, метод `findRoomsWithMaxActiveBookings()`:

```sql
SELECT r.* FROM rooms r
WHERE (
    SELECT COUNT(b.id) FROM bookings b
    WHERE b.room_id = r.id AND b.status = 'CONFIRMED'
) = (
    SELECT MAX(active_count) FROM (
        SELECT COUNT(b2.id) AS active_count FROM bookings b2
        WHERE b2.status = 'CONFIRMED'
        GROUP BY b2.room_id
    ) AS counts
)
```

Запрос находит комнаты с наибольшим числом подтверждённых бронирований. Используется в `HomeController.java` для блока **"Популярные комнаты"** на главной странице.

---

## Как запустить и проверить

### Запуск
```bash
# Требуется PostgreSQL с базой booking_db
# Настройки подключения в src/main/resources/application.properties

./mvnw spring-boot:run
```

### Проверка требований в браузере

| Требование | Как проверить |
|---|---|
| Регистрация | `/register` — создать нового пользователя |
| Вход / выход | `/login` — войти как `user/user123` |
| Список комнат + фильтры | `/rooms` — использовать фильтры вместимости и проектора |
| CriteriaBuilder | Любой поиск на `/rooms` вызывает `RoomSpecification` |
| Стороннее API | `/rooms/{id}` — цена отображается в рублях и долларах |
| AJAX доступность | Форма бронирования — выбрать комнату и время |
| Динамическое оборудование | Форма бронирования — кнопка "Добавить оборудование" |
| Пагинация | `/bookings/my` — при наличии более 10 бронирований |
| CRUD комнат | Войти как `admin/admin123` → на странице комнаты кнопки "Редактировать" и "Удалить" |
| Отзывы (REST + AJAX) | `/rooms/{id}` — форма отзыва внизу страницы |
| Сложный SQL | Главная страница — блок "Популярные комнаты" |
| Обработка ошибок | Перейти на `/rooms/99999` — кастомная страница 404 |
