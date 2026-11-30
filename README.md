# Lexora — Learn a language through stories

Lexora is a Java web application where learners discover a language through stories and the cultural context that gives words meaning. Learners can read a passage first, then reveal a word definition or paragraph translation when they need help. Vocabulary practice and comprehension quizzes build on what they have just read.

The starter library includes **The Lantern Seller of Lyon** in French and **A Cup of Chai** in English. Both stories have clickable glossaries and seven-question quizzes. The French story also includes optional English translations for each paragraph.

## Features by role

| Role | What you can do |
| --- | --- |
| Learner | Read approved lessons, use the glossary and vocabulary practice, take quizzes, track completion and best scores, read instructor feedback, edit profile information and target language, and start or reply to forum topics. |
| Instructor | Submit a story and quiz for approval, revise and resubmit your own lessons, see learner scores and attempt counts for your lessons, view lesson analytics, and send feedback. |
| Administrator | Create accounts and assign roles, edit or deactivate non-admin accounts, delete eligible accounts after confirmation, approve or reject lessons, configure registration and the default target language, and monitor recent activity. |

Guest readers can read the stories and try quizzes. Sign in as a learner before taking a quiz to save scores and attempts across sessions.

## Run locally

### Requirements

- JDK 17 or newer and Apache Maven
- MySQL 8 and a SQL client such as MySQL Workbench
- Apache Tomcat 10.1

### Setup

1. Clone this repository and open the project root, where [pom.xml](pom.xml) is located.
2. Start MySQL. Run [database/schema.sql](database/schema.sql), then [database/seed.sql](database/seed.sql). For an existing Lexora database, rerun the updated schema to add learner preferences. Rerun the seed if you need the latest starter stories, vocabulary, or quizzes.
3. Set the database environment variables below in the terminal or service configuration that launches Tomcat. Use your local database credentials.
4. Run `mvn clean package` from the project root. Copy the resulting `target/lexora.war` into Tomcat's `webapps` directory. Start Tomcat with `bin\catalina.bat run` on Windows or `bin/catalina.sh run` on macOS and Linux.
5. Check the [database health endpoint](http://localhost:8080/lexora/health) for `Lexora database connection: OK`, then open the [Lexora homepage](http://localhost:8080/lexora/).

| Variable | Purpose | Local default |
| --- | --- | --- |
| `LEXORA_DB_URL` | JDBC URL for the Lexora database | `jdbc:mysql://localhost:3306/lexora_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` |
| `LEXORA_DB_USER` | MySQL username | `root` |
| `LEXORA_DB_PASSWORD` | MySQL password | Empty |

If MySQL is configured on port `3307`, replace `3306` with `3307` in the JDBC URL and restart Tomcat. Keep credentials out of Git. If the homepage reports that Tomcat's JSP work directory is unusable, run Tomcat with a writable `CATALINA_BASE`. If the health endpoint returns `503`, check that MySQL is running and the URL, username, and password match the database server.

### Set up demo accounts

On a fresh local database, register **Demo Instructor** with `instructor@example.test` and **Demo Admin** with `admin@example.test`. Use passwords of at least 12 characters and sign out after creating each account. Public registration creates learner accounts. Apply these role changes once in your local database:

```sql
USE lexora_db;

UPDATE users SET role = 'INSTRUCTOR' WHERE email = 'instructor@example.test';
UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.test';
```

Sign back in to open the dashboard for that role. After the first admin is set up, **Admin → Manage users** can create more accounts and assign roles. Register a third account to demo the learner experience.

## How the Java code fits together

```mermaid
flowchart LR
    Browser -->|HTTP request| Servlet["Java servlet"]
    Servlet --> DAO["DAO"]
    DAO -->|JDBC| MySQL["MySQL"]
    Servlet --> JSP["JSP view"]
    JSP -->|HTML response| Browser
```

| Path | What it contains |
| --- | --- |
| [controller](src/main/java/com/lexora/controller) | Servlets for HTTP requests, form validation, and access checks |
| [dao](src/main/java/com/lexora/dao) | JDBC queries and database transactions |
| [model](src/main/java/com/lexora/model) | Java classes and records for lessons, quiz questions, and user accounts |
| [views](src/main/webapp/WEB-INF/views) | JSP templates for stories, quizzes, and dashboards |
| [database](database) | MySQL schema and example data |
| [docs](docs) | Architecture notes, an ER diagram, and a review demo outline |

For the Java walkthrough, start with [QuizServlet.java](src/main/java/com/lexora/controller/QuizServlet.java). Tomcat calls `doGet()` to open the quiz and `doPost()` to grade it. The servlet validates the answers in Java and passes data to JSP for display. For signed-in learners, [ProgressDAO.java](src/main/java/com/lexora/dao/ProgressDAO.java) inserts the attempt and updates the best score in one transaction. The DAOs use prepared statements and try-with-resources. [Architecture notes](docs/architecture.md) · [ER diagram](docs/er-diagram.md)

## Verification and review demo

The app was built with Maven and tested end to end on Tomcat and MySQL. Checks covered quiz scoring and retries, saved progress across sign-ins, role restrictions, approval and resubmission, account management, private feedback, forum replies, and changes to public registration. These were integration checks against a running app. The repository currently has no Java unit-test suite.

For the live review:

1. Open **The Lantern Seller of Lyon**. Select **dorée** for its meaning and reveal the first paragraph's translation. This shows how Lexora uses stories and culture to teach language in context.
2. Submit a story and quiz as the instructor, then approve it as the admin and find it in the learner library.
3. Take the published quiz as a learner and open **My progress**. Switch to the instructor to send feedback, then open the learner dashboard again to show the message.
4. Walk through the quiz servlet and the progress transaction. Use GitHub commit history to discuss team contributions that the repository records.

The instructor editor supports one question per submission. Learner interaction uses forum topics and replies. The admin activity panel refreshes every 10 seconds. [Full review outline](docs/presentation-outline.md)

## Submission checklist

- Prepare and open the PDF or PowerPoint before uploading. Include screenshots from the role dashboards and a diagram of the Java request flow.
- Check that the latest changes are on GitHub and that reviewers can open the repository. [Lexora repository](https://github.com/v-iterates/Lexora)
- Submit the presentation file and repository link through the review form.
