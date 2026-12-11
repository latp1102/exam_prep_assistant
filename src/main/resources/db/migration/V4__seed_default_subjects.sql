insert into subjects (user_id, name, description, created_at, updated_at)
select u.id, defaults.name, defaults.description, utc_timestamp(6), utc_timestamp(6)
from users u
cross join (
    select 'Đại số tuyến tính' as name, 'Ma trận, định thức và hệ phương trình tuyến tính' as description
    union all select 'Toán rời rạc', 'Logic, tập hợp, đồ thị và tổ hợp'
    union all select 'Cấu trúc dữ liệu và giải thuật', 'Các cấu trúc dữ liệu và thuật toán cơ bản'
    union all select 'Lập trình hướng đối tượng', 'Các nguyên lý và kỹ thuật lập trình hướng đối tượng'
    union all select 'Hệ điều hành', 'Tiến trình, luồng, quản lý bộ nhớ và hệ thống tệp'
    union all select 'Kiến trúc máy tính', 'Tổ chức và hoạt động của các thành phần máy tính'
    union all select 'Công nghệ phần mềm', 'Quy trình, phương pháp và quản lý phát triển phần mềm'
    union all select 'Phân tích thiết kế hệ thống', 'Phân tích yêu cầu và thiết kế hệ thống thông tin'
) defaults
where not exists (
    select 1
    from subjects existing
    where existing.user_id = u.id
);
