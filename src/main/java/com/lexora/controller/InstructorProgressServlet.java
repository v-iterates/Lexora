package com.lexora.controller;

import com.lexora.dao.AccountDAO;
import com.lexora.dao.InstructorProgressDAO;
import com.lexora.model.UserAccount;
import com.lexora.model.UserAccount.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/instructor/progress")
public class InstructorProgressServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final InstructorProgressDAO progress = new InstructorProgressDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response, true);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response, boolean submit)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        UserAccount user = AccountServlet.currentAccount(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/account");
            return;
        }
        try {
            if (user.role() != Role.INSTRUCTOR || !accounts.hasActiveRole(user.id(), Role.INSTRUCTOR)) {
                response.sendError(403, "An active instructor account is required.");
                return;
            }
            String token = AccountServlet.formToken(request.getSession(false));
            if (submit) {
                request.setCharacterEncoding("UTF-8");
                if (!token.equals(request.getParameter("token"))) {
                    response.sendError(403);
                    return;
                }
                String message = AccountServlet.trimmed(request, "message");
                int learner;
                int lesson;
                try {
                    learner = Integer.parseInt(request.getParameter("learner"));
                    lesson = Integer.parseInt(request.getParameter("lesson"));
                } catch (NumberFormatException ex) {
                    response.sendError(400, "Select a learner result.");
                    return;
                }
                if (message.isEmpty() || message.length() > 1000) {
                    response.sendError(400, "Enter feedback of up to 1,000 characters.");
                    return;
                }
                if (!progress.sendFeedback(user.id(), learner, lesson, message)) {
                    response.sendError(404, "This learner result is unavailable.");
                    return;
                }
                request.getSession(false).setAttribute("feedbackSent", true);
                response.sendRedirect(request.getContextPath() + "/instructor/progress");
                return;
            }
            request.setAttribute("sent", request.getSession(false).getAttribute("feedbackSent"));
            request.getSession(false).removeAttribute("feedbackSent");
            request.setAttribute("formToken", token);
            request.setAttribute("analytics", progress.analytics(user.id()));
            request.setAttribute("results", progress.results(user.id()));
            request.setAttribute("feedback", progress.feedback(user.id(), false));
            request.getRequestDispatcher("/WEB-INF/views/instructor-progress.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load instructor progress", ex);
            response.sendError(500, "Unable to complete the instructor progress request.");
        }
    }
}
