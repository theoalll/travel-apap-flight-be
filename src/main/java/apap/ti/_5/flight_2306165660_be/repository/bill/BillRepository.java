package apap.ti._5.flight_2306165660_be.repository.bill;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;

import apap.ti._5.flight_2306165660_be.model.bill.Bill;

public interface BillRepository extends JpaRepository<Bill, UUID> {
    @SuppressWarnings("null")
    public Optional<Bill> findById(UUID id);

    public List<Bill> findByStatus(int status);

    public List<Bill> findByServiceNameIgnoreCase(String serviceName);

    public List<Bill> findByCustomerId(UUID customerId);

    public List<Bill> findByCustomerIdAndStatus(UUID customerId, int status);

    @SuppressWarnings("null")
    public List<Bill> findAll();

    /**
     * Retrieve a list of Bill objects based on the given filters.
     *
     * @param customerId the customer ID to filter by, or null to ignore
     * @param serviceName the service name to filter by, or null to ignore
     * @param status the status to filter by, or null to ignore
     * @return a list of Bill objects
     */
    @Query("SELECT b FROM Bill b WHERE " +
           "(:customerId IS NULL OR b.customerId = :customerId) AND " +
           "(:serviceName IS NULL OR LOWER(b.serviceName) = LOWER(CAST(:serviceName AS String))) AND " +
           "(:status IS NULL OR b.status = :status)")
    List<Bill> findAllByFilter(
        @Param("customerId") UUID customerId, 
        @Param("serviceName") String serviceName, 
        @Param("status") Integer status
    );
    /**
     * Retrieve a list of Bill objects based on the given filters.
     *
     * @param customerId the customer ID to filter by
     * @param status the status to filter by, or null to ignore
     * @param sort the sort order to use when retrieving the list of Bill objects
     * @return a list of Bill objects
     */
    @Query("SELECT b FROM Bill b WHERE b.customerId = :customerId AND (:status IS NULL OR b.status = :status)")
    List<Bill> findByCustomerIdAndStatus(
        @Param("customerId") UUID customerId, 
        @Param("status") Integer status, 
        Sort sort
    );
}
