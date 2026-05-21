package com.buka.interaction.repository;

import com.buka.common.pojo.entity.Review;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {
    // 根据商品ID查询所有主评
    List<Review> findByProductIdAndParentIdIsNull(Long productId);

    // 根据商品ID查询全部评价（含回复），按创建时间升序
    List<Review> findByProductIdOrderByCreateTimeAsc(Long productId);
}