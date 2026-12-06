package enterprise.sharma.prateek.inventory.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import enterprise.sharma.prateek.inventory.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	Optional<Inventory> findByProductCode(String productCode);

}
