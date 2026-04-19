package com.vava.backend.Repository;

import com.vava.backend.Entity.Question;
import com.vava.backend.Enum.QuestionDifficulty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    @Query(value = """
            SELECT COUNT(*) > 1
            FROM questions q
            WHERE q.question_text = :questionText
            AND (:id is null OR q.id <> :id)
        """, nativeQuery = true)
    boolean existsByQuestionTextAndId(@Param("questionText") String questionText, @Param("id") Long id);

    @Query("""
        SELECT q FROM Question q
        WHERE (:type IS NULL OR q.type = :type)
        AND (:subject IS NULL OR q.subject = :subject)
        AND (:difficulty IS NULL OR q.difficulty = :difficulty)
        AND (:status IS NULL OR q.status = :status)
    """)
    Page<Question> findQuestionsWithFilters(
            @Param("type") String type,
            @Param("subject") String subject,
            @Param("difficulty") String difficulty,
            @Param("status") Boolean status,
            Pageable pageable
    );
}
