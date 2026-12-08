package com.hackerrank.challenge.adapters.persistence.repository;

import com.hackerrank.challenge.adapters.persistence.entity.QuestionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuestionRepository extends JpaRepository<QuestionEntity, Long> {
  List<QuestionEntity> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}