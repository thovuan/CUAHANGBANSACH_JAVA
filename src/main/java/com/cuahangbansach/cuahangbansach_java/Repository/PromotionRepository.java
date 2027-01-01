package com.cuahangbansach.cuahangbansach_java.Repository;

import com.cuahangbansach.cuahangbansach_java.Model.KHUYENMAI;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<KHUYENMAI, String> {

    @Query(value = "select * from KHUYENMAI where conditioncost <= :Cost and quantity > 0", nativeQuery = true)
    public List<KHUYENMAI> GetSuggestPromotion(long Cost);

    @Modifying
    @Transactional
    @Query(value = "update KHUYENMAI set quantity = quantity - 1 where code = :code and quantity > 0 and conditioncost <= :cost", nativeQuery = true)
    public int UsePromotion(String code, long cost);
}
