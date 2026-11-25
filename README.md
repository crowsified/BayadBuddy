# BayadBuddy — Pay · Plan · Progress (Java Swing)

Offline personal-finance app (Java 11+). No external libraries.

## Run
    # Linux/macOS
    javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out bayadbuddy.Main
    # Windows (PowerShell)
    dir src -Recurse -Filter *.java | % FullName > sources.txt; javac -encoding UTF-8 -d out @sources.txt; java -cp out bayadbuddy.Main
Or open the folder in IntelliJ/NetBeans/Eclipse and run `bayadbuddy.Main`.

## Pages
| Page | Status |
|---|---|
| Overview (safe-to-spend, 50/30/20, bills needing attention, ledger) | WORKING |
| Bills (summary, filters, search, add bill, mark paid, Budget Rescue) | WORKING |
| Budget (envelopes) | PREPARED – live preview + TODO list (ui/BudgetPage.java) |
| Goals (savings jars) | PREPARED – live preview + TODO list (ui/GoalsPage.java) |
| Floating robot -> AI chat + suggestion box | WORKING (offline rule-based; swap `ChatAdvisor` for an LLM later) |

## OOP map (for your paper, Section 3.5)
- Encapsulation: `Account` private balance, changed only via `deposit()/withdraw()`; `Bill.markPaid()` blocks double payment.
- Inheritance: `Account` -> `CashAccount/EWalletAccount/SavingsAccount`; `Transaction` -> `Income/Expense`; `BasePage` -> all pages.
- Polymorphism: `Account.canWithdraw()`, `Transaction.signedAmount()`, `RecurrenceRule` (one-time/weekly/monthly), `ChatAdvisor`.
- Abstraction: `Account`, `Transaction`, `BasePage`, `Repository<T>`, `RecurrenceRule`, `ChatAdvisor`, `Refreshable`.
- Composition + Observer: `FinanceService` owns accounts/bills/ledger; `onChange()` refreshes every page.
- Layers: `model` / `service` (+ repository) / `ui` / `util`. BigDecimal for money, java.time for dates.

## Still to do (matches your proposal)
JSON/CSV `Repository` implementation, PIN hashing, JUnit tests, Budget + Goals pages, welcome/setup screen, reports/settings.
