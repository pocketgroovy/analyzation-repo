package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientCarousel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ClientCarouselRepository extends JpaRepository<ClientCarousel, Long> {

    List<ClientCarousel> findAllByOrderByDisplayOrderAsc();

    @Modifying
    @Query(value = "UPDATE ClientCarousel c SET c.displayOrder = c.displayOrder - 1 WHERE c.displayOrder > :displayOrder")
    void updateDisplayOrders(Integer displayOrder);

    @Modifying
    @Query("UPDATE ClientCarousel c SET c.displayOrder = c.displayOrder - 1 WHERE c.displayOrder > :start AND c.displayOrder <= :end")
    void shiftUpDisplayOrder(int start, int end);

    @Modifying
    @Query("UPDATE ClientCarousel c SET c.displayOrder = c.displayOrder + 1 WHERE c.displayOrder < :start AND c.displayOrder >= :end")
    void shiftDowDisplayOrder(int start, int end);

    @Modifying
    @Query("UPDATE ClientCarousel c SET c.displayOrder = :newDisplayOrder WHERE c.id = :id")
    void updatePosition(Long id, int newDisplayOrder);
}
