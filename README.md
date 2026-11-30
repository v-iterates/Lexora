# Lexora — Learn a language through stories

Lexora is a Java web app for reading short stories, learning vocabulary in context, and checking comprehension. It uses Java 17, Jakarta Servlets and JSP, Maven, JDBC, and MySQL.

## Project stage

The first review demonstrated a MySQL-backed library, lesson pages, vocabulary, cultural notes, and a database health endpoint. The current build lets learners read the French and English starter stories, take quizzes, see scores and answer explanations, and retry.

Both stories now have clickable vocabulary and seven quiz questions each. The French story includes an optional English translation under each paragraph.

Learners can create an account and sign in. While signed in, quiz submissions save their best score and attempt count in MySQL. The **My progress** page shows those results across sessions. Guests can still read and take quizzes, with best scores held for the browser session.

Instructors can submit a story with a cultural note and a one-question quiz. They can revise their own rejected or previously approved stories and send them back for review. Admins can preview the submission, including its answer key, and approve or reject it. Approved stories appear in the learner library.

- **Learners** can practice vocabulary, edit their profile and target language, see quiz completion and instructor feedback, and post or reply in the learner discussion forum.
- **Instructors** can see their own lessons' learner results and analytics and send feedback to learners who took a quiz.
- **Admins** can manage users, change public registration and default target-language settings, and view recent activity. The activity view refreshes every 10 seconds.

## Run locally

1. Install a JDK (17 or newer), Maven, MySQL 8, and Apache Tomcat 10.1. Check that `java -version` and `mvn -version` report the expected JDK. If Maven picks up an older installation, point `JAVA_HOME` to your JDK directory.
2. Start MySQL. Open and execute [schema.sql](database/schema.sql) and then [seed.sql](database/seed.sql) in MySQL Workbench. On an existing Lexora database, rerun the updated schema to add learner preferences. Rerun the seed if you have yet to import the expanded reading aids and questions.
3. In the terminal that will start Tomcat, set `LEXORA_DB_USER` and `LEXORA_DB_PASSWORD` to your MySQL credentials. The default connection uses `localhost:3306/lexora_db`, user `root`, and a blank password. Set `LEXORA_DB_URL` if your database uses a different address. Keep credentials out of Git.
4. From the project root, run `mvn clean package`. Copy `target/lexora.war` into Tomcat's `webapps` directory and start Tomcat. On Windows, run `bin\catalina.bat run` from the Tomcat directory to see startup errors.
5. Open [Lexora](http://localhost:8080/lexora/) and check [database health](http://localhost:8080/lexora/health). If health returns 503, check the MySQL service, port, and credentials. If the app returns 404, check the Tomcat deployment log and WAR filename.

### Final review demo

Open **The Lantern Seller of Lyon**, click **dorée** to see its meaning, and expand the first English translation. Take the quiz and miss one question to show the explanation. Retry for 100%, then open **A Cup of Chai** to show its own vocabulary and quiz. See the [review outline](docs/presentation-outline.md) for the answer key and technical walkthrough.

To demonstrate saved progress, create a learner account with a fictional name and email. Take the quiz while signed in, then sign out and sign back in to see the saved result.

### Set up local instructor and admin accounts

Register two demo accounts through Lexora using `instructor@example.test` and `admin@example.test`. Sign out after registering each account. Then run these statements in MySQL Workbench against your local database:

```sql
USE lexora_db;
UPDATE users SET role = 'INSTRUCTOR' WHERE email = 'instructor@example.test';
UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.test';
```

Sign in again with each account to open its dashboard. Public registration creates learner accounts. The SQL setup is useful for the first local admin. After that, use **Admin → Manage users** to create accounts with any role, edit or deactivate non-admin accounts, or delete a non-admin account after confirmation. Existing admin accounts are protected from changes in this screen.

1. As the instructor, submit a short story and its quiz. The story appears as **Pending** in your dashboard.
2. As the admin, open the pending story, preview its text and answer key, then choose **Approve and publish**.
3. Open **Stories** and find the published lesson. Read it and take the quiz as a learner. To demonstrate revision, reject a second submission and have the instructor open **Edit**, change the story or quiz question, and select **Resubmit for review**. A revision to an approved story takes it out of the library until it is approved again.

## How the Java code fits together

- **Servlets** handle HTTP requests. `QuizServlet` loads a quiz on GET and grades the submitted answers on POST.
- **DAOs** run parameterized SQL with JDBC. `QuizDAO` loads the questions and answer keys from MySQL by lesson ID.
- **Models** hold the lesson and question data.
- **Reading support** uses `StoryParagraph` to split the text and match glossary terms. `ParagraphHelpDAO` loads English translations by paragraph number.
- **JSP views** render the library, lesson, quiz form, and results. The answer key first appears in the feedback after a valid submission.

The quiz score is the number of correct answers divided by the number of questions, multiplied by 100 and rounded. `ProgressDAO` writes the attempt and updates the learner's best percentage in one transaction. `AccountServlet` handles sign-in and only opens **My progress** for a signed-in learner. Passwords are stored as salted PBKDF2 hashes. See the [architecture notes](docs/architecture.md) for the request flow.
