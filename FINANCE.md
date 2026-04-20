# Finance API — Frontend Reference

Базовый URL: `/api/v1/finance`  
Swagger UI: `/swagger-ui.html`  
Все запросы требуют заголовок `Authorization: Bearer <token>` (кроме `/api/v1/auth/login`).

---

## Общие соглашения

### Формат ответа

Все ответы оборачиваются в единую оболочку:

```jsonc
// Успех
{ "success": true, "data": { ... } }

// Ошибка
{ "success": false, "message": "описание", "errors": ["field: reason"] }
```

### Типы дат

| Тип | Формат | Пример |
|-----|--------|--------|
| Дата | `YYYY-MM-DD` | `"2025-01-25"` |
| Дата+время | ISO 8601 | `"2025-01-25T10:30:00+03:00"` |

### HTTP статусы

| Код | Когда |
|-----|-------|
| 200 | Успешный GET / PUT |
| 201 | Успешный POST (создание) |
| 204 | Успешный DELETE (тело пустое) |
| 400 | Ошибка валидации |
| 401 | Нет/невалидный токен |
| 403 | Нет прав |
| 404 | Ресурс не найден |
| 500 | Серверная ошибка |

---

## Справочник enum-ов

```ts
type AccountType   = "CASH" | "DEBIT" | "CREDIT_CARD" | "CREDIT_LOAN"
type Direction     = "IN" | "OUT"
type Category      = "SALARY" | "DIVIDEND" | "INTEREST" | "LOAN_PAYMENT" |
                     "CARD_PAYMENT" | "LOAN_ISSUED" | "LOAN_RECEIVED" | "TRANSFER" | "OTHER"
type LoanStatus    = "ACTIVE" | "PAID" | "OVERDUE"
type PaymentStatus = "PENDING" | "PAID" | "OVERDUE"
type AssetType     = "SECURITIES" | "PRECIOUS_METALS" | "REAL_ESTATE" | "VEHICLE" | "OTHER"
type Liquidity     = "HIGH" | "MEDIUM" | "LOW"
type Granularity   = "MONTH" | "DAY"
type Frequency     = "ONCE" | "DAILY" | "WEEKLY" | "MONTHLY" | "YEARLY"
type DayOfWeek     = "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY"
```

**Значения `Direction` для отображения:**
- `IN` → приход (зелёный), `OUT` → расход (красный)

**Значения `AccountType` для отображения:**
- `CASH` — наличные
- `DEBIT` — дебетовый счёт / вклад / депозит
- `CREDIT_CARD` — кредитная карта (баланс отрицательный = долг)
- `CREDIT_LOAN` — кредит / ипотека (баланс отрицательный = остаток долга)

**Примечание по балансу:**  
Счета типов `CREDIT_CARD` и `CREDIT_LOAN` имеют отрицательный `balance` когда есть задолженность. Например, долг по кредитной карте 50 000 ₽ → `balance: -50000`.

---

## Аутентификация

### POST /api/v1/auth/login

Запрос:
```json
{
  "email": "user@example.com",
  "password": "secret123"
}
```

Ответ `200`:
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGci...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": "uuid",
      "email": "user@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "role": "ADMIN",
      "createdAt": "2025-01-01T00:00:00+03:00"
    }
  }
}
```

Токен хранить в `localStorage` / `sessionStorage`, передавать в каждом запросе:
```
Authorization: Bearer eyJhbGci...
```

---

## Сводка капитала

### GET /finance/summary

Главный экран — агрегированная картина капитала.

Ответ `200`:
```json
{
  "success": true,
  "data": {
    "netWorth": 1250000.00,
    "cash": {
      "total": 320000.00
    },
    "debt": {
      "total": -480000.00,
      "creditCards": -80000.00,
      "loans": -400000.00
    },
    "issuedLoans": {
      "total": 150000.00,
      "overdue": 0.00
    },
    "liquidAssets": {
      "total": 1260000.00,
      "byLiquidity": {
        "high": 260000.00,
        "medium": 0.00,
        "low": 1000000.00
      }
    },
    "upcoming30Days": {
      "income": 150000.00,
      "expenses": -42000.00,
      "net": 108000.00
    }
  }
}
```

**Логика `netWorth`:**  
`cash.total + debt.creditCards + debt.loans + issuedLoans.total + liquidAssets.total`  
(долги уже отрицательные, поэтому складываются)

---

## Счета

### GET /finance/accounts

Список всех активных счетов.

Ответ `200`:
```json
{
  "success": true,
  "data": [
    {
      "id": "3fa85f64-...",
      "name": "Тинькофф Black",
      "type": "DEBIT",
      "currency": "RUB",
      "balance": 85000.00,
      "creditLimit": null,
      "interestRate": null,
      "minPayment": null,
      "isActive": true,
      "createdAt": "2025-01-01T00:00:00+03:00"
    },
    {
      "id": "4ab96c75-...",
      "name": "Тинькофф Платинум",
      "type": "CREDIT_CARD",
      "currency": "RUB",
      "balance": -23500.00,
      "creditLimit": 150000.00,
      "interestRate": 29.9,
      "minPayment": 1000.00,
      "isActive": true,
      "createdAt": "2025-01-01T00:00:00+03:00"
    }
  ]
}
```

### GET /finance/accounts/{id}

Ответ аналогичен одному объекту из списка выше.

### POST /finance/accounts

Запрос:
```json
{
  "name": "Сбербанк",
  "type": "DEBIT",
  "currency": "RUB",
  "balance": 50000.00,
  "creditLimit": null,
  "interestRate": null,
  "minPayment": null
}
```

- `balance` — начальный остаток (для кредитов задавать отрицательным: `-400000`)
- `currency` — ISO 4217, 3 символа, по умолчанию `"RUB"`
- `creditLimit` — обязательно для `CREDIT_CARD`
- `interestRate` — годовая ставка в процентах (например `29.9`)
- `minPayment` — минимальный ежемесячный платёж

Ответ `201`: объект счёта.

### PUT /finance/accounts/{id}

Тело аналогично POST. Ответ `200`: обновлённый объект.  
`balance` при обновлении **не меняется** — он меняется только через транзакции.

### DELETE /finance/accounts/{id}

Мягкое удаление (архивирование). Ответ `204`.

---

## Транзакции

Фактические операции — источник «факт» в гриде и истории.

### GET /finance/transactions

Query-параметры:

| Параметр | Тип | По умолчанию | Описание |
|----------|-----|-------------|---------|
| `accountId` | UUID | — | Фильтр по счёту |
| `category` | Category | — | Фильтр по категории |
| `from` | DATE | начало текущего месяца | Дата от |
| `to` | DATE | сегодня | Дата до |

Ответ `200`:
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "accountId": "uuid",
      "amount": 150000.00,
      "direction": "IN",
      "category": "SALARY",
      "scheduledOperationId": "uuid | null",
      "description": "Зарплата январь",
      "date": "2025-01-25",
      "createdAt": "2025-01-25T12:00:00+03:00"
    }
  ]
}
```

Список отсортирован по `date DESC`.

### POST /finance/transactions

```json
{
  "accountId": "uuid",
  "amount": 5000.00,
  "direction": "OUT",
  "category": "OTHER",
  "description": "Продукты",
  "date": "2025-01-15"
}
```

- `amount` — всегда положительное число
- `direction` — `"IN"` увеличивает баланс счёта, `"OUT"` уменьшает

Ответ `201`: объект транзакции.

### DELETE /finance/transactions/{id}

Удаление транзакции **автоматически откатывает баланс** счёта. Ответ `204`.

---

## Плановые операции

Циклические правила, которые генерируют план в гриде и могут исполняться в транзакции.

### GET /finance/scheduled

Список всех активных плановых операций.

Ответ `200`:
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "accountId": "uuid",
      "name": "Зарплата",
      "category": "SALARY",
      "amount": 150000.00,
      "direction": "IN",
      "recurrence": {
        "frequency": "MONTHLY",
        "interval": 1,
        "dayOfMonth": 25
      },
      "startDate": "2025-01-01",
      "endDate": null,
      "nextOccurrence": "2025-02-25",
      "occurrencesCount": 1,
      "isActive": true
    }
  ]
}
```

### GET /finance/scheduled/{id}

Один объект.

### GET /finance/scheduled/upcoming?days=30

Все будущие исполнения в ближайшие N дней (по умолчанию 30).

Ответ `200`:
```json
{
  "success": true,
  "data": [
    {
      "operationId": "uuid",
      "name": "Платёж по ипотеке",
      "accountId": "uuid",
      "category": "LOAN_PAYMENT",
      "amount": 42000.00,
      "direction": "OUT",
      "date": "2025-01-28"
    }
  ]
}
```

Список отсортирован по `date ASC`. Удобно для виджета «ближайшие платежи».

### POST /finance/scheduled

```json
{
  "accountId": "uuid",
  "name": "Платёж по ипотеке",
  "category": "LOAN_PAYMENT",
  "amount": 42000.00,
  "direction": "OUT",
  "startDate": "2025-01-28",
  "endDate": "2040-01-28",
  "recurrence": {
    "frequency": "MONTHLY",
    "interval": 1,
    "dayOfMonth": 28
  }
}
```

Ответ `201`: объект операции.

### PUT /finance/scheduled/{id}

Тело аналогично POST. После обновления `nextOccurrence` пересчитывается. Ответ `200`.

### DELETE /finance/scheduled/{id}

Архивирование (мягкое удаление). Ответ `204`.

### POST /finance/scheduled/{id}/execute

Исполнить операцию прямо сейчас:
- Создаёт транзакцию на дату `nextOccurrence`
- Обновляет баланс счёта
- Сдвигает `nextOccurrence` на следующую дату по правилу
- Если правило исчерпано — деактивирует операцию

Тело запроса: пустое `{}`

Ответ `200`:
```json
{
  "success": true,
  "data": { "transactionId": "uuid" }
}
```

---

## Правило повторения (RecurrenceRule)

Используется в плановых операциях и в генерации графика займов.

### Структура

```ts
interface RecurrenceRule {
  frequency: Frequency          // обязательное
  interval?: number             // по умолчанию 1
  dayOfMonth?: number           // 1–28 или -1 (последний день месяца)
  daysOfWeek?: DayOfWeek[]      // для WEEKLY
  weekOfMonth?: number          // 1 = первая, -1 = последняя неделя месяца
  dayOfWeek?: DayOfWeek         // используется вместе с weekOfMonth
  monthOfYear?: number          // 1–12, для YEARLY
  maxOccurrences?: number       // максимум повторений (null = бессрочно)
}
```

### Примеры

```jsonc
// Каждый месяц 25-го
{ "frequency": "MONTHLY", "interval": 1, "dayOfMonth": 25 }

// Каждый последний день месяца
{ "frequency": "MONTHLY", "interval": 1, "dayOfMonth": -1 }

// Каждый первый понедельник месяца
{ "frequency": "MONTHLY", "interval": 1, "weekOfMonth": 1, "dayOfWeek": "MONDAY" }

// Каждые 2 недели по понедельникам и пятницам
{ "frequency": "WEEKLY", "interval": 2, "daysOfWeek": ["MONDAY", "FRIDAY"] }

// Раз в год 15 марта
{ "frequency": "YEARLY", "interval": 1, "dayOfMonth": 15, "monthOfYear": 3 }

// Каждый день, максимум 10 раз
{ "frequency": "DAILY", "interval": 1, "maxOccurrences": 10 }

// Разово
{ "frequency": "ONCE" }
```

---

## Грид (pivot-таблица)

Центральный экран. По горизонтали — время, по вертикали — счета → категории.

### GET /finance/grid

Query-параметры:

| Параметр | Тип | По умолчанию | Описание |
|----------|-----|-------------|---------|
| `from` | DATE | начало текущего месяца | Начало периода |
| `to` | DATE | конец текущего года | Конец периода |
| `granularity` | `MONTH` \| `DAY` | `MONTH` | Детализация колонок |
| `accounts` | UUID[] | все | Фильтр счетов (через запятую) |

**Режим MONTH** — колонка на каждый месяц, значения агрегированы.  
**Режим DAY** — колонка на каждый день (использовать для раскрытия одного месяца: `from=2025-01-01&to=2025-01-31&granularity=DAY`).

Ответ `200`:
```json
{
  "success": true,
  "data": {
    "columns": [
      {
        "key": "2025-01",
        "type": "MONTH",
        "year": 2025,
        "month": 1,
        "day": null,
        "label": "Jan 2025"
      },
      {
        "key": "2025-02",
        "type": "MONTH",
        "year": 2025,
        "month": 2,
        "day": null,
        "label": "Feb 2025"
      }
    ],
    "rows": [
      {
        "type": "ACCOUNT",
        "accountId": "uuid",
        "name": "Тинькофф Black",
        "currency": "RUB",
        "cells": {
          "2025-01": { "plan": 150000.00, "actual": 148000.00 },
          "2025-02": { "plan": 150000.00, "actual": 0.00 }
        },
        "children": [
          {
            "type": "CATEGORY",
            "category": "SALARY",
            "direction": "IN",
            "cells": {
              "2025-01": { "plan": 150000.00, "actual": 150000.00 },
              "2025-02": { "plan": 150000.00, "actual": 0.00 }
            }
          },
          {
            "type": "CATEGORY",
            "category": "OTHER",
            "direction": "OUT",
            "cells": {
              "2025-01": { "plan": 0.00, "actual": -2000.00 },
              "2025-02": { "plan": 0.00, "actual": 0.00 }
            }
          }
        ]
      }
    ]
  }
}
```

### Ключи колонок

| Granularity | Формат ключа | Пример |
|-------------|-------------|--------|
| `MONTH` | `YYYY-MM` | `"2025-01"` |
| `DAY` | `YYYY-MM-DD` | `"2025-01-15"` |

### Поведение значений ячейки

- `plan` — положительное: источник `IN`, отрицательное: источник `OUT`
- `actual` — аналогично: положительное = приход, отрицательное = расход
- `plan: 0` при `actual: 0` — пустая ячейка, можно скрыть

### Логика сборки плана

Для каждого дня, попадающего в колонку:
1. Берётся значение из `planned_values` (ручной ввод) — **приоритет**
2. Если его нет — берётся значение из `scheduled_operations`, если на этот день выпадает исполнение по recurrence-правилу

### Раскрытие месяца на фронте

```
// Свёрнутый вид (весь год, по месяцам)
GET /finance/grid?from=2025-01-01&to=2025-12-31&granularity=MONTH

// Раскрытый январь (только январь, по дням)
GET /finance/grid?from=2025-01-01&to=2025-01-31&granularity=DAY&accounts=uuid1,uuid2
```

Рекомендуется хранить оба запроса в состоянии — год и раскрытый месяц — и отображать их совместно.

### PUT /finance/grid/cell

Запись значения в ячейку. Оба поля (`plan`, `actual`) опциональны, но хотя бы одно должно быть заполнено.

```json
{
  "accountId": "uuid",
  "category": "SALARY",
  "direction": "IN",
  "date": "2025-01-25",
  "plan": 150000.00,
  "actual": null
}
```

| Поле | Действие на сервере |
|------|-------------------|
| `plan != null` | Upsert в `planned_values` по `(accountId, category, date)` |
| `actual != null` | Создаёт новую транзакцию и обновляет баланс счёта |

Ответ `204` (тело пустое). После записи — обновить грид через повторный GET.

---

## Выданные займы

### GET /finance/loans/issued

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "debtorName": "Иван Иванов",
      "principal": 100000.00,
      "interestRate": 5.0,
      "currency": "RUB",
      "issueDate": "2025-01-01",
      "dueDate": "2025-12-31",
      "status": "ACTIVE",
      "notes": "Под расписку",
      "createdAt": "2025-01-01T00:00:00+03:00",
      "payments": [
        {
          "id": "uuid",
          "amount": 10000.00,
          "dueDate": "2025-02-01",
          "paidDate": null,
          "paidAmount": null,
          "status": "PENDING"
        },
        {
          "id": "uuid",
          "amount": 10000.00,
          "dueDate": "2025-03-01",
          "paidDate": null,
          "paidAmount": null,
          "status": "PENDING"
        }
      ]
    }
  ]
}
```

### GET /finance/loans/issued/{id}

Один объект с полным списком `payments`.

### POST /finance/loans/issued

```json
{
  "debtorName": "Иван Иванов",
  "principal": 100000.00,
  "interestRate": 5.0,
  "currency": "RUB",
  "issueDate": "2025-01-01",
  "dueDate": "2025-12-31",
  "notes": "Под расписку",
  "paymentRecurrence": {
    "frequency": "MONTHLY",
    "interval": 1,
    "dayOfMonth": 1
  },
  "paymentAmount": 10000.00
}
```

- Если `paymentRecurrence` + `paymentAmount` переданы — сервер автоматически генерирует весь список платежей от `issueDate` до `dueDate`
- Если не переданы — займ без графика платежей

Ответ `201`: объект займа с заполненным `payments`.

### PUT /finance/loans/issued/{id}

Обновление метаданных займа (имя должника, суммы, даты, заметки). Платёжный график не перегенерируется.

Тело аналогично POST. Ответ `200`.

### PUT /finance/loans/issued/{loanId}/payments/{paymentId}/pay

Отметить платёж как оплаченный.

```json
{
  "paidDate": "2025-02-01",
  "paidAmount": 10000.00
}
```

- `paidAmount` опционально — если не передан, берётся `amount` платежа
- Когда все платежи оплачены — статус займа автоматически становится `PAID`

Ответ `200`: обновлённый объект платежа.

---

## Ликвидное имущество

### GET /finance/assets

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "name": "Tesla акции",
      "type": "SECURITIES",
      "currentValue": 260000.00,
      "currency": "RUB",
      "liquidity": "HIGH",
      "acquiredAt": "2024-06-01",
      "notes": "100 акций по 2600 ₽",
      "createdAt": "2024-06-01T00:00:00+03:00"
    }
  ]
}
```

**Значения `liquidity`:**
- `HIGH` — можно продать за дни (акции, крипта)
- `MEDIUM` — недели (автомобиль)
- `LOW` — месяцы (недвижимость)

### GET /finance/assets/{id}

Один объект.

### POST /finance/assets

```json
{
  "name": "Tesla акции",
  "type": "SECURITIES",
  "currentValue": 260000.00,
  "currency": "RUB",
  "liquidity": "HIGH",
  "acquiredAt": "2024-06-01",
  "notes": "100 акций по 2600 ₽"
}
```

Ответ `201`: объект актива.

### PUT /finance/assets/{id}

Обновление, в том числе `currentValue` для отражения рыночного изменения. Ответ `200`.

### DELETE /finance/assets/{id}

Жёсткое удаление. Ответ `204`.

---

## Типовые сценарии

### Инициализация приложения

```
1. GET /finance/summary          → виджеты на дашборде
2. GET /finance/accounts         → список счетов для фильтров
3. GET /finance/scheduled/upcoming?days=30  → виджет "ближайшие платежи"
```

### Открытие грид-экрана

```
1. GET /finance/grid?from=2025-01-01&to=2025-12-31&granularity=MONTH
   → рендер таблицы (строки — счета+категории, колонки — месяцы)

2. Пользователь раскрывает январь:
   GET /finance/grid?from=2025-01-01&to=2025-01-31&granularity=DAY
   → рендер вложенных колонок-дней для января
```

### Ввод фактической операции в ячейку

```
PUT /finance/grid/cell
{ "accountId": "...", "category": "OTHER", "direction": "OUT",
  "date": "2025-01-15", "actual": 3500.00 }

→ 204
→ инвалидировать кэш грида, перезапросить GET /finance/grid
```

### Добавление кредитной карты

```
POST /finance/accounts
{ "name": "Тинькофф Платинум", "type": "CREDIT_CARD",
  "currency": "RUB", "balance": -23500.00,
  "creditLimit": 150000.00, "interestRate": 29.9, "minPayment": 1000.00 }

POST /finance/scheduled
{ "accountId": "...", "name": "Минимальный платёж Тинькофф",
  "category": "CARD_PAYMENT", "amount": 1000.00, "direction": "OUT",
  "startDate": "2025-02-01",
  "recurrence": { "frequency": "MONTHLY", "interval": 1, "dayOfMonth": 1 } }
```

### Добавление ипотеки

```
POST /finance/accounts
{ "name": "Ипотека Сбербанк", "type": "CREDIT_LOAN",
  "currency": "RUB", "balance": -4200000.00, "interestRate": 8.5 }

POST /finance/scheduled
{ "accountId": "...", "name": "Ипотека", "category": "LOAN_PAYMENT",
  "amount": 42000.00, "direction": "OUT",
  "startDate": "2025-01-28", "endDate": "2045-01-28",
  "recurrence": { "frequency": "MONTHLY", "interval": 1, "dayOfMonth": 28 } }
```

### Выдача займа другу с помесячным погашением

```
POST /finance/loans/issued
{
  "debtorName": "Пётр Петров",
  "principal": 60000.00,
  "interestRate": 0,
  "currency": "RUB",
  "issueDate": "2025-01-01",
  "dueDate": "2025-06-30",
  "paymentRecurrence": { "frequency": "MONTHLY", "interval": 1, "dayOfMonth": 1 },
  "paymentAmount": 10000.00
}
→ 201: займ с 6 платежами по 10 000 ₽

// Когда друг вернул:
PUT /finance/loans/issued/{loanId}/payments/{paymentId}/pay
{ "paidDate": "2025-02-01" }
```

---

# Frontend Logic

## Навигация и структура приложения

```
/login                   — публичный маршрут
/                        → редирект на /dashboard
/dashboard               — сводка капитала
/grid                    — главная таблица план/факт
/accounts                — счета
/scheduled               — плановые операции
/transactions            — история транзакций
/loans                   — выданные займы
/assets                  — ликвидное имущество
```

Все маршруты кроме `/login` — приватные. Если токен отсутствует или истёк → редирект на `/login`.

**Боковое меню (sidebar):**
```
● Сводка          /dashboard
● Грид            /grid
─────────────────────────
● Счета           /accounts
● Транзакции      /transactions
● Плановые        /scheduled
─────────────────────────
● Займы выданные  /loans
● Имущество       /assets
```

---

## Аутентификация

### Хранение токена

```ts
// После успешного логина
localStorage.setItem('token', data.token)
localStorage.setItem('tokenExpiresAt', String(Date.now() + data.expiresIn * 1000))

// При каждом запросе
headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }

// Проверка на истечение (при каждом переходе по маршруту)
if (Date.now() > Number(localStorage.getItem('tokenExpiresAt'))) {
  localStorage.clear()
  redirect('/login')
}
```

### Глобальный перехватчик ответов

Если сервер вернул `401` — очистить хранилище и редиректнуть на `/login`.  
Если `500` — показать глобальный toast «Серверная ошибка, попробуйте позже».

---

## Глобальное состояние

Минимальный глобальный стор (Zustand / Pinia / Redux — на усмотрение):

```ts
interface AppStore {
  // Аутентификация
  token: string | null
  user: UserResponse | null

  // Справочники (загружаются один раз при старте)
  accounts: AccountResponse[]

  // Действия
  loadAccounts(): Promise<void>   // GET /finance/accounts
  logout(): void
}
```

`accounts` загружается один раз при входе в приложение и используется во всех формах где нужен выбор счёта. Инвалидировать после создания / архивирования счёта.

---

## Экран: Сводка (`/dashboard`)

### Загрузка

```
При монтировании:
  GET /finance/summary
  GET /finance/scheduled/upcoming?days=30
```

### Компоненты

**Карточки капитала** (верхняя строка):

| Карточка | Значение | Цвет |
|----------|----------|------|
| Чистый капитал | `summary.netWorth` | зелёный если > 0, красный если < 0 |
| Наличные и счета | `summary.cash.total` | нейтральный |
| Долги | `summary.debt.total` | красный |
| Выданные займы | `summary.issuedLoans.total` | синий |
| Имущество | `summary.liquidAssets.total` | нейтральный |

**Прогноз на 30 дней** (отдельный блок):
- Ожидаемые поступления: `upcoming30Days.income` (зелёный)
- Ожидаемые расходы: `upcoming30Days.expenses` (красный, abs значение)
- Итог: `upcoming30Days.net` (зелёный/красный)

**Виджет «Ближайшие платежи»** — список из `GET /scheduled/upcoming?days=30`:
- Сортировка по `date ASC`
- Группировка по дням
- Каждая строка: иконка направления, название операции, счёт, сумма, дата
- Кнопка «Исполнить» → `POST /scheduled/{id}/execute` → обновить summary и счета

**Разбивка долгов** (если `debt.total != 0`):
- Кредитные карты: `debt.creditCards`
- Кредиты: `debt.loans`

**Разбивка имущества по ликвидности**:
- Высокая (дни): `liquidAssets.byLiquidity.high`
- Средняя (недели): `liquidAssets.byLiquidity.medium`
- Низкая (месяцы): `liquidAssets.byLiquidity.low`

---

## Экран: Грид (`/grid`)

Центральный и наиболее сложный экран.

### Состояние экрана

```ts
interface GridScreenState {
  // Параметры запроса
  from: string          // YYYY-MM-DD, по умолчанию — начало текущего года
  to: string            // YYYY-MM-DD, по умолчанию — конец текущего года
  selectedAccounts: string[]  // UUID[], пусто = все

  // Данные
  monthGrid: GridResponse | null      // granularity=MONTH
  dayGrid: GridResponse | null        // granularity=DAY, только если expandedMonth != null
  expandedMonth: string | null        // "YYYY-MM" раскрытого месяца

  // UI
  loading: boolean
  expandedAccounts: Set<string>       // UUID счетов с раскрытыми категориями
}
```

### Логика загрузки

```
При монтировании и при изменении from/to/selectedAccounts:
  monthGrid = GET /finance/grid?from&to&granularity=MONTH&accounts=...

При раскрытии месяца (клик на заголовок месяца):
  expandedMonth = "2025-01"
  dayGrid = GET /finance/grid
              ?from=2025-01-01
              &to=2025-01-31
              &granularity=DAY
              &accounts=...
```

### Структура таблицы

```
Строки (rows) — вертикальная ось:
  ▸ Тинькофф Black   ← ACCOUNT строка, кликабельна для раскрытия
      Зарплата IN     ← CATEGORY строка, видна когда счёт раскрыт
      Прочее OUT      ← CATEGORY строка

Колонки (columns) — горизонтальная ось:
  Свёрнутый вид:  [Янв 2025] [Фев 2025] [Мар 2025] ...
  Раскрытый янв:  [01.01] [02.01] ... [31.01]
```

**Рендер строки ACCOUNT** (свёрнута):
- Иконка ▸ + название счёта + тип + валюта
- В каждой ячейке: план / факт (две строки)
- Клик → раскрыть/свернуть `children`

**Рендер строки ACCOUNT** (раскрыта):
- Иконка ▾ + название
- Показать все `children` (CATEGORY строки)

**Рендер строки CATEGORY**:
- Отступ слева + иконка направления + название категории
- В каждой ячейке: план / факт (редактируемые)

### Рендер ячейки

```
Свёрнутый месяц (ACCOUNT строка):
  план:  сумма всех children.cells[colKey].plan
  факт:  сумма всех children.cells[colKey].actual
  → только для чтения, показывает агрегат

Свёрнутый месяц (CATEGORY строка):
  план:  cells[colKey].plan
  факт:  cells[colKey].actual
  → нередактируемо (месяц не раскрыт)

Раскрытый день (CATEGORY строка):
  план:  cells[colKey].plan   ← input, редактируемый
  факт:  cells[colKey].actual ← input, редактируемый
```

**Цвета значений:**
- `direction = IN`:  положительное значение → зелёный
- `direction = OUT`: отрицательное значение → красный
- 0 → серый / скрыть

### Редактирование ячейки

```
Пользователь кликает на ячейку план/факт в раскрытом дне:
  → input становится активным (inline-редактирование)

Пользователь вводит значение и нажимает Enter или уходит из поля:
  PUT /finance/grid/cell {
    accountId,
    category,
    direction,
    date: "2025-01-15",
    plan: <значение> | null,    // если редактировали план
    actual: <значение> | null   // если редактировали факт
  }
  → 204
  → перезапросить dayGrid (текущий раскрытый месяц)
  → перезапросить monthGrid (для обновления агрегатов)
```

**Валидация на клиенте:**
- Только числа (допускать десятичные)
- Пустое поле = не отправлять (не 0, а именно ничего)
- Нельзя вводить отрицательные числа (direction определяет знак)

### Панель управления гридом

Над таблицей:
- **Период**: date range picker для `from` / `to` (выбор года / произвольного диапазона)
- **Счета**: multi-select чекбоксы из глобального `accounts`
- **Кнопка «Свернуть всё»**: сбросить `expandedMonth = null`, `expandedAccounts = {}`

---

## Экран: Счета (`/accounts`)

### Загрузка

```
При монтировании:
  GET /finance/accounts
```

### Список счетов

Карточки или таблица. Для каждого счёта:

| Поле | Отображение |
|------|-------------|
| `name` | Заголовок |
| `type` | Бейдж: Наличные / Дебетовый / Кредитная карта / Кредит |
| `balance` | Крупно. Если < 0 → красный цвет |
| `currency` | Рядом с балансом |
| `creditLimit` | «Лимит: 150 000 ₽» (только для CREDIT_CARD) |
| `interestRate` | «Ставка: 8.5% годовых» |
| `minPayment` | «Мин. платёж: 1 000 ₽» (только для CREDIT_CARD) |

Кнопки: **Редактировать** / **Архивировать** (с подтверждением).

### Форма создания / редактирования

Поля:
- `name` — текстовый input
- `type` — select: Наличные / Дебетовый / Кредитная карта / Кредит
- `currency` — select: RUB / USD / EUR (или free input)
- `balance` — число. Подсказка: «Для кредитов вводите отрицательное значение»
- `creditLimit` — показывать только если `type = CREDIT_CARD`
- `interestRate` — показывать если `type = CREDIT_CARD || CREDIT_LOAN`
- `minPayment` — показывать только если `type = CREDIT_CARD`

После сохранения:
- `POST /finance/accounts` → обновить глобальный стор `accounts`
- `PUT /finance/accounts/{id}` → обновить глобальный стор `accounts`
- `DELETE /finance/accounts/{id}` → обновить глобальный стор `accounts`

---

## Экран: Транзакции (`/transactions`)

### Загрузка

```
При монтировании:
  GET /finance/transactions?from=<начало месяца>&to=<сегодня>
```

### Фильтры

Панель над списком:
- `accountId` — select из `accounts` (глобальный стор)
- `category` — select из enum Category
- `from` / `to` — date picker (диапазон)
- Кнопка «Применить»

### Список транзакций

Группировка по дате (DATE заголовок → список операций за этот день).  
Сортировка: дата DESC.

Для каждой транзакции:
| Поле | Отображение |
|------|-------------|
| `direction` | Иконка ↑ зелёная (IN) / ↓ красная (OUT) |
| `category` | Читаемое название (см. таблицу ниже) |
| `description` | Серый текст, если есть |
| `amount` | Правый край. IN → зелёный `+150 000 ₽`, OUT → красный `−5 000 ₽` |
| `scheduledOperationId` | Если не null → бейдж «Плановая» |

**Названия категорий для отображения:**

| Enum | RU |
|------|----|
| SALARY | Зарплата |
| DIVIDEND | Дивиденды |
| INTEREST | Банковский процент |
| LOAN_PAYMENT | Платёж по кредиту |
| CARD_PAYMENT | Платёж по карте |
| LOAN_ISSUED | Выдан займ |
| LOAN_RECEIVED | Возврат займа |
| TRANSFER | Перевод |
| OTHER | Прочее |

Кнопка **Удалить** (с подтверждением): `DELETE /finance/transactions/{id}` → обновить список и summary.

### Форма создания транзакции

- `accountId` — select из `accounts`
- `direction` — toggle IN / OUT
- `amount` — число, положительное
- `category` — select
- `date` — date picker (по умолчанию сегодня)
- `description` — textarea, необязательно

После `POST /finance/transactions` → добавить в список, обновить summary.

---

## Экран: Плановые операции (`/scheduled`)

### Загрузка

```
При монтировании:
  GET /finance/scheduled
  GET /finance/scheduled/upcoming?days=90
```

### Список операций

Таблица или карточки. Для каждой:
- Название, категория, счёт
- Направление + сумма
- `nextOccurrence` — следующее исполнение (выделить красным если уже прошло)
- Краткое описание правила (см. «Читаемое описание recurrence» ниже)
- Кнопка **Исполнить сейчас** → `POST /scheduled/{id}/execute`
- Кнопки **Редактировать** / **Архивировать**

### Читаемое описание recurrence

Преобразовывать `RecurrenceRule` в строку на клиенте:

| Правило | Строка |
|---------|--------|
| `ONCE` | «Однократно» |
| `DAILY, interval=1` | «Каждый день» |
| `DAILY, interval=N` | «Каждые N дней» |
| `WEEKLY, daysOfWeek=[MON,FRI]` | «Каждую неделю: пн, пт» |
| `MONTHLY, dayOfMonth=25` | «Каждый месяц 25-го» |
| `MONTHLY, dayOfMonth=-1` | «Каждый последний день месяца» |
| `MONTHLY, weekOfMonth=1, dayOfWeek=MONDAY` | «Каждый первый понедельник месяца» |
| `YEARLY, dayOfMonth=15, monthOfYear=3` | «Ежегодно 15 марта» |

### Форма создания / редактирования

Поля:
- `accountId` — select
- `name` — текст
- `category` — select
- `direction` — toggle IN / OUT
- `amount` — число
- `startDate` — date picker
- `endDate` — date picker, необязательно
- **Конструктор правила повторения** (см. ниже)

### Конструктор RecurrenceRule (UI-компонент)

Многошаговый select:

**Шаг 1 — Частота (`frequency`):**
```
○ Однократно
○ Ежедневно
○ Еженедельно
○ Ежемесячно
○ Ежегодно
```

**Шаг 2 — зависит от частоты:**

`DAILY`:
- «Каждые [N] дней» — число input для `interval`
- «Максимум [N] раз» — число input для `maxOccurrences`, необязательно

`WEEKLY`:
- «Каждые [N] недель» — `interval`
- «По дням:» — чекбоксы: Пн Вт Ср Чт Пт Сб Вс → `daysOfWeek`

`MONTHLY` — radio:
```
○ Каждый [__] день месяца       → dayOfMonth (input 1-28, или -1 = «последний»)
○ Каждый [первый▾] [понедельник▾] месяца  → weekOfMonth + dayOfWeek
```

`YEARLY`:
- «Каждый год [15] [марта▾]» → `dayOfMonth` + `monthOfYear`

Живой превью: «Следующие 3 исполнения: 25 янв, 25 фев, 25 мар».  
Превью вычислять на клиенте по той же логике что `RecurrenceEngine`.

---

## Экран: Займы выданные (`/loans`)

### Загрузка

```
При монтировании:
  GET /finance/loans/issued
```

### Список займов

Карточки. Для каждого займа:
- Имя должника, сумма, валюта
- Статус: бейдж ACTIVE (синий) / PAID (зелёный) / OVERDUE (красный)
- Дата выдачи → дата погашения
- Процент (если > 0)
- Прогресс-бар: оплачено / всего платежей
- Раскрываемый список платежей

### Список платежей займа (раскрывается)

Таблица:
| Дата | Сумма | Статус | Действие |
|------|-------|--------|---------|
| 01.02.2025 | 10 000 ₽ | PENDING | [Отметить оплаченным] |
| 01.03.2025 | 10 000 ₽ | OVERDUE | [Отметить оплаченным] |
| 01.04.2025 | 10 000 ₽ | PAID ✓ | — |

**Цвета статуса платежа:**
- `PENDING` — нейтральный
- `OVERDUE` — красный (дата уже прошла)
- `PAID` — зелёный

Кнопка «Отметить оплаченным» → модальное окно:
```
Дата оплаты: [date picker, по умолчанию сегодня]
Фактическая сумма: [число, по умолчанию = amount платежа]
[Подтвердить]
```
→ `PUT /finance/loans/issued/{loanId}/payments/{paymentId}/pay`  
→ обновить список займа

### Форма создания займа

Поля:
- `debtorName` — текст
- `principal` — число
- `interestRate` — число (0 = беспроцентный)
- `currency` — select
- `issueDate` — date picker
- `dueDate` — date picker
- `notes` — textarea

**График платежей** — необязательный блок:
- Toggle «Настроить график платежей»
- Если включён: показать конструктор RecurrenceRule + поле `paymentAmount`
- Живой превью: список дат платежей от `issueDate` до `dueDate`

---

## Экран: Ликвидное имущество (`/assets`)

### Загрузка

```
При монтировании:
  GET /finance/assets
```

### Список активов

Карточки или таблица. Для каждого актива:
- Название, тип, валюта
- `currentValue` — крупно
- `liquidity` — бейдж: Высокая (зелёный) / Средняя (жёлтый) / Низкая (серый)
- `acquiredAt` — если есть
- Кнопки **Редактировать** / **Удалить**

Итоговая строка внизу: **Всего: {сумма всех активов в RUB}**  
(если у активов разные валюты — показать по каждой отдельно)

### Форма создания / редактирования

- `name` — текст
- `type` — select: Ценные бумаги / Драгметаллы / Недвижимость / Транспорт / Прочее
- `currentValue` — число
- `currency` — select
- `liquidity` — radio: Высокая / Средняя / Низкая
- `acquiredAt` — date picker, необязательно
- `notes` — textarea, необязательно

---

## Обработка ошибок

### Глобально (перехватчик HTTP)

| Ситуация | Действие |
|----------|---------|
| `401` | Очистить токен → редирект `/login` |
| `403` | Toast «Нет доступа» |
| `404` | Toast «Запись не найдена» |
| `500` | Toast «Серверная ошибка» |
| Нет сети | Toast «Нет соединения с сервером» |

### Форма (локально)

Ответ `400` содержит `errors: ["field: reason"]`.  
Парсить и показывать под соответствующим полем.  
Пример: `"amount: must be greater than 0"` → подсветить поле `amount`.

---

## UX-детали

**Подтверждение деструктивных действий** (модальное окно):
- Архивирование счёта
- Удаление транзакции
- Удаление актива

**Состояния загрузки:**
- Скелетон при первичной загрузке страницы
- Spinner / disabled кнопка при отправке формы
- Inline-индикатор при сохранении ячейки грида

**Форматирование чисел:**
- Разделитель тысяч: пробел (`150 000`)
- Десятичный разделитель: запятая (`150 000,50`)
- Валюта добавляется символом: `₽`, `$`, `€`
- Отрицательные суммы: со знаком минус и красным цветом

**Пустые состояния (empty state):**
- Нет счетов → «Добавьте первый счёт» + кнопка создания
- Нет транзакций за период → «Операций не найдено»
- Нет плановых операций → «Добавьте первую плановую операцию»

**Обновление данных после мутаций:**
- После любого `POST` / `PUT` / `DELETE` на финансовые данные — обновить `GET /finance/summary`
- После изменения транзакций — обновить баланс счёта (перезапросить `GET /finance/accounts`)
- Грид не обновлять автоматически при навигации — только по явному действию пользователя (кнопка «Обновить» или после записи ячейки)
```
