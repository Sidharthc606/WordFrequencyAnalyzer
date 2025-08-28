package com.example;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class WordFrequencyAnalyzer {
    public static void main(String[] args) {
        try {
            InputStream inputStream = WordFrequencyAnalyzer.class
                    .getClassLoader()
                    .getResourceAsStream("input.txt");

            if (inputStream == null) {
                System.err.println("Error: input.txt not found in resources/");
                return;
            }

            String text = new String(inputStream.readAllBytes());

            String[] words = text.toLowerCase()
                    .replaceAll("[^a-z0-9\\s]", " ")
                    .split("\\s+");

            Map<String, Long> wordCount = Arrays.stream(words)
                    .filter(w -> !w.isBlank())
                    .collect(Collectors.groupingBy(w -> w, Collectors.counting()));

            List<Map.Entry<String, Long>> sortedWords = wordCount.entrySet()
                    .stream()
                    .sorted((a, b) -> {
                        int freqCompare = Long.compare(b.getValue(), a.getValue());
                        return (freqCompare == 0) ? a.getKey().compareTo(b.getKey()) : freqCompare;
                    })
                    .toList();

            Path outputDir = Paths.get("target/output");
            Files.createDirectories(outputDir);

            Path outputFile = outputDir.resolve("output.txt");
            try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
                for (Map.Entry<String, Long> entry : sortedWords) {
                    writer.write(entry.getKey() + " : " + entry.getValue());
                    writer.newLine();
                }
            }

            System.out.println("Word frequency analysis complete. Check target/output/output.txt");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}