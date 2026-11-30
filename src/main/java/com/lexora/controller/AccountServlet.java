package com.lexora.controller;

import com.lexora.dao.LearnerDAO;
import com.lexora.dao.ProgressDAO;
import com.lexora.model.Learner;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@WebServlet(urlPatterns = {"/account", "/progress"})
public class AccountServlet extends HttpServlet {
    private static final String FORM_TOKEN = "accountFormToken";
    private final LearnerDAO learners = new LearnerDAO();
    private final ProgressDAO progress = new ProgressDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        Learner learner = currentLearner(request);
        if ("/progress".equals(request.getServletPath())) {
            if (learner == null) {
                response.sendRedirect(request.getContextPath() + "/account");
                return;
            }
            try {
                request.setAttribute("learner", learner);
                request.setAttribute("entries", progress.findForLearner(learner.id()));
                request.setAttribute("formToken", formToken(request.getSession(false)));
                request.getRequestDispatcher("/WEB-INF/views/progress.jsp").forward(request, response);
            } catch (SQLException ex) {
                getServletContext().log("Could not load learner progress", ex);
                response.sendError(500, "Could not load learner progress.");
            }
        } else if (learner != null) {
            response.sendRedirect(request.getContextPath() + "/progress");
        } else {
            showForm(request, response, "register".equals(request.getParameter("mode")), null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        if (!"/account".equals(request.getServletPath())) {
            response.sendError(405);
            return;
        }
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(FORM_TOKEN);
        if (expected == null || !expected.equals(request.getParameter("token"))) {
            response.sendError(403, "Open the account page again before submitting.");
            return;
        }
        String mode = request.getParameter("mode");
        if ("logout".equals(mode)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        if (currentLearner(request) != null) {
            response.sendRedirect(request.getContextPath() + "/progress");
            return;
        }

        boolean registering = "register".equals(mode);
        String email = trimmed(request, "email").toLowerCase(Locale.ROOT);
        String name = trimmed(request, "name");
        String password = Optional.ofNullable(request.getParameter("password")).orElse("");
        if (email.length() > 150 || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                || password.isEmpty() || password.length() > 128
                || (registering && (name.isEmpty() || name.length() > 100 || password.length() < 12))) {
            response.setStatus(400);
            showForm(request, response, registering, "Check your name, email, and password.");
            return;
        }
        try {
            if (registering && !learners.register(name, email, password)) {
                response.setStatus(409);
                showForm(request, response, true, "An account with that email already exists.");
                return;
            }
            Optional<Learner> learner = learners.authenticate(email, password);
            if (learner.isEmpty()) {
                response.setStatus(401);
                showForm(request, response, registering, "The email or password did not match.");
                return;
            }
            session.invalidate();
            request.getSession(true).setAttribute("learner", learner.get());
            response.sendRedirect(request.getContextPath() + "/progress");
        } catch (SQLException ex) {
            getServletContext().log("Could not complete account request", ex);
            response.sendError(500, "Could not complete the account request.");
        }
    }

    static Learner currentLearner(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Learner) session.getAttribute("learner");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, boolean registering, String error)
            throws ServletException, IOException {
        request.setAttribute("registering", registering);
        request.setAttribute("formError", error);
        request.setAttribute("formToken", formToken(request.getSession()));
        request.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(request, response);
    }

    private String formToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(FORM_TOKEN);
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute(FORM_TOKEN, token);
            }
            return token;
        }
    }

    private String trimmed(HttpServletRequest request, String name) {
        return Optional.ofNullable(request.getParameter(name)).orElse("").strip();
    }
}
