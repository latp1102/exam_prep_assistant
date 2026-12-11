package com.examprep.repository;

import com.examprep.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByChapterIdOrderByOrderIndexAscIdAsc(Long chapterId);

    long countByChapterId(Long chapterId);
}
