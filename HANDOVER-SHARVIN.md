# Handover: User Management & Risk Detection

For Sharvin. This covers UC001 Register Account, UC002 Login and UC015 Flag At-Risk Student.
Built on 1 January 2027, following the SRS, the Figma design and the style of the other modules.
There is no database yet: users and flags are kept in memory and reset when the server restarts.

## Try it

1. Run `mvn clean package`, deploy `target/mindhub.war`, open `/mindhub/login`.
2. Log in with a demo account. There is one admin, one student and one professional, listed in the
   constructor of `UserService.java`.
3. Student: take the assessment and choose the last option every time. Log out.
4. Admin: log in. The "New student flagged" popup appears. Choose Review Now and submit a decision.
5. Register a new student. Confirm the account with the link printed in the server console (`[MOCK EMAIL]`).

## Pages

| URL | Who | Purpose | Figma frame |
|---|---|---|---|
| `/register`, `/register/success`, `/register/exists`, `/register/verify` | Everyone | UC001 | 1:425, 1:660, 6:13, 6:17, 6:15 |
| `/login`, `/login/utmid`, `/forgot-password`, `/reset-password` | Everyone | UC002 | 6:19, 6:25, 6:28 |
| `/dashboard` | Logged in | Student home (your `dashboard.html`). `DashboardController` sends each role to its first page | 6:27 |
| `/logout` (POST) | Logged in | Ends the session | - |
| `/admin/risks`, `/admin/risks/skip`, `/admin/risks/review` | Admin | UC015 | 36:1248, 36:1285, 36:1322 |

## New files (yours)

All under `src/main/`.

| Folder | Files |
|---|---|
| `java/com/example/mindhub/controller` | `RegisterController`, `LoginController`, `RiskController` |
| `java/com/example/mindhub/service` | `UserService`, `PasswordService`, `EmailService`, `RiskService` |
| `java/com/example/mindhub/model` | `User`, `Registration`, `Login`, `PasswordReset`, `RiskFlag`, `FlagReview` |
| `java/com/example/mindhub/filter` | `LoginFilter` |
| `webapp/WEB-INF/templates` | `register`, `account-message`, `login`, `reset-password`, `dashboard`, `admin-risk-list` (`.html`) |
| `webapp/resources/css` | `user-risk.css` |
| `webapp/images` | `study-desk.png`, `uni-students.png`, `graduation.png`, `check-circle.svg` |

The templates have no name and matric comment yet. Please add yours after you have reviewed them.

## Changes in shared files

These files are in Hizwan's packages, so you do not need to commit them.

| File | Change |
|---|---|
| `webapp/WEB-INF/web.xml` | Session settings (30 minutes, cookie only) and `LoginFilter`. It must stay above `AdminFilter` |
| `templates/fragments.html` | Link to `user-risk.css`, Logout button, logo opens `/dashboard`, new `guestNavbar`, `adminSidebar` now takes the active page, Risk Monitoring Log link |
| `templates/admin-module-list.html`, `admin-module-form.html` | Use `adminSidebar('modules')` |
| `controller/AssessmentController.java` | Calls `riskService.checkAssessment(...)` after a student submits, then notifies the admins |
| `filter/AdminFilter.java` | Comment only. This filter and the 403 page were added earlier by Hizwan's module |
| `README.md` | Start page, login and filter notes |

## Changes in your files for the other modules

| File | Change |
|---|---|
| `service/UserService.java` | Demo professional, `getUser(id)` and `getUsers(role)` |
| `controller/LoginController.java` | `/dashboard` moved to `DashboardController` |
| `templates/dashboard.html` | Book Session link and the consent popup |

## How it works

- **Session:** `LoginController` starts a new session and sets `userId`, `userName` and `role` (`admin`, `student` or `professional`). Other modules can read these.
- **Access:** `LoginFilter` sends guests to `/login`. `AdminFilter` shows the 403 page to non-admins. A new module's URL must be added to the `loginFilter` mapping in `web.xml`.
- **Risk from assessment:** a student is flagged when any DASS scale is Severe or Extremely Severe.
- **Risk from chatbot:** the chatbot module must call `riskService.checkChatMessage(userName, message)`. It looks for the words in `RISK_KEYWORDS` and does not save the message. Nothing calls it yet.
- **Notification:** the popup shows the newest flag that is not skipped or reviewed. Admins also get a notification when an
  assessment flags a student.

## SRS requirements

| Requirement | Status |
|---|---|
| FR UC001-A register with name, email, password | Done |
| QR UC001-A, B email and password rules, real-time errors | Done (CSS while typing, checked again on the server) |
| CR UC001-A unique email | Done, ignores upper and lower case |
| UC001 confirmation email | Mock: link printed in the server console |
| FR UC002-A email and password login | Done |
| FR UC002-A UTMDigital SSO | **Not done.** The button shows a "not available yet" message |
| QR UC002-B error message | Done |
| CR UC002-A lock for 15 minutes after 3 failed logins | Done |
| UC002 A1 reset link | Done with the mock email. Works once, for 30 minutes |
| FR UC015-A flag from scores or chatbot | Scores done. Chatbot check is ready but not connected |
| QR UC015-A notify admin immediately | **Partly.** Notification, mock email and popup for the admin, shown when a page loads. Mental health professionals are not notified |
| CR UC015-A reason and timestamp | Done |
| UC015 A1 false flag adjusts the algorithm | **Partly.** The decision is saved, the rules do not change |

## Different from Figma

- Added because Figma has no screen for it: Register link on the login page, Logout button, Reset Password form, close button on the review popup.
- "Wrong Password!" is now "Wrong Email or Password!".
- The two risk filters are Flag source and Status. Reviewed flags show the decision instead of the Review button.
- About and Contact go nowhere yet.

## Still to do

1. Database: create `UserDAO` and `RiskFlagDAO`, then replace the lists in `UserService` and `RiskService`. Store the flag's `userId`, as it only has the student's name now.
2. Remove the demo accounts and the sample flags ("Student 1" and so on) from the two constructors.
3. Replace `EmailService` with a real mail server. The console links give access to accounts.
4. Decide whether you need an admin page to list, edit and delete users. The SRS mentions user role management, but there is no use case or Figma screen for it. Without it, only students can be created, and the CRUD part of the rubric has no user update or delete.
5. Review the risk levels and keywords with your team. They were chosen for this build and are not clinical advice.
