package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.DiscussionDAO;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/discussion")
public class DiscussionServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final DiscussionDAO discussions = new DiscussionDAO();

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
            UserAccount account = RoleAccess.require(request, response, accounts, Role.LEARNER);
            if (account == null || (post && !RoleAccess.checkForm(request, response))) return;
            Integer id = null;
            if (request.getParameter("topic") != null) {
                try {
                    id = Integer.valueOf(request.getParameter("topic"));
                } catch (NumberFormatException ex) {
                    response.sendError(400, "Choose a valid discussion.");
                    return;
                }
            }
            DiscussionDAO.Post topic = id == null ? null : discussions.topic(id);
            if (id != null && topic == null) {
                response.sendError(404, "Discussion not found.");
                return;
            }
            if (post) {
                String title = AccountServlet.trimmed(request, "title");
                String body = AccountServlet.trimmed(request, "body");
                if (body.isEmpty() || body.length() > 2000 || (id == null && (title.isEmpty() || title.length() > 180))) {
                    response.setStatus(400);
                    request.setAttribute("error", "Check the title and message length.");
                } else {
                    if (!discussions.publish(account.id(), id, title, body)) {
                        response.sendError(404, "Discussion not found.");
                        return;
                    }
                    request.getSession(false).setAttribute("discussionPosted", true);
                    response.sendRedirect(request.getContextPath() + "/discussion" + (id == null ? "" : "?topic=" + id));
                    return;
                }
            }
            request.setAttribute("topic", topic);
            request.setAttribute("posts", discussions.posts(id));
            request.setAttribute("posted", request.getSession(false).getAttribute("discussionPosted"));
            request.getSession(false).removeAttribute("discussionPosted");
            request.setAttribute("formToken", AccountServlet.formToken(request.getSession(false)));
            request.getRequestDispatcher("/WEB-INF/views/discussion.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load discussions", ex);
            response.sendError(500, "Unable to complete the discussion request.");
        }
    }
}
