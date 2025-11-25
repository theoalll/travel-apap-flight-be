package apap.ti._5.flight_2306165660_be.repository.bill;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import apap.ti._5.flight_2306165660_be.model.bill.Bill;

public interface BillRepository extends JpaRepository<Bill, UUID> {
    public Optional<Bill> findById(UUID id);

    public List<Bill> findByStatus(int status);

    public List<Bill> findByServiceNameIgnoreCase(String serviceName);

    public List<Bill> findByCustomerId(UUID customerId);

    public List<Bill> findAll();
}
