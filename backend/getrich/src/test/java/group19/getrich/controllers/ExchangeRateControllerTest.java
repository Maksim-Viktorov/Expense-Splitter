// package group19.getrich.controllers;

// import group19.getrich.services.ExchangeRateService;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.test.web.servlet.MockMvc;

// import static org.mockito.Mockito.when;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// //Cost Tokens, only run when necessary!!!!!!!!

// @WebMvcTest(ExchangeRateController.class)
// public class ExchangeRateControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private ExchangeRateService exchangeRateService;

//     @Test
//     @DisplayName("Should return exchange rate for valid currencies")
//     void testGetExchangeRateSuccess() throws Exception {
//         when(exchangeRateService.getExchangeRate("USD", "EUR")).thenReturn(0.85);

//         mockMvc.perform(get("/api/exchange-rate/USD/EUR"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().string("0.85"));
//     }

//     @Test
//     @DisplayName("Should return 1.0 for same currency")
//     void testGetExchangeRateSameCurrency() throws Exception {
//         when(exchangeRateService.getExchangeRate("USD", "USD")).thenReturn(1.0);

//         mockMvc.perform(get("/api/exchange-rate/USD/USD"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().string("1.0"));
//     }

//     @Test
//     @DisplayName("Should return 400 for invalid source currency")
//     void testGetExchangeRateInvalidFromCurrency() throws Exception {
//         when(exchangeRateService.getExchangeRate("INVALID", "EUR"))
//                 .thenThrow(new IllegalArgumentException("Invalid currency code: INVALID"));

//         mockMvc.perform(get("/api/exchange-rate/INVALID/EUR"))
//                 .andExpect(status().isBadRequest())
//                 .andExpect(jsonPath("$.error").value("Invalid currency code: INVALID"));
//     }

//     @Test
//     @DisplayName("Should return 400 for invalid target currency")
//     void testGetExchangeRateInvalidToCurrency() throws Exception {
//         when(exchangeRateService.getExchangeRate("USD", "XYZ"))
//                 .thenThrow(new IllegalArgumentException("Invalid currency code: XYZ"));

//         mockMvc.perform(get("/api/exchange-rate/USD/XYZ"))
//                 .andExpect(status().isBadRequest())
//                 .andExpect(jsonPath("$.error").value("Invalid currency code: XYZ"));
//     }

//     @Test
//     @DisplayName("Should return 500 for service exception")
//     void testGetExchangeRateServiceError() throws Exception {
//         when(exchangeRateService.getExchangeRate("USD", "EUR"))
//                 .thenThrow(new RuntimeException("API error"));

//         mockMvc.perform(get("/api/exchange-rate/USD/EUR"))
//                 .andExpect(status().isInternalServerError());
//     }

//     @Test
//     @DisplayName("Should handle various currency pairs")
//     void testGetExchangeRateVariousPairs() throws Exception {
//         when(exchangeRateService.getExchangeRate("EUR", "GBP")).thenReturn(0.86);

//         mockMvc.perform(get("/api/exchange-rate/EUR/GBP"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().string("0.86"));
//     }

//     @Test
//     @DisplayName("Should handle JPY conversion")
//     void testGetExchangeRateJPY() throws Exception {
//         when(exchangeRateService.getExchangeRate("USD", "JPY")).thenReturn(149.50);

//         mockMvc.perform(get("/api/exchange-rate/USD/JPY"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().string("149.5"));
//     }
// }
