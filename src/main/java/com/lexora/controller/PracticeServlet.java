package com.lexora.controller;

import com.lexora.dao.LessonDAO;
import com.lexora.dao.VocabularyDAO;
import com.lexora.dao.VocabularyDAO.VocabularyItem;
import com.lexora.model.Lesson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebServlet("/practice")
public class PracticeServlet extends HttpServlet {
    private final LessonDAO lessons = new LessonDAO();
    private final VocabularyDAO vocabulary = new VocabularyDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        show(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        show(request, response, true);
    }

    private void show(HttpServletRequest request, HttpServletResponse response, boolean submitted)
            throws ServletException, IOException {
        int lessonId;
        int position;
        try {
            lessonId = Integer.parseInt(request.getParameter("id"));
            String step = request.getParameter("step");
            position = step == null ? 0 : Integer.parseInt(step);
        } catch (NumberFormatException ex) {
            response.sendError(400, "Choose a lesson and valid exercise.");
            return;
        }
        try {
            Lesson lesson = lessons.findApprovedById(lessonId).orElse(null);
            if (lesson == null) {
                response.sendError(404, "Lesson not found.");
                return;
            }
            List<VocabularyItem> words = vocabulary.findByLesson(lessonId);
            if (words.size() < 2 || position < 0 || position >= words.size()) {
                response.sendError(404, "Exercise unavailable.");
                return;
            }
            VocabularyItem word = words.get(position);
            List<String> translations = new ArrayList<>(words.stream().map(VocabularyItem::translation).distinct().toList());
            if (translations.size() < 2) {
                response.sendError(404, "Exercise unavailable.");
                return;
            }
            if (submitted) {
                request.setCharacterEncoding("UTF-8");
                String choice = request.getParameter("choice");
                if (!translations.contains(choice)) {
                    response.sendError(400, "Choose one of the meanings.");
                    return;
                }
                request.setAttribute("correct", word.translation().equals(choice));
                request.setAttribute("meaning", word.translation());
            } else {
                translations.remove(word.translation());
                Collections.shuffle(translations);
                List<String> options = new ArrayList<>(translations.subList(0, Math.min(3, translations.size())));
                options.add(word.translation());
                Collections.shuffle(options);
                request.setAttribute("options", options);
            }
            request.setAttribute("lesson", lesson);
            request.setAttribute("term", word.word());
            request.setAttribute("step", position);
            request.setAttribute("next", (position + 1) % words.size());
            request.getRequestDispatcher("/WEB-INF/views/practice.jsp").forward(request, response);
        } catch (SQLException ex) {
            getServletContext().log("Unable to load vocabulary practice", ex);
            response.sendError(500, "Unable to load vocabulary practice.");
        }
    }
}
