package com.example.aievaluation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Plain unit tests for the deterministic part of the evaluator. No Spring context, database or AI call is needed. */
class EvaluationServiceTest {

    @Test
    void allKeywordsPresentScoresHundred() {
        assertEquals(100, EvaluationService.keywordScore("Paris is the capital of France.", "Paris"));
    }

    @Test
    void halfOfTheKeywordsScoresFifty() {
        assertEquals(50, EvaluationService.keywordScore("You can use Maven.", "Maven,Gradle"));
    }

    @Test
    void matchingIsCaseInsensitive() {
        assertEquals(100, EvaluationService.keywordScore("ORDER IS SHIPPED", "shipped"));
    }

    @Test
    void missingKeywordsScoreZero() {
        assertEquals(0, EvaluationService.keywordScore("I do not know.", "Maven,Gradle"));
    }

    @Test
    void blankKeywordsAreIgnored() {
        assertEquals(100, EvaluationService.keywordScore("anything", ""));
        assertEquals(100, EvaluationService.keywordScore("anything", null));
    }
}
