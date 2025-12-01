package group19.getrich.services;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import group19.getrich.models.ReceiptParseResult;


@Service
public class GeminiService {
    private final String apiKey;   //gemini api key
    private final RestTemplate restTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    GeminiService() {
        this.apiKey = System.getenv("GEMINI_API_KEY");   //environment variable
        this.restTemplate = new RestTemplate();
    }
    
    public String sendText(String message){

        Map<String,String> text = Map.of("text",message);
        Map<String,Object> part = Map.of("parts",text);
        Map<String,Object> requestBody = Map.of("contents", part);  //build request body

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";   
        
        HttpHeaders myHeader = new HttpHeaders();
        myHeader.set("x-goog-api-key", apiKey);
        myHeader.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String,Object>> request = new HttpEntity<>(requestBody, myHeader);   //send request
        
        try{
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            if(response.getStatusCode() == HttpStatus.OK){
                return response.getBody();
            }else{
                throw new RuntimeException("API returned error :failed to fetch response from gemini");
            }
        }catch(Exception e){
            throw new RuntimeException("Error fetching response from gemini: " + e.getMessage());
        }

    }

    public ReceiptParseResult parseReceipt(MultipartFile receipt) throws IOException{
        String prompt = """
                You are a structured data extractor for receipts.
        I will give you an image of a receipt.
        Return ONLY one JSON object with the following fields:

        {
          "expense_name": string or null,
          "total": number or null,
          "currency": string or null,
          "line_items": [
            {
              "name": string,
              "unit_price": number or null,
              "line_total": number or null
            }
          ]
        }

        Rules:
        - DO NOT use backticks (`` ` ``), code blocks, markdown, or explanations.
        - DO NOT wrap the JSON in ```json or any other code fences.
        - Output MUST begin with { and end with }.
        - If a field is missing or unclear, set it to null.
        - Use plain numbers for money.
        - total must be the final amount paid.
        - Return ONLY the JSON object. No explanation.
        - If the quantity is more than 1, expand it into multiple separate items
                """;

        byte[] bytes = receipt.getBytes();
        
        String base64 = Base64.getEncoder().encodeToString(bytes);
        Map<String, Object> inlineData = Map.of(
            "mime_type", receipt.getContentType(),
            "data", base64
        );

        Map<String, Object> text = Map.of("text", prompt);
        Map<String, Object> image = Map.of("inline_data", inlineData);
        Map<String, Object> content = Map.of("parts", List.of(text, image));
        Map<String, Object> requestBody = Map.of("contents", List.of(content));

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-goog-api-key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if(!response.getStatusCode().is2xxSuccessful()){
                throw new RuntimeException("API error: " + response.getStatusCode());
            }
            String body = response.getBody();

            JsonNode origin = objectMapper.readTree(body);
            JsonNode texts = origin
                .path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text");
            
            String modelJSON = texts.asText();

            return objectMapper.readValue(modelJSON, ReceiptParseResult.class);
        } catch (Exception e) {
            throw new RuntimeException("Error calling API" + e.getMessage(), e);
        }
    }
//     curl "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent" \
//   -H "x-goog-api-key: $GEMINI_API_KEY" \
//   -H 'Content-Type: application/json' \
//   -X POST \
//   -d '{
//     "contents": [
//       {
//         "parts": [
//           {
//             "text": "Explain how AI works in a few words"
//           }
//         ]
//       }
//     ]
//   }'     this is the example request provided by google gemini api doc, used to build the request in java
}
