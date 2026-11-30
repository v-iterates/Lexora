package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

final class RoleAccess {
    private RoleAccess() {}

    static UserAccount require(HttpServletRequest request, HttpServletResponse response, AccountDAO accounts,
                               Role role) throws IOException, SQLException {
        response.setHeader("Cache-Control", "no-store");
        UserAccount user = AccountServlet.currentAccount(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/account");
            return null;
        }
        if (user.role() != role) {
            response.sendError(403);
            return null;
        }
        if (!accounts.hasActiveRole(user.id(), role)) {
            request.getSession(false).invalidate();
            response.sendRedirect(request.getContextPath() + "/account");
            return null;
        }
        return user;
    }

    static boolean checkForm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        if (AccountServlet.formToken(request.getSession(false)).equals(request.getParameter("token"))) return true;
        response.sendError(403, "Open the page again before submitting.");
        return false;
    }
}
