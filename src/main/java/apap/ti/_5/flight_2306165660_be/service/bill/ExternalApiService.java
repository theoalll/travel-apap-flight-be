package apap.ti._5.flight_2306165660_be.service.bill;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import apap.ti._5.flight_2306165660_be.dto.bill.external.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.CustomerCouponDTO;

@Service
public class ExternalApiService {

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

    // ======= GET SALDO CUSTOMER =======
    public Float getCustomerSaldo() {
        // try {
            
        // } catch (Exception e) {
        //     // TODO: handle exception
        // }
        // return null;
        return 100000f;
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

    // ======= FLIGHT SERVICE =======
    public boolean getFlightBooking(String flightBookingId) {
        try {
            String url = flightBeUrl + "/api/bookings/" + flightBookingId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<?>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<?>>() {}
            );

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

    public void callbackFlightPaymentStatus(String flightBookingId, int status) {
        try {
            String url = flightBeUrl + "/api/bookings/" + flightBookingId + "/payment-callback";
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