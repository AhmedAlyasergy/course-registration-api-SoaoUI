# Course Registration API: SoapUI demo repository

Software Testing course, 12th project, **Group 5**. Tool: **SoapUI Open Source 5.10.1**

| Name | ID |
|---|---|
| Ahmed Fawzy Ahmed Youssef El-Yasergy | 231005915 |
| Reem Hussein Hassan Hussein Hassan | 231004206 |
| Nour Ahmed Abdelhamid Maatouk Mohamed | 231014666 |

This repository contains:
- the system under test: a Spring Boot REST API with real validation rules
- the SoapUI project with our tests
- the CSV test data
- the Groovy scripts used in the tests

You can reproduce the demo in about 15 minutes by following sections 1–3.

```
course-registration-api/
├── src/                          Spring Boot source code (the system under test)
├── pom.xml                       Maven build file
└── soapui/
    ├── course-registration-soapui-project.xml   SoapUI project (TC01, TC02)
    ├── test-data/gpa-credit-limit.csv           15 EP/BVA test rows
    └── scripts/                                 Groovy scripts and request body used in TC02
```

---

## 1. Install the tools (about 5 minutes)

| Tool | Version we used | Download |
|---|---|---|
| JDK | Temurin 25 (any version from 17 up works) | https://adoptium.net |
| IntelliJ IDEA | 2026.3 (free edition) | https://www.jetbrains.com/idea/download |
| SoapUI Open Source | 5.10.1 | https://www.soapui.org/downloads/latest-release/ |

To check the JDK, open a new Command Prompt and run `java -version`. It should show 17 or higher.

## 2. Start the API (about 3 minutes)

1. In IntelliJ, choose **File → Open** and select this folder (the one with `pom.xml`). Choose **Trust Project**.
2. If a **"Maven build script found"** popup appears, click **Load**. Wait for the dependencies to download (1–3 minutes the first time).
3. Open `src/main/java/edu/swtesting/registration/CourseRegistrationApplication.java` and click the green ▶ next to `main`.
4. Wait until the Run window shows `Tomcat started on port 8080`.
5. To check it, open http://localhost:8080/api/courses in a browser. You should see 6 courses as JSON.

## 3. Run the SoapUI tests (about 3 minutes)

1. In SoapUI, choose **File → Import Project** and select `soapui/course-registration-soapui-project.xml`.
   - The project must stay inside the `soapui` folder, because TC02 reads the CSV from `soapui/test-data/`.
2. Expand **Registration Rules** and double-click a TestCase. Click the green ▶ in its window.
3. Open **TestCase Log** at the bottom of the TestCase window to see each step's result.

| TestCase | What it tests | Expected result |
|---|---|---|
| **TC01 Valid registration** | Reset, then one valid registration. Assertions: HTTP status `201` and JSONPath `$.status` = `APPROVED` | Green (FINISHED) |
| **TC02 GPA credit limit BVA** | Data-driven test: 15 CSV rows of equivalence partitioning (EP) and boundary value analysis (BVA) values for GPA and credit hours, sent through one request | **Red (FAILED) on row R09**: the planted defect (section 5) |

### How TC02 works

SoapUI Open Source has no DataSource step (that feature is only in the paid ReadyAPI), so we built the loop with Groovy scripts:

| Step | Type | What it does |
|---|---|---|
| Init | Groovy Script | Sets `rowIndex` = 0 |
| Reset | HTTP Request | `POST /api/test/reset` clears earlier registrations |
| Load row | Groovy Script | Reads row `rowIndex` from the CSV into TestCase properties |
| Register row | REST Request | Sends the body with `${#TestCase#gpa}` and similar placeholders. A **Script Assertion** compares the response with the row's `expectedStatus` and `expectedResult` |
| Next row | Groovy Script | Adds 1 to `rowIndex` and jumps back to **Load row** until every row has run |

In TC02's **Options**, *"Abort test if an error occurs"* is **turned off**, so every row runs even after a failure.

The script and body sources are in `soapui/scripts/`.

---

## 4. The system under test

### Endpoints

| Method | URL | What it does |
|---|---|---|
| GET | `/api/courses` | List all courses with their free seats |
| GET | `/api/courses/{code}` | One course |
| POST | `/api/registrations` | Register a student in a course |
| GET | `/api/registrations` | List all registrations |
| GET | `/api/registrations/{id}` | One registration |
| DELETE | `/api/registrations/{id}` | Drop a registration |
| POST | `/api/test/reset` | Clear all registrations (test setup) |

Example body for `POST /api/registrations`:
```json
{"studentId":"231005915","studentName":"Ahmed Fawzy","gpa":3.5,"currentCreditHours":15,"courseCode":"CS101"}
```
- **Approved:** `201` with `"status":"APPROVED"`
- **Rejected:** a `4xx` status with a body like `{"status":422,"error":"CREDIT_LIMIT_EXCEEDED","field":"...","message":"..."}`

### Business rules (checked in this order)

| # | Rule | Valid values | On failure |
|---|---|---|---|
| 1 | `studentId` | exactly 9 digits | 400 `INVALID_STUDENT_ID` |
| 2 | `studentName` | 3–50 characters | 400 `INVALID_NAME` |
| 3 | `gpa` | 0.00–4.00 | 400 `INVALID_GPA` |
| 4 | `currentCreditHours` | 0–21 | 400 `INVALID_CREDIT_HOURS` |
| 5 | `courseCode` | 2–4 capital letters + 3 digits | 400 `INVALID_COURSE_CODE` |
| 6 | Course exists | in the catalog | 404 `COURSE_NOT_FOUND` |
| 7 | Not a duplicate | same student cannot take the same course twice | 409 `DUPLICATE_REGISTRATION` |
| 8 | Seat available | course not full | 409 `COURSE_FULL` |
| 9 | Credit limit | current + course hours ≤ GPA limit | 422 `CREDIT_LIMIT_EXCEEDED` |

**Credit limit by GPA:**

| GPA | Maximum total credit hours |
|---|---|
| below 2.00 | 12 |
| 2.00 to 2.99 | 18 |
| 3.00 and above | 21 |

**Courses:**

| Code | Credit hours |
|---|---|
| CS101 | 3 |
| CS201 | 3 |
| SE301 | 3 |
| MATH201 | 4 |
| PRJ499 | 6 |
| SWT401 | 3 (only 2 seats) |

---

## 5. Planted defect

`RegistrationService.maxCreditHours()` (marked `DEMO DEFECT`) uses `gpa > 3.0` instead of `gpa >= 3.0`. Because of this, a student with a GPA of **exactly 3.00** gets the 18-hour limit instead of 21.

TC02 finds it at the boundary:

> R09 (BVA: GPA 3.00 - total 21 = honour limit): expected 201 APPROVED but got 422 CREDIT_LIMIT_EXCEEDED

**To fix it:**
1. Change `>` to `>=`.
2. Restart the app.
3. Run TC02 again. All 15 rows pass (FINISHED).

The code in this repository keeps the defect on purpose, so the failing test can be shown in the demo.

---

## 6. Common problems

| Problem | Fix |
|---|---|
| SoapUI shows `Connection refused` | The API is not running. Start it in IntelliJ (section 2). |
| TC01 fails with `409 DUPLICATE_REGISTRATION` | The **Reset** step is missing, or it runs after the registration step. Move it to be the first step. |
| TC02: `FileNotFoundException ... gpa-credit-limit.csv` | The project file is not in the `soapui` folder, or the CSV is not in `soapui/test-data/`. |
| JSONPath assertions are greyed out | Run the request once first. SoapUI only enables JSON assertions after it has seen a JSON response. |
| `Contains` assertion fails unexpectedly | It is case-sensitive: `Get` ≠ `GET`. Tick **Ignore Case**, or match the exact text. |
| Script Assertion: `Unexpected input: '{'` | JSON was pasted into the Groovy editor. Paste the Groovy code from `soapui/scripts/` instead. |
| HTTPS requests to public APIs fail with `Connection reset` | Antivirus HTTPS scanning or a proxy is interfering. Check **Preferences → Proxy Settings**. (The local API uses plain HTTP, so it is not affected.) |

---

## 7. Sources and AI use

- **AI disclosure:** The API code (system under test), the Groovy scripts in `soapui/scripts/`, the CSV test data and this README were produced with help from an AI assistant (Claude, by Anthropic). The group reviewed every file, built the SoapUI tests in the SoapUI GUI ourselves, and can explain every line.
- SoapUI documentation (we used it for property expansion, script assertions and Groovy test steps): https://www.soapui.org/docs/
- Spring Boot documentation: https://docs.spring.io/spring-boot/
- No tutorial project was copied. The system under test and the tests were written for this project.
