package com.session20_bai4.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressResponse {
    private int totalLessonsCompleted;
    private List<String> graduatedCourses;
}
