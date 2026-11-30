package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.PublishingDAO;
import com.lexora.dao.PublishingDAO.Submission;
import com.lexora.dao.QuizDAO;
import com.lexora.model.QuizQuestion;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet(urlPatterns = {"/instructor", "/admin"})
public class PublishingServlet extends HttpServlet {
    private static final String SUBMISSION_TOKEN = "lessonSubmissionToken";
    private static final List<String> LEVELS = List.of("BEGINNER", "INTERMEDIATE", "ADVANCED");
    private final AccountDAO accounts = new AccountDAO();
    private final PublishingDAO publishing = new PublishingDAO();
    private final QuizDAO quizzes = new QuizDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handle(request, response, true);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, boolean post)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        UserAccount account = AccountServlet.currentAccount(request);
        if (account == null) {
            response.sendRedirect(request.getContextPath() + "/account");
            return;
        }
        boolean admin = "/admin".equals(request.getServletPath());
        Role required = admin ? Role.ADMIN : Role.INSTRUCTOR;
        try {
            if (account.role() != required) {
                response.sendError(403, "This page requires the " + required.name().toLowerCase(java.util.Locale.ROOT) + " role.");
                return;
            }
            if (!accounts.hasActiveRole(account.id(), required)) {
                request.getSession(false).invalidate();
                response.sendError(403, "Your account access changed. Return to Lexora and sign in again.");
                return;
            }
            if (post) {
                request.setCharacterEncoding("UTF-8");
                HttpSession session = request.getSession(false);
                if (!AccountServlet.formToken(session).equals(request.getParameter("token"))) {
                    response.sendError(403, "Open the dashboard again before submitting.");
                    return;
                }
                if (admin) review(request, response);
                else submit(request, response, account.id());
            } else if (admin) {
                showAdmin(request, response);
            } else {
                showInstructor(request, response, account.id());
            }
        } catch (SQLException ex) {
            getServletContext().log("Unable to process lesson publishing", ex);
            response.sendError(500, "Unable to complete this publishing request.");
        }
    }

    private void showInstructor(HttpServletRequest request, HttpServletResponse response, int instructorId)
            throws SQLException, ServletException, IOException {
        if (request.getParameter("id") != null) {
            int id = lessonId(request);
            PublishingDAO.Revision revision = id > 0 ? publishing.findEditable(instructorId, id) : null;
            if (revision == null) {
                response.sendError(404, "Editable lesson not found.");
                return;
            }
            request.setAttribute("editId", id);
            request.setAttribute("revision", revision);
        }
        HttpSession session = request.getSession(false);
        synchronized (session) {
            if (session.getAttribute(SUBMISSION_TOKEN) == null) {
                session.setAttribute(SUBMISSION_TOKEN, UUID.randomUUID().toString());
            }
            request.setAttribute("submissionToken", session.getAttribute(SUBMISSION_TOKEN));
        }
        request.setAttribute("entries", publishing.findSubmissions(instructorId));
        request.setAttribute("levels", LEVELS);
        request.setAttribute("letters", QuizQuestion.OPTION_LETTERS);
        show(request, response, "instructor");
    }

    private void showAdmin(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        if (request.getParameter("id") != null) {
            int id = lessonId(request);
            PublishingDAO.Preview preview = id > 0 ? publishing.findPending(id) : null;
            if (preview == null) {
                response.sendError(404, "Pending lesson not found.");
                return;
            }
            request.setAttribute("preview", preview);
            request.setAttribute("lessonId", id);
            request.setAttribute("questions", quizzes.findPendingQuestions(id));
        } else {
            request.setAttribute("entries", publishing.findSubmissions(null));
        }
        request.setAttribute("letters", QuizQuestion.OPTION_LETTERS);
        show(request, response, "admin");
    }

    private void submit(HttpServletRequest request, HttpServletResponse response, int instructorId)
            throws IOException, ServletException, SQLException {
        boolean editing = request.getParameter("id") != null;
        int id = editing ? lessonId(request) : 0;
        long version = readVersion(request);
        if (editing && (id < 1 || version < 1)) {
            response.sendError(400, "Choose a valid lesson.");
            return;
        }
        Submission submission = new Submission(field(request, "title"), field(request, "language"),
            field(request, "level"), field(request, "story"), field(request, "culturalNote"),
            field(request, "question"), QuizQuestion.OPTION_LETTERS.stream()
                .map(letter -> field(request, "option" + letter)).toList(),
            field(request, "answer"), field(request, "explanation"));
        if (!valid(submission)) {
            response.setStatus(400);
            request.setAttribute("error", "Complete the required fields and check their length.");
            showInstructor(request, response, instructorId);
            return;
        }
        HttpSession session = request.getSession(false);
        synchronized (session) {
            Object token = session.getAttribute(SUBMISSION_TOKEN);
            if (token == null || !token.equals(request.getParameter("submissionToken"))) {
                response.sendError(409, "This form was already submitted. Open the instructor dashboard again.");
                return;
            }
            if (editing) {
                if (!publishing.revise(instructorId, id, version, submission)) {
                    response.sendError(409, "This lesson cannot be revised from this form. Reopen the lesson from your dashboard.");
                    return;
                }
            } else {
                publishing.submit(instructorId, submission);
            }
            session.removeAttribute(SUBMISSION_TOKEN);
        }
        notifyThenRedirect(request, response, editing ? "Revised story and quiz submitted for review."
            : "Story and quiz submitted for review.");
    }

    private void review(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        int id = lessonId(request);
        String decision = field(request, "decision");
        long version = readVersion(request);
        if (id < 1 || version < 1 || !List.of("approve", "reject").contains(decision)) {
            response.sendError(400, "Select a pending lesson and a decision.");
            return;
        }
        boolean approve = "approve".equals(decision);
        if (!publishing.review(id, version, approve)) {
            response.sendError(409, "This submission changed. Return to the pending list and reopen it.");
            return;
        }
        notifyThenRedirect(request, response, approve ? "Lesson approved and published." : "Lesson rejected.");
    }

    private void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        request.setAttribute("formToken", AccountServlet.formToken(session));
        synchronized (session) {
            request.setAttribute("notice", session.getAttribute("publishingNotice"));
            session.removeAttribute("publishingNotice");
        }
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    private void notifyThenRedirect(HttpServletRequest request, HttpServletResponse response, String notice)
            throws IOException {
        request.getSession(false).setAttribute("publishingNotice", notice);
        response.sendRedirect(request.getContextPath() + request.getServletPath());
    }

    private int lessonId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private long readVersion(HttpServletRequest request) {
        try {
            return Long.parseLong(request.getParameter("version"));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String field(HttpServletRequest request, String name) {
        return AccountServlet.trimmed(request, name);
    }

    private boolean valid(Submission s) {
        return validText(s.title(), 180) && validText(s.language(), 60) && LEVELS.contains(s.level())
            && validText(s.story(), 20_000) && s.culturalNote().length() <= 2_000
            && validText(s.question(), 500) && s.options().stream().allMatch(option -> validText(option, 250))
            && QuizQuestion.OPTION_LETTERS.contains(s.answer()) && validText(s.explanation(), 1_000);
    }

    private boolean validText(String text, int maxLength) {
        return !text.isEmpty() && text.length() <= maxLength;
    }
}
