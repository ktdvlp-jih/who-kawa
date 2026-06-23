package com.whokawa.analysis.entity;

import com.whokawa.analysis.AnalysisStatus;
import com.whokawa.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "analysis_session")
@Getter
@Setter
@NoArgsConstructor
public class AnalysisSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AnalysisStatus status = AnalysisStatus.CREATED;

    @Column(name = "photo_path", length = 512)
    private String photoPath;

    @Column(name = "photo_metrics", columnDefinition = "text")
    private String photoMetricsJson;

    @Column(name = "quiz_answers", columnDefinition = "text")
    private String quizAnswersJson;

    @Column(name = "character_scores", columnDefinition = "text")
    private String characterScoresJson;

    @Column(name = "primary_character", length = 32)
    private String primaryCharacter;

    @Column(name = "happiness_scores", columnDefinition = "text")
    private String happinessScoresJson;

    @Column(name = "report_text", columnDefinition = "text")
    private String reportText;

    @Column(name = "fortune_text", columnDefinition = "text")
    private String fortuneText;
}
