# Lexora — Learn a language through stories

Lexora is a Java web app for reading short stories, learning vocabulary in context, and checking comprehension. It uses Java 17, Jakarta Servlets and JSP, Maven, JDBC, and MySQL.

## Project stage

The first review demonstrated a MySQL-backed library, lesson pages, vocabulary, cultural notes, and a database health endpoint. The final-review build adds a complete learner flow for the French and English starter stories. Read a story, take its quiz, see your score and answer explanations, and retry. Each lesson's best percentage is kept in the current browser session.

Both stories now have clickable vocabulary and seven quiz questions each. The French story includes an optional English translation under each paragraph.

The next milestone is adding more graded stories with vocabulary and comprehension questions. Learner accounts can follow when scores need to persist across sessions.

## Run locally

1. Install a JDK (17 or newer), Maven, MySQL 8, and Apache Tomcat 10.1. Check that `java -version` and `mvn -version` report the expected JDK. If Maven picks up an older installation, point `JAVA_HOME` to your JDK directory.
2. Start MySQL. Open and execute [schema.sql](database/schema.sql) and then [seed.sql](database/seed.sql) in MySQL Workbench. Run both updated files on an existing Lexora database too. The schema adds paragraph support and the seed supplies the reading aids and questions.
3. In the terminal that will start Tomcat, set `LEXORA_DB_USER` and `LEXORA_DB_PASSWORD` to your MySQL credentials. The default connection uses `localhost:3306/lexora_db`, user `root`, and a blank password. Set `LEXORA_DB_URL` if your database uses a different address. Keep credentials out of Git.
4. From the project root, run `mvn clean package`. Copy `target/lexora.war` into Tomcat's `webapps` directory and start Tomcat. On Windows, run `bin\catalina.bat run` from the Tomcat directory to see startup errors.
5. Open [Lexora](http://localhost:8080/lexora/) and check [database health](http://localhost:8080/lexora/health). If health returns 503, check the MySQL service, port, and credentials. If the app returns 404, check the Tomcat deployment log and WAR filename.

### Final review demo

Open **The Lantern Seller of Lyon**, click **dorée** to see its meaning, and expand the first English translation. Take the quiz and miss one question to show the explanation. Retry for 100%, then open **A Cup of Chai** to show its own vocabulary and quiz. See the [review outline](docs/presentation-outline.md) for the answer key and technical walkthrough.

## How the Java code fits together

- **Servlets** handle HTTP requests. `QuizServlet` loads a quiz on GET and grades the submitted answers on POST.
- **DAOs** run parameterized SQL with JDBC. `QuizDAO` loads the questions and answer keys from MySQL by lesson ID.
- **Models** hold the lesson and question data.
- **Reading support** uses `StoryParagraph` to split the text and match glossary terms. `ParagraphHelpDAO` loads English translations by paragraph number.
- **JSP views** render the library, lesson, quiz form, and results. The answer key first appears in the feedback after a valid submission.

The quiz score is the number of correct answers divided by the number of questions, multiplied by 100 and rounded. Java stores the best percentage by lesson ID in the HTTP session. See the [architecture notes](docs/architecture.md) for the request flow.
