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
    public Optional<Bill> findById(UUID id);

    public List<Bill> findByStatus(int status);

    public List<Bill> findByServiceNameIgnoreCase(String serviceName);

    public List<Bill> findByCustomerId(UUID customerId);

    public List<Bill> findByCustomerIdAndStatus(UUID customerId, int status);

    public List<Bill> findAll();

    @Query("SELECT b FROM Bill b WHERE " +
           "(:customerId IS NULL OR b.customerId = :customerId) AND " +
           "(:serviceName IS NULL OR LOWER(b.serviceName) = LOWER(CAST(:serviceName AS String))) AND " +
           "(:status IS NULL OR b.status = :status)")
    List<Bill> findAllByFilter(
        @Param("customerId") UUID customerId, 
        @Param("serviceName") String serviceName, 
        @Param("status") Integer status
    );
    @Query("SELECT b FROM Bill b WHERE b.customerId = :customerId AND (:status IS NULL OR b.status = :status)")
    List<Bill> findByCustomerIdAndStatus(
        @Param("customerId") UUID customerId, 
        @Param("status") Integer status, 
        Sort sort
    );
}
