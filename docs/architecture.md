# Lexora architecture

Browser → Servlet → DAO → JDBC → MySQL  
Servlet → JSP → HTML response

## Quiz request flow

1. The lesson page links to a quiz when its approved story has questions.
2. On GET, QuizServlet retrieves the approved lesson and its questions. The JSP renders the question text and choices.
3. On POST, Java checks that each question has exactly one valid answer. It compares the answers with the database answer key and calculates the percentage.
4. For a guest, the servlet keeps the best percentage in the HTTP session. For a signed-in learner, ProgressDAO inserts the quiz attempt and updates the best score and attempt count in one database transaction. The JSP shows the submitted answers, the correct answers, and the explanations.

## Learner accounts

AccountServlet registers learner accounts and signs learners in. LearnerDAO stores a salted password hash and retrieves the active learner for authentication. After sign-in, the servlet creates a new session and stores the learner ID and name. The progress page uses the session's learner ID to query the approved stories and their saved scores.

## Database relationships

- One lesson can have many vocabulary entries and at most one quiz.
- One quiz can have many questions.
- Each learner can have many quiz attempts and one progress row per lesson.
