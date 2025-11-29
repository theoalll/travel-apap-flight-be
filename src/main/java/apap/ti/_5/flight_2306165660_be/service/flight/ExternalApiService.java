package apap.ti._5.flight_2306165660_be.service.flight;

import java.util.List;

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

import apap.ti._5.flight_2306165660_be.dto.flight.external.request.AddBillDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.BaseResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.BillResponseDTO;
import apap.ti._5.flight_2306165660_be.dto.flight.external.response.CustomerResponseDTO;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class ExternalApiService {
    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.bill-service-url}")
    private String billBeUrl;

    @Value("${flight-be.app.api-key}") 
    private String apiKey;

    @Value("${external.tour-service-url}")
    private String tourBeUrl;

    /**
     * Creates HttpHeaders object with the Authorization header from the current HTTP request
     * and adds the API-KEY header.
     *
     * @return HttpHeaders object with the Authorization and API-KEY headers
     */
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

        // add api key header
        headers.set("API-KEY", apiKey);

        return headers;
    }

    /**
     * Creates a new bill using the provided AddBillDTO object.
     * 
     * @param addBillDTO the request DTO containing the bill's details
     * @return a response entity containing the created bill's details
     * @throws Exception if there is an error while creating the bill
     */
    @SuppressWarnings("null")
	public BillResponseDTO createBill(AddBillDTO addBillDTO) {
        try{
            HttpHeaders headers = createHeaders();
            headers.set("Content-Type", "application/json");
            HttpEntity<AddBillDTO> requestEntity = new HttpEntity<>(addBillDTO, headers);

            ResponseEntity<BaseResponseDTO<BillResponseDTO>> response = restTemplate.exchange(
                billBeUrl + "/api/bill/create",
                HttpMethod.POST,
                requestEntity,
                new ParameterizedTypeReference<BaseResponseDTO<BillResponseDTO>>() {}
            );

            return response.getBody().getData();
        } catch (Exception e){
            e.printStackTrace(); // handle errornya sesuai yang kalian mau 
            return BillResponseDTO.builder().message(e.getMessage()).build();
        }
    }

    /**
     * Retrieves a customer object from the external tour service based on the provided email.
     * 
     * @param email the email of the customer to retrieve
     * @return the retrieved customer object, or null if there is an error
     */
    @SuppressWarnings("null")
	public CustomerResponseDTO getCustomerByEmail(String email) {
        try {
            String url = tourBeUrl + "/api/profile/customers?email=" + email;
            HttpEntity<List<CustomerResponseDTO>> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<List<CustomerResponseDTO>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<List<CustomerResponseDTO>>>() {}
            );

            return response.getBody().getData().get(0);
        } catch (Exception e) {
            e.printStackTrace(); // handle errornya sesuai yang kalian mau 
            return null;
        }
    }
}
