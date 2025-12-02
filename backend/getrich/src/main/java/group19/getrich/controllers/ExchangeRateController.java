package group19.getrich.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import group19.getrich.services.ExchangeRateService;

@RestController
@RequestMapping("/api/exchange-rate")
public class ExchangeRateController {
    private final ExchangeRateService exchangeRateService;

    public ExchangeRateController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }
    
    @GetMapping("/{from}/{to}")
    public ResponseEntity<?> getExchangeRate(@PathVariable String from, @PathVariable String to)
    {
        try{
        Double rate = exchangeRateService.getExchangeRate(from, to);
        return ResponseEntity.ok(rate);
        }catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));  //if u get 400, the currency code is invalid
        }catch(Exception e){
            return ResponseEntity.status(500).body(null);
        }
    }
}
