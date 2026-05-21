// ChatMessageRepository.java
package com.buka.interaction.repository;

import com.buka.common.pojo.entity.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findBySessionIdOrderByCreateTimeAsc(Long sessionId);
}