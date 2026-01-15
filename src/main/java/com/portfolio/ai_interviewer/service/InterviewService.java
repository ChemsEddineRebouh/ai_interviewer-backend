package com.portfolio.ai_interviewer.service;

import com.portfolio.ai_interviewer.model.Interview;
import com.portfolio.ai_interviewer.service.strategy.InterviewGenerationStrategy;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private final Map<String, InterviewGenerationStrategy> strategyMap;

    public InterviewService(List<InterviewGenerationStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        s -> s.getClass().getSimpleName(),
                        Function.identity()
                ));
    }

    public String startInterview(Interview interview) {
        InterviewGenerationStrategy strategy = strategyMap.values().stream()
                .filter(s -> s.supports(interview.getType().name()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No strategy found for type: " + interview.getType()));

        return strategy.generateFirstQuestion(interview);
    }
}