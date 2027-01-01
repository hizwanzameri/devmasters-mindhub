package com.example.mindhub.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.mindhub.model.AssessmentResult;

@Component
public class DassService {
    public record Question(String scale, String text) {
    }

    // Reads the DASS-21 questions from a file. Replace with the DASS API call later.
    public List<Question> loadQuestions() {
        try (InputStream input = getClass().getResourceAsStream("/dass21.txt")) {
            if (input == null) {
                throw new IllegalStateException("DASS questions are not available.");
            }

            return new String(input.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(line -> line.split("\\|"))
                    .map(parts -> new Question(parts[0], parts[1]))
                    .toList();
        } catch (IOException exception) {
            throw new IllegalStateException("DASS questions are not available.", exception);
        }
    }

    // Finds the next question without an answer, then goes back to the skipped ones
    public int nextQuestion(Map<Integer, Integer> answers, int total, int after) {
        for (int i = 0; i < total; i++) {
            int number = Math.floorMod(after + i, total) + 1;

            if (!answers.containsKey(number)) {
                return number;
            }
        }

        return 1;
    }

    public AssessmentResult createResult(int id, List<Question> questions, Map<Integer, Integer> answers) {
        return new AssessmentResult(id, LocalDate.now(), List.of(
                createScale("Depression", questions, answers, 10, 14, 21, 28),
                createScale("Anxiety", questions, answers, 8, 10, 15, 20),
                createScale("Stress", questions, answers, 15, 19, 26, 34)));
    }

    // The last four numbers are the lowest scores for each level above Normal
    private AssessmentResult.Scale createScale(
            String name,
            List<Question> questions,
            Map<Integer, Integer> answers,
            int mild,
            int moderate,
            int severe,
            int extremelySevere) {

        int score = 0;

        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).scale().equals(name)) {
                score += answers.get(i + 1);
            }
        }

        // DASS-21 scores are doubled to match the full DASS-42 levels
        score *= 2;

        String level;

        if (score >= extremelySevere) {
            level = "Extremely Severe";
        } else if (score >= severe) {
            level = "Severe";
        } else if (score >= moderate) {
            level = "Moderate";
        } else if (score >= mild) {
            level = "Mild";
        } else {
            level = "Normal";
        }

        return new AssessmentResult.Scale(name, score, level);
    }
}
