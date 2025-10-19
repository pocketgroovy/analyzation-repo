package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.entity.Message;
import org.springframework.stereotype.Repository;

@Repository
public class MessagePagingRepositoryImpl extends AbstractPagingRepository<Message> {
}
