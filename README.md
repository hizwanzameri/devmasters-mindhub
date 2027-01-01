How to run

1. Run 'mvn clean package'
2. Run the generate war file in target folder on server.
3. Navigate to http://localhost:8080/mindhub/login

Pages (Learning Modules & Self-Assessment)

- Student learning modules: /modules
- Student self-assessment (DASS-21): /assessment
- Student assessment results: /results
- Admin manage learning modules: /admin/modules
- Error screens: /assessment/error, /results/error and /access-denied

Pages (User Management & Risk Detection, see HANDOVER-SHARVIN.md)

- Register: /register
- Login and reset password: /login
- Student dashboard: /dashboard
- Admin risk monitoring log: /admin/risks

Pages (Booking Counselling Session & Prescription Reporting, see HANDOVER-LAILA.md)

- Student booking: /bookings/new and /bookings
- Professional home, bookings, sessions and reports: /professional

Pages (Request Consent & System Notification, see HANDOVER-AZRAEI.md)

- Student consent request: /consent
- Admin consent requests: /admin/consents
- Own notifications: /notifications
- Admin notification center: /admin/notifications

Access

- LoginFilter sends visitors who are not logged in to /login. Add the URL of a new module to its mapping in web.xml.
- AdminFilter blocks all /admin pages unless the session role is "admin".
- RoleFilter opens /bookings and /consent for students, and /professional for professionals. The roles are set in web.xml.
- DashboardController sends each role to its first page after login.
- LoginController sets userId, userName and role in the session.
- The demo accounts are in the constructor of UserService.java.
- Emails are not sent. The links are printed in the server console.

The sample counselling session can only be started in the first hour after the server starts. Restart the server shortly
before a demo.

Data is kept in memory until the database is added, so it resets when the server restarts.
