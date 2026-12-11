package com.examprep.controller;

import com.examprep.dto.response.ApiResponse;
import com.examprep.dto.response.LessonResponse;
import com.examprep.security.SecurityUtils;
import com.examprep.service.LessonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LessonResponse>>> listByChapter(@RequestParam Long chapterId) {
        return ResponseEntity.ok(ApiResponse.ok(
                lessonService.listByChapter(SecurityUtils.getCurrentUserId(), chapterId)));
    }
}
