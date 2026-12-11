insert into subjects (user_id, name, description, created_at, updated_at)
select u.id, defaults.name, defaults.description, utc_timestamp(6), utc_timestamp(6)
from users u
cross join (
    select 'THPT - Toán' as name, 'Toán học theo chương trình trung học phổ thông' as description
    union all select 'THPT - Ngữ văn', 'Đọc hiểu, tiếng Việt và làm văn theo chương trình trung học phổ thông'
    union all select 'THPT - Tiếng Anh', 'Ngữ pháp, từ vựng và kỹ năng tiếng Anh bậc trung học phổ thông'
    union all select 'THPT - Vật lý', 'Vật lý theo chương trình trung học phổ thông'
    union all select 'THPT - Hóa học', 'Hóa học theo chương trình trung học phổ thông'
    union all select 'THPT - Sinh học', 'Sinh học theo chương trình trung học phổ thông'
    union all select 'THPT - Lịch sử', 'Lịch sử theo chương trình trung học phổ thông'
    union all select 'THPT - Địa lý', 'Địa lý theo chương trình trung học phổ thông'
    union all select 'THPT - Tin học', 'Tin học và kỹ năng số theo chương trình trung học phổ thông'
    union all select 'THPT - Giáo dục kinh tế và pháp luật',
        'Kinh tế, pháp luật và công dân theo chương trình trung học phổ thông'
) defaults
where exists (
    select 1
    from subjects seeded
    where seeded.user_id = u.id
      and seeded.name = 'Đại số tuyến tính'
      and seeded.description = 'Ma trận, định thức và hệ phương trình tuyến tính'
)
and not exists (
    select 1
    from subjects existing
    where existing.user_id = u.id
      and existing.name = defaults.name
);

update subjects
set description = concat('Đại học: ', lower(substring(description, 1, 1)), substring(description, 2))
where (name = 'Đại số tuyến tính' and description = 'Ma trận, định thức và hệ phương trình tuyến tính')
   or (name = 'Toán rời rạc' and description = 'Logic, tập hợp, đồ thị và tổ hợp')
   or (name = 'Cấu trúc dữ liệu và giải thuật' and description = 'Các cấu trúc dữ liệu và thuật toán cơ bản')
   or (name = 'Lập trình hướng đối tượng' and description = 'Các nguyên lý và kỹ thuật lập trình hướng đối tượng')
   or (name = 'Hệ điều hành' and description = 'Tiến trình, luồng, quản lý bộ nhớ và hệ thống tệp')
   or (name = 'Kiến trúc máy tính' and description = 'Tổ chức và hoạt động của các thành phần máy tính')
   or (name = 'Công nghệ phần mềm' and description = 'Quy trình, phương pháp và quản lý phát triển phần mềm')
   or (name = 'Phân tích thiết kế hệ thống' and description = 'Phân tích yêu cầu và thiết kế hệ thống thông tin');
