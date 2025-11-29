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
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import apap.ti._5.flight_2306165660_be.dto.bill.external.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.request.UseCouponRequestDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerCouponDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.CustomerResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.OrderedPlanDetailResponseDTO;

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

    @Value("${flight-be.app.coupon-api-key}")
    private String couponApiKey;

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

            headers.set("API-KEY", couponApiKey);
        }

        return headers;
    }

    // ======= GET PROMO FROM COUPONS =======
    public CouponDTO getPromoFromCoupons(String couponCode) {
        try {
            UseCouponRequestDTO useCouponRequestDTO = new UseCouponRequestDTO(couponCode);

            HttpHeaders headers = createHeaders();
            headers.set("Content-Type", "application/json");
            HttpEntity<UseCouponRequestDTO> requestEntity = new HttpEntity<>(useCouponRequestDTO, headers);

            String url = vehicleBeUrl + "/api/loyalty/coupons/use";

            ResponseEntity<BaseResponseDTO<CustomerCouponDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                new ParameterizedTypeReference<BaseResponseDTO<CustomerCouponDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                System.out.println("BERHASIL MENDAPATKAN COUPON");
                System.out.println(response.getBody().getData().getCoupon());
                return response.getBody().getData().getCoupon();
            }

            System.err.println("Coupon response body is null for couponCode: " + couponCode);
            return CouponDTO.builder().message("Coupon response body is null for couponCode: " + couponCode).build();
        } catch (Exception e) {
            System.err.println("Error fetching coupon from vehicle BE for code " + couponCode + ": " + e.getMessage());
            return CouponDTO.builder().message(e.getMessage()).build();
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

            HttpHeaders headers = createHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.set("Content-Type", "application/json");
            
            Long payload = 0-dBalance;
            HttpEntity<Long> entity = new HttpEntity<>(payload, headers);

            RestTemplate restTemplate = new RestTemplate();
            restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

            ResponseEntity<BaseResponseDTO<CustomerResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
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

    // CEK ORDERED PLAN STATUS
    public OrderedPlanDetailResponseDTO getOrderedPlanDetail(String orderedPlanId) {
        try {
            String url = insuranceBeUrl + "/api/ordered-plans/" + orderedPlanId;
            HttpEntity<OrderedPlanDetailResponseDTO> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<OrderedPlanDetailResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<OrderedPlanDetailResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            System.err.println("Ordered plan detail response body is null for id: " + orderedPlanId);
            return OrderedPlanDetailResponseDTO.builder().message("Ordered plan detail response body is null for id: " + orderedPlanId).build();
        } catch (Exception e) {
            System.err.println("Error fetching ordered plan detail from insurance BE for id " + orderedPlanId + ": " + e.getMessage());
            return OrderedPlanDetailResponseDTO.builder().message("Error fetching ordered plan detail from insurance BE for id " + orderedPlanId + ": " + e.getMessage()).build();
        }
    }
    
    public String callbackPaymentStatus(String serviceName, String serviceReferenceId) {
        try {
            String url = "";

            switch (serviceName) {
                case "Flight":
                    url = flightBeUrl + "/api/bookings/" + serviceReferenceId + "/payment-callback";
                    break;
                case "Accommodation":
                    url = accommodationBeUrl + "/api/accommodations/bookings/" + serviceReferenceId + "/payment-callback";
                    break;
                case "Insurance":
                    url = insuranceBeUrl + "/api/policies/" + serviceReferenceId + "/payment-callback";
                    break;
                case "VehicleRental":
                    url = vehicleBeUrl + "/api/vehicles/rentals/" + serviceReferenceId + "/payment-callback";
                    break;
                case "TourPackage":
                    url = tourBeUrl + "/api/tours/bookings/" + serviceReferenceId + "/payment-callback";
                    break;
                default:
                    break;
            }

            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<?>> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<?>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Successfully sent payment status callback to service BE for reference id " + serviceReferenceId);
                return "success";
            } else {
                String error = "Failed to send payment status callback to service BE for reference id " + serviceReferenceId + ". Status code: " + response.getStatusCode();
                System.err.println(error);
                return error;
            }
        } catch (Exception e) {
            String error = "Error sending payment status callback to service BE for reference id " + serviceReferenceId + ": " + e.getMessage();
            System.err.println(error);
            return error;
        }
    }
}