package com.cotereview.domain.card.repository;

import com.cotereview.domain.card.entity.Problem;
import com.cotereview.domain.ProblemLink.Site;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {

    Optional<Problem> findBySiteAndExternalId(Site site, String externalId);
}
