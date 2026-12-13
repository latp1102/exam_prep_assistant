package com.examprep.service;

import com.examprep.entity.Chapter;
import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.LessonRepository;
import com.examprep.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultCurriculumSeederTest {

    @Mock private SubjectRepository subjectRepository;
    @Mock private ChapterRepository chapterRepository;
    @Mock private LessonRepository lessonRepository;

    @InjectMocks private DefaultCurriculumSeeder seeder;

    @Test
    void addsStudyNotesToExistingDefaultChapters() {
        User user = new User();
        user.setId(1L);

        Subject subject = new Subject();
        subject.setId(10L);

        Chapter chapter = new Chapter();
        chapter.setSubject(subject);
        chapter.setName("Lớp 10 — Mệnh đề, tập hợp và hàm số");

        when(subjectRepository.findByUserIdAndName(1L, "THPT - Toán"))
                .thenReturn(Optional.of(subject));
        when(chapterRepository.findBySubjectIdOrderByOrderIndexAscIdAsc(10L))
                .thenReturn(List.of(chapter));

        seeder.seedForUser(user);

        assertTrue(chapter.getStudyNotes().contains("Mệnh đề và tập hợp"));
        assertTrue(chapter.getStudyNotes().contains("Hàm số và đồ thị"));
        assertTrue(chapter.getStudyNotes().contains("Gợi ý ôn tập"));
    }
}
