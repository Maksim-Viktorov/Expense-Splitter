package group19.getrich.controllers;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import group19.getrich.services.GeminiService;

@RestController
@RequestMapping("/api/gemini")
@CrossOrigin(origins = "http://localhost:5173")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/{shortMessage}")
    public String getGeminiResponse(@PathVariable String shortMessage){
        return geminiService.sendText(shortMessage);
    }

    @PostMapping("/parse-receipt")
    public ResponseEntity<?> parseReceipt(
            @RequestParam("receipt") MultipartFile receipt
    ) throws IOException {
        System.out.println("Received file: " + receipt.getOriginalFilename());

        // Temporary stubbed data so we know the endpoint + frontend work
        var result = geminiService.parseReceipt(receipt);
        return ResponseEntity.ok(result);

    }
}
