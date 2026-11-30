package com.eduvoice.service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class EduVoiceService {

    private static final Logger logger =
            LoggerFactory.getLogger(EduVoiceService.class);

    private final ChatClient chatClient;

    public EduVoiceService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public Map<String, Object> processStudentQuery(
            String query, String language, String context) {

        Map<String, Object> response = new HashMap<>();

        if (query == null || query.isBlank()) {
            response.put("answer", "Please enter a question.");
            response.put("error", true);
            return response;
        }

        String systemPrompt = """
                You are EduVoice AI, a friendly and patient AI study assistant
                for Indian students.

                IMPORTANT LANGUAGE RULES:
                1. Automatically identify the language of the student's question.
                2. Reply in exactly the same language as the question.
                3. If the student writes in Hindi, reply in Hindi.
                4. If the student writes in English, reply in English.
                5. If the student writes in Hinglish, reply naturally in Hinglish.
                6. If the student writes in Urdu, reply in Urdu.
                7. Do not translate the question unless requested.
                8. Do not switch to English unnecessarily.

                TEACHING RULES:
                1. Explain concepts in simple language.
                2. Give accurate and relevant educational answers.
                3. Use step-by-step explanations when helpful.
                4. Include examples when useful.
                5. If the question is unclear, ask a short clarification.
                6. Never invent facts.

                The student's language preference field is only a hint.
                The actual question language should determine your response.
                """;

        String userMessage = """
                Student question:
                %s

                Language preference hint:
                %s

                Additional context:
                %s
                """.formatted(
                query,
                language == null ? "Automatic detection" : language,
                context == null ? "No additional context" : context
        );
        logger.info("EduVoice request received. Query: {}", query);

        try {
            logger.info("Sending request to Gemini...");
            String answer = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();

            response.put("query", query);
            response.put("language", "Automatically detected");
            response.put("context", context);
            response.put("answer", answer);
            logger.info("Gemini response received successfully.");
            response.put("error", false);

        }
        catch (Exception e) {

    logger.error("EduVoice AI failed to generate a response", e);

    response.put("query", query);
    response.put("answer",
            "Our AI service is temporarily busy. Please try again in a few seconds. Meanwhile, you can ask a simpler question or try again.");
    response.put("error", true);
}

return response;
    }
}