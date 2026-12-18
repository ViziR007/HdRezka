# UI-автотести для automationexercise.com

Навчальний проєкт з автоматизації UI-тестування інтернет-магазину
[automationexercise.com](https://automationexercise.com), сайту, створеного для практики автотестів.

Тести написано в стилі **BDD**: кожен сценарій — це текст англійською (Given / When / Then),
який розуміє навіть людина, що не пише код. Архітектура повторює підхід великого робочого
проєкту автотестів: Cucumber + TestNG + Selenide, Page Objects на спільному базовому класі,
Hooks, класи параметрів, Checkstyle і PMD.

Що покрито:

- навігацію сайтом;
- фільтр **за категоріями** (Women / Men / Kids);
- фільтр **за брендами**;
- **пошук** товарів;
- сторінку **деталей товару**;
- **кошик**;
- **оформлення замовлення** зареєстрованим користувачем: акаунт створюється через API,
  а після тесту видаляється. Це [зразковий тест](docs/04-reference-test.md), з яким можна
  порівнювати всі інші.

## Документація

| Посібник | Про що |
|---|---|
| [Як писати автотести](docs/01-writing-tests.md) | як влаштований проєкт, як писати сценарії, кроки і Page Objects, правила, приклад нового тесту від нуля |
| [GitHub і CI](docs/02-github-and-ci.md) | гілки, коміти, Pull Request, GitHub Actions, звіт Allure, секрети, оформлення для резюме |
| [Jira](docs/03-jira.md) | зв'язок задач із кодом, Jira Automation, автоматичні баги при падінні тестів |
| [Зразковий тест](docs/04-reference-test.md) | один тест, у якому зібрано всі правила: розбір кожного шару і чекліст для порівняння |
| [Дослідження сайту](docs/05-exploring-the-site.md) | як перед тестом знайти й перевірити API, локатори та сторінки за логіном: DevTools, Postman, curl |

## Стек

| Що | Навіщо |
|---|---|
| **Java 21** | мова |
| **Gradle** (Groovy) | збирання, залежності, запуск |
| **Cucumber 7** | сценарії у файлах `.feature` мовою Gherkin (Given / When / Then) |
| **TestNG** | запускає сценарії Cucumber, у тому числі паралельно |
| **PicoContainer** | передає спільні дані сценарію (`WorldOfData`) у класи кроків |
| **Selenide** | керує браузером, сам чекає на елементи (без `Thread.sleep`) |
| **RestAssured** | запити до API сайту: створити й видалити тестового користувача |
| **AssertJ** | перевірки (`assertThat(...)`), у тому числі soft assertions |
| **Allure** | HTML-звіт: сценарії, кроки, скріншоти при падінні |
| **Lombok** | прибирає шаблонний код (гетери, конструктори) |
| **Log4j2** | логи запуску |
| **Checkstyle + PMD** | перевірка стилю коду і типових помилок |
| **GitHub Actions** | CI: перевірка коду на кожен PR, UI-тести вручну |

## Структура проєкту

```
src/main/java/                       ← "бібліотека" фреймворку: як працювати з сайтом
├── driver/
│   ├── Browser.java                 налаштування Selenide: браузер, таймаути, блокування реклами, Allure
│   └── baseclass/BaseClass.java     базовий клас Page Objects: відкрити сторінку, клік, ввести текст, дочекатися...
├── model/api/                       робота з API сайту
│   ├── client/ApiClient.java        базовий URL, формат запиту, запис запитів у звіт Allure
│   ├── dto/ApiResult.java           відповідь API: responseCode і message
│   └── services/UserApi.java        створити / видалити акаунт
├── model/dto/UserAccount.java       дані користувача: з них і створюють акаунт, і перевіряють сторінку
├── model/data/UserAccountFactory.java  новий унікальний користувач для кожного сценарію
├── model/ui/
│   ├── dto/Product.java             назва і ціна товару
│   └── pages/                       Page Objects: одна сторінка = один клас
│       ├── common/                  блоки, що є на багатьох сторінках
│       │   ├── HeaderBlock.java     верхнє меню
│       │   ├── SidebarBlock.java    фільтри Category і Brands
│       │   └── CartModalBlock.java  спливаюче вікно "Added!"
│       ├── ProductListPage.java     будь-яка сторінка зі списком товарів
│       ├── HomePage.java
│       ├── ProductsPage.java        каталог + пошук
│       ├── ProductDetailsPage.java
│       ├── CartPage.java
│       ├── LoginPage.java
│       ├── CheckoutPage.java        адреса доставки й огляд замовлення
│       └── PaymentPage.java
└── params/                          константи й налаштування
    ├── GeneralParam.java            URL сайту, браузер, headless, таймаути
    ├── UrlParams.java               адреси сторінок
    └── lib/                         enum'и тестових даних: CategoryEnum, BrandEnum

src/test/java/                       ← самі тести
├── runner/
│   ├── RunCucumberTest.java         точка входу: TestNG запускає всі сценарії (паралельно)
│   └── RunFailedScenariosTest.java  повторний запуск лише впалих сценаріїв
├── steps/
│   ├── Hooks.java                   що виконується до і після кожного сценарію
│   ├── api/UserApiSteps.java        створення користувача через API і його видалення після сценарію
│   └── ui/                          кроки (step definitions), згруповані за розділами
│       ├── navigation/  catalogue/  search/  product/  cart/  login/  checkout/
└── datastore/WorldOfData.java       дані, які сценарій запам'ятовує між кроками

src/test/resources/
├── features/ui/                     сценарії (.feature), згруповані за розділами
│   ├── navigation/  catalogue/  search/  product/  cart/  checkout/
├── allure.properties  cucumber.properties  log4j2.xml

config/checkstyle.xml  config/pmd-rules.xml    правила перевірки коду
```

## Як це працює разом

```
Navigation.feature                     текст сценарію
  "When user clicks on "Products" link in header"
        │  Cucumber шукає крок із таким текстом
        ▼
NavigationSteps.java                   крок (step definition)
  @When("user clicks on {string} link in header")
  headerBlock.clickOnHeaderLink(linkText);
        │  крок викликає Page Object
        ▼
HeaderBlock.java                       Page Object: знає локатори
  clickOnVisibleElement(getHeaderLink(linkText));
        │  Page Object використовує дії базового класу
        ▼
BaseClass.java                         дочекатися видимості й клікнути (Selenide)
```

## Як запустити

Потрібні **JDK 21+** і **Google Chrome**. Gradle окремо ставити не треба: його завантажить
wrapper (`gradlew`).

```powershell
# Усі сценарії (39), браузер без вікна, 2 паралельні потоки
./gradlew test

# Лише smoke (24 найважливіші сценарії)
./gradlew test "-Dcucumber.filter.tags=@smoke"

# Один розділ або комбінація тегів
./gradlew test "-Dcucumber.filter.tags=@search"
./gradlew test "-Dcucumber.filter.tags=@catalogue and not @regression"

# Один сценарій за назвою
./gradlew test "-Dcucumber.filter.name=Search ignores letter case"

# Бачити браузер, по одному сценарію
./gradlew test -Dheadless=false -Ddataproviderthreadcount=1

# Усі сценарії + повтор лише впалих (збірка червона, тільки якщо сценарій упав двічі)
./gradlew test rerunFailed --continue

# Перевірка коду: компіляція, Checkstyle, PMD
./gradlew checkstyleMain checkstyleTest pmdMain pmdTest
```

> У PowerShell параметр із пробілами або `@` беріть у лапки цілком, як у прикладах вище.

Звіт Allure:

```powershell
./gradlew test allureReport --continue   # тести + звіт у build/reports/allure-report/allureReport
./gradlew allureServe                    # відкрити звіт останнього запуску в браузері
```

Параметри, які можна передати через `-D`:

| Параметр | За замовчуванням |
|---|---|
| `baseUrl` | `https://automationexercise.com` |
| `browser` | `chrome` |
| `headless` | `true` |
| `browserSize` | `1920x1080` |
| `timeout` | `10000` (мс, скільки Selenide чекає на елемент) |
| `dataproviderthreadcount` | `2` (скільки сценаріїв іде паралельно) |
| `cucumber.filter.tags` | усі сценарії |
| `cucumber.filter.name` | усі сценарії |

## Що покрито

| Feature | Сценарій | Тег |
|---|---|---|
| Navigation | Головна відкривається: слайдер, фільтри, товари | smoke |
| | "Products" у меню відкриває каталог | smoke |
| | "Cart" у меню відкриває порожній кошик | regression |
| | "Home" у меню повертає на головну | regression |
| CategoryFilter | Кожна з 7 категорій відкриває свою сторінку (Scenario Outline) | smoke |
| | Усі товари в "Men > Jeans" справді з цієї категорії | regression |
| | Зміна категорії замінює товари на сторінці | regression |
| BrandFilter | Для кожного з 8 брендів кількість товарів = лічильнику біля бренду (Scenario Outline) | smoke |
| | Усі товари на сторінці "Mast & Harbour" справді цього бренду | regression |
| | Сума лічильників брендів = кількості товарів у каталозі | regression |
| Search | Назва кожного результату містить слово пошуку (jeans, saree, Blue, Cotton) | smoke |
| | Пошук знаходить і за категорією, не лише за назвою | regression |
| | Пошук не залежить від регістру | regression |
| | Пошук за повною назвою | regression |
| | Пошук без збігів не показує товарів | regression |
| | Поле пошуку зберігає запит, URL його містить | regression |
| ProductDetails | "View Product" відкриває деталі саме цього товару | smoke |
| | Деталі показують категорію, ціну, наявність, стан, бренд (таблиця даних) | regression |
| Cart | Товар, доданий з каталогу, з'являється в кошику | smoke |
| | Два різні товари обидва в кошику | regression |
| | Кількість зі сторінки товару (1 і 4) зберігається в кошику з правильною сумою | regression |
| Checkout | Зареєстрований користувач бачить у замовленні товари, суму і свою адресу; далі відкривається оплата (**зразковий тест**, тег `@reference`) | smoke |

Усього **39 сценаріїв**, з них **24** у smoke.

## Важливі рішення

- **Свіжий браузер на кожен сценарій** (`Hooks`): кошик і cookies не перетікають між
  сценаріями, тож їх можна запускати в будь-якому порядку й паралельно.
- **`WorldOfData` замість статичних змінних**: PicoContainer створює новий об'єкт на кожен
  сценарій, тож паралельні сценарії не бачать даних один одного.
- **Блокування реклами** (`Browser`): рекламні домени Google не вантажаться й не перекривають
  кнопки. Це головна причина нестабільних тестів на цьому сайті.
- **Сайт буває перевантажений** і замість сторінки показує «This website is under heavy load
  (queue full)». Від цього три захисти:
  - 2 паралельні потоки замість 3;
  - `BaseClass.openPage` бачить цю сторінку, чекає 5 секунд і відкриває ще раз (до 3 спроб);
  - `rerunFailed` перезапускає впалі сценарії. Якщо він є в команді, збірка червона лише
    тоді, коли сценарій упав **обидва** рази; обидва запуски лишаються у звіті Allure.
- **UI-тести в CI лише вручну**: сайт показує серверам GitHub сторінку перевірки на бота
  (подробиці в [docs/02-github-and-ci.md](docs/02-github-and-ci.md), розділ 4.1). Перевірка
  коду (Checkstyle, PMD) сайту не потребує, тому йде автоматично на кожен PR.
