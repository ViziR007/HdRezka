# GitHub і CI: покроковий посібник

Як зберігати проєкт на GitHub, працювати через гілки й Pull Request і запускати
тести автоматично (CI) за допомогою GitHub Actions.

---

## 1. Основні поняття (за 2 хвилини)

| Термін | Простими словами |
|---|---|
| **Репозиторій (repo)** | папка проєкту з усією історією змін |
| **Коміт (commit)** | «знімок» змін з описом: що і навіщо змінили |
| **Гілка (branch)** | окрема лінія роботи. `main` — головна, стабільна версія |
| **Push** | відправити свої коміти на GitHub |
| **Pull** | забрати чужі зміни з GitHub до себе |
| **Pull Request (PR)** | прохання влити вашу гілку в `main`; тут роблять ревʼю й запускається CI |
| **Merge** | влити гілку в `main` |
| **CI** (Continuous Integration) | сервер, який сам запускає тести на кожну зміну |
| **GitHub Actions** | вбудований у GitHub CI. Налаштовується файлами в `.github/workflows/` |
| **Workflow** | один такий файл: «коли» запускати і «що» робити |
| **Artifact** | файл, який CI зберіг після запуску (у нас — звіт Allure) |

## 2. Одноразове налаштування

### 2.1 Git знає, хто ви

```powershell
git config --global user.name "Ваше Ім'я"
```

Для особистого публічного проєкту краще не світити робочу пошту в історії комітів.
Використайте приховану адресу GitHub: **Settings → Emails → «Keep my email addresses
private»**. Там буде адреса вигляду `12345+нік@users.noreply.github.com`.
Задайте її лише для цього проєкту (команду запускати в папці проєкту):

```powershell
git config user.email "12345+нік@users.noreply.github.com"
```

> У цьому проєкті так уже налаштовано.

### 2.2 Вхід у GitHub з консолі

Найпростіше — через GitHub CLI (`gh`):

```powershell
gh auth login
```

Обирайте: GitHub.com → SSH (або HTTPS) → Login with a web browser.
Перевірка: `gh auth status`.

### 2.3 Створити репозиторій і перший push

> Для цього проєкту репозиторій **уже створено**: [`ViziR007/HdRezka`](https://github.com/ViziR007/HdRezka)
> (публічний), а remote `origin` налаштовано. Перший раз код відправляють так:
>
> ```powershell
> git push -u origin main
> ```

Для нового проєкту в майбутньому все робить одна команда, запущена в папці проєкту:

```powershell
gh repo create назва-репо --private --source . --remote origin --push
```

`--private` створює приватний репозиторій, `--public` — публічний.
Видимість можна змінити пізніше: **Settings → General → Danger Zone → Change visibility**.

**Для резюме репозиторій має бути публічним**, інакше рекрутер його не побачить.
Перед тим як відкрити, перевірте, що в коді немає паролів, токенів і робочих даних.

## 3. Щоденна робота: гілка → коміт → PR → CI → merge

Ніколи не працюйте прямо в `main`. Кожна задача — окрема гілка.

```powershell
# 1. Оновити main
git checkout main
git pull

# 2. Створити гілку для задачі
git checkout -b feature/subscription-test

# 3. ...пишемо сценарій і кроки, запускаємо локально: ./gradlew test...

# 4. Подивитися, що змінилось
git status
git diff

# 5. Закомітити
git add .
git commit -m "Add subscription test for the footer"

# 6. Відправити гілку на GitHub
git push -u origin feature/subscription-test

# 7. Відкрити Pull Request
gh pr create --fill
```

Далі:
1. Перед PR запустіть UI-тести локально: `./gradlew test`. У CI вони автоматично
   не запускаються (чому — див. розділ 4.1), тож локальний прогін і є головною перевіркою.
2. На кожен PR автоматично запускається **Code quality**: компіляція, Checkstyle, PMD.
   Унизу PR видно ✅ або ❌. Якщо ❌, натисніть **Details**, виправте й запуште ще раз.
3. За бажанням запустіть UI-тести в CI для своєї гілки вручну (розділ 4.2):
   у полі **Use workflow from** оберіть свою гілку.
4. Коли все ✅ — **Merge pull request** → **Confirm merge** → **Delete branch**.

### Назви гілок

| Префікс | Для чого | Приклад |
|---|---|---|
| `feature/` | нові тести чи можливості | `feature/login-tests` |
| `fix/` | виправлення тесту | `fix/flaky-cart-modal` |
| `chore/` | налаштування, залежності | `chore/update-selenide` |

Якщо працюєте з Jira, додайте ключ задачі: `feature/QA-12-login-tests`
(див. [03-jira.md](03-jira.md)).

### Повідомлення коміту

Коротко, англійською, у наказовому способі: що робить коміт.

- ✅ `Add brand filter tests`
- ✅ `Fix flaky add-to-cart click covered by ad`
- ❌ `fix`, `changes`, `asdf`, `wip`

## 4. Як працює наш CI

У проєкті два workflow:

| Файл | Коли запускається | Що робить |
|---|---|---|
| [`code-quality.yml`](../.github/workflows/code-quality.yml) | сам: на кожен push у `main` і кожен PR | компіляція, Checkstyle, PMD — сайт не потрібен |
| [`ui-tests.yml`](../.github/workflows/ui-tests.yml) | вручну, кнопкою **Run workflow** | сценарії Cucumber у браузері + звіт Allure |

### Code quality

```yaml
name: Code quality

# Compiles the code and runs Checkstyle and PMD. It never opens the site,
# so unlike the UI tests it can run on every push and pull request.
on:
  push:
    branches: [main]
  pull_request:

jobs:
  code-quality:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v7

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: "21"

      - uses: gradle/actions/setup-gradle@v6

      - name: Compile, Checkstyle and PMD
        run: |
          chmod +x gradlew
          ./gradlew compileTestJava checkstyleMain checkstyleTest pmdMain pmdTest --continue

      - name: Upload Checkstyle and PMD reports
        if: failure()
        uses: actions/upload-artifact@v7
        with:
          name: code-quality-reports
          path: |
            build/reports/checkstyle
            build/reports/pmd
```

### UI tests

```yaml
name: UI tests

# Manual runs only: the site shows a bot-verification page to GitHub-hosted runners,
# so automatic runs failed for reasons unrelated to the code.
on:
  workflow_dispatch:
    inputs:
      tags:
        description: "Cucumber tags, e.g. @smoke or \"@search and not @regression\". Empty = all scenarios"
        required: false
        default: ""

jobs:
  ui-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v7

      - uses: actions/setup-java@v6
        with:
          distribution: temurin
          java-version: "21"

      - uses: gradle/actions/setup-gradle@v6

      # Tests, the rerun of failed scenarios and the report run in one Gradle call:
      # a separate `allureReport` call finds no results. --continue builds the report even when tests fail.
      - name: Run scenarios and build Allure report
        env:
          TAGS: ${{ inputs.tags }}
        run: |
          chmod +x gradlew
          if [ -n "$TAGS" ]; then
            ./gradlew test rerunFailed allureReport --continue -Dcucumber.filter.tags="$TAGS"
          else
            ./gradlew test rerunFailed allureReport --continue
          fi

      - name: Upload Allure report
        if: always()
        uses: actions/upload-artifact@v7
        with:
          name: allure-report
          path: build/reports/allure-report/allureReport
          if-no-files-found: error
```

`uses:` — готова дія від когось (як бібліотека), `run:` — звичайні команди в терміналі.

Що тут важливо:
- `test rerunFailed allureReport` в **одній** команді Gradle. Якщо запустити звіт окремою
  командою, Gradle не бачить результатів тестів і звіт виходить порожнім (`NO-SOURCE`).
- `rerunFailed` — повторний запуск лише впалих сценаріїв (на випадок перевантаження сайту).
- `--continue` — виконати всі задачі, навіть якщо тести впали. Крок усе одно стане червоним,
  тож падіння не загубиться.
- `if: always()` у завантаженні звіту — зберегти його і після падіння тестів.
- `if-no-files-found: error` — якщо звіту немає, крок впаде, а не мовчки пропуститься.
- `@v7`, `@v6` — версії дій. Застарілі версії GitHub позначає попередженням;
  оновлюйте їх (або доручіть це Dependabot, розділ 5.6).

### 4.1 Чому CI запускається лише вручну

Спершу CI запускався сам на кожен push у `main` і на кожен PR:

```yaml
on:
  push:
    branches: [main]
  pull_request:
  workflow_dispatch:
```

Перший запуск пройшов 37 з 37. Але далі всі тести почали падати однаково:
`Element not found {.features_items h2.title}`. Скріншоти у звіті Allure показали
причину: замість сайту — сторінка «Please wait while your request is being verified...».
Сайт перевіряє на бота запити із серверів GitHub Actions і не пускає їх далі.

Висновки, які варто запам'ятати:
- **Це падіння через середовище, а не баг продукту і не баг тесту.** Звіт зі скріншотами
  допоміг зрозуміти це за хвилину, а не годину.
- **Перевірки на бота не обходять.** Якщо це ваш продукт, просять команду вимкнути
  перевірку для тестового середовища або дозволити IP-адреси CI.
- **Перезапуск не лікує стабільну проблему.** Ми перезапустили, і результат не змінився.
- Тому автоматичні запуски UI-тестів вимкнено, а **Run workflow** лишився: так можна
  перевірити, чи пропускає сайт сервери GitHub знову. Якщо пропускає, поверніть блок `on:` вище.
- А от перевірці коду сайт не потрібен, тому вона винесена в окремий workflow
  **Code quality** і йде автоматично. Так кожен PR усе одно отримує ✅/❌.

### 4.2 Як подивитися результат і запустити вручну

1. Репозиторій → вкладка **Actions**.
2. Клікніть потрібний запуск, далі job **ui-tests**.
3. Розгорніть крок **Run scenarios and build Allure report**: там той самий вивід, що й локально (PASSED/FAILED).
4. Унизу сторінки запуску, в розділі **Artifacts**, завантажте `allure-report`, розпакуйте
   й відкрийте `index.html`. Якщо звіт не відкривається з диска, виконайте в розпакованій
   папці `npx http-server` або `python -m http.server` і відкрийте адресу з консолі.

**Запуск вручну (наприклад, лише smoke):** **Actions** → **UI tests** (ліворуч) →
**Run workflow** → у полі `tags` впишіть `@smoke` → **Run workflow**.
У поле можна писати й вирази Cucumber: `@search and not @regression`, `@cart or @product`.

Або з консолі:

```powershell
gh workflow run ui-tests.yml -f tags=@smoke
gh run watch
```

## 5. Корисні доповнення до CI

### 5.1 Нічний запуск за розкладом

Додайте в `on:` блок `schedule`. Час у UTC, формат cron:
`хвилина година день місяць день_тижня`.

```yaml
on:
  schedule:
    - cron: "0 3 * * 1-5"     # щобудня о 03:00 UTC
```

### 5.2 Бейдж статусу в README

Додайте на початок `README.md`, і всі бачитимуть, чи проходять тести:

```markdown
![Code quality](https://github.com/ViziR007/HdRezka/actions/workflows/code-quality.yml/badge.svg)
```

### 5.3 Звіт Allure на GitHub Pages (посилання замість завантаження)

Звіт стане доступним за адресою `https://<нік>.github.io/<репо>/`, і посилання можна
дати в резюме.

> GitHub Pages безкоштовні для **публічних** репозиторіїв. Для приватних потрібен платний план.

1. **Settings → Pages → Source: GitHub Actions**.
2. У workflow замініть крок **Upload Allure report** на крок `Upload report for Pages`
   (він лишається всередині job `ui-tests`). Нижче, на тому ж рівні відступу, що й
   `ui-tests:`, додайте другий job `deploy-report`:

```yaml
      - name: Upload report for Pages
        if: always() && github.ref == 'refs/heads/main'
        uses: actions/upload-pages-artifact@v5
        with:
          path: build/reports/allure-report/allureReport

  deploy-report:
    needs: ui-tests
    if: always() && github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    permissions:
      pages: write
      id-token: write
    environment:
      name: github-pages
      url: ${{ steps.deployment.outputs.page_url }}
    steps:
      - id: deployment
        uses: actions/deploy-pages@v5
```

### 5.4 Секрети (паролі, токени)

**Ніколи** не пишіть паролі й токени в код: навіть після видалення вони лишаються
в історії git.

1. **Settings → Secrets and variables → Actions → New repository secret**.
2. Назва `JIRA_API_TOKEN`, значення — сам токен.
3. У workflow: `${{ secrets.JIRA_API_TOKEN }}`.

GitHub сам приховує значення секретів у логах (`***`).

### 5.5 Захист гілки main

Щоб у `main` нічого не потрапляло без PR і зелених тестів:
**Settings → Branches → Add branch ruleset** (або **Rules → Rulesets**):

- Target: `main`;
- ✅ Require a pull request before merging;
- ✅ Require status checks to pass → додайте `code-quality` (UI-тести йдуть вручну, тож їх не додаємо);
- ✅ Block force pushes.

> Для приватних репозиторіїв на безкоштовному плані ці правила не діють,
> а для публічних працюють безкоштовно.

### 5.6 Автооновлення залежностей (Dependabot)

Файл `.github/dependabot.yml`. Раз на тиждень GitHub сам відкриватиме PR з новими
версіями Selenide, Cucumber тощо, і CI перевірить, що нічого не зламалось:

```yaml
version: 2
updates:
  - package-ecosystem: gradle
    directory: /
    schedule:
      interval: weekly
  - package-ecosystem: github-actions
    directory: /
    schedule:
      interval: weekly
```

## 6. Типові проблеми в CI

| Помилка | Причина | Рішення |
|---|---|---|
| `./gradlew: Permission denied` | у `gradlew` немає права на виконання | `git update-index --chmod=+x gradlew`, потім коміт (у нас уже зроблено) |
| `/bin/sh^M: bad interpreter` | Windows-переноси рядків (CRLF) у `gradlew` | файл `.gitattributes` з `* text=auto eol=lf` (у нас уже є) |
| Локально проходить, у CI падає | інший розмір екрана, повільніша машина | задайте `browserSize`, використовуйте очікування Selenide, а не `sleep` |
| `Could not resolve ...` | не завантажилась залежність | перезапустіть job; перевірте назву й версію в `build.gradle.kts` |
| Тести впали, а звіту немає | крок звіту без `if: always()` | додати `if: always()` |
| `allureReport NO-SOURCE`, артефакт порожній | звіт зібрано окремою командою Gradle | `./gradlew test allureReport --continue` однією командою |

## 7. Як оформити репозиторій для резюме

1. Зробіть репозиторій **публічним**.
2. Праворуч на сторінці репозиторію натисніть ⚙️ біля **About**: додайте опис і теги
   (topics): `test-automation`, `selenide`, `cucumber`, `bdd`, `testng`, `java`, `allure`,
   `page-object`, `github-actions`.
3. У профілі GitHub → **Customize your pins** → закріпіть цей репозиторій.
4. Додайте бейдж CI (5.2) і посилання на звіт Allure (5.3) на початок README.
5. Тримайте історію комітів чистою: зрозумілі повідомлення, робота через PR.
6. У резюме опишіть коротко, наприклад: *«BDD UI test framework: Java 21, Cucumber,
   TestNG, Selenide, Page Object, Allure; 38 parallel scenarios (search, filters, cart);
   Checkstyle and PMD on every PR via GitHub Actions»* і дайте посилання.
