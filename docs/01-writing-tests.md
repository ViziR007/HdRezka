# Як правильно писати автотести

Простий посібник для початківця. Усі приклади взято з цього проєкту.

---

## 1. Що таке автотест

Автотест — це ручний тест-кейс, записаний так, щоб його виконував комп'ютер.
У цьому проєкті тест складається з **трьох шарів**:

| Шар | Де лежить | Хто його «читає» |
|---|---|---|
| **Сценарій** (`.feature`) | `src/test/resources/features/ui/...` | людина: QA, аналітик, менеджер |
| **Кроки** (step definitions) | `src/test/java/steps/ui/...` | Cucumber: перекладає речення сценарію в код |
| **Page Objects** | `src/main/java/model/ui/pages/...` | код: знає, де на сторінці кнопки й поля |

Сценарій каже **що** перевіряємо, кроки — **якими діями**, Page Object — **де саме** на сторінці.

## 2. Що автоматизувати, а що ні

**Автоматизуйте:**
- сценарії, які повторюються в кожному релізі (smoke, регрес);
- головні шляхи користувача: пошук, фільтри, кошик, логін;
- перевірки з багатьма даними (усі 8 брендів, усі 7 категорій).

**Не автоматизуйте:**
- те, що перевіряють один раз;
- дизайн «на око» (колір, відступи);
- те, що часто змінюється, поки фіча не стабілізується;
- капчі та анти-бот захист: їх для тестів вимикають на тестовому середовищі, а не обходять.

Теги в нас: `@smoke` — найважливіше, «сайт загалом живий»; `@regression` — решта.
Плюс тег розділу на рівні Feature: `@navigation`, `@catalogue`, `@search`, `@product`, `@cart`.

---

## 3. Шар 1: сценарій (Gherkin)

Сценарій пишуть мовою **Gherkin**: ключові слова англійською й прості речення.

```gherkin
@catalogue @brandFilter                       ← теги для всієї Feature
Feature: Brand filter                          ← що тестуємо
  As a shopper I want to filter products by brand

  Background:                                  ← виконується перед КОЖНИМ сценарієм цього файлу
    Given user opens products page

  @smoke
  Scenario: Every product on the "Mast & Harbour" page is of that brand
    When user selects brand "Mast & Harbour" in sidebar
    Then details page of every listed product shows brand "Mast & Harbour"
```

| Слово | Значення |
|---|---|
| `Given` | передумова, стан до дії |
| `When` | дія, яку перевіряємо |
| `Then` | очікуваний результат |
| `And` / `But` | продовження попереднього слова |
| `Background` | спільні `Given` для всіх сценаріїв файлу |

### Scenario Outline: один сценарій, багато даних

Замість 8 однакових сценаріїв для 8 брендів пишемо один шаблон і таблицю:

```gherkin
  Scenario Outline: Brand "<brand>" page shows as many products as its counter
    Given user remembers the product counter of brand "<brand>"
    When user selects brand "<brand>" in sidebar
    Then number of listed products equals the remembered counter
    Examples:
      | brand          |
      | Polo           |
      | H&M            |
      | Mast & Harbour |
```

Cucumber запустить сценарій стільки разів, скільки рядків у `Examples`, і підставить
значення замість `<brand>`.

### Таблиця даних (DataTable): багато полів в одному кроці

```gherkin
    Then product details are:
      | Name     | Blue Top     |
      | Category | Women > Tops |
      | Price    | Rs. 500      |
```

У коді таблиця приходить як `Map<String, String>` (див. `ProductDetailsSteps`).

### Правила хорошого сценарію

1. **Пишіть мовою користувача, а не мовою коду.**
   - ❌ `When user clicks xpath "//a[@href='/products']"`
   - ✅ `When user clicks on "Products" link in header`
2. **Один сценарій — одна поведінка.** Назва (`Scenario:`) каже, що має статися.
3. **`When` — одна дія.** Якщо дій кілька, то або це підготовка (у `Given`), або два сценарії.
4. **`Then` перевіряє результат, а не робить дії.**
5. **Перевикористовуйте кроки.** Перш ніж писати новий крок, пошукайте схожий (Ctrl+Shift+F
   по тексту в `steps/`). `user opens products page` уже є — не пишіть `I go to catalogue`.
6. **Без деталей реалізації.** У сценарії немає таймаутів, локаторів і назв класів.

---

## 4. Шар 2: кроки (step definitions)

Кожне речення сценарію пов'язане з методом через анотацію з тим самим текстом:

```java
public class FilterSteps {

    private final SidebarBlock sidebarBlock = new SidebarBlock();
    private final ProductListPage productListPage = new ProductListPage();
    private final WorldOfData worldOfData;

    public FilterSteps(WorldOfData worldOfData) {          // ← PicoContainer передасть сюди дані сценарію
        this.worldOfData = worldOfData;
    }

    @When("user selects brand {string} in sidebar")       // ← {string} = текст у лапках зі сценарію
    public void userSelectsBrandInSidebar(String brand) {
        sidebarBlock.selectBrand(BrandEnum.of(brand));
    }

    @Then("number of listed products equals the remembered counter")
    public void numberOfListedProductsEqualsTheRememberedCounter() {
        assertThat(productListPage.getProductsCount())
                .isEqualTo(worldOfData.getExpectedProductCount());
    }
}
```

Параметри в тексті кроку: `{string}` — у лапках, `{int}` — ціле число, `{word}` — одне слово.

### Як передати значення між кроками: `WorldOfData`

Часто `Given` щось запам'ятовує, а `Then` це перевіряє. Для цього є `WorldOfData`:

```java
@Given("user remembers the product counter of brand {string}")
public void userRemembersTheProductCounterOfBrand(String brand) {
    worldOfData.setExpectedProductCount(sidebarBlock.getProductCountShownForBrand(BrandEnum.of(brand)));
}
```

PicoContainer створює **новий** `WorldOfData` на кожен сценарій і передає **той самий** об'єкт
усім класам кроків цього сценарію. Тому паралельні сценарії не заважають один одному.
❌ Ніколи не зберігайте такі дані в `static` полях: паралельні сценарії перезапишуть їх.

### Правила для кроків

- **У кроці немає локаторів.** Лише виклики Page Objects і перевірки.
- **Перевірки (`assertThat`) — тільки в `Then`-кроках.** Page Object повертає значення,
  а крок вирішує, правильне воно чи ні.
- **Один клас кроків — один розділ** (`CartSteps`, `SearchSteps`...). Спільні кроки для всіх
  списків товарів — у `ProductListSteps`.
- **Конкретні перевірки.**
  - ❌ `assertThat(cart.getProductNames()).isNotEmpty();` — «щось там є».
  - ✅ `assertThat(cart.getProductNames()).containsExactlyInAnyOrderElementsOf(remembered);`
- **Soft assertions**, коли перевіряєте багато полів чи товарів: побачите всі розбіжності
  одразу, а не лише першу. Не забудьте `softly.assertAll()` в кінці.

---

## 5. Шар 3: Page Objects і `BaseClass`

Page Object знає **де** елементи й **як** з ними працювати. Кожен наслідує `BaseClass`.

```java
public class ProductsPage extends ProductListPage {

    private final SelenideElement searchField = $(By.xpath("//input[@id='search_product']"));
    private final SelenideElement searchBtn = $(By.xpath("//button[@id='submit_search']"));

    public void searchProduct(String query) {
        setValueToVisibleElement(searchField, query);    // ← дії з BaseClass
        clickOnVisibleElement(searchBtn);
        waitForListTitle(SEARCHED_PRODUCTS_TITLE);
    }
}
```

### Навіщо `BaseClass`

У ньому зібрано дії, з яких будуються всі сторінки: `openPage`, `clickOnVisibleElement`,
`clickOnVisibleElementWithScrollTo`, `setValueToVisibleElement`, `hoverOnElement`,
`getTextOfVisibleElement`, `isElementDisplayedWithWait` тощо. Кожна дія **сама чекає**,
поки елемент стане видимим. Тому:
- Page Objects короткі й однакові на вигляд;
- якщо треба змінити, як ми клікаємо (наприклад, додати лог), правимо одне місце;
- ніде немає `Thread.sleep`.

### Правила для Page Objects

- **Назви методів — що робить користувач:** `clickOnAddToCartBtn`, `selectBrand`, `getProductName`.
- **Методи повертають дані, а не перевіряють їх.** `getModalTitle()` повертає текст, а
  `assertThat` — у кроці.
- **Блоки, що повторюються на різних сторінках** (меню, бічна панель, спливаюче вікно) —
  окремі класи в `pages/common/`.
- **Константи й тестові дані — у `params/`**, а не «магічними» рядками в коді.

### Локатори: як писати XPath

У проєкті локатори пишуться через `By.xpath(...)`. Обирайте найстабільнішу «зачіпку»:

| Пріоритет | Приклад | Коментар |
|---|---|---|
| 1. `id` | `//input[@id='search_product']` | унікальний, рідко змінюється |
| 2. `data-*` атрибут | `//*[@data-cy='confirm']` | спеціально для тестів, якщо розробники додали |
| 3. Осмислений атрибут чи клас | `//div[@class='brands-name']//a[@href='/brand_products/Polo']` | добре, якщо клас означає зміст, а не стиль |
| 4. Текст | `//a[normalize-space()='Add to cart']` | ламається при зміні тексту чи мови |
| ❌ Ніколи | `/html/body/div[3]/div/div[2]/a[5]` | ламається від будь-якої зміни верстки |

Корисні прийоми XPath:

| Що | XPath |
|---|---|
| атрибут дорівнює | `//input[@id='quantity']` |
| клас містить слово | `//h2[contains(@class,'title')]` |
| текст без зайвих пробілів | `//h4[normalize-space()='Blue Top']` |
| текст починається з | `//p[starts-with(normalize-space(),'Category:')]` |
| елемент усередині іншого | `//div[@id='cartModal']//button` |
| N-й елемент зі списку | `(//div[@class='product-image-wrapper'])[2]` |
| рядок таблиці, що містить текст | `//tr[.//h4[normalize-space()='Blue Top']]` |
| пошук від знайденого елемента | `card.$(By.xpath(".//p"))` ← крапка на початку! |

**Як перевірити локатор:** F12 → вкладка Elements → Ctrl+F → вставте XPath.
Праворуч має бути `1 of 1`. Якщо `1 of 5`, локатор неунікальний.

> Реальний випадок із проєкту: посилання «Products» у меню починається з іконки-символу,
> тому `normalize-space()='Products'` його не знаходив. Рішення:
> `normalize-space(text()[last()])='Products'` — порівнюємо лише останній текстовий вузол.

---

## 6. Hooks: що відбувається до й після сценарію

`steps/Hooks.java`:

| Хук | Що робить |
|---|---|
| `@Before(order = 0)` | налаштовує Selenide (один раз) і пише в лог початок сценарію |
| `@After(order = 90)` | якщо сценарій упав, додає скріншот у звіт |
| `@After(order = 80)` | закриває браузер, тож наступний сценарій стартує з чистим кошиком |

`@Before` виконуються від меншого `order` до більшого, `@After` — навпаки.

---

## 7. Покроково: додаємо новий тест від нуля

Приклад: підписка у футері показує повідомлення про успіх.

**Крок 1. Пройдіть сценарій руками.** Відкрийте сайт, прокрутіть униз, введіть email у поле
Subscription, натисніть стрілку. З'являється «You have been successfully subscribed!»

**Крок 2. Знайдіть локатори** (F12 → Inspect): поле `//input[@id='susbscribe_email']`,
кнопка `//button[@id='subscribe']`, повідомлення `//div[@id='success-subscribe']`.
Перевірте кожен через Ctrl+F.

**Крок 3. Напишіть сценарій** `src/test/resources/features/ui/footer/Subscription.feature`:

```gherkin
@footer
Feature: Subscription
  As a shopper I want to subscribe to news

  @regression
  Scenario: Subscribing with a valid email shows a success message
    Given user opens home page
    When user subscribes with email "test@example.com"
    Then subscription message "You have been successfully subscribed!" is displayed
```

`user opens home page` уже існує — перевикористовуємо.

**Крок 4. Запустіть, щоб побачити заготовки кроків.** Cucumber підкаже, яких кроків бракує,
і надрукує готові заготовки методів:

```powershell
./gradlew test "-Dcucumber.filter.tags=@footer"
```

**Крок 5. Додайте Page Object** `src/main/java/model/ui/pages/common/FooterBlock.java`:

```java
public class FooterBlock extends BaseClass {

    private final SelenideElement subscribeEmailField = $(By.xpath("//input[@id='susbscribe_email']"));
    private final SelenideElement subscribeBtn = $(By.xpath("//button[@id='subscribe']"));
    private final SelenideElement successMessage = $(By.xpath("//div[@id='success-subscribe']"));

    public void subscribe(String email) {
        setValueToVisibleElement(subscribeEmailField, email);
        clickOnVisibleElementWithScrollTo(subscribeBtn);
    }

    public String getSuccessMessage() {
        return getTextOfVisibleElement(successMessage);
    }
}
```

**Крок 6. Додайте кроки** `src/test/java/steps/ui/footer/FooterSteps.java`:

```java
public class FooterSteps {

    private final FooterBlock footerBlock = new FooterBlock();

    @When("user subscribes with email {string}")
    public void userSubscribesWithEmail(String email) {
        footerBlock.subscribe(email);
    }

    @Then("subscription message {string} is displayed")
    public void subscriptionMessageIsDisplayed(String expectedMessage) {
        assertThat(footerBlock.getSuccessMessage()).isEqualTo(expectedMessage);
    }
}
```

**Крок 7. Запустіть з вікном браузера:**

```powershell
./gradlew test "-Dcucumber.filter.tags=@footer" -Dheadless=false
```

**Крок 8. Зламайте навмисно.** Змініть очікуваний текст у сценарії, переконайтеся, що тест
падає з зрозумілим повідомленням, і поверніть як було. Тест, який ніколи не падає, нічого
не перевіряє.

**Крок 9. Перевірте код і всі тести:**

```powershell
./gradlew checkstyleMain checkstyleTest pmdMain pmdTest
./gradlew test
```

**Крок 10. Закомітьте** у свою гілку й відкрийте Pull Request
(див. [02-github-and-ci.md](02-github-and-ci.md)).

---

## 8. Тест упав — що робити

1. **Прочитайте повідомлення в консолі.** AssertJ пише, що очікувалося й що прийшло:
   ```
   expected: "Rs. 500"
    but was: "Rs. 400"
   ```
   Selenide пише, який елемент не знайшовся, скільки чекав і де зберіг HTML сторінки:
   ```
   Element not found {By.xpath: //div[@id='cartModal']}
   Page source: file:/.../build/reports/tests/1797596508887.1.html
   Timeout: 10 s.
   ```
2. **Відкрийте звіт Allure** (`./gradlew allureServe`): кроки сценарію і скріншот у момент падіння.
3. **Подивіться збережений HTML сторінки** (шлях після `Page source:`).
4. **Запустіть з вікном**: `-Dheadless=false -Ddataproviderthreadcount=1`.
5. **Вирішіть, чий це баг:**
   - сайт поводиться неправильно → **баг продукту**, заводимо в Jira;
   - змінилась верстка й локатор застарів → виправляємо Page Object;
   - падає через середовище (сайт перевантажений, перевірка на бота) → це не баг тесту
     й не баг продукту; див. нижче.

> Реальний випадок із проєкту: 3 сценарії пошуку впали з `Element not found`. У збереженому
> HTML було «This website is under heavy load (queue full)». Тести були правильні, просто
> три паралельні браузери перевантажили сайт. Рішення: 2 потоки замість 3 і `rerunFailed`.

## 9. Нестабільні (flaky) тести

Flaky-тест то проходить, то падає без змін у коді. Через них команда перестає довіряти тестам.

| Причина | Як лікувати |
|---|---|
| `Thread.sleep` або відсутність очікування | дії `BaseClass`, які самі чекають |
| Реклама, cookie-банер, попап перекриває кнопку | закрити або заблокувати (у нас `Browser`) |
| Сценарії залежать один від одного | свіжий браузер і `WorldOfData` на кожен сценарій |
| Дані в `static` полях при паралельному запуску | лише `WorldOfData` |
| Сайт не витримує навантаження | менше потоків (`dataproviderthreadcount`) |
| Дані на сервері змінюються | брати очікування з самої сторінки, а не хардкодити |

Від перевантаження сайту в проєкті три захисти: 2 потоки замість 3; `openPage` у `BaseClass`
розпізнає сторінку «under heavy load» і пробує ще раз; `./gradlew test rerunFailed` перезапускає
впалі сценарії, і збірка червона, лише якщо сценарій упав двічі.

`rerunFailed` — це другий шанс для падінь через **середовище**. Він не лікує flaky-тест:
сценарій, що падає двічі, — справжня проблема, а перше падіння лишається у звіті.
Якщо сценарій регулярно проходить лише з другого разу, шукайте причину, а не покладайтеся на повтор.

## 10. Чекліст перед комітом

- [ ] Сценарій написано мовою користувача, назва пояснює, що перевіряється
- [ ] Перевикористано наявні кроки, де можна
- [ ] У кроках немає локаторів; `assertThat` — лише в `Then`
- [ ] У Page Objects немає перевірок, а дії йдуть через `BaseClass`
- [ ] Немає `Thread.sleep` і `static` даних сценарію
- [ ] Перевірки конкретні, а не «щось є»
- [ ] Тест падає, якщо зламати те, що він перевіряє
- [ ] Стоять теги: розділ на Feature і `@smoke` або `@regression` на сценарії
- [ ] `./gradlew checkstyleMain checkstyleTest pmdMain pmdTest` без помилок
- [ ] `./gradlew test` зелений
- [ ] Немає паролів, токенів і особистих даних у коді

## 11. Словник

| Термін | Що означає |
|---|---|
| **BDD** | Behaviour-Driven Development: тести описують поведінку звичайною мовою |
| **Gherkin** | мова сценаріїв: Feature, Scenario, Given, When, Then |
| **Feature-файл** | файл `.feature` зі сценаріями однієї функції |
| **Step definition** | Java-метод, прив'язаний до речення сценарію |
| **Scenario Outline** | шаблон сценарію + таблиця `Examples` |
| **DataTable** | таблиця даних усередині кроку |
| **Background** | спільні кроки на початку кожного сценарію файлу |
| **Hook** | код до/після сценарію (`@Before`, `@After`) |
| **Тег** | мітка `@smoke`, за якою обирають, що запускати |
| **Page Object** | клас, що описує сторінку: її елементи й дії з ними |
| **Локатор** | «адреса» елемента: XPath або CSS |
| **PicoContainer** | бібліотека, що передає спільні об'єкти в класи кроків |
| **Soft assertion** | перевірка, що збирає всі помилки, а не зупиняється на першій |
| **Flaky** | нестабільний тест |
| **Headless** | браузер без вікна |
| **Checkstyle / PMD** | інструменти, що перевіряють стиль коду й типові помилки |
