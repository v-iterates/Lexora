package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.InstructorProgressDAO;
import com.lexora.dao.ProgressDAO.Entry;
import com.lexora.dao.ProgressDAO;
import com.lexora.dao.SystemDAO;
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
import java.util.Locale;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@WebServlet(urlPatterns = {"/account", "/progress"})
public class AccountServlet extends HttpServlet {
    private static final String FORM_TOKEN = "accountFormToken";
    private final AccountDAO accounts = new AccountDAO();
    private final ProgressDAO progress = new ProgressDAO();
    private final InstructorProgressDAO feedback = new InstructorProgressDAO();
    private final SystemDAO system = new SystemDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        response.setHeader("Cache-Control", "no-store");
        UserAccount account = currentAccount(request);
        if ("/progress".equals(request.getServletPath())) {
            if (account == null) {
                response.sendRedirect(request.getContextPath() + "/account");
                return;
            }
            if (account.role() != Role.LEARNER) {
                response.sendError(403);
                return;
            }
            try {
                if (!accounts.hasActiveRole(account.id(), Role.LEARNER)) {
                    request.getSession(false).invalidate();
                    response.sendRedirect(request.getContextPath() + "/account");
                    return;
                }
                request.setAttribute("learner", account);
                List<Entry> entries = progress.findForLearner(account.id());
                request.setAttribute("entries", entries);
                request.setAttribute("completed", entries.stream().filter(entry -> entry.attempts() > 0).count());
                request.setAttribute("feedback", feedback.feedback(account.id(), true));
                request.setAttribute("formToken", formToken(request.getSession(false)));
                request.getRequestDispatcher("/WEB-INF/views/progress.jsp").forward(request, response);
            } catch (SQLException ex) {
                getServletContext().log("Could not load learner progress", ex);
                response.sendError(500, "Could not load learner progress.");
            }
        } else if (account != null) {
            response.sendRedirect(request.getContextPath() + dashboard(account));
        } else {
            try {
                showForm(request, response, "register".equals(request.getParameter("mode")), null);
            } catch (SQLException ex) {
                getServletContext().log("Unable to load registration settings", ex);
                response.sendError(500, "Unable to open the account page.");
            }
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
        UserAccount active = currentAccount(request);
        if (active != null) {
            response.sendRedirect(request.getContextPath() + dashboard(active));
            return;
        }

        boolean registering = "register".equals(mode);
        String email = trimmed(request, "email").toLowerCase(Locale.ROOT);
        String name = trimmed(request, "name");
        String password = Optional.ofNullable(request.getParameter("password")).orElse("");
        try {
            if (registering && !system.settings().registrationOpen()) {
                response.setStatus(403);
                showForm(request, response, false, "Public registration is closed.");
                return;
            }
            if (!validEmail(email)
                || password.isEmpty() || password.length() > 128
                || (registering && (name.isEmpty() || name.length() > 100 || password.length() < 12))) {
                response.setStatus(400);
                showForm(request, response, registering, "Check your name, email, and password.");
                return;
            }
            if (registering && !accounts.register(name, email, password)) {
                response.setStatus(409);
                showForm(request, response, true, "An account with that email already exists.");
                return;
            }
            Optional<UserAccount> account = accounts.authenticate(email, password);
            if (account.isEmpty()) {
                response.setStatus(401);
                showForm(request, response, registering, "The email or password did not match.");
                return;
            }
            session.invalidate();
            request.getSession(true).setAttribute("account", account.get());
            response.sendRedirect(request.getContextPath() + dashboard(account.get()));
        } catch (SQLException ex) {
            getServletContext().log("Could not complete account request", ex);
            response.sendError(500, "Could not complete the account request.");
        }
    }

    static UserAccount currentAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (UserAccount) session.getAttribute("account");
    }

    private String dashboard(UserAccount account) {
        return switch (account.role()) {
            case LEARNER -> "/progress";
            case INSTRUCTOR -> "/instructor";
            case ADMIN -> "/admin";
        };
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, boolean registering, String error)
            throws ServletException, IOException, SQLException {
        boolean registrationOpen = system.settings().registrationOpen();
        request.setAttribute("registrationOpen", registrationOpen);
        request.setAttribute("registering", registering && registrationOpen);
        request.setAttribute("formError", error);
        request.setAttribute("formToken", formToken(request.getSession()));
        request.getRequestDispatcher("/WEB-INF/views/account.jsp").forward(request, response);
    }

    static String formToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(FORM_TOKEN);
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute(FORM_TOKEN, token);
            }
            return token;
        }
    }

    static String trimmed(HttpServletRequest request, String name) {
        return Optional.ofNullable(request.getParameter(name)).orElse("").strip();
    }

    static boolean validEmail(String email) {
        return email.length() <= 150 && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }
}
