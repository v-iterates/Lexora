# Lexora final review

1. Introduce the problem. Standalone vocabulary drills give learners few chances to see words in context. Lexora pairs a short story with a glossary, a cultural note, and a comprehension quiz.
2. Show the starting point. The first review demonstrated the Java/MySQL library, read-only lesson pages, and database connectivity.
3. Demo the learner flow. Read The Lantern Seller of Lyon, open its quiz, and choose **Light** and **To close the shop** for 1 out of 2. Show the explanation. Retry with **Light** and **To help someone find their way** for 2 out of 2. Open A Cup of Chai and show its own quiz.
4. Walk through the code. Show the form in `quiz.jsp`, the POST handler in `QuizServlet`, and the prepared statement in `QuizDAO`. Explain how Java compares each answer with the MySQL answer key, computes a percentage, and keeps the best score in the session.
5. Explain the next milestone. Add learner accounts, then connect them to the existing progress and quiz attempts tables so scores can survive the browser session.
