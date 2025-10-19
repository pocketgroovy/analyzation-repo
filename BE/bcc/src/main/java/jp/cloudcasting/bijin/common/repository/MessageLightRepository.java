package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.MessageLight;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface MessageLightRepository extends JpaRepository<MessageLight, Long>, JpaSpecificationExecutor<MessageLight>{	

}
