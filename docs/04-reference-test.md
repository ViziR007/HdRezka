# Зразковий тест: оформлення замовлення

Це один тест, у якому зібрано всі правила з [01-writing-tests.md](01-writing-tests.md).
Коли пишете новий тест, відкрийте цей файл і пройдіться по [чеклісту](#5-чекліст-порівняйте-свій-тест)
внизу: якщо ваш тест відповідає на всі пункти «так», він написаний правильно.

Як я досліджував API й сторінки сайту для цього тесту, описано в
[05-exploring-the-site.md](05-exploring-the-site.md).

Запуск лише цього тесту:

```powershell
./gradlew test "-Dcucumber.filter.tags=@reference"
```

Щоб бачити браузер:

```powershell
./gradlew test "-Dcucumber.filter.tags=@reference" -Dheadless=false
```

---

## 1. Що перевіряє тест

Зареєстрований користувач кладе товар у кошик і переходить до оформлення. На сторінці
оформлення тест перевіряє три речі: правильний товар і кількість, правильну суму, і що адреса
доставки — саме адреса цього користувача. Після цього тест натискає «Place Order» і чекає, що
відкриється форма оплати.

Файл `src/test/resources/features/ui/checkout/Checkout.feature`:

```gherkin
@checkout @reference
Feature: Checkout
  As a registered shopper I want to review my order before paying,
  so that I can check the products, the total and where the order will be delivered.

  @smoke
  Scenario: Order review shows the cart products, the total and the user's delivery address
    Given a registered user exists
    And user logs in as the registered user
    And header shows the registered user is logged in
    And user opens details page of product with id 1
    When user sets quantity 2 and adds the product to cart
    And user clicks "View Cart" in cart pop-up
    And user proceeds to checkout
    Then order review shows product "Blue Top" with quantity 2 and total "Rs. 1000"
    And order total amount is "Rs. 1000"
    And delivery address is the registered user's address
    When user places the order
    Then payment form is displayed
```

Зверніть увагу:

- **Мова бізнесу, а не інтерфейсу.** Немає «click button with xpath…». Сценарій зрозуміє
  аналітик або менеджер.
- **Над Feature є «навіщо»** (As a … I want … so that …). Через рік буде зрозуміло, чому тест
  існує.
- **Теги:** `@checkout` — розділ, `@smoke` — входить у швидкий прогін, `@reference` — щоб
  запускати лише його.
- **Перевикористані кроки.** «user opens details page…» і «user clicks "View Cart"…» вже були в
  інших сценаріях. Новий код написано лише для нового: логін, оформлення, API.
- **Перевірок рівно стільки, скільки треба для мети тесту.** Тест не перевіряє ще раз ціни в
  каталозі чи фільтри: це роблять інші сценарії.

---

## 2. Шлях одного рядка через шари

Як рядок `Then order total amount is "Rs. 1000"` перетворюється на дію в браузері:

```
Checkout.feature        Then order total amount is "Rs. 1000"          ← ЩО перевіряємо
      │
      ▼
CheckoutSteps.java      assertThat(checkoutPage.getTotalAmount())      ← перевірка (assert)
                            .isEqualTo(expectedTotal)
      │
      ▼
CheckoutPage.java       getTextOfVisibleElement(totalAmount)           ← ДЕ на сторінці (локатор)
      │
      ▼
BaseClass.java          element.shouldBe(visible).getText()            ← ЯК працювати з елементом
```

Кожен шар знає лише той, що під ним:

| Шар | Знає | Не знає |
|---|---|---|
| Feature | що робить користувач | про кнопки, XPath, API |
| Steps | які сторінки викликати й що має бути | локатори |
| Page | локатори й дії зі сторінкою | що правильно, а що ні (немає `assert`) |
| BaseClass | як чекати й клікати | про конкретний сайт |

---

## 3. Нове в цьому тесті: тестові дані через API

### Чому не через UI?

Можна було б у кожному тесті заповнювати форму реєстрації (17 полів, 30+ секунд). Але
реєстрація — не те, що перевіряє цей тест. Якщо форма реєстрації зламається, впаде й тест
оформлення, і буде незрозуміло, що саме зламалося. Тому **дані для тесту створюються через
API**: один запит, близько секунди, і він не залежить від інших сторінок.

### Як це влаштовано

```
src/main/java/model/
├── api/
│   ├── client/ApiClient.java      базовий URL, формат запиту, запис у звіт Allure
│   ├── dto/ApiResult.java         відповідь API: responseCode і message
│   └── services/UserApi.java      createAccount / deleteAccount
├── dto/UserAccount.java           усі поля користувача
└── data/UserAccountFactory.java   новий унікальний користувач на кожен виклик
```

**`UserAccountFactory`** генерує унікальний e-mail (`autotest.1a2b3c4d@example.com`), тому:

- сценарії можуть іти паралельно й не заважати один одному;
- якщо минулий запуск не прибрав за собою, новий не впаде з «email already exists»;
- домен `example.com` зарезервований для прикладів, тож листи ніколи не потраплять до
  справжньої людини.

**`ApiClient`** — єдине місце з налаштуваннями запитів. Фільтр `AllureRestAssured` додає кожен
запит і відповідь у звіт Allure: при падінні видно, що саме відповів сервер.

**`ApiResult`** враховує особливість саме цього сайту: він **завжди** відповідає HTTP 200, а
справжній код кладе в тіло відповіді:

```json
{"responseCode": 201, "message": "User created!"}
```

Тому перевіряти треба `responseCode` з тіла, а не HTTP-статус. Якщо сайт перевантажений і
замість JSON повертає HTML-сторінку, `ApiResult` каже про це прямо, а не падає з незрозумілою
помилкою розбору JSON.

### Одне джерело правди

Користувача створено з об'єкта `UserAccount`, і **той самий об'єкт** використовується для
перевірки адреси на сторінці:

```java
private List<String> expectedAddressLines(UserAccount user) {
    return List.of(
            user.getTitle() + ". " + user.getFirstName() + " " + user.getLastName(),
            user.getCompany(),
            user.getAddress1(),
            ...
```

Очікувані дані ніде не надруковані вдруге. Змінили місто у фабриці — тест автоматично чекає
нове місто.

### Прибирання після себе

```java
@After(order = 70)
public void deleteRegisteredUser(Scenario scenario) { ... }
```

- Видаляє той самий клас, що й створює (`UserApiSteps`): «хто насмітив, той і прибирає».
- `@After` виконується **навіть якщо тест упав**.
- Якщо видалити не вдалося, це пишеться в лог і у звіт, але тест через це **не падає**:
  прибирання не має ховати справжній результат тесту.
- `order = 70`: Cucumber виконує `@After` від більшого числа до меншого. Спочатку скріншот
  (90), потім закрити браузер (80), потім видалити акаунт (70).

---

## 4. Деталі, на які варто звернути увагу

| Що | Де | Чому так |
|---|---|---|
| Локатори `data-qa` | `LoginPage` | атрибути, які розробники додали саме для тестів: вони не зміняться при зміні дизайну. Найкращий вибір, якщо є |
| Сторінка не має `assert` | `CheckoutPage`, `PaymentPage` | сторінка повертає дані (`getTotalAmount()`), а правильні вони чи ні, вирішує крок |
| `boolean isPaymentFormDisplayed()` з очікуванням | `PaymentPage` | Selenide чекає до 10 с, поки форма з'явиться. Жодного `sleep` |
| Soft assertions | `CheckoutSteps.orderReviewShowsProduct` | одна перевірка рядка дає всі помилки одразу (і кількість, і суму), а не лише першу |
| `.as("quantity of %s", ...)` | `CheckoutSteps` | при падінні видно, *що саме* не збіглося, а не просто `expected 2 but was 1` |
| Зрозуміла помилка, коли крок пропущено | `WorldOfData.getRegisteredUser()` | якщо хтось напише сценарій без «a registered user exists», помилка прямо скаже, який крок додати |
| Дані сценарію в `WorldOfData` | `UserApiSteps`, `LoginSteps`, `CheckoutSteps` | PicoContainer дає кожному сценарію свій об'єкт, тож паралельні сценарії не бачать чужих користувачів |
| Тест зупиняється перед оплатою | `PaymentPage` | вводити дані картки в тестах не потрібно: мета — перевірити огляд замовлення |

### Чого тут навмисно немає

- **Логін через API.** Сайт не має API, яке видає сесію браузера, тому логін іде через форму.
  Якби таке API було, ідеально було б логінитися через нього й підкладати cookie: це швидше,
  і тест не залежить від форми логіну.
- **Оплата карткою.** Тест закінчується на появі форми оплати.

---

## 5. Чекліст: порівняйте свій тест

Відповідь на кожне питання має бути **«так»**.

**Сценарій (`.feature`)**

1. Назва сценарію каже, що перевіряється, а не що робиться?
2. Кроки написано мовою користувача, без XPath, id і назв класів?
3. Сценарій перевіряє **одну** річ і має 3–12 кроків?
4. Є теги розділу і рівня (`@smoke` / `@regression`)?
5. Перевикористано вже наявні кроки, де вони підходять?

**Код**

6. Локатори є лише в Page Objects?
7. `assert` є лише в класах кроків?
8. Немає `Thread.sleep` / `Selenide.sleep` у тесті (лише очікування умови)?
9. Дані між кроками передаються через `WorldOfData`, а не через `static` змінні?
10. Очікувані значення не продубльовано, якщо їх можна взяти з одного джерела?

**Незалежність**

11. Тест сам створює потрібні дані (бажано через API) і не розраховує на інші тести?
12. Тест прибирає за собою, навіть якщо впав?
13. Тест проходить, якщо запустити його окремо, у будь-якому порядку і паралельно з іншими?

**Перевірка самого тесту**

14. Тест пройшов кілька разів поспіль?
15. **Тест падає, якщо зламати очікування**, і повідомлення пояснює, що не так?
16. Checkstyle і PMD без помилок?

---

## 6. Як перевірено цей тест

- **Зелений:** `./gradlew test "-Dcucumber.filter.tags=@reference or @cart"` — усі 5
  сценаріїв пройшли.
- **Червоний, коли треба:** очікувану суму тимчасово змінили на `"Rs. 999"`. Тест упав з
  повідомленням `expected: "Rs. 999" but was: "Rs. 1000"` і вказав рядок 16 feature-файлу.
  Потім зміну повернули. Тест, який ніколи не падає, нічого не перевіряє — тому цей крок
  обов'язковий для кожного нового тесту.
- **Прибирання працює:** у звіті Allure є запит `DELETE /api/deleteAccount` з відповіддю
  `Account deleted!`.
- **Якість коду:** `checkstyleMain checkstyleTest pmdMain pmdTest` — без порушень.
