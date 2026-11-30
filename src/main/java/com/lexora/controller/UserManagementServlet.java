package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.AccountDAO.ManagedUser;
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
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Locale;

@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {
    private static final String NOTICE = "userManagementNotice";
    private final AccountDAO accounts = new AccountDAO();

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
        try {
            if (account.role() != Role.ADMIN || !accounts.hasActiveRole(account.id(), Role.ADMIN)) {
                response.sendError(403, "This page requires the admin role.");
                return;
            }
            if (!post) {
                show(request, response);
                return;
            }
            request.setCharacterEncoding("UTF-8");
            HttpSession session = request.getSession(false);
            if (!AccountServlet.formToken(session).equals(request.getParameter("token"))) {
                response.sendError(403, "Open user management again before submitting.");
                return;
            }
            change(request, response, session);
        } catch (SQLException ex) {
            getServletContext().log("Unable to manage users", ex);
            response.sendError(500, "Unable to complete this user-management request.");
        }
    }

    private void change(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws SQLException, ServletException, IOException {
        String action = AccountServlet.trimmed(request, "action");
        int id = readId(request);
        String notice;
        try {
            if ("delete".equals(action)) {
                if (id < 1 || !"yes".equals(request.getParameter("confirm"))) {
                    fail(request, response, 400, "Confirm the account deletion first.");
                    return;
                }
                if (!accounts.delete(id)) {
                    fail(request, response, 409, "The account is unavailable or protected.");
                    return;
                }
                notice = "Account deleted.";
            } else if ("create".equals(action) || "update".equals(action)) {
                boolean creating = "create".equals(action);
                String name = AccountServlet.trimmed(request, "name");
                String email = AccountServlet.trimmed(request, "email").toLowerCase(Locale.ROOT);
                String password = request.getParameter("password");
                Role role = readRole(request);
                String active = AccountServlet.trimmed(request, "active");
                if (name.isEmpty() || name.length() > 100 || !AccountServlet.validEmail(email) || role == null
                        || (creating && (password == null || password.length() < 12 || password.length() > 128))
                        || (!creating && (id < 1 || (!"yes".equals(active) && !"no".equals(active))))) {
                    fail(request, response, 400, "Check the name, email, role, and password requirements.");
                    return;
                }
                boolean saved = creating ? accounts.create(name, email, password, role)
                    : accounts.update(id, name, email, role, "yes".equals(active));
                if (!saved) {
                    fail(request, response, 409, creating ? "An account with that email already exists."
                        : "The account is unavailable or protected.");
                    return;
                }
                notice = creating ? "Account created." : "Account updated.";
            } else {
                response.sendError(400, "Choose a user-management action.");
                return;
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            if (ex.getErrorCode() == 1062) {
                fail(request, response, 409, "An account with that email already exists.");
                return;
            }
            if (ex.getErrorCode() == 1451 && "delete".equals(action)) {
                fail(request, response, 409, "This account has linked records. You can deactivate it instead.");
                return;
            }
            throw ex;
        }
        session.setAttribute(NOTICE, notice);
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws SQLException, ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("error", message);
        show(request, response);
    }

    private void show(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<ManagedUser> users = accounts.listUsers();
        int id = readId(request);
        if (request.getParameter("id") != null) {
            ManagedUser user = users.stream().filter(item -> item.id() == id && item.role() != Role.ADMIN)
                .findFirst().orElse(null);
            if (user != null) {
                request.setAttribute("editing", user);
            } else if (response.getStatus() < 400) {
                response.sendError(404, "Editable account not found.");
                return;
            }
        }
        HttpSession session = request.getSession(false);
        request.setAttribute("formToken", AccountServlet.formToken(session));
        request.setAttribute("notice", session.getAttribute(NOTICE));
        session.removeAttribute(NOTICE);
        request.setAttribute("roles", Role.values());
        request.setAttribute("users", users);
        request.getRequestDispatcher("/WEB-INF/views/admin-users.jsp").forward(request, response);
    }

    private int readId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Role readRole(HttpServletRequest request) {
        try {
            return Role.valueOf(AccountServlet.trimmed(request, "role"));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
