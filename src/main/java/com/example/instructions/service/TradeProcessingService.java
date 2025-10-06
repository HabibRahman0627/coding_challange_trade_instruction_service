package com.example.instructions.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.example.instructions.exception.TradeProcessingException;
import com.example.instructions.kafka.TradeKafkaPublisher;
import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.model.TradeInput;
import com.example.instructions.storage.InMemoryTradeStorage;
import com.example.instructions.validator.TradeValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class TradeProcessingService {

    private final com.example.instructions.service.TransformationService transformationService;
    private final TradeValidator tradeValidator;
    private final TradeKafkaPublisher kafkaPublisher;
    private final InMemoryTradeStorage tradeStorage;
    private final ObjectMapper objectMapper;

    public List<String> processFile(MultipartFile file) throws TradeProcessingException {
        log.info("Processing file: {} (size: {} bytes)", file.getOriginalFilename(), file.getSize());

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new TradeProcessingException("File name is null");
        }

        try {
            List<TradeInput> trades;

            if (filename.endsWith(".csv")) {
                trades = parseCsv(file);
            } else if (filename.endsWith(".json")) {
                trades = parseJson(file);
            } else {
                throw new TradeProcessingException("Unsupported file format. Only CSV and JSON are supported.");
            }

            return processTradesAsync(trades, "FILE_UPLOAD:" + filename);

        } catch (IOException | CsvException e) {
            log.error("Error processing file: {}", filename, e);
            throw new TradeProcessingException("Failed to process file: " + e.getMessage(), e);
        }
    }

    public String processTrade(TradeInput tradeInput, String source) throws TradeProcessingException {
        log.info("Processing single trade: {} from source: {}", tradeInput.getTradeId(), source);

        // Validate input
        tradeValidator.validate(tradeInput);
        CanonicalTrade canonical = transformationService.toCanonical(tradeInput, source);
        tradeStorage.store(canonical);
        PlatformTrade platformTrade = transformationService.toPlatformFormat(canonical);

        // Publish to Kafka
        kafkaPublisher.publishTrade(platformTrade);

        log.info("Successfully processed trade: {}", tradeInput.getTradeId());
        return canonical.getTradeId();
    }


     //Process multiple trades asynchronously

    private List<String> processTradesAsync(List<TradeInput> trades, String source) {
        List<String> processedIds = new ArrayList<>();
        List<CompletableFuture<String>> futures = new ArrayList<>();

        for (TradeInput trade : trades) {
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return processTrade(trade, source);
                } catch (Exception e) {
                    log.error("Failed to process trade: {}", trade.getTradeId(), e);
                    return null;
                }
            });
            futures.add(future);
        }

        // Wait for all to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Collect results
        futures.forEach(future -> {
            try {
                String id = future.get();
                if (id != null) {
                    processedIds.add(id);
                }
            } catch (Exception e) {
                log.error("Error retrieving result", e);
            }
        });

        log.info("Processed {} out of {} trades successfully", processedIds.size(), trades.size());
        return processedIds;
    }

    //Parse CSV file
    private List<TradeInput> parseCsv(MultipartFile file) throws IOException, CsvException {
        List<TradeInput> trades = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVReader csvReader = new CSVReader(reader)) {

            List<String[]> records = csvReader.readAll();

            if (records.isEmpty()) {
                throw new IOException("CSV file is empty");
            }

            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);

                if (record.length < 7) {
                    log.warn("Skipping invalid CSV row: {}", (Object) record);
                    continue;
                }

                TradeInput trade = TradeInput.builder()
                        .tradeId(record[0])
                        .accountNumber(record[1])
                        .securityId(record[2])
                        .tradeType(record[3])
                        .quantity(Integer.parseInt(record[4]))
                        .price(new BigDecimal(record[5]))
                        .tradeDate(record[6])
                        .settlementDate(record.length > 7 ? record[7] : null)
                        .broker(record.length > 8 ? record[8] : null)
                        .counterparty(record.length > 9 ? record[9] : null)
                        .build();

                trades.add(trade);
            }
        }

        log.info("Parsed {} trades from CSV", trades.size());
        return trades;
    }

    // Parse JSON file
    private List<TradeInput> parseJson(MultipartFile file) throws IOException {
        TradeInput[] tradesArray = objectMapper.readValue(file.getInputStream(), TradeInput[].class);
        log.info("Parsed {} trades from JSON", tradesArray.length);
        return List.of(tradesArray);
    }
}