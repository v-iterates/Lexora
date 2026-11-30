# Lexora final review

1. Introduce the problem. Standalone vocabulary drills give learners few chances to see words in context. Lexora pairs a short story with a glossary, a cultural note, and a comprehension quiz.
2. Show the starting point. The first review demonstrated the Java/MySQL library, read-only lesson pages, and database connectivity.
3. Demo the learner flow. Open The Lantern Seller of Lyon, select **dorée**, and reveal paragraph 1 in English. Take the quiz and miss one question to show **6 out of 7 (86%)** with an explanation. Retry for **100%**. The French answer key is **B, C, A, C, B, D, A**. Open A Cup of Chai and show its own glossary and quiz.
4. Show saved progress. Sign in with a demo learner before taking the quiz. After submission, open **My progress** to see the attempt count and best score. Sign out and sign back in to show that the result was saved to MySQL.
5. Walk through the code. `LessonServlet` loads the reading aids, `QuizServlet` grades the answers, and `ProgressDAO` writes the attempt and updates the best score in one transaction.
6. Explain the next milestone. Give instructors a way to create and submit a lesson, then give admins a queue to approve or reject it.
