package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.ProfileDAO;
import com.lexora.dao.ProfileDAO.Profile;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Locale;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final ProfileDAO profiles = new ProfileDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response, true);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, boolean post)
            throws ServletException, IOException {
        try {
            UserAccount user = RoleAccess.require(request, response, accounts, Role.LEARNER);
            if (user == null) return;
            Profile profile;
            if (post) {
                if (!RoleAccess.checkForm(request, response)) return;
                profile = new Profile(AccountServlet.trimmed(request, "name"),
                    AccountServlet.trimmed(request, "email").toLowerCase(Locale.ROOT),
                    AccountServlet.trimmed(request, "language"));
                if (profile.name().isEmpty() || profile.name().length() > 100 || !AccountServlet.validEmail(profile.email())
                        || profile.language().isEmpty() || profile.language().length() > 60) {
                    response.setStatus(400);
                    request.setAttribute("error", "Enter a name, valid email, and target language.");
                } else {
                    try {
                        if (!profiles.update(user.id(), profile)) {
                            response.sendError(403);
                            return;
                        }
                        request.getSession(false).setAttribute("account", new UserAccount(user.id(), profile.name(), user.role()));
                        request.getSession(false).setAttribute("profileSaved", true);
                        response.sendRedirect(request.getContextPath() + "/profile");
                        return;
                    } catch (SQLIntegrityConstraintViolationException ex) {
                        if (ex.getErrorCode() != 1062) throw ex;
                        response.setStatus(409);
                        request.setAttribute("error", "That email is already in use.");
                    }
                }
            } else {
                profile = profiles.find(user.id());
                if (profile == null) {
                    response.sendError(403);
                    return;
                }
            }
            request.setAttribute("profile", profile);
            request.setAttribute("saved", request.getSession(false).getAttribute("profileSaved"));
            request.getSession(false).removeAttribute("profileSaved");
            request.setAttribute("formToken", AccountServlet.formToken(request.getSession(false)));
            request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load learner profile", ex);
            response.sendError(500, "Unable to complete the profile request.");
        }
    }
}
