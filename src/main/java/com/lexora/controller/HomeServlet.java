package com.lexora.controller;
import com.lexora.dao.LessonDAO;
import com.lexora.model.Lesson;
import com.lexora.model.StoryParagraph;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns={"","/home"})
public class HomeServlet extends HttpServlet {
    private final LessonDAO dao=new LessonDAO();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException {
        try {
            List<Lesson> lessons = dao.findApprovedLessons();
            if (!lessons.isEmpty()) {
                Lesson openingStory = lessons.get(0);
                List<String> paragraphs = StoryParagraph.splitStory(openingStory.getContent());
                int openingLength = Math.min(2, paragraphs.size());
                req.setAttribute("openingStory", openingStory);
                req.setAttribute("openingParagraphs", paragraphs.subList(0, openingLength));
                if (paragraphs.size() > openingLength) {
                    req.setAttribute("continueAt", openingLength + 1);
                }
                req.setAttribute("otherStories", lessons.subList(1, lessons.size()));
            }
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req,resp);
        } catch(SQLException e) {
            getServletContext().log("Unable to load lessons. Check MySQL setup.",e);
            resp.sendError(500,"Lexora could not load lessons. Check database/schema.sql and your database connection.");
        }
    }
}
