# Lexora architecture

Browser → Servlet → DAO → JDBC → MySQL  
Servlet → JSP → HTML response

## Quiz request flow

1. The lesson page links to a quiz when its approved story has questions.
2. On GET, QuizServlet retrieves the approved lesson and its questions. The JSP renders the question text and choices.
3. On POST, Java checks that each question has exactly one valid answer. It compares the answers with the database answer key and calculates the percentage.
4. For a guest, the servlet keeps the best percentage in the HTTP session. For a signed-in learner, ProgressDAO inserts the quiz attempt and updates the best score and attempt count in one database transaction. The JSP shows the submitted answers, the correct answers, and the explanations.

## Learner accounts

AccountServlet registers learner accounts and signs users in. AccountDAO stores a salted password hash and retrieves active accounts for authentication. After sign-in, the servlet creates a new session with the account ID, name, and role. The progress page uses the session's learner ID to query the approved stories and their saved scores.

## Lesson publishing

PublishingServlet checks the signed-in account's role against MySQL before opening either dashboard or accepting a form. PublishingDAO saves the story, quiz, and question in one transaction with the story marked `PENDING`. The admin can preview the story and answer key, then move it to `APPROVED` or `REJECTED`. Public story and quiz queries select approved lessons.

The instructor can revise a submission they own once it is no longer pending. The revision keeps the lesson and quiz IDs, updates the editable question, and returns the lesson to `PENDING`. A version check prevents a form for an older revision from being applied after the lesson has changed.

## Admin user management

UserManagementServlet verifies the active admin role before listing or changing accounts. AccountDAO creates accounts with salted password hashes and updates or deletes non-admin accounts. Deactivation preserves account records while blocking access. Deletion follows the foreign key rules in MySQL.

## Reports, practice, and discussion

InstructorProgressDAO joins quiz progress with lesson ownership. An instructor can only send feedback on an existing result for one of their lessons. Learners read their own feedback in the progress dashboard.

Vocabulary practice uses approved lessons' glossary entries to build multiple-choice exercises. Practice responses are independent of quiz attempt records. The learner profile combines account details with a target-language preference. Signed-in learners can start topics and reply in the discussion forum.

SystemServlet guards registration settings and recent activity with the admin role. The activity snapshot reads recent changes and submissions from the database. The admin page requests a fresh snapshot every ten seconds.

## Database relationships

- One lesson can have many vocabulary entries and at most one quiz.
- One quiz can have many questions.
- Each learner can have many quiz attempts and one progress row per lesson.
