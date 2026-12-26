package com.cotereview.domain.card.entity;

import com.cotereview.domain.ProblemLink;
import com.cotereview.domain.ProblemLink.Site;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** 여러 사용자가 함께 쓰는 문제 정보. 본문은 저장하지 않는다. */
@Entity
@Table(name = "problems",
        uniqueConstraints = @UniqueConstraint(name = "uk_problems_site", columnNames = {"site", "external_id"}))
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Site site;

    @Column(name = "external_id", nullable = false, length = 191)
    private String externalId;

    @Column(nullable = false, length = 1000)
    private String url;

    protected Problem() {}

    public Problem(ProblemLink link) {
        this.site = link.site();
        this.externalId = link.externalId();
        this.url = link.url();
    }

    public Long getId() { return id; }
    public Site getSite() { return site; }
    public String getUrl() { return url; }
}
