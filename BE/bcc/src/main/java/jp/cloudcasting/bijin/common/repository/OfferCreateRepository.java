package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferCreate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OfferCreateRepository extends JpaRepository<OfferCreate, Long>, JpaSpecificationExecutor<OfferCreate> {

}
