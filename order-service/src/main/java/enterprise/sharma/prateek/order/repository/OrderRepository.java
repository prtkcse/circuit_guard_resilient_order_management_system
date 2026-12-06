package enterprise.sharma.prateek.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import enterprise.sharma.prateek.order.entity.CustomerOrder;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long>{

}
