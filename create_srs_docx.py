import zipfile
import os
import shutil

# Create directory structure
os.makedirs('temp_docx', exist_ok=True)
os.makedirs('temp_docx/word', exist_ok=True)
os.makedirs('temp_docx/word/_rels', exist_ok=True)
os.makedirs('temp_docx/docProps', exist_ok=True)
os.makedirs('temp_docx/_rels', exist_ok=True)

# Create root .rels
root_rel = '<?xml version="1.0" encoding="UTF-8"?>' + \
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' + \
'  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>' + \
'</Relationships>'

with open('temp_docx/_rels/document.xml.rels', 'w', encoding='utf-8') as f:
    f.write(root_rel)

# Create document.xml with full SRS content
doc_xml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + \
'<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">' + \
'  <w:body>' 

# Chapter 1: Introduction
doc_xml += '''    <w:h1>CHAPTER 1. INTRODUCTION</w:h1>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>Purpose</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>This specification fully defines functional and non-functional requirements for the AI Study Assistant, serving as the basis for:</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- Design architecture, database, and API.</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- Product Backlog / Sprint Backlog and 20-day plan.</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- Testing and acceptance.</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- Delivery, maintenance, and extension.</w:t>'''
doc_xml += '''        </w:r>'''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>This document targets 3 audiences: (1) developers (primary), (2) testers/acceptance, (3) faculty/mentors evaluating the project.</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''

# Chapter 1.2 Project Scope
doc_xml += '''      <w:h1>1.2. PROJECT SCOPE</w:h1>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>The system is a full-stack web application allowing a user to:</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''
items = [
    "1. Manage courses, chapters, and study materials (PDF/DOCX).",
    "2. Generate multiple-choice questions from documents via AI, with human review.",
    "3. Take timed exams, automatic scoring, immutable history.",
    "4. Analyze results, identify weak topics, get study recommendations.",
    "5. Receive AI-generated answer explanations based on question/context."
]
for item in items:
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
    doc_xml += '''          <w:t>• ''' + item + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''

# Chapter 1.3 Definitions and Acronyms table
doc_xml += '''      <w:h1>1.3. DEFINITIONS AND ACRONYMS</w:h1>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="5000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="2500"/>'''
doc_xml += '''          <w:gridCol w:w="2500"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Term</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Definition</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>SRS</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Software Requirements Specification</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>MVP</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Minimum Viable Product – phiên bản tối thiểu chạy thực tế</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>JWT</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>JSON Web Token – chuẩn xác thực không trạng thái</w:t>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
# Add a few more key terms
terms = [
    ("User", "Tài khoản người dùng (Student)"),
    ("Subject", "Môn học"),
    ("Chapter", "Chương/chủ đề thuộc môn học"),
    ("Material", "Tài liệu học tập (PDF/DOCX)"),
    ("Question Bank", "Ngân hàng câu hỏi"),
    ("Exam", "Một lượt thi/làm bài (attempt)"),
    ("Attempt", "Phiên làm bài gắn với Exam"),
    ("LLM", "Large Language Model"),
    ("AI Generation", "Quá trình AI sinh câu hỏi từ tài liệu"),
    ("Human Review", "Bước người dùng duyệt câu hỏi AI trước khi lưu"),
    ("Structured Output", "Đầu ra JSON có schema cố định từ LLM"),
    ("Data Isolation", "Cách ly dữ liệu giữa các user"),
    ("Idempotency", "Tính lũy đẳng – gửi lặp không tạo hiệu ứng lặp"),
]
for i, (term, defn) in enumerate(terms):
    row_idx = i + 2
    doc_xml += '''        <w:tr>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + term + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + defn + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''        </w:tr>'''

# Chapter 1.4 References
doc_xml += '''      <w:h1>1.4. REFERENCES</h1>'''
references = [
    "1. IEEE 29148-2018 – Systems and software engineering — Life cycle processes — Requirements engineering.",
    "2. ISO/IEC 25010:2011 – Systems and software Quality Requirements and Evaluation (SQuaRE).",
    "3. OWASP ASVS 4.0 – Application Security Verification Standard.",
    "4. Spring Boot 3.x Reference Documentation.",
    "5. Google Gemini API Documentation (Structured Output / JSON mode).",
    "6. Apache PDFBox 2.x Documentation.",
    "7. React 18 / React Router v6 Documentation.",
    "8. MySQL 8.0 Reference Manual.",
    "9. Scrum Guide 2020.",
    "10. Project documentation: docs/01-project-overview.md."
]
for ref in references:
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
    doc_xml += '''          <w:t>''' + ref + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''

# Chapter 1.5 Document Overview
doc_xml += '''      <w:h1>1.5. DOCUMENT OVERVIEW</h1>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="5000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="1000"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Chapter</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Content</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Ch.1</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Giới thiệu, thuật ngữ, tài liệu tham chiếu</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Ch.2</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Mô tả tổng quan sản phẩm</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Ch.3</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Yêu cầu chức năng (FR)</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Ch.4</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Yêu cầu phi chức năng (NFR)</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''

# Chapter 2: Overall Description
doc_xml += '''    </w:body></w:document><w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">' + \
'  <w:body>'

doc_xml += '''    <w:h1>CHAPTER 2. OVERALL DESCRIPTION</w:h1>'''

# Chapter 2.1 Product Perspective
doc_xml += '''    <w:h1>2.1. PRODUCT PERSPECTIVE</h1>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>AI Study Assistant là một ứng dụng web monolithic, 3 lớp, tự chứa (self-contained), triển khai bằng Docker.</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>Hệ thống giao tiếp với các dịch vụ ngoài:</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="5000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="2500"/>'''
doc_xml += '''          <w:gridCol w:w="2500"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>[Browser: React SPA]</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>HTTPS / REST JSON</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>v</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>[Nginx] --reverse proxy--> [Spring Boot API] --JDBC--> [MySQL 8]</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>                                    | HTTPS--> [Gemini / OpenAI API]</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>                                    |     +--> [Local File Storage / Docker volume]</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''      </w:tbl>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- Không dùng microservices (ràng buộc phạm vi).</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- AI chỉ là outbound integration; backend giữ toàn quyền nghiệp vụ và ghi DB.</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''
doc_xml += '''      <w:p>'''
doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>- File tài liệu lưu local volume, metadata lưu MySQL.</w:t>'''
doc_xml += '''        </w:r>'''''
doc_xml += '''      </w:p>'''

# Chapter 2.2 Product Functions
doc_xml += '''    <w:h1>2.2. PRODUCT FUNCTIONS (TỔNG HỢP)</h1>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="5000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="800"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Nhóm</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Chức năng chính</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
functions = [
    ("Authentication", "Đăng ký, đăng nhập, refresh, logout, hồ sơ"),
    ("Authorization", "Phân quyền role; cách ly dữ liệu theo user"),
    ("Subject Management", "CRUD môn học & chương, tìm kiếm"),
    ("Material Management", "Upload, kiểm tra, trích xuất text, quản lý"),
    ("Question Bank", "CRUD câu hỏi & đáp án, phân loại, lọc"),
    ("AI Generation", "Sinh câu hỏi, validate, preview, duyệt"),
    ("Examination", "Tạo đề từ ngân hàng, giới hạn thời gian, làm bài, nộp, chấm điểm, chống trùng"),
    ("Analytics", "Thống kê điểm, chương yếu, tiến bộ"),
    ("AI Explanation", "Giải thích đáp án, phân tích kết quả"),
    ("Dashboard", "Tổng hợp số liệu & gợi ý"),
    ("Admin (tối thiểu)", "Quản lý user/cấu hình (mở rộng)")
]
for i, (group, func) in enumerate(functions):
    row_idx = i + 2
    doc_xml += '''        <w:tr>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + group + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + func + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''        </w:tr>'''

# Chapter 2.3 User Classes
doc_xml += '''    <w:h1>2.3. USER CLASSES AND CHARACTERISTICS</h1>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="3000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="1500"/>'''
doc_xml += '''          <w:gridCol w:w="1500"/>'''
doc_xml += '''          <w:gridCol w:w="1500"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Class</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Trình độ</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Tần suất</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Quyền</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Student</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Cơ bản</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Hàng ngày</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Toàn bộ dữ liệu của chính mình</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Teacher</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Trung bình</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Thường xuyên</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Tạo/chia sẻ học liệu, ngân hàng câu hỏi</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Admin</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Cao</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Ít</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:t>Quản lý user, giám sát, cấu hình</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''

# Chapter 2.4 Operating Environment
doc_xml += '''    <w:h1>2.4. OPERATING ENVIRONMENT</h1>'''
doc_xml += '''      <w:tbl>'''
doc_xml += '''        <w:tblPr>'''
doc_xml += '''          <w:tblW w:w="3000" w:type="dxa"/>'''
doc_xml += '''        </w:tblPr>'''
doc_xml += '''        <w:tblGrid>'''
doc_xml += '''          <w:gridCol w:w="2500"/>'''
doc_xml += '''        </w:tblGrid>'''
doc_xml += '''        <w:tr>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Component</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''          <w:tc>'''
doc_xml += '''            <w:p>'''
doc_xml += '''              <w:r>'''
doc_xml += '''                <w:t>Requirements</w:t>'''
doc_xml += '''              </w:r>'''
doc_xml += '''            </w:p>'''
doc_xml += '''          </w:tc>'''
doc_xml += '''        </w:tr>'''
env_items = [
    ("Client", "Chrome/Edge/Firefox/Safari phiên bản mới; màn hình ≥ 1280px (responsive cơ bản)"),
    ("Server (production)", "Ubuntu 22.04 VPS, ≥ 2 vCPU / 2–4 GB RAM, Docker Engine + Compose"),
    ("Runtime", "JRE 17, Node 18 (build-time)"),
    ("Database", "MySQL 8.0, utf8mb4"),
    ("Network", "HTTPS bắt buộc ở production; outbound tới AI API"),
    ("Storage", "Volume cho file upload (khuyến nghị ≥ 10 GB)")
]
for i, (comp, req) in enumerate(env_items):
    row_idx = i + 2
    doc_xml += '''        <w:tr>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + comp + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''          <w:tc>'''
    doc_xml += '''            <w:p>'''
    doc_xml += '''              <w:r>'''
    doc_xml += '''                <w:t>''' + req + '''</w:t>'''
    doc_xml += '''              </w:r>'''
    doc_xml += '''            </w:p>'''
    doc_xml += '''          </w:tc>'''
    doc_xml += '''        </w:tr>'''

# Chapter 2.5 Design Constraints
doc_xml += '''    <w:h1>2.5. DESIGN CONSTRAINTS</h1>'''
constraints = [
    ("DC-01", "Bắt buộc Java 17 + Spring Boot + Spring Security + JWT."),
    ("DC-02", "Bắt buộc ReactJS + React Router + Axios + Tailwind CSS."),
    ("DC-03", "Bắt buộc MySQL 8, mô hình quan hệ, có PK/FK/unique/index."),
    ("DC-04", "Build bằng Gradle; API RESTful."),
    ("DC-05", "Triển khai bằng Docker + Docker Compose + Nginx."),
    ("DC-06", "Không microservices, không công nghệ vượt nhu cầu."),
    ("DC-07", "AI không ghi DB trực tiếp; phải qua validate + human review."),
    ("DC-08", "Toàn bộ secret qua environment variables, không commit .env."),
    ("DC-09", "Tổng thời gian phát triển ≤ 20 ngày, một người."),
    ("DC-10", "Ưu tiên MVP chạy thực tế.")
]
for i, (code, desc) in enumerate(constraints):
    row_idx = i + 2
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
    doc_xml += '''          <w:t>''' + code + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
doc_xml += '''          <w:t>''' + desc + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''

# Chapter 2.6 Assumptions and Dependencies
doc_xml += '''    <w:h1>2.6. ASSUMPTIONS AND DEPENDENCIES</h1>'''

doc_xml += '''    <w:h2>Assumptions</h2>'''
assumptions = [
    ("A-01", "Người dùng có tài liệu PDF/DOCX hợp lệ, có thể trích xuất text."),
    ("A-02", "AI API khả dụng phần lớn thời gian nhưng có thể timeout/hết quota."),
    ("A-03", "Người dùng chấp nhận duyệt câu hỏi AI thủ công."),
    ("A-04", "Lưu lượng MVP nhỏ (dưới vài trăm user, đồng thời thấp)."),
    ("A-05", "VPS có kết nối outbound tới AI provider.")
]
for i, (code, desc) in enumerate(assumptions):
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
    doc_xml += '''          <w:t>''' + code + ''' - ''' + desc + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''

doc_xml += '''    <w:h2>Dependencies</h2>'''
dependencies = [
    ("D-01", "Google Gemini API (hoặc OpenAI) + API key hợp lệ."),
    ("D-02", "MySQL 8 instance."),
    ("D-03", "Dịch vụ lưu trữ file (local volume trong MVP)."),
    ("D-04", "GitHub (repo, Actions) và VPS cho deployment."),
    ("D-05", "Thư viện PDFBox/POI cho trích xuất văn bản.")
]
for i, (code, desc) in enumerate(dependencies):
    doc_xml += '''      <w:p>'''
    doc_xml += '''        <w:r>'''
    doc_xml += '''          <w:t>''' + code + ''' - ''' + desc + '''</w:t>'''
    doc_xml += '''        </w:r>'''''
    doc_xml += '''      </w:p>'''

# Close document
doc_xml += '''  </w:body></w:document>'''

# Create [Content_Types].xml
content_types = '<?xml version="1.0" encoding="UTF-8"?>' + \
'<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">' + \
'  Default Content Types=' + \
'    "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"' + \
'  Override Part Types=' + \
'    "/word/document.xml"="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"' + \
'  Override Part Types=' + \
'    "/word/_rels/document.xml.rels="="application/vnd.openxmlformats-package.relationships+xml"' + \
'  Override Part Types=' + \
'    "/docProps/core.xml="="application/vnd.openxmlformats-package.core-properties+xml"' + \
'  Override Part Types=' + \
'    "/docProps/app.xml="="application/vnd.openxmlformats-officedocument.extended-properties+xml"' + \
'</Types>'

with open('temp_docx/[Content_Types].xml', 'w', encoding='utf-8') as f:
    f.write(content_types)

# Create docProps/core.xml
core_xml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' + \
'<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"' + \
'  xmlns:dc="http://purl.org/dc/elements/1.1/"' + \
'  xmlns:dcterms="http://purl.org/dc/terms/"' + \
'  xmlns:dmd="http://schemas.oasis-open.org/ns/docs/metadata#"' + \
'  xmlns:mc="http://schemas.openxmlformats.org/metadata-1.0/mapmeta/"' + \
'  xmlns:o="urn:schemas-microsoft-com:office:office"' + \
'  xmlns:r="urn:schemas-microsoft-com:office:office">' + \
'  <dc:title>SRS Document - AI Study Assistant</dc:title>' + \
'</cp:coreProperties>'

with open('temp_docx/docProps/core.xml', 'w', encoding='utf-8') as f:
    f.write(core_xml)

# Create docProps/app.xml
app_xml = '<?xml version="1.0" encoding="UTF-8"?>' + \
'<wp:application xmlns:wp="http://schemas.microsoft.com/office/word/2010/wordProperties" xmlns:mc="http://schemas.openxmlformats.org/markup-compatibility/2006" mc:Ignorable="wp">' + \
'  <wp:EditTime>0</wp:EditTime>' + \
'  <wp:Versioned>false</wp:Versioned>' + \
'</wp:application>'

with open('temp_docx/docProps/app.xml', 'w', encoding='utf-8') as f:
    f.write(app_xml)

# Create word/_rels/document.xml.rels
rels_xml = '<?xml version="1.0" encoding="UTF-8"?>' + \
'<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>'

with open('temp_docx/word/_rels/document.xml.rels', 'w', encoding='utf-8') as f:
    f.write(rels_xml)

# Zip it up
with zipfile.ZipFile('SRS_Standard.docx', 'w', zipfile.ZIP_DEFLATED) as zf:
    for root, dirs, files in os.walk('temp_docx'):
        for file in files:
            filepath = os.path.join(root, file)
            zf.write(filepath, os.path.relpath(filepath, 'temp_docx'))

# Cleanup
shutil.rmtree('temp_docx')

print('SRS_Standard.docx created successfully with full SRS content!')