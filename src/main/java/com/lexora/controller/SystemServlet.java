package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.SystemDAO;
import com.lexora.dao.SystemDAO.Settings;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/system")
public class SystemServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final SystemDAO system = new SystemDAO();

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
            if (RoleAccess.require(request, response, accounts, Role.ADMIN) == null) return;
            if (post) {
                if (!RoleAccess.checkForm(request, response)) return;
                String language = AccountServlet.trimmed(request, "defaultLanguage");
                String registration = request.getParameter("registration");
                if (language.isEmpty() || language.length() > 60 || (!"open".equals(registration) && !"closed".equals(registration))) {
                    response.sendError(400, "Enter a valid language and registration setting.");
                    return;
                }
                system.update(new Settings("open".equals(registration), language));
                request.getSession(false).setAttribute("settingsSaved", true);
                response.sendRedirect(request.getContextPath() + "/admin/system");
                return;
            }
            request.setAttribute("events", system.recentActivity());
            if ("activity".equals(request.getParameter("view"))) {
                request.getRequestDispatcher("/WEB-INF/views/activity.jsp").forward(request, response);
                return;
            }
            request.setAttribute("settings", system.settings());
            request.setAttribute("saved", request.getSession(false).getAttribute("settingsSaved"));
            request.getSession(false).removeAttribute("settingsSaved");
            request.setAttribute("formToken", AccountServlet.formToken(request.getSession(false)));
            request.getRequestDispatcher("/WEB-INF/views/admin-system.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load system settings or activity", ex);
            response.sendError(500, "Unable to complete the system request.");
        }
    }
}
