package com.example.instructions.controller;

import com.example.instructions.exception.TradeProcessingException;
import com.example.instructions.model.TradeInput;
import com.example.instructions.service.TradeProcessingService;
import com.example.instructions.storage.InMemoryTradeStorage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Trade Instructions", description = "APIs for processing trade instructions")
public class TradeInstructionsController {

    private final TradeProcessingService tradeProcessingService;
    private final InMemoryTradeStorage tradeStorage;

    @PostMapping("/upload")
    @Operation(summary = "Upload trade file", description = "Upload CSV or JSON file containing trade instructions")
    @ApiResponse(responseCode = "200", description = "File processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid file format or content")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) throws TradeProcessingException {


        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "File is empty"));
        }

        List<String> processedIds = tradeProcessingService.processFile(file);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("processed_count", processedIds.size());
        response.put("trade_ids", processedIds);

        return ResponseEntity.ok(response);

    }

    @PostMapping("/submit")
    @Operation(summary = "Submit single trade", description = "Submit a single trade instruction via JSON")
    @ApiResponse(responseCode = "201", description = "Trade processed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid trade data")
    public ResponseEntity<Map<String, Object>> submitTrade(@Valid @RequestBody TradeInput tradeInput) {


        try {
            String tradeId = tradeProcessingService.processTrade(tradeInput, "API_DIRECT");

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("trade_id", tradeId);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (TradeProcessingException e) {
            log.error("Error processing trade", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{tradeId}")
    @Operation(summary = "Get trade by ID", description = "Retrieve a processed trade from in-memory storage")
    public ResponseEntity<?> getTrade(@PathVariable String tradeId) {
        return tradeStorage.retrieve(tradeId)
                .map(trade -> ResponseEntity.ok().body(trade))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "List all trades", description = "Retrieve all trades from in-memory storage")
    public ResponseEntity<Map<String, Object>> listTrades() {
        Map<String, Object> response = new HashMap<>();
        response.put("trades", tradeStorage.getAll());
        response.put("count", tradeStorage.size());

        return ResponseEntity.ok(response);
    }
}