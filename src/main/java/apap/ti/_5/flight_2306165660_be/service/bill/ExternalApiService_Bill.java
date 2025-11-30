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
import apap.ti._5.flight_2306165660_be.dto.bill.external.response.PolicyResponseDTO;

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
    
    /**
     * Fetches a coupon from the vehicle BE by its code.
     *
     * @param couponCode the code of the coupon to fetch
     * @return the coupon fetched from the Vehicle BE, or a CouponDTO with an error message
     * @throws Exception if there is an error fetching the coupon
     */
    @SuppressWarnings("null")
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
    
    /**
     * Fetches a customer's saldo from the tour BE by their ID.
     * 
     * @param id the ID of the customer to fetch the saldo for
     * @return the customer's saldo if found, or -1 if an error occurs
     * @throws Exception if there is an error fetching the customer's saldo
     */
    @SuppressWarnings("null")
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

    /**
     * Deducts a customer's saldo from the tour BE by their ID.
     * 
     * @param id the ID of the customer to deduct the saldo for
     * @param dBalance the amount to deduct from the customer's saldo
     * @return the customer's saldo if found, or -1 if an error occurs
     * @throws Exception if there is an error deducting the customer's saldo
     */
    @SuppressWarnings("null")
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

    // CEK POLICY STATUS

    /**
     * Retrieves a policy by its ID.
     * 
     * @param policyId the ID of the policy to retrieve
     * @return the policy's details if found, or a response DTO with an error message if an error occurs
     * @throws Exception if there is an error retrieving the policy
     */
    @SuppressWarnings("null")
	public PolicyResponseDTO getPolicy(String policyId) {
        try {
            String url = insuranceBeUrl + "/api/policies/" + policyId;
            HttpEntity<PolicyResponseDTO> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<PolicyResponseDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            System.err.println("Ordered plan detail response body is null for id: " + policyId);
            return PolicyResponseDTO.builder().message("Ordered plan detail response body is null for id: " + policyId).build();
        } catch (Exception e) {
            System.err.println("Error fetching ordered plan detail from insurance BE for id " + policyId + ": " + e.getMessage());
            return PolicyResponseDTO.builder().message("Error fetching ordered plan detail from insurance BE for id " + policyId + ": " + e.getMessage()).build();
        }
    }
    
    /**
     * Sends a payment status callback to the relevant service BE.
     *
     * @param serviceName the name of the service to send the callback to
     * @param serviceReferenceId the reference ID of the booking to send the callback for
     * @return "success" if the callback was sent successfully, or an error message if an error occurs
     * @throws Exception if there is an error sending the callback
     */
    @SuppressWarnings("null")
	public String callbackPaymentStatus(String serviceName, String serviceReferenceId) {
        try {
            String url = "";

            switch (serviceName) {
                case "Flight":
                    url = flightBeUrl + "/api/bookings/" + serviceReferenceId + "/payment-callback";
                    break;
                case "Accommodation":
                    url = accommodationBeUrl + "/api/bookings/" + serviceReferenceId + "/pay";
                    break;
                case "Insurance":
                    url = insuranceBeUrl + "/api/policies/" + serviceReferenceId + "/payment-callback";
                    break;
                case "VehicleRental":
                    url = vehicleBeUrl + "/api/bookings/" + serviceReferenceId + "/payment-callback";
                    break;
                case "TourPackage":
                    url = tourBeUrl + "/api/tour-package/packages/" + serviceReferenceId + "/confirm-payment";
                    break;
                default:
                    break;
            }

            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            if (serviceName.equals("Accommodation")) {
                HttpHeaders headers = entity.getHeaders();
                headers.set("API-KEY", "APIKEYBOOKINGCALLBACK");
                
                entity = new HttpEntity<>(entity.getBody(), headers);
            }
            
            ResponseEntity<BaseResponseDTO<?>> response;

            if (serviceName.equals("TourPackage")) {
                RestTemplate restTemplate = new RestTemplate();
                restTemplate.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

                response = restTemplate.exchange(
                    url,
                    HttpMethod.PATCH,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<?>>() {}
                );
            } else {
                response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<BaseResponseDTO<?>>() {}
                );
            }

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