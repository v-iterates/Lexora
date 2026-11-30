# Lexora final review

1. Introduce the problem. Standalone vocabulary drills give learners few chances to see words in context. Lexora pairs a short story with a glossary, a cultural note, and a comprehension quiz.
2. Show the starting point. The first review demonstrated the Java/MySQL library, read-only lesson pages, and database connectivity.
3. Demo the learner flow. Open The Lantern Seller of Lyon, select **dorée**, and reveal paragraph 1 in English. Take the quiz and miss one question to show **6 out of 7 (86%)** with an explanation. Retry for **100%**. The French answer key is **B, C, A, C, B, D, A**. Open A Cup of Chai and show its own glossary and quiz.
4. Show saved progress. Sign in with a demo learner before taking the quiz. After submission, open **My progress** to see the attempt count and best score. Sign out and sign back in to show that the result was saved to MySQL.
5. Walk through the code. `LessonServlet` loads the reading aids, `QuizServlet` grades the answers, and `ProgressDAO` writes the attempt and updates the best score in one transaction.
6. Show the publishing workflow. Use the demo accounts from the README. Submit a story as the instructor, approve it as the admin, then open the new story and quiz as a learner. Explain how `PublishingServlet` checks roles and how `PublishingDAO` saves the story and quiz together.
7. To show revisions, reject a submission, edit it as the instructor, and approve the revised version. Then show **Manage users** and demonstrate creating or deactivating a fictional account.
8. Take the newly published quiz as a learner. Open **Learner progress and feedback** as the instructor, show the score in the report, and send a short note. Switch back to the learner to read it under **My progress**.
9. If there is time, show **Practice vocabulary**, a learner discussion topic and reply, and **System settings and activity** on the admin dashboard.
