package com.lexora.controller;

import com.lexora.dao.LessonDAO;
import com.lexora.dao.QuizDAO;
import com.lexora.model.Lesson;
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
            String bestScoreKey = "quizBestScore:" + lessonId;
            if (submitted) {
                String token = session == null ? null : (String) session.getAttribute(TOKEN);
                if (token == null || !token.equals(request.getParameter("token"))) {
                    response.sendError(403, "Open the quiz again before submitting.");
                    return;
                }
                grade(request, response, questions, session, bestScoreKey);
            } else {
                synchronized (session) {
                    if (session.getAttribute(TOKEN) == null) {
                        session.setAttribute(TOKEN, UUID.randomUUID().toString());
                    }
                }
            }

            request.setAttribute("lesson", lesson.get());
            request.setAttribute("questions", questions);
            request.setAttribute("letters", QuizQuestion.OPTION_LETTERS);
            request.setAttribute("token", session.getAttribute(TOKEN));
            request.setAttribute("bestScore", session.getAttribute(bestScoreKey));
            request.getRequestDispatcher("/WEB-INF/views/quiz.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load quiz for lesson " + lessonId, ex);
            response.sendError(500, "Could not load this quiz.");
        }
    }

    private void grade(HttpServletRequest request, HttpServletResponse response,
                       List<QuizQuestion> questions, HttpSession session, String bestScoreKey) {
        Map<Integer, String> answers = new HashMap<>();
        int correct = 0;
        for (QuizQuestion question : questions) {
            String[] values = request.getParameterValues("answer_" + question.id());
            if (values == null || values.length != 1 || !question.options().containsKey(values[0])) {
                request.setAttribute("validationError", "Select one answer for every question.");
                response.setStatus(400);
                return;
            }
            answers.put(question.id(), values[0]);
            if (question.correctOption().equals(values[0])) {
                correct++;
            }
        }

        int percentage = (int) Math.round(100.0 * correct / questions.size());
        synchronized (session) {
            Integer best = (Integer) session.getAttribute(bestScoreKey);
            if (best == null || percentage > best) {
                session.setAttribute(bestScoreKey, percentage);
            }
        }
        request.setAttribute("answers", answers);
        request.setAttribute("correctCount", correct);
        request.setAttribute("percentage", percentage);
    }
}
