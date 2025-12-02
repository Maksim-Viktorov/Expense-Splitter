// package group19.getrich.services;

// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;

// import static org.junit.jupiter.api.Assertions.*;

// /**
//  * Unit tests for ExchangeRateService.
//  * Note: These tests focus on input validation. API-dependent tests are marked separately.
//  */       

// //This Test cost keys, only run when necessary!!!!!!!!
// public class ExchangeRateServiceTest {

//     private final ExchangeRateService service = new ExchangeRateService();

//     // ==================== Currency Validation Tests ====================

//     @Test
//     @DisplayName("Should reject invalid source currency code")
//     void testInvalidFromCurrency() {
//         IllegalArgumentException exception = assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("INVALID", "USD")
//         );
//         assertTrue(exception.getMessage().contains("Invalid currency code"));
//         assertTrue(exception.getMessage().contains("INVALID"));
//     }

//     @Test
//     @DisplayName("Should reject invalid target currency code")
//     void testInvalidToCurrency() {
//         IllegalArgumentException exception = assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("USD", "XYZ")
//         );
//         assertTrue(exception.getMessage().contains("Invalid currency code"));
//         assertTrue(exception.getMessage().contains("XYZ"));
//     }

//     @Test
//     @DisplayName("Should reject empty currency code")
//     void testEmptyCurrencyCode() {
//         assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("", "USD")
//         );
//     }

//     @Test
//     @DisplayName("Should reject lowercase currency code")
//     void testLowercaseCurrencyCode() {
//         // ISO 4217 codes are uppercase, lowercase should be rejected
//         assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("usd", "EUR")
//         );
//     }

//     @Test
//     @DisplayName("Should reject mixed case currency code")
//     void testMixedCaseCurrencyCode() {
//         assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("Usd", "EUR")
//         );
//     }

//     @Test
//     @DisplayName("Should reject numeric currency code")
//     void testNumericCurrencyCode() {
//         assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("123", "USD")
//         );
//     }

//     @Test
//     @DisplayName("Should reject currency code with special characters")
//     void testSpecialCharactersCurrencyCode() {
//         assertThrows(
//             IllegalArgumentException.class,
//             () -> service.getExchangeRate("US$", "EUR")
//         );
//     }

//     @Test
//     @DisplayName("Should reject null currency code")
//     void testNullCurrencyCode() {
//         assertThrows(
//             Exception.class,
//             () -> service.getExchangeRate(null, "USD")
//         );
//     }

//     // ==================== Valid Currency Code Tests ====================
//     // These tests verify that valid codes pass validation (may fail on API call in offline environment)

//     @Test
//     @DisplayName("Should accept valid USD currency code")
//     void testValidUSDCode() {
//         // This may throw RuntimeException if API is unavailable, but should not throw IllegalArgumentException
//         try {
//             service.getExchangeRate("USD", "EUR");
//         } catch (IllegalArgumentException e) {
//             fail("USD should be a valid currency code");
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable - validation passed
//             assertTrue(e.getMessage().contains("Error fetching") || e.getMessage().contains("API"));
//         }
//     }

//     @Test
//     @DisplayName("Should accept valid EUR currency code")
//     void testValidEURCode() {
//         try {
//             service.getExchangeRate("EUR", "USD");
//         } catch (IllegalArgumentException e) {
//             fail("EUR should be a valid currency code");
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable
//         }
//     }

//     @Test
//     @DisplayName("Should accept valid CNY currency code")
//     void testValidCNYCode() {
//         try {
//             service.getExchangeRate("CNY", "USD");
//         } catch (IllegalArgumentException e) {
//             fail("CNY should be a valid currency code");
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable
//         }
//     }

//     @Test
//     @DisplayName("Should accept valid JPY currency code")
//     void testValidJPYCode() {
//         try {
//             service.getExchangeRate("JPY", "USD");
//         } catch (IllegalArgumentException e) {
//             fail("JPY should be a valid currency code");
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable
//         }
//     }

//     @Test
//     @DisplayName("Should accept valid GBP currency code")
//     void testValidGBPCode() {
//         try {
//             service.getExchangeRate("GBP", "EUR");
//         } catch (IllegalArgumentException e) {
//             fail("GBP should be a valid currency code");
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable
//         }
//     }

//     // ==================== Same Currency Tests ====================

//     @Test
//     @DisplayName("Should handle same source and target currency")
//     void testSameCurrency() {
//         try {
//             Double rate = service.getExchangeRate("USD", "USD");
//             // If API works, rate should be 1.0
//             if (rate != null) {
//                 assertEquals(1.0, rate, 0.001, "Same currency exchange rate should be 1.0");
//             }
//         } catch (RuntimeException e) {
//             // Expected if API is unavailable
//         }
//     }
// }
