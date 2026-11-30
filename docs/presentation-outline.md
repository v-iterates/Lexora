# Lexora final review

1. Introduce the problem. Standalone vocabulary drills give learners few chances to see words in context. Lexora pairs a short story with a glossary, a cultural note, and a comprehension quiz.
2. Show the starting point. The first review demonstrated the Java/MySQL library, read-only lesson pages, and database connectivity.
3. Demo the learner flow. Open The Lantern Seller of Lyon, select **dorée**, and reveal paragraph 1 in English. Take the quiz and miss one question to show **6 out of 7 (86%)** with an explanation. Retry for **100%**. The French answer key is **B, C, A, C, B, D, A**. Open A Cup of Chai and show its own glossary and quiz.
4. Walk through the code. Show how `LessonServlet` reads vocabulary and translations from MySQL and how `StoryParagraph` matches complete words and phrases. Then show how `QuizServlet` compares submitted answers with the MySQL answer key and keeps the best percentage in the session.
5. Explain the next milestone. Add more graded stories and use the same reading and quiz flow for each. Learner accounts and progress history can come after the library grows.
