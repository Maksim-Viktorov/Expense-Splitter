package group19.getrich.services;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;


@Service
public class GeminiService {
    private final String apiKey;   //gemini api key
    private final RestTemplate restTemplate;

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
