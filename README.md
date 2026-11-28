# SpendWise Enterprise
### PS033 - Corporate Financial Expense Analytics & Budget Reconciliation System

A company expense platform built as **Spring Boot microservices**. Employees submit expense claims, **HR** manages employees and
categories, approves or rejects claims, and sees a live **budget reconciliation** report for the whole company.

## Who uses it

| Role | What they can do |
|------|------------------|
| **HR** | Manage the **employee directory** (add, view, activate/deactivate) - manage **expense categories & monthly budgets** - **approve / reject** claims (a comment is required when rejecting) - see the **company dashboard** (spend vs budget, by department, top spenders) |
| **Employee** | Submit expense claims - track their status (Pending / Approved / Rejected) - delete a claim while it is still pending - see **their own** monthly report |

Rules built in: HR cannot approve their own claim - an expense can only be reviewed once - inactive categories cannot be used -
future-dated expenses are refused - every API call needs a valid JWT.

## Architecture

```
                         Browser (UI served by the gateway)
                                      |
                              API Gateway  :8080      <- validates the JWT, adds user headers, load-balances
                                      |
      +-------------+----------------+-----------------+------------------+
      |             |                |                 |                  |
 Auth Service  Category Service  Expense Service   Report Service     Eureka Server :8761
   :8081          :8083            :8082              :8084         (every service registers here)

 Inter-service calls (OpenFeign, resolved through Eureka):
     Expense Service ---> Category Service    (is this category valid and active?)
     Report Service  ---> Expense Service     (claims for the month)
     Report Service  ---> Category Service    (budgets)   => Expense -> Category -> Report
```

| Service | Port | Responsibility |
|---------|------|----------------|
| eureka-server | 8761 | Service discovery |
| api-gateway | 8080 | Single entry point, JWT check, routing, load balancing, serves the web UI |
| auth-service | 8081 | Login, JWT creation, **employee directory** |
| expense-service | 8082 | Expense claims and the approval workflow |
| category-service | 8083 | Categories and company monthly budgets |
| report-service | 8084 | Monthly analytics and budget reconciliation |

Each service has its own database (H2, stored in a `data/` folder next to where you run it). Nothing else to install.

## Requirements

1. **JDK 17 or newer** (17 or 21 both work). Check: `java -version`
2. **Maven 3.8+** (check: `mvn -version`) - *not needed if you use STS / IntelliJ, they bundle Maven*
3. An internet connection the **first** time (Maven downloads the libraries)
4. Free ports: 8080, 8081, 8082, 8083, 8084, 8761

## How to run - pick ONE way

### Way 1 - Scripts (quickest)
1. Unzip the project and open a terminal **inside the `spendwise-enterprise` folder**.
2. **Windows:** `start-all.bat`  |  **Mac/Linux/Git Bash:** `./start-all.sh`
   It builds everything, then starts the six services in the right order (about 1.5 minutes).
3. Open **http://localhost:8080** and log in.
4. Stop with `stop-all.bat` / `./stop-all.sh`.

### Way 2 - Spring Tool Suite (STS) / Eclipse
1. **File > Import > Maven > Existing Maven Projects**, choose the `spendwise-enterprise` folder, tick all 7 projects, Finish.
2. Wait for the bottom-right progress bar to finish (libraries downloading).
3. Open the **Boot Dashboard** (or right-click each class > **Run As > Spring Boot App**) and start in this order,
   waiting about 15 seconds between each:
   1. `EurekaServerApplication`  2. `AuthServiceApplication`  3. `CategoryServiceApplication`
   4. `ExpenseServiceApplication`  5. `ReportServiceApplication`  6. `GatewayApplication`
4. Open **http://localhost:8080**.

### Way 3 - IntelliJ IDEA
1. **File > Open** and select the root `pom.xml` > **Open as Project**. Let Maven import finish.
2. Run each `*Application` class (green arrow next to `main`) in the order above, or use the **Services** tool window.

### Way 4 - VS Code
Install *Extension Pack for Java* and *Spring Boot Extension Pack*, open the folder, and start the six apps from the
**Spring Boot Dashboard** in the order above.

## Demo accounts

| Role | Username | Password |
|------|----------|----------|
| HR | `hr` (Priya Sharma) | `hr123` |
| HR | `rahul` (Rahul Verma) | `hr123` |
| Employee | `ravi` (Engineering) | `emp123` |
| Employee | `anita` (Sales) | `emp123` |
| Employee | `karthik` (Finance) | `emp123` |
| Employee | `meena` (Marketing) | `emp123` |

13 sample expense claims are created automatically (dated relative to today), so the dashboard has data immediately.

## 5-minute demo script for the review

1. **Eureka** - open http://localhost:8761: all five services are registered.
2. **Security** - open `api-tests.http` request 11 (or `curl http://localhost:8080/api/expenses/my`): **401 without a token**.
3. **Employee** - log in as `ravi`. Submit a claim (e.g. Taxi, 850, Travel). It appears as **Pending**. Open *My Report*.
4. **Role control** - as Ravi, the HR tabs do not exist, and `GET /api/employees` returns **403**.
5. **HR** - log out, log in as `hr`. *Approvals*: approve Ravi's claim, reject another one (note the required comment).
6. **Dashboard** - the approved amount moves the budget bars. Over 80% turns amber, over 100% red.
7. **Employee directory** - *Employees* tab: add a new employee, deactivate one, then try to log in as that user (blocked).
8. **Categories** - change/add a category with a monthly budget and watch the dashboard budget total change.
9. **Load balancing** - see below.

## Load-balancing demo

1. With everything running, start a **second copy** of the Expense Service on another port:
   - Terminal: `java -jar expense-service/target/expense-service-1.0.0.jar --server.port=8092`
   - STS: duplicate the `ExpenseServiceApplication` run configuration and add the program argument `--server.port=8092`
2. Wait about 30 seconds, refresh the Eureka page: `EXPENSE-SERVICE` now shows two instances.
3. In the app, click *My Expenses* repeatedly. The header badge flips between
   `served by expense-service:8082` and `served by expense-service:8092`. Both copies share the same database file, so data is consistent.

## Run the tests

```
mvn test
```

| Test | Type | What it proves |
|------|------|----------------|
| `JwtServiceTest` (auth) | Unit | Token carries username, role and expiry |
| `ExpenseServiceTest` (expense) | Unit (Mockito) | New claims start Pending, inactive category refused, HR cannot approve own claim, rejection needs a comment |
| `ReportServiceTest` (report) | Unit (Mockito) | Spend vs budget maths and OK / WARNING / EXCEEDED thresholds |
| `CategoryApiIntegrationTest` (category) | Integration (MockMvc + H2) | Real controller, service and database: list, HR create, employee forbidden, duplicate conflict |

## API summary (all through `http://localhost:8080`)

| Method & path | Who | Purpose |
|---------------|-----|---------|
| `POST /api/auth/login` | public | Returns JWT + profile |
| `GET /api/employees` | HR | Employee directory |
| `POST /api/employees` | HR | Add employee |
| `PUT /api/employees/{id}` | HR | Edit employee |
| `PATCH /api/employees/{id}/status` | HR | Activate / deactivate |
| `GET /api/employees/me` | any | Own profile |
| `GET /api/categories?activeOnly=true` | any | List categories |
| `POST /api/categories`, `PUT /api/categories/{id}`, `PATCH /api/categories/{id}/status` | HR | Manage categories and budgets |
| `POST /api/expenses` | any | Submit claim (calls Category Service) |
| `GET /api/expenses/my?month=2026-11` | any | Own claims |
| `GET /api/expenses?status=PENDING&month=2026-11` | HR | All claims |
| `PATCH /api/expenses/{id}/review` | HR | Approve / reject |
| `DELETE /api/expenses/{id}` | owner | Delete own pending claim |
| `GET /api/reports/monthly?month=2026-11` | any | HR: company report. Employee: personal report |

Ready-made requests are in `api-tests.http`.

## How the pieces map to the problem statement

| Requirement | Where |
|-------------|-------|
| JWT authentication | `auth-service` creates the token, `api-gateway/JwtAuthFilter` validates it on every call |
| Expense Service logs expenses | `expense-service` |
| Category Service manages categories | `category-service` |
| Report Service generates summaries | `report-service` |
| Inter-service communication Expense -> Category -> Report | OpenFeign clients: `expense-service/CategoryClient`, `report-service/ExpenseClient` and `CategoryClient` |
| Eureka registration | every service has the Eureka client; `eureka-server` |
| Routing via API Gateway | `api-gateway/src/main/resources/application.yml` routes |
| Load balancing | `lb://` routes + Feign use Spring Cloud LoadBalancer (round-robin) |
| Unit & integration testing | see the test table above |
| Deploy | build with `mvn clean package`, run the six jars (see scripts); each is a self-contained executable jar |

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `mvn` is not recognised | Install Maven and add it to PATH, or use STS / IntelliJ (Way 2 or 3) |
| `Port 80xx already in use` | Close the old run: `stop-all.bat` / `./stop-all.sh`, or end the old Java process |
| Login says "503 / Service Unavailable" right after startup | Services need ~30 seconds to register with Eureka. Wait and retry |
| Wrong Java version error | Install JDK 17+ and make sure `JAVA_HOME` points to it |
| Want a clean database | Stop everything and delete the `data` folder(s), then restart (demo data is re-created) |
| Browser still shows old login | Click Logout, or clear site data for localhost |
| Want to look inside a database | Open `http://localhost:8082/h2-console` (JDBC URL `jdbc:h2:file:./data/expensedb;AUTO_SERVER=TRUE`, user `sa`, empty password). Use `authdb` on 8081, `categorydb` on 8083 |

## Security notes (for the report / viva)

- Passwords are stored as **BCrypt hashes**, never in plain text.
- The JWT is signed (HS256) and expires in 8 hours. The secret is in `application.yml` for the demo; in production use an environment variable or a vault.
- The gateway removes any `X-User-*` header a client sends and sets its own from the verified token, so identity cannot be forged.
- Services trust those headers, so in a real deployment only the gateway should be reachable from outside (firewall / private network).

## Moving to MySQL (optional)

Add the `mysql-connector-j` dependency to the three data services and replace the `spring.datasource` block in their `application.yml`
with your MySQL URL, user and password. Hibernate creates the tables automatically (`ddl-auto: update`).
