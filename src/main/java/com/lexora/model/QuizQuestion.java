package com.lexora.model;

import java.util.Map;
import java.util.List;

public record QuizQuestion(int id, String text, Map<String, String> options,
                           String correctOption, String explanation) {
    public static final List<String> OPTION_LETTERS = List.of("A", "B", "C", "D");
}
