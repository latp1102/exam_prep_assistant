package com.examprep.service;

import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DefaultSubjectSeeder {

    private static final List<DefaultSubject> DEFAULT_SUBJECTS = List.of(
            new DefaultSubject("Đại số tuyến tính", "Đại học: ma trận, định thức và hệ phương trình tuyến tính"),
            new DefaultSubject("Toán rời rạc", "Đại học: logic, tập hợp, đồ thị và tổ hợp"),
            new DefaultSubject("Cấu trúc dữ liệu và giải thuật", "Đại học: các cấu trúc dữ liệu và thuật toán cơ bản"),
            new DefaultSubject("Lập trình hướng đối tượng", "Đại học: các nguyên lý và kỹ thuật lập trình hướng đối tượng"),
            new DefaultSubject("Hệ điều hành", "Đại học: tiến trình, luồng, quản lý bộ nhớ và hệ thống tệp"),
            new DefaultSubject("Kiến trúc máy tính", "Đại học: tổ chức và hoạt động của các thành phần máy tính"),
            new DefaultSubject("Công nghệ phần mềm", "Đại học: quy trình, phương pháp và quản lý phát triển phần mềm"),
            new DefaultSubject("Phân tích thiết kế hệ thống", "Đại học: phân tích yêu cầu và thiết kế hệ thống thông tin"),
            new DefaultSubject("THPT - Toán", "Toán học theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Ngữ văn", "Đọc hiểu, tiếng Việt và làm văn theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Tiếng Anh", "Ngữ pháp, từ vựng và kỹ năng tiếng Anh bậc trung học phổ thông"),
            new DefaultSubject("THPT - Vật lý", "Vật lý theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Hóa học", "Hóa học theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Sinh học", "Sinh học theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Lịch sử", "Lịch sử theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Địa lý", "Địa lý theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Tin học", "Tin học và kỹ năng số theo chương trình trung học phổ thông"),
            new DefaultSubject("THPT - Giáo dục kinh tế và pháp luật",
                    "Kinh tế, pháp luật và công dân theo chương trình trung học phổ thông")
    );

    private final SubjectRepository subjectRepository;

    public DefaultSubjectSeeder(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Transactional
    public void seedIfEmpty(User user) {
        if (subjectRepository.countByUserId(user.getId()) > 0) {
            return;
        }

        List<Subject> subjects = DEFAULT_SUBJECTS.stream()
                .map(defaultSubject -> {
                    Subject subject = new Subject();
                    subject.setUser(user);
                    subject.setName(defaultSubject.name());
                    subject.setDescription(defaultSubject.description());
                    return subject;
                })
                .toList();
        subjectRepository.saveAll(subjects);
    }

    private record DefaultSubject(String name, String description) {}
}
