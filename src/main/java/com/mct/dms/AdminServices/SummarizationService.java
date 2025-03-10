package com.mct.dms.AdminServices;

import java.util.Arrays;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SummarizationService {

    @Value("${summarization.max-summary-length}")
    private int maxSummaryLength;

    private static final Logger log = LoggerFactory.getLogger(SummarizationService.class);

    // This is a set of common stop words to ignore
    private final Set<String> stopWords = new HashSet<>(Arrays.asList(
            "the", "is", "in", "at", "of", "on", "and", "a", "to"
    ));

    // Define a maximum character limit for the summary (adjust this value as needed)
    private static final int MAX_SUMMARY_LENGTH = 400;

    public String summarize(String text) {
        if (text == null || text.isEmpty()) {
            return "No text available to summarize.";
        }
        // Split the text into sentences using full stop as delimiter
        String[] sentences = text.split("\\. ");

        // Create a priority queue to rank sentences based on their scores
        PriorityQueue<String> rankedSentences = new PriorityQueue<>((a, b)
                -> Integer.compare(calculateSentenceScore(b), calculateSentenceScore(a))
        );

        // Add sentences to the priority queue
        rankedSentences.addAll(Arrays.asList(sentences));

        // Limit the summary length by choosing top sentences and staying within character limit
        StringBuilder summary = new StringBuilder();
        int summaryLength = 0;

        // While the summary length is less than the maximum length, add top sentences
        while (!rankedSentences.isEmpty() && summaryLength < maxSummaryLength) {
            String sentence = rankedSentences.poll() + ". ";
            // Ensure adding this sentence doesn't exceed the max character limit
            if (summaryLength + sentence.length() <= maxSummaryLength) {
                summary.append(sentence);
                summaryLength += sentence.length();
            }
        }

        return summary.toString().trim();  // Return as a single paragraph
    }

    /**
     * Calculate a simple score for a sentence based on word frequency
     * (excluding stop words).
     */
    private int calculateSentenceScore(String sentence) {
        String[] words = sentence.toLowerCase().split("\\s+");
        int score = 0;
        for (String word : words) {
            if (!stopWords.contains(word)) {
                score++;  // Increment score for meaningful words
            }
        }
        return score;
    }
}
