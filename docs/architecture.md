# Lexora architecture

Browser → Servlet → DAO → JDBC → MySQL  
Servlet → JSP → HTML response

## Quiz request flow

1. The lesson page links to a quiz when its approved story has questions.
2. On GET, QuizServlet retrieves the approved lesson and its questions. The JSP renders the question text and choices.
3. On POST, Java checks that each question has exactly one valid answer. It compares the answers with the database answer key and calculates the percentage.
4. The servlet updates the best percentage for that lesson in the HTTP session. The JSP shows the submitted answers, the correct answers, and the explanations.

## Database relationships

- One lesson can have many vocabulary entries and at most one quiz.
- One quiz can have many questions.
- The schema also has account, progress, attempt history, and saved vocabulary tables for future milestones. The current best-score feature uses the HTTP session.
