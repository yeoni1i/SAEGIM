package com.cotereview.card.repository;

import com.cotereview.card.entity.Problem;
import com.cotereview.domain.ProblemLink.Site;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {

    Optional<Problem> findBySiteAndExternalId(Site site, String externalId);
}
