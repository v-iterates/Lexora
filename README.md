# Lexora — Learn a language through stories

Lexora is a Java web app for reading short stories, learning vocabulary in context, and checking comprehension. It uses Java 17, Jakarta Servlets and JSP, Maven, JDBC, and MySQL.

## Project stage

The first review demonstrated a MySQL-backed library, lesson pages, vocabulary, cultural notes, and a database health endpoint. The final-review build adds a complete learner flow for the French and English starter stories. Read a story, take its quiz, see your score and answer explanations, and retry. Each lesson's best percentage is kept in the current browser session.

The next milestone is learner accounts with progress saved in MySQL. Saved vocabulary and instructor tools can follow once accounts are in place.

## Run locally

1. Install a JDK (17 or newer), Maven, MySQL 8, and Apache Tomcat 10.1. Check that `java -version` and `mvn -version` report the expected JDK. If Maven picks up an older installation, point `JAVA_HOME` to your JDK directory.
2. Start MySQL. Open and execute [schema.sql](database/schema.sql) and then [seed.sql](database/seed.sql) in MySQL Workbench. If you already have the first-review database, run the updated seed script to add the second quiz and vocabulary.
3. In the terminal that will start Tomcat, set `LEXORA_DB_USER` and `LEXORA_DB_PASSWORD` to your MySQL credentials. The default connection uses `localhost:3306/lexora_db`, user `root`, and a blank password. Set `LEXORA_DB_URL` if your database uses a different address. Keep credentials out of Git.
4. From the project root, run `mvn clean package`. Copy `target/lexora.war` into Tomcat's `webapps` directory and start Tomcat. On Windows, run `bin\catalina.bat run` from the Tomcat directory to see startup errors.
5. Open [Lexora](http://localhost:8080/lexora/) and check [database health](http://localhost:8080/lexora/health). If health returns 503, check the MySQL service, port, and credentials. If the app returns 404, check the Tomcat deployment log and WAR filename.

### Final review demo

Open **The Lantern Seller of Lyon** and point out a glossary entry. Take the quiz and get one answer wrong to show the 50% result and its explanation. Retry with both answers correct to show the best score rise to 100%. Then open **A Cup of Chai** and show that it has a separate quiz and session score. See the [review outline](docs/presentation-outline.md) for the technical walkthrough.

## How the Java code fits together

- **Servlets** handle HTTP requests. `QuizServlet` loads a quiz on GET and grades the submitted answers on POST.
- **DAOs** run parameterized SQL with JDBC. `QuizDAO` loads the questions and answer keys from MySQL by lesson ID.
- **Models** hold the lesson and question data.
- **JSP views** render the library, lesson, quiz form, and results. The answer key first appears in the feedback after a valid submission.

The quiz score is the number of correct answers divided by the number of questions, multiplied by 100 and rounded. Java stores the best percentage by lesson ID in the HTTP session. See the [architecture notes](docs/architecture.md) for the request flow.
