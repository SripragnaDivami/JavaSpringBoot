package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeaguePredictionRank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaguePredictionRankRepository extends JpaRepository<LeaguePredictionRank, Long> {

    List<LeaguePredictionRank> findByLeaguePredictionIdOrderByPredictedPosition(Long leaguePredictionId);
}
