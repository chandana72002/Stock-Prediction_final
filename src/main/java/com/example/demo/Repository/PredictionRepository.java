package com.example.demo.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.UserEntity.Prediction;
import com.example.demo.UserEntity.User;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    // Get predictions for specific user
    List<Prediction> findByUser(User user);

    // Count predictions for a user
    long countByUser(User user);

	long countByUserAndCorrect(User user, boolean b);

}