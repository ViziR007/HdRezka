# Jira: як пов'язати автотести із задачами

Цей розділ знадобиться, коли захочете вести проєкт як у справжній команді:
задачі в Jira, код на GitHub, тести в CI, і все пов'язано між собою.

> Для особистого проєкту створіть **власний** безкоштовний сайт Jira
> (atlassian.com → Jira → Get it free), а не використовуйте робочу Jira.
> Безкоштовний план підтримує до 10 користувачів і містить Jira Automation
> з обмеженою кількістю запусків на місяць. Для навчального проєкту цього достатньо.

Нижче варіанти від найпростішого до складнішого. Робіть їх по черзі, коли буде потреба.

---

## Варіант 1. Задачі для автотестів (без жодних інтеграцій)

1. Створіть проєкт: **Projects → Create project → Scrum** (або Kanban), ключ, наприклад, `QA`.
2. На кожен новий тест чи набір тестів — задача:
   - **Summary:** `Automate: brand filter shows correct product count`
   - **Description:** сценарій мовою Gherkin (Given / When / Then,
     див. [01-writing-tests.md](01-writing-tests.md), розділ 3);
   - **Labels:** `automation`, `smoke`.
3. Статуси: `To Do → In Progress → In Review → Done`.

Цього вже достатньо, щоб показати на співбесіді процес: «задача → гілка → PR → CI → Done».

## Варіант 2. Зв'язати GitHub і Jira (ключ задачі в гілці й коміті)

Після цього в кожній задачі Jira видно її гілки, коміти, PR і статус CI.

**Налаштування (один раз):**
1. Jira → **Apps → Explore more apps** → знайдіть **GitHub for Jira** (від Atlassian) → **Get app**.
2. **Connect GitHub organization** → увійдіть у GitHub → дозвольте доступ до репозиторію
   `HdRezka`.

**Як користуватися:** просто пишіть ключ задачі (`QA-12`):

| Де | Приклад |
|---|---|
| Назва гілки | `feature/QA-12-subscription-test` |
| Коміт | `QA-12 Add subscription test` |
| Назва PR | `QA-12 Subscription test` |

**Smart commits** — керування задачею прямо з коміту:

```
QA-12 #comment Тест готовий, чекає ревʼю
QA-12 #time 1h 30m
QA-12 #done
```

`#comment` додає коментар, `#time` списує час, `#done` переводить задачу в статус
з такою назвою (перехід `Done` має існувати у вашому workflow).

## Варіант 3. Jira Automation: задача рухається сама

Jira Automation — правила «**Якщо** сталося X → **то** зроби Y» без коду.
Відкривається так: **Project settings → Automation → Create rule**.

### Правило А. PR змерджено → задача в Done

Потрібен варіант 2 (GitHub for Jira).

1. **Trigger:** `Pull request merged`.
2. **Action:** `Transition work item` → статус `Done`.
3. Назва правила: `PR merged → Done` → **Turn on**.

Тепер після merge PR з `QA-12` у назві задача `QA-12` сама закривається.

### Правило Б. Гілку створено → задача In Progress

1. **Trigger:** `Branch created`.
2. **Action:** `Transition work item` → `In Progress`.

### Правило В. Тести в CI впали → створити баг у Jira

Тут GitHub Actions «стукає» в Jira, коли тести впали.

**Крок 1. Правило в Jira:**
1. **Trigger:** `Incoming webhook`. Jira покаже **URL** і **Secret**: скопіюйте обидва.
2. **Action:** `Create work item`:
   - Project: `QA`, Work type: `Bug`;
   - Summary: `UI tests failed on {{webhookData.branch}}`;
   - Description:
     ```
     Workflow run: {{webhookData.runUrl}}
     Commit: {{webhookData.commit}}
     Allure report: download the "allure-report" artifact from the run above.
     ```
3. **Turn on**.

`{{webhookData.поле}}` — це значення з JSON, який надішле GitHub (крок 3).

**Крок 2. Секрети в GitHub** (див. [02-github-and-ci.md](02-github-and-ci.md), розділ 5.4):
- `JIRA_WEBHOOK_URL` — URL з правила;
- `JIRA_WEBHOOK_SECRET` — Secret з правила.

> У нашому проєкті CI запускається лише вручну (див. [02-github-and-ci.md](02-github-and-ci.md),
> розділ 4.1), тож це правило спрацює лише після ручного запуску. Повна користь від нього —
> коли CI запускається сам.

**Крок 3. Крок у workflow.** Додайте в кінець `steps` у `.github/workflows/ui-tests.yml`:

```yaml
      - name: Report failure to Jira
        if: failure() && github.ref == 'refs/heads/main'
        env:
          URL: ${{ secrets.JIRA_WEBHOOK_URL }}
          TOKEN: ${{ secrets.JIRA_WEBHOOK_SECRET }}
          RUN_URL: ${{ github.server_url }}/${{ github.repository }}/actions/runs/${{ github.run_id }}
        run: |
          curl -sS -X POST "$URL" \
            -H "Content-Type: application/json" \
            -H "X-Automation-Webhook-Token: $TOKEN" \
            -d "{\"branch\": \"${GITHUB_REF_NAME}\", \"commit\": \"${GITHUB_SHA}\", \"runUrl\": \"${RUN_URL}\"}"
```

- `if: failure()` — крок виконується, лише якщо щось упало;
- `github.ref == 'refs/heads/main'` — баги заводяться лише для `main`, а не для кожного
  незавершеного PR.

> Порада: не заводьте баг автоматично на кожне падіння, поки тести не стабільні,
> інакше Jira заповниться дублікатами. Спочатку позбудьтеся flaky-тестів.

## Варіант 4. Без Automation: Jira REST API напряму

Якщо Automation недоступна, баг можна створити запитом до API.

1. Створіть API token: **id.atlassian.com → Security → API tokens → Create API token**.
2. Секрети в GitHub: `JIRA_BASE_URL` (`https://ваш-сайт.atlassian.net`),
   `JIRA_EMAIL`, `JIRA_API_TOKEN`.
3. Крок у workflow:

```yaml
      - name: Create Jira bug
        if: failure() && github.ref == 'refs/heads/main'
        env:
          JIRA_BASE_URL: ${{ secrets.JIRA_BASE_URL }}
          JIRA_EMAIL: ${{ secrets.JIRA_EMAIL }}
          JIRA_API_TOKEN: ${{ secrets.JIRA_API_TOKEN }}
          RUN_URL: ${{ github.server_url }}/${{ github.repository }}/actions/runs/${{ github.run_id }}
        run: |
          curl -sS -X POST "$JIRA_BASE_URL/rest/api/2/issue" \
            -u "$JIRA_EMAIL:$JIRA_API_TOKEN" \
            -H "Content-Type: application/json" \
            -d "{\"fields\": {
                  \"project\": {\"key\": \"QA\"},
                  \"issuetype\": {\"name\": \"Bug\"},
                  \"summary\": \"UI tests failed on ${GITHUB_REF_NAME}\",
                  \"description\": \"Run: ${RUN_URL}\"}}"
```

## Варіант 5. Керування тест-кейсами (Xray, Zephyr)

Це платні додатки до Jira, де тест-кейси — окремий тип задач, а результати автотестів
підтягуються в Jira як «Test Execution». Так працюють багато великих команд.

Як це поєднується з нашим проєктом (Cucumber і Xray добре працюють разом):
- Cucumber після запуску пише результати у форматі JSON: `build/cucumber/cucumber.json`
  (це налаштовано в `RunCucumberTest`, плагін `json:`). Xray імпортує саме цей формат
  через свій REST API, і кожен сценарій стає результатом тесту в Jira;
- щоб сценарій прив'язався до тест-кейсу в Jira, над ним ставлять тег із ключем задачі:
  ```gherkin
  @QA-45 @smoke
  Scenario: A product added from the catalogue appears in the cart
  ```
- Xray вміє й навпаки: тест-кейси пишуть у Jira мовою Gherkin, а перед запуском
  завантажують їх як `.feature`-файли. Так працюють великі команди, де сценарії
  погоджують аналітики й QA.

Для навчання достатньо знати, що такий підхід існує. Почніть з варіантів 1–3.

## Підсумок: увесь процес разом

```
Jira: задача QA-12 "Automate subscription test"   (To Do)
  │
  ├─ git checkout -b feature/QA-12-subscription-test
  │      → Jira Automation: QA-12 → In Progress
  │
  ├─ пишемо тест, коміт "QA-12 Add subscription test", push
  │
  ├─ ./gradlew test локально ✅, gh pr create, за потреби Run workflow у CI
  │      → у задачі QA-12 видно PR і статус CI
  │
  └─ Merge PR
         → Jira Automation: QA-12 → Done
         → якщо тести в main впадуть: автоматично створиться Bug
```
