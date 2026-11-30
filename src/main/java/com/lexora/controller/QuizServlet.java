package com.lexora.controller;

import com.lexora.dao.LessonDAO;
import com.lexora.dao.AccountDAO;
import com.lexora.dao.ProgressDAO;
import com.lexora.dao.QuizDAO;
import com.lexora.model.Lesson;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import com.lexora.model.QuizQuestion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@WebServlet("/quiz")
public class QuizServlet extends HttpServlet {
    private static final String TOKEN = "quizToken";
    private final LessonDAO lessons = new LessonDAO();
    private final QuizDAO quizzes = new QuizDAO();
    private final ProgressDAO progress = new ProgressDAO();
    private final AccountDAO accounts = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showQuiz(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showQuiz(request, response, true);
    }

    private void showQuiz(HttpServletRequest request, HttpServletResponse response, boolean submitted)
            throws ServletException, IOException {
        int lessonId;
        try {
            lessonId = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException ex) {
            response.sendError(400, "A valid lesson ID is required.");
            return;
        }

        try {
            Optional<Lesson> lesson = lessons.findApprovedById(lessonId);
            List<QuizQuestion> questions = quizzes.findQuestions(lessonId);
            if (lesson.isEmpty() || questions.isEmpty()) {
                response.sendError(404, "Quiz not found.");
                return;
            }

            response.setHeader("Cache-Control", "no-store");
            HttpSession session = request.getSession(!submitted);
            UserAccount account = AccountServlet.currentAccount(request);
            UserAccount learner = account != null && account.role() == Role.LEARNER ? account : null;
            if (learner != null && !accounts.hasActiveRole(learner.id(), Role.LEARNER)) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/account");
                return;
            }
            String bestScoreKey = "quizBestScore:" + lessonId;
            String tokenKey = learner == null ? TOKEN : TOKEN + ":" + lessonId;
            if (session == null) {
                response.sendError(403, "Open the quiz again before submitting.");
                return;
            }
            synchronized (session) {
                String token = (String) session.getAttribute(tokenKey);
                if (submitted) {
                    if (token == null || !token.equals(request.getParameter("token"))) {
                        response.sendError(403, "Open the quiz again before submitting.");
                        return;
                    }
                    Integer score = grade(request, response, questions);
                    if (score != null) {
                        if (learner == null) {
                            Integer best = (Integer) session.getAttribute(bestScoreKey);
                            if (best == null || score > best) session.setAttribute(bestScoreKey, score);
                        } else {
                            progress.recordAttempt(learner.id(), lessonId, score, questions.size());
                            // A repeated POST for this form must not insert another attempt.
                            session.removeAttribute(tokenKey);
                        }
                    }
                } else if (token == null) {
                    session.setAttribute(tokenKey, UUID.randomUUID().toString());
                }
            }

            request.setAttribute("lesson", lesson.get());
            request.setAttribute("questions", questions);
            request.setAttribute("letters", QuizQuestion.OPTION_LETTERS);
            request.setAttribute("token", session.getAttribute(tokenKey));
            request.setAttribute("signedIn", learner != null);
            request.setAttribute("bestScore", learner == null ? session.getAttribute(bestScoreKey)
                : progress.findBestScore(learner.id(), lessonId));
            request.getRequestDispatcher("/WEB-INF/views/quiz.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load quiz for lesson " + lessonId, ex);
            response.sendError(500, "Could not load this quiz.");
        }
    }

    private Integer grade(HttpServletRequest request, HttpServletResponse response,
                          List<QuizQuestion> questions) {
        Map<Integer, String> answers = new HashMap<>();
        int correct = 0;
        for (QuizQuestion question : questions) {
            String[] values = request.getParameterValues("answer_" + question.id());
            if (values == null || values.length != 1 || !question.options().containsKey(values[0])) {
                request.setAttribute("validationError", "Select one answer for every question.");
                response.setStatus(400);
                return null;
            }
            answers.put(question.id(), values[0]);
            if (question.correctOption().equals(values[0])) {
                correct++;
            }
        }

        int percentage = (int) Math.round(100.0 * correct / questions.size());
        request.setAttribute("answers", answers);
        request.setAttribute("correctCount", correct);
        request.setAttribute("percentage", percentage);
        return percentage;
    }
}
