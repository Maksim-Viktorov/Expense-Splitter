package group19.getrich.Services;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ExchangeRateService {
    
    private final String apiKey ;   //free api key
    private final RestTemplate restTemplate;
    private static final Set<String> ISO4217_CURRENCIES = Set.of(   //set of valid currency codes
    "AED","AFN","ALL","AMD","ANG","AOA","ARS","AUD","AWG","AZN",
    "BAM","BBD","BDT","BGN","BHD","BIF","BMD","BND","BOB","BRL",
    "BSD","BTN","BWP","BYN","BZD","CAD","CDF","CHF","CLP","CNY",
    "COP","CRC","CUC","CUP","CVE","CZK","DJF","DKK","DOP","DZD",
    "EGP","ERN","ETB","EUR","FJD","FKP","FOK","GBP","GEL","GGP",
    "GHS","GIP","GMD","GNF","GTQ","GYD","HKD","HNL","HRK","HTG",
    "HUF","IDR","ILS","IMP","INR","IQD","IRR","ISK","JEP","JMD",
    "JOD","JPY","KES","KGS","KHR","KID","KMF","KRW","KWD","KYD",
    "KZT","LAK","LBP","LKR","LRD","LSL","LYD","MAD","MDL","MGA",
    "MKD","MMK","MNT","MOP","MRU","MUR","MVR","MWK","MXN","MYR",
    "MZN","NAD","NGN","NIO","NOK","NPR","NZD","OMR","PAB","PEN",
    "PGK","PHP","PKR","PLN","PYG","QAR","RON","RSD","RUB","RWF",
    "SAR","SBD","SCR","SDG","SEK","SGD","SHP","SLE","SLL","SOS",
    "SRD","SSP","STN","SYP","SZL","THB","TJS","TMT","TND","TOP",
    "TRY","TTD","TVD","TWD","TZS","UAH","UGX","USD","UYU","UZS",
    "VES","VND","VUV","WST","XAF","XCD","XDR","XOF","XPF","YER",
    "ZAR","ZMW","ZWL"
);

    ExchangeRateService() {
        this.apiKey = "f010742d6250d79e14e2132b";
        this.restTemplate = new RestTemplate();
    }

    public Double getExchangeRate(String fromCurrency, String toCurrency)   //"USD,EUR,CNY...."
    {
        String url = String.format("https://v6.exchangerate-api.com/v6/%s/pair/%s/%s",apiKey,fromCurrency,toCurrency);
        
        if(!ISO4217_CURRENCIES.contains(fromCurrency)){
            throw new IllegalArgumentException("Invalid currency code: "+fromCurrency);
        }
        if(!ISO4217_CURRENCIES.contains(toCurrency)){
            throw new IllegalArgumentException("Invalid currency code: "+toCurrency);
        }
        try{
            ExchangeRateResponse response = restTemplate.getForObject(url, ExchangeRateResponse.class);
    
            if(response!=null && response.getResult().equals("success")){
                return response.getConversion_rate();
            }else{
                throw new RuntimeException("API returned error :failed to fetch exchange rate");
            } 
        }catch(Exception e){
            throw new RuntimeException("Error fetching exchange rate: " + e.getMessage());
        }
    }

    public static class ExchangeRateResponse {     //parsing the json response
    private String result;
    private String documentation;
    private String terms_of_use;
    private long time_last_update_unix;
    private String time_last_update_utc;
    private long time_next_update_unix;
    private String time_next_update_utc;
    private String base_code;
    private String target_code;
    private Double conversion_rate;

    // Getters and Setters
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getDocumentation() { return documentation; }
    public void setDocumentation(String documentation) { this.documentation = documentation; }

    public String getTerms_of_use() { return terms_of_use; }
    public void setTerms_of_use(String terms_of_use) { this.terms_of_use = terms_of_use; }

    public long getTime_last_update_unix() { return time_last_update_unix; }
    public void setTime_last_update_unix(long time_last_update_unix) { this.time_last_update_unix = time_last_update_unix; }

    public String getTime_last_update_utc() { return time_last_update_utc; }
    public void setTime_last_update_utc(String time_last_update_utc) { this.time_last_update_utc = time_last_update_utc; }

    public long getTime_next_update_unix() { return time_next_update_unix; }
    public void setTime_next_update_unix(long time_next_update_unix) { this.time_next_update_unix = time_next_update_unix; }

    public String getTime_next_update_utc() { return time_next_update_utc; }
    public void setTime_next_update_utc(String time_next_update_utc) { this.time_next_update_utc = time_next_update_utc; }

    public String getBase_code() { return base_code; }
    public void setBase_code(String base_code) { this.base_code = base_code; }

    public String getTarget_code() { return target_code; }
    public void setTarget_code(String target_code) { this.target_code = target_code; }

    public Double getConversion_rate() { return conversion_rate; }
    public void setConversion_rate(Double conversion_rate) { this.conversion_rate = conversion_rate; }
}
}
