package apap.ti._5.flight_2306165660_be.service.bill;

import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import apap.ti._5.flight_2306165660_be.dto.bill.external.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.request.DeductSaldoDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerCouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerResponseDTO;

@Service
public class ExternalApiService_Bill {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.flight-service-url}")
    private String flightBeUrl;

    @Value("${external.accommodation-service-url}")
    private String accommodationBeUrl;

    @Value("${external.insurance-service-url}")
    private String insuranceBeUrl;

    @Value("${external.vehicle-service-url}")
    private String vehicleBeUrl;

    @Value("${external.tour-service-url}")
    private String tourBeUrl;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        // Get token from current HTTP request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            }
        }

        return headers;
    }

    // ======= GET PROMO FROM COUPONS =======
    public int getPromoFromCoupons(String couponCode) {
        try {
            String url = vehicleBeUrl + "/api/loyalty/coupons/use";
            HttpEntity<CustomerCouponDTO> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<CustomerCouponDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<CustomerCouponDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData().getCoupon().getPercentOff();
            }

            System.err.println("Coupon response body is null for couponCode: " + couponCode);
            return -1;
        } catch (Exception e) {
            System.err.println("Error fetching coupon from vehicle BE for code " + couponCode + ": " + e.getMessage());
            return -1;
        }
    }

    // ======== GET SALDO ==========
    public Long getCustomerSaldo(UUID id) {
        try {
            String url = tourBeUrl + "/api/profile/customers/" + id;
            HttpEntity<CustomerResponseDTO> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<CustomerResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<CustomerResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData().getBalance();
            }

            System.err.println("Customer saldo response body is null for id: " + id);
            return Long.valueOf(-1);
        } catch (Exception e) {
            System.err.println("Error fetching customer saldo from tour BE for id " + id + ": " + e.getMessage());
            return Long.valueOf(-1);
        }
    }

    public Long deductCustomerSaldo(UUID id, Long dBalance) {
        try {
            String url = tourBeUrl + "/api/profile/customers/" + id + "/balance";

            DeductSaldoDTO dto = DeductSaldoDTO.builder()
                .dBalance(0-dBalance)
                .build();

            HttpHeaders headers = createHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<DeductSaldoDTO> entity = new HttpEntity<>(dto, headers);

            ResponseEntity<BaseResponseDTO<CustomerResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<CustomerResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData().getBalance();
            }

            System.err.println("Customer saldo response body is null for id: " + id);
            return Long.valueOf(-1);
        } catch (Exception e) {
            System.err.println("Error fetching customer saldo from tour BE for id " + id + ": " + e.getMessage());
            return Long.valueOf(-1);
        }
    }

    // ======= FLIGHT SERVICE =======
    public boolean getFlightBooking(String flightBookingId) {
        try {
            String url = flightBeUrl + "/api/bookings/" + flightBookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            System.out.println("=====================");
            System.out.println("URL: " + url);
            System.out.println("Request Headers: " + entity.getHeaders());
            System.out.println("=====================");

            ResponseEntity<BaseResponseDTO<?>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<?>>() {}
            );

            System.out.println("Response from flight BE: " + response);

            if (response.getBody() != null && response.getBody().getData() != null) {
                return true;
            }

            System.err.println("Flight booking response body is null for userId: " + flightBookingId);
            return false;
        } catch (Exception e) {
            System.err.println("Error fetching flight booking from BE for id " + flightBookingId + ": " + e.getMessage());
            return false;
        }
    }

    public void callbackPaymentStatus(String serviceName, String flightBookingId) {
        try {
            String url = "";

            switch (serviceName) {
                case "Flight":
                    url = flightBeUrl + "/api/bookings/" + flightBookingId + "/payment-callback";
                    break;
                case "Accommodation":
                    url = accommodationBeUrl + "/api/accommodations/bookings/" + flightBookingId + "/payment-callback";
                    break;
                case "Insurance":
                    url = insuranceBeUrl + "/api/insurances/bookings/" + flightBookingId + "/payment-callback";
                    break;
                case "VehicleRental":
                    url = vehicleBeUrl + "/api/vehicles/rentals/" + flightBookingId + "/payment-callback";
                    break;
                case "TourPackage":
                    url = tourBeUrl + "/api/tours/bookings/" + flightBookingId + "/payment-callback";
                    break;
                default:
                    break;
            }

            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Void.class
            );
        } catch (Exception e) {
            System.err.println("Error sending payment status callback to flight BE for booking id " + flightBookingId + ": " + e.getMessage());
        }
    }
}