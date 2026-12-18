package com.nushop.assistant;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariantRepository extends JpaRepository<Variant, Long> {
    List<Variant> findByStockGreaterThan(int stock);
}
