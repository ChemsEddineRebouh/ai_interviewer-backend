package com.portfolio.ai_interviewer.service;

import com.portfolio.ai_interviewer.dto.OllamaRequest;
import com.portfolio.ai_interviewer.dto.OllamaResponse;
import com.portfolio.ai_interviewer.model.Interview;
import com.portfolio.ai_interviewer.repository.InterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class InterviewService {

    private final RestClient restClient;
    private final InterviewRepository interviewRepository;

    public InterviewService(InterviewRepository interviewRepository) {
        this.interviewRepository = interviewRepository;
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:11434/api")
                .build();
    }

    public String startInterview(Interview interview) {
        String topic = getTopicBasedOnType(interview.getType().name());

        String prompt = "You are a technical interviewer for a Java Developer role. " +
                "Generate a challenging FIRST multiple-choice question strictly about " + topic + ". " +
                "List options as A) B) C) D). " +
                "Do NOT include the answer yet.";

        return callOllama(prompt);
    }

    public String chat(Long interviewId, String userMessage, String context) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new RuntimeException("Interview not found"));

        String topic = getTopicBasedOnType(interview.getType().name());

        if (context == null || context.isEmpty()) {
            context = "Unknown previous question.";
        }

        String prompt = String.format("""
            You are a tough technical interviewer.
            
            ### PREVIOUS QUESTION:
            "%s"
            
            ### CANDIDATE'S ANSWER:
            "%s"
            
            ### INSTRUCTIONS:
            1. Evaluate the answer based on the previous question.
            2. Start response with **"Correct!"** or **"Incorrect."**.
            3. Explain briefly why.
            4. Ask a NEW multiple-choice question strictly about **%s**.
            5. Ensure the question tests deep understanding, not just syntax.
            6. List options as A) B) C) D).
            """, context, userMessage, topic);

        return callOllama(prompt);
    }

    private String getTopicBasedOnType(String type) {
        if ("BEHAVIORAL".equalsIgnoreCase(type)) {
            return "soft skills, conflict resolution, situational judgment, or teamwork";
        } else {
            return "Java Collections (List, Set, Map performance), GoF Design Patterns (Singleton, Factory, Observer, Strategy), Data Structures (Trees, Graphs, Stacks), or Big O Notation";
        }
    }

    private String callOllama(String prompt) {
        try {
            OllamaRequest request = new OllamaRequest("llama3", prompt);
            OllamaResponse response = restClient.post()
                    .uri("/generate")
                    .body(request)
                    .retrieve()
                    .body(OllamaResponse.class);

            return response != null ? response.getResponse() : "Error generating response";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error connecting to Ollama: " + e.getMessage();
        }
    }
}