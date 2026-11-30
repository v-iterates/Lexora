package com.lexora.model;

import com.lexora.dao.VocabularyDAO.VocabularyItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record StoryParagraph(List<Part> parts, String englishText) {
    public record Part(String text, Integer vocabularyId) {}
    private record Term(int id, Pattern pattern) {}

    public static List<StoryParagraph> build(String story, List<VocabularyItem> vocabulary,
                                              Map<Integer, String> meanings) {
        // Try longer phrases before shorter words that might start at the same spot.
        List<Term> terms = vocabulary.stream()
            .filter(item -> !item.word().isBlank())
            .sorted(Comparator.comparingInt((VocabularyItem item) -> item.word().length()).reversed())
            .map(item -> new Term(item.id(), Pattern.compile("(?<![\\p{L}\\p{M}\\p{N}])"
                + Pattern.quote(item.word()) + "(?![\\p{L}\\p{M}\\p{N}])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)))
            .toList();
        List<StoryParagraph> paragraphs = new ArrayList<>();
        List<String> blocks = splitStory(story);
        for (int i = 0; i < blocks.size(); i++) {
            paragraphs.add(new StoryParagraph(markVocabulary(blocks.get(i), terms), meanings.get(i + 1)));
        }
        return paragraphs;
    }

    public static List<String> splitStory(String story) {
        return story.isBlank() ? List.of() : List.of(story.strip().split("\\R\\h*\\R(?:\\h*\\R)*"));
    }

    private static List<Part> markVocabulary(String paragraph, List<Term> terms) {
        List<Part> parts = new ArrayList<>();
        int position = 0;
        while (position < paragraph.length()) {
            int start = paragraph.length();
            int end = start;
            Term found = null;
            for (Term term : terms) {
                Matcher match = term.pattern().matcher(paragraph);
                if (match.find(position) && match.start() < start) {
                    start = match.start();
                    end = match.end();
                    found = term;
                }
            }
            if (start > position) {
                parts.add(new Part(paragraph.substring(position, start), null));
            }
            if (found != null) {
                parts.add(new Part(paragraph.substring(start, end), found.id()));
            }
            position = end;
        }
        return parts;
    }
}
