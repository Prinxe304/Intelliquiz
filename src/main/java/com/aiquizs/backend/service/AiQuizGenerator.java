package com.aiquizs.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.aiquizs.backend.dto.AiQuestion;
import com.aiquizs.backend.entity.Difficulty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiQuizGenerator {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public List<AiQuestion> generate(List<String> topics , Difficulty difficulty, int count) throws Exception {
        String topicsText = (topics == null || topics.isEmpty()) ? "Arithmetic" : String.join(", ", topics);

        String prompt = """
                Return ONLY valid JSON. No markdown, no code fences, no extra text.
                Output must start with '[' and end with ']'.
                Generate %d quant math MCQ questions.
                Difficulty: %s
                Topics: %s
                Each item format:
                {"topic":"...","questionText":"...","options":["...","...","...","..."],"correctIndex":0,"explanation":"..."}
                Rules:
                - options length must be 4
                - correctIndex must be 0..3
                - only one correct option
                """.formatted(count, difficulty, topicsText);

        String raw = chatClient.prompt().user(prompt).call().content();
        String json = extractJsonPayload(raw);
        return objectMapper.readValue(json, new TypeReference<List<AiQuestion>>() {});

    }

    private String extractJsonPayload(String raw) throws Exception {
        if (raw == null) throw new RuntimeException("Empty AI response");
        String text = raw.trim();
        if (text.isEmpty()) throw new RuntimeException("Empty AI response");

        text = stripCodeFences(text).trim();

        int arrayStart = text.indexOf('[');
        int arrayEnd = text.lastIndexOf(']');
        if (arrayStart >= 0 && arrayEnd > arrayStart) {
            return text.substring(arrayStart, arrayEnd + 1).trim();
        }

        int objStart = text.indexOf('{');
        int objEnd = text.lastIndexOf('}');
        if (objStart >= 0 && objEnd > objStart) {
            String objJson = text.substring(objStart, objEnd + 1).trim();
            JsonNode node = objectMapper.readTree(objJson);
            JsonNode questions = node.get("questions");
            if (questions != null && questions.isArray()) {
                return questions.toString();
            }
            return objJson;
        }

        throw new RuntimeException("AI response is not valid JSON");
    }

    private String stripCodeFences(String text) {
        String t = text;
        if (t.startsWith("```")) {
            t = t.replaceAll("^```[a-zA-Z]*\\s*", "");
        }
        if (t.endsWith("```")) {
            t = t.replaceAll("\\s*```$", "");
        }
        return t;
    }

}
