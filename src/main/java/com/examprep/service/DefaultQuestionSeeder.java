package com.examprep.service;

import com.examprep.entity.Chapter;
import com.examprep.entity.Question;
import com.examprep.entity.QuestionOption;
import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.QuestionRepository;
import com.examprep.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class DefaultQuestionSeeder {

    private static final int MINIMUM_QUESTIONS_PER_COURSE = 40;
    private static final String PTIT_IT_PROGRAM =
            "https://daotao.ptit.edu.vn/chuong-trinh-dao-tao/nganh-cong-nghe-thong-tin/";
    private static final String ATTRIBUTION =
            "Câu hỏi tự biên soạn, không trích từ đề thi PTIT. Chương trình tham chiếu: " + PTIT_IT_PROGRAM;

    private static final List<CourseBank> COURSE_BANKS = List.of(
            bank("Đại số tuyến tính",
                    f("Hạng của ma trận", "Số pivot trong dạng bậc thang, cũng là số chiều không gian hàng.", 0),
                    f("Khử Gauss", "Dùng phép biến đổi sơ cấp trên hàng để đưa ma trận về dạng bậc thang.", 0),
                    f("Dạng bậc thang", "Mỗi hàng khác không có pivot nằm bên phải pivot của hàng phía trên.", 0),
                    f("Hệ phương trình không tương thích", "Hệ có ít nhất một hàng dạng 0 = c với c khác 0 sau khi khử.", 0),
                    f("Biến tự do", "Biến không ứng với cột pivot và có thể nhận giá trị tùy ý trong nghiệm tổng quát.", 0),
                    f("Hệ thuần nhất", "Hệ tuyến tính có mọi phần tử ở vế phải bằng 0.", 0),
                    f("Ma trận nghịch đảo", "Ma trận A^-1 thỏa mãn AA^-1 = A^-1A = I.", 0),
                    f("Định thức", "Đại lượng vô hướng bằng 0 khi và chỉ khi ma trận vuông suy biến.", 0),
                    f("Quy tắc Cramer", "Phương pháp giải hệ vuông khả nghịch bằng tỉ số các định thức.", 0),
                    f("Ma trận chuyển vị", "Ma trận thu được khi đổi vị trí hàng và cột của ma trận ban đầu.", 0),
                    f("Không gian vector", "Tập hợp có phép cộng vector và nhân vô hướng thỏa các tiên đề tuyến tính.", 1),
                    f("Tổ hợp tuyến tính", "Tổng hữu hạn các vector được nhân với những hệ số vô hướng.", 1),
                    f("Độc lập tuyến tính", "Tổ hợp tuyến tính bằng vector không chỉ có nghiệm các hệ số đều bằng 0.", 1),
                    f("Không gian sinh", "Tập tất cả tổ hợp tuyến tính của một họ vector.", 1),
                    f("Cơ sở", "Họ vector độc lập tuyến tính và sinh ra toàn bộ không gian.", 1),
                    f("Số chiều", "Số vector trong một cơ sở của không gian vector hữu hạn chiều.", 1),
                    f("Không gian con", "Tập con chứa vector không và đóng với phép cộng, nhân vô hướng.", 1),
                    f("Không gian nghiệm", "Tập các nghiệm của hệ thuần nhất Ax = 0.", 1),
                    f("Không gian cột", "Không gian sinh bởi các cột của ma trận.", 1),
                    f("Định lý hạng - số khuyết", "Số chiều miền xác định bằng hạng cộng số chiều kernel của ánh xạ.", 1),
                    f("Ánh xạ tuyến tính", "Ánh xạ bảo toàn phép cộng vector và phép nhân với vô hướng.", 2),
                    f("Kernel của ánh xạ", "Tập vector được ánh xạ tuyến tính biến thành vector không.", 2),
                    f("Ảnh của ánh xạ", "Tập các vector có thể nhận được làm đầu ra của ánh xạ.", 2),
                    f("Ma trận biểu diễn", "Ma trận mô tả tọa độ đầu ra của ánh xạ tuyến tính theo các cơ sở đã chọn.", 2),
                    f("Trị riêng", "Số lambda sao cho tồn tại vector khác không v thỏa Av = lambda v.", 2),
                    f("Vector riêng", "Vector khác không chỉ đổi độ lớn theo phép biến đổi ma trận, không đổi phương.", 2),
                    f("Đa thức đặc trưng", "Đa thức det(A - lambda I), có nghiệm là các trị riêng của A.", 2),
                    f("Chéo hóa", "Biểu diễn A = PDP^-1 với D là ma trận chéo nếu A có đủ vector riêng độc lập.", 2),
                    f("Tích vô hướng", "Phép toán trả về một vô hướng và có thể dùng để xác định độ dài, góc.", 3),
                    f("Hai vector trực giao", "Hai vector có tích vô hướng bằng 0.", 3),
                    f("Cơ sở trực chuẩn", "Cơ sở gồm các vector đôi một trực giao và đều có độ dài bằng 1.", 3),
                    f("Phép chiếu trực giao", "Vector trong không gian con gần vector ban đầu nhất theo chuẩn Euclid.", 3),
                    f("Quy trình Gram-Schmidt", "Biến một họ vector độc lập thành họ trực giao có cùng không gian sinh.", 3),
                    f("Bình phương tối thiểu", "Chọn nghiệm làm nhỏ nhất tổng bình phương sai số của hệ thừa phương trình.", 3),
                    f("Phương trình chuẩn", "Hệ A^T A x = A^T b dùng để tìm nghiệm bình phương tối thiểu.", 3),
                    f("Ma trận trực giao", "Ma trận vuông Q thỏa Q^TQ = I.", 3),
                    f("Ma trận suy biến", "Ma trận vuông không khả nghịch, tương đương có định thức bằng 0.", 0),
                    f("Phép biến đổi sơ cấp", "Hoán đổi hàng, nhân hàng với số khác 0 hoặc cộng bội một hàng vào hàng khác.", 0),
                    f("Tích ma trận", "Phần tử hàng i cột j là tích vô hướng giữa hàng i của ma trận trái và cột j của ma trận phải.", 0),
                    f("Ma trận đơn vị", "Ma trận vuông có các phần tử đường chéo chính bằng 1, ngoài đường chéo bằng 0.", 0)),

            bank("Toán rời rạc",
                    f("Mệnh đề", "Câu khẳng định có giá trị chân lý đúng hoặc sai.", 0),
                    f("Hằng đúng", "Mệnh đề phức hợp đúng với mọi cách gán giá trị chân lý.", 0),
                    f("Hằng sai", "Mệnh đề phức hợp sai với mọi cách gán giá trị chân lý.", 0),
                    f("Tương đương logic", "Hai mệnh đề có cùng giá trị chân lý trong mọi trường hợp.", 0),
                    f("Vị từ", "Mệnh đề chứa biến, chỉ xác định giá trị chân lý khi biến được gán hoặc lượng hóa.", 0),
                    f("Lượng từ phổ quát", "Ký hiệu diễn đạt mệnh đề đúng với mọi phần tử trong miền xét.", 0),
                    f("Lượng từ tồn tại", "Ký hiệu diễn đạt có ít nhất một phần tử trong miền xét làm mệnh đề đúng.", 0),
                    f("Modus ponens", "Từ p và p kéo theo q, suy ra q.", 0),
                    f("Chứng minh quy nạp", "Chứng minh mệnh đề cơ sở rồi chứng minh bước quy nạp từ n sang n+1.", 0),
                    f("Phản chứng", "Giả sử phủ định kết luận và suy ra mâu thuẫn.", 0),
                    f("Quan hệ phản xạ", "Quan hệ R trên A thỏa aRa với mọi a thuộc A.", 1),
                    f("Quan hệ đối xứng", "Nếu aRb thì bRa với mọi cặp phần tử trong miền.", 1),
                    f("Quan hệ bắc cầu", "Nếu aRb và bRc thì aRc.", 1),
                    f("Quan hệ tương đương", "Quan hệ đồng thời phản xạ, đối xứng và bắc cầu.", 1),
                    f("Lớp tương đương", "Tập các phần tử có quan hệ tương đương với một phần tử đã chọn.", 1),
                    f("Quan hệ thứ tự bộ phận", "Quan hệ phản xạ, phản đối xứng và bắc cầu.", 1),
                    f("Hàm đơn ánh", "Hàm mà hai đầu vào khác nhau luôn cho hai đầu ra khác nhau.", 1),
                    f("Hàm toàn ánh", "Mỗi phần tử của tập đích là ảnh của ít nhất một phần tử miền xác định.", 1),
                    f("Hàm song ánh", "Hàm vừa đơn ánh vừa toàn ánh.", 1),
                    f("Nguyên lý Dirichlet", "Nếu phân nhiều vật hơn số hộp thì có hộp chứa ít nhất hai vật.", 2),
                    f("Quy tắc cộng", "Đếm các lựa chọn loại trừ nhau bằng tổng số cách của từng loại.", 2),
                    f("Quy tắc nhân", "Đếm các quy trình nhiều bước bằng tích số cách thực hiện từng bước.", 2),
                    f("Hoán vị", "Cách sắp xếp có thứ tự tất cả phần tử của một tập hữu hạn.", 2),
                    f("Tổ hợp", "Cách chọn một tập con mà không xét thứ tự các phần tử.", 2),
                    f("Bao hàm - loại trừ", "Tính lực lượng hợp bằng tổng lực lượng các tập rồi hiệu chỉnh phần giao.", 2),
                    f("Hệ thức truy hồi", "Công thức xác định số hạng dựa trên một hay nhiều số hạng trước đó.", 2),
                    f("Bậc của đỉnh", "Số cạnh kề với đỉnh, tính khuyên hai lần trong đồ thị vô hướng.", 3),
                    f("Đường đi", "Dãy đỉnh mà mỗi cặp đỉnh liên tiếp được nối bởi một cạnh.", 3),
                    f("Chu trình", "Đường đi khép kín có đỉnh đầu trùng đỉnh cuối.", 3),
                    f("Đồ thị liên thông", "Mọi cặp đỉnh đều có đường đi nối chúng.", 3),
                    f("Cây", "Đồ thị vô hướng liên thông và không chứa chu trình.", 3),
                    f("Cây khung", "Cây con chứa tất cả đỉnh của một đồ thị liên thông.", 3),
                    f("Duyệt BFS", "Duyệt đồ thị theo từng lớp khoảng cách bằng hàng đợi.", 3),
                    f("Duyệt DFS", "Đi sâu theo các nhánh bằng đệ quy hoặc ngăn xếp.", 3),
                    f("Đường đi ngắn nhất", "Đường đi có tổng trọng số nhỏ nhất giữa các đỉnh được xét.", 3),
                    f("Đồ thị hai phía", "Đồ thị có thể chia đỉnh thành hai tập sao cho mọi cạnh nối hai tập khác nhau.", 3),
                    f("Công thức Euler cho cây", "Cây có n đỉnh thì có n - 1 cạnh.", 3),
                    f("Đồ thị có hướng", "Đồ thị mà mỗi cạnh có chiều từ một đỉnh nguồn đến một đỉnh đích.", 3),
                    f("Ma trận kề", "Ma trận biểu diễn quan hệ kề nhau giữa từng cặp đỉnh.", 3),
                    f("Định lý bắt tay", "Tổng bậc các đỉnh của đồ thị vô hướng bằng hai lần số cạnh.", 3),
                    f("Tổ hợp chập k", "Số cách chọn k phần tử từ n phần tử không xét thứ tự là n!/(k!(n-k)!).", 2)),

            bank("Cấu trúc dữ liệu và giải thuật",
                    f("Độ phức tạp Big-O", "Cận trên tiệm cận mô tả tốc độ tăng của tài nguyên theo kích thước đầu vào.", 0),
                    f("Độ phức tạp O(1)", "Thời gian thực hiện bị chặn bởi hằng số, không phụ thuộc kích thước đầu vào.", 0),
                    f("Tìm kiếm tuyến tính", "Kiểm tra lần lượt các phần tử, có thời gian xấu nhất O(n).", 0),
                    f("Tìm kiếm nhị phân", "Liên tục chia đôi miền tìm kiếm đã được sắp xếp, có thời gian O(log n).", 0),
                    f("Đệ quy", "Kỹ thuật hàm giải bài toán bằng cách gọi lại chính nó trên bài toán nhỏ hơn.", 0),
                    f("Bất biến vòng lặp", "Mệnh đề đúng trước và sau mỗi vòng lặp, hỗ trợ chứng minh thuật toán.", 0),
                    f("Độ phức tạp bộ nhớ", "Lượng bộ nhớ phụ trợ cần dùng theo kích thước đầu vào.", 0),
                    f("Sắp xếp ổn định", "Thuật toán giữ nguyên thứ tự tương đối của các phần tử có khóa bằng nhau.", 0),
                    f("Chia để trị", "Chia bài toán thành bài toán con, giải chúng rồi kết hợp kết quả.", 0),
                    f("Quy hoạch động", "Lưu kết quả bài toán con chồng lặp để tránh tính toán lại.", 0),
                    f("Mảng", "Cấu trúc lưu phần tử liên tiếp trong bộ nhớ và truy cập theo chỉ số.", 1),
                    f("Danh sách liên kết đơn", "Chuỗi nút mà mỗi nút trỏ đến nút kế tiếp.", 1),
                    f("Ngăn xếp", "Cấu trúc LIFO, phần tử thêm sau được lấy ra trước.", 1),
                    f("Hàng đợi", "Cấu trúc FIFO, phần tử thêm trước được lấy ra trước.", 1),
                    f("Hàng đợi ưu tiên", "Cấu trúc lấy phần tử có độ ưu tiên cao nhất trước.", 1),
                    f("Deque", "Cấu trúc cho phép thêm và xóa ở cả hai đầu.", 1),
                    f("Danh sách liên kết đôi", "Mỗi nút có liên kết đến cả nút trước và nút sau.", 1),
                    f("Heap nhị phân", "Cây nhị phân gần đầy thỏa tính chất heap giữa nút cha và nút con.", 1),
                    f("Heap tối thiểu", "Heap mà khóa tại mỗi nút không lớn hơn khóa của các nút con.", 1),
                    f("Bảng băm", "Cấu trúc ánh xạ khóa sang vị trí lưu trữ qua hàm băm.", 2),
                    f("Va chạm băm", "Tình huống hai khóa khác nhau được ánh xạ vào cùng vị trí.", 2),
                    f("Thăm dò tuyến tính", "Xử lý va chạm bằng cách kiểm tra tuần tự các ô kế tiếp trong bảng.", 2),
                    f("Cây tìm kiếm nhị phân", "Cây mà khóa ở nhánh trái nhỏ hơn và ở nhánh phải lớn hơn khóa nút.", 2),
                    f("Duyệt inorder", "Duyệt cây theo thứ tự trái, nút hiện tại, phải.", 2),
                    f("Cây AVL", "Cây tìm kiếm nhị phân tự cân bằng với chênh lệch chiều cao hai nhánh bị giới hạn.", 2),
                    f("Sắp xếp trộn", "Thuật toán chia đôi dãy rồi trộn các dãy con đã sắp xếp trong O(n log n).", 3),
                    f("Quicksort", "Thuật toán phân hoạch quanh pivot rồi sắp xếp đệ quy các phần.", 3),
                    f("Sắp xếp chèn", "Chèn từng phần tử vào đúng vị trí trong phần đã được sắp xếp.", 3),
                    f("Sắp xếp chọn", "Mỗi lượt chọn phần tử nhỏ nhất còn lại và đưa về đầu phần chưa sắp xếp.", 3),
                    f("Đồ thị dạng danh sách kề", "Lưu danh sách các đỉnh kề cho từng đỉnh, hiệu quả với đồ thị thưa.", 3),
                    f("Đồ thị dạng ma trận kề", "Lưu quan hệ cạnh bằng ma trận vuông, tra cạnh nhanh nhưng tốn O(V^2).", 3),
                    f("Thuật toán BFS", "Duyệt theo lớp bằng hàng đợi và tìm đường ngắn nhất trong đồ thị không trọng số.", 3),
                    f("Thuật toán DFS", "Duyệt sâu theo nhánh và thường được cài bằng ngăn xếp hoặc đệ quy.", 3),
                    f("Dijkstra", "Tìm đường đi ngắn nhất từ nguồn khi trọng số cạnh không âm.", 3),
                    f("Thuật toán tham lam", "Mỗi bước chọn phương án cục bộ tốt nhất theo một tiêu chí.", 3),
                    f("Độ phức tạp O(n log n)", "Mức tăng thường gặp của các thuật toán sắp xếp hiệu quả dựa trên so sánh.", 0),
                    f("Tìm kiếm nội suy", "Ước lượng vị trí cần tìm từ giá trị khóa trong mảng đã sắp xếp.", 3),
                    f("Bảng băm chuỗi", "Xử lý va chạm bằng cách lưu các phần tử cùng vị trí trong một cấu trúc phụ.", 2),
                    f("Ngăn xếp lời gọi", "Lưu khung thực thi của các hàm đang hoạt động, gồm tham số và biến cục bộ.", 1),
                    f("Cây bao trùm tối thiểu", "Cây khung có tổng trọng số cạnh nhỏ nhất của đồ thị liên thông có trọng số.", 3)),

            bank("Lập trình hướng đối tượng",
                    f("Lớp", "Khuôn mẫu mô tả dữ liệu và hành vi chung của các đối tượng.", 0),
                    f("Đối tượng", "Thực thể cụ thể được tạo từ lớp, có trạng thái và hành vi.", 0),
                    f("Đóng gói", "Ẩn trạng thái bên trong và cung cấp thao tác có kiểm soát qua giao diện.", 0),
                    f("Tính trừu tượng", "Tập trung vào hành vi cần thiết và ẩn chi tiết triển khai.", 0),
                    f("Thuộc tính", "Dữ liệu mô tả trạng thái của một đối tượng hoặc lớp.", 0),
                    f("Phương thức", "Hành vi được định nghĩa trong lớp và có thể thao tác trạng thái đối tượng.", 0),
                    f("Hàm tạo", "Phương thức đặc biệt được gọi khi khởi tạo đối tượng.", 0),
                    f("Bất biến đối tượng", "Điều kiện luôn phải đúng đối với trạng thái hợp lệ của đối tượng.", 0),
                    f("Phạm vi truy cập private", "Giới hạn thành viên để chỉ mã bên trong lớp khai báo trực tiếp truy cập.", 0),
                    f("Từ khóa static", "Khai báo thành viên thuộc về lớp thay vì từng đối tượng riêng lẻ.", 0),
                    f("Kế thừa", "Cơ chế tạo lớp mới dựa trên lớp hiện có để tái sử dụng và chuyên biệt hóa.", 1),
                    f("Ghi đè phương thức", "Lớp con cung cấp triển khai mới cho phương thức kế thừa có cùng hợp đồng.", 1),
                    f("Đa hình", "Khả năng gọi cùng một giao diện nhưng nhận hành vi phù hợp với kiểu thực tế.", 1),
                    f("Interface", "Hợp đồng mô tả các hành vi mà kiểu triển khai phải cung cấp.", 1),
                    f("Lớp trừu tượng", "Lớp không thể khởi tạo trực tiếp và có thể khai báo hành vi chưa hoàn chỉnh.", 1),
                    f("Nạp chồng phương thức", "Định nghĩa nhiều phương thức cùng tên nhưng khác danh sách tham số.", 1),
                    f("Liên kết động", "Chọn triển khai phương thức lúc chạy theo kiểu thực tế của đối tượng.", 1),
                    f("Upcasting", "Tham chiếu đối tượng lớp con qua kiểu của lớp cha hoặc interface.", 1),
                    f("Composition", "Quan hệ sở hữu mạnh trong đó vòng đời thành phần gắn với đối tượng bao chứa.", 1),
                    f("Aggregation", "Quan hệ toàn thể - bộ phận yếu, trong đó các thành phần có thể tồn tại độc lập.", 1),
                    f("Ngoại lệ", "Đối tượng biểu diễn tình huống bất thường làm gián đoạn luồng xử lý thông thường.", 2),
                    f("Khối finally", "Khối xử lý thường được chạy sau try/catch để giải phóng tài nguyên.", 2),
                    f("Generics", "Cơ chế tham số hóa kiểu giúp tái sử dụng mã mà vẫn kiểm tra kiểu tĩnh.", 2),
                    f("Collection", "Cấu trúc thư viện dùng để lưu và thao tác nhóm đối tượng.", 2),
                    f("Tính bất biến của kiểu dữ liệu", "Trạng thái đối tượng không thể thay đổi sau khi được tạo.", 2),
                    f("Nguyên tắc trách nhiệm đơn", "Mỗi lớp hoặc module nên có một lý do chính để thay đổi.", 3),
                    f("Nguyên tắc mở - đóng", "Thành phần nên mở rộng được mà không phải sửa mã ổn định hiện có.", 3),
                    f("Nguyên tắc thay thế Liskov", "Đối tượng lớp con có thể thay thế lớp cha mà không phá vỡ tính đúng đắn.", 3),
                    f("Nguyên tắc phân tách interface", "Khách hàng không nên phụ thuộc vào các phương thức không sử dụng.", 3),
                    f("Đảo ngược phụ thuộc", "Module cấp cao nên phụ thuộc vào abstraction thay vì chi tiết triển khai.", 3),
                    f("Mẫu Strategy", "Đóng gói các thuật toán có thể thay thế trong những đối tượng riêng.", 3),
                    f("Mẫu Factory", "Tách trách nhiệm tạo đối tượng khỏi mã sử dụng đối tượng.", 3),
                    f("Mẫu Observer", "Thông báo cho các đối tượng đăng ký khi trạng thái chủ thể thay đổi.", 3),
                    f("Kiểm thử đơn vị", "Kiểm tra một đơn vị nhỏ như phương thức hoặc lớp trong phạm vi cô lập.", 3),
                    f("Refactoring", "Cải thiện cấu trúc bên trong mà không làm thay đổi hành vi quan sát được.", 3),
                    f("Độ kết dính", "Mức độ các thành phần trong một module cùng phục vụ một trách nhiệm.", 3),
                    f("Mức độ ghép nối", "Mức phụ thuộc giữa các module hoặc lớp khác nhau.", 3),
                    f("Ép kiểu xuống", "Chuyển tham chiếu lớp cha về kiểu lớp con cụ thể.", 1),
                    f("Phương thức khởi tạo mặc định", "Hàm tạo không có tham số do ngôn ngữ hoặc lập trình viên cung cấp.", 0),
                    f("Kiểu liệt kê", "Kiểu dữ liệu biểu diễn một tập hữu hạn các giá trị có tên.", 2)),

            bank("Hệ điều hành",
                    f("Kernel", "Phần lõi quản lý tài nguyên và cung cấp dịch vụ cơ bản cho hệ thống.", 0),
                    f("Lời gọi hệ thống", "Giao diện để chương trình yêu cầu dịch vụ từ kernel.", 0),
                    f("Tiến trình", "Chương trình đang thực thi cùng trạng thái và tài nguyên được cấp.", 0),
                    f("Luồng", "Đơn vị thực thi nhẹ chia sẻ không gian địa chỉ của tiến trình.", 0),
                    f("PCB", "Cấu trúc lưu thông tin quản lý và trạng thái của một tiến trình.", 0),
                    f("Chuyển ngữ cảnh", "Lưu trạng thái tác vụ hiện tại và khôi phục trạng thái tác vụ khác.", 0),
                    f("Bộ lập lịch CPU", "Thành phần chọn tiến trình hoặc luồng tiếp theo được cấp CPU.", 0),
                    f("Lập lịch ưu tiên", "Chọn tác vụ dựa trên giá trị ưu tiên được gán.", 0),
                    f("Lập lịch Round Robin", "Cấp CPU theo lát thời gian luân phiên cho các tác vụ sẵn sàng.", 0),
                    f("Chế độ người dùng", "Chế độ hạn chế quyền truy cập trực tiếp vào tài nguyên đặc quyền.", 0),
                    f("Điều kiện tranh chấp", "Kết quả phụ thuộc vào thứ tự xen kẽ của các thao tác đồng thời.", 1),
                    f("Vùng găng", "Đoạn mã truy cập tài nguyên dùng chung cần được thực thi loại trừ lẫn nhau.", 1),
                    f("Mutex", "Khóa nhị phân dùng để bảo vệ vùng găng khỏi truy cập đồng thời.", 1),
                    f("Semaphore", "Biến đồng bộ hóa có thao tác nguyên tử để phối hợp truy cập tài nguyên.", 1),
                    f("Deadlock", "Tình trạng nhóm tiến trình chờ vô hạn tài nguyên do tiến trình khác giữ.", 1),
                    f("Loại trừ lẫn nhau", "Điều kiện deadlock yêu cầu tài nguyên không thể được dùng đồng thời.", 1),
                    f("Giữ và chờ", "Điều kiện deadlock trong đó tiến trình đang giữ tài nguyên lại chờ tài nguyên khác.", 1),
                    f("Chờ vòng tròn", "Chuỗi tiến trình chờ tài nguyên theo vòng khép kín.", 1),
                    f("Thuật toán Banker", "Phương pháp tránh deadlock bằng cách chỉ cấp phát nếu trạng thái vẫn an toàn.", 1),
                    f("Phân trang", "Chia bộ nhớ logic thành trang và bộ nhớ vật lý thành khung trang.", 2),
                    f("Bảng trang", "Cấu trúc ánh xạ số trang logic sang số khung vật lý.", 2),
                    f("TLB", "Bộ nhớ đệm nhỏ lưu các ánh xạ địa chỉ gần đây từ bảng trang.", 2),
                    f("Lỗi trang", "Ngoại lệ xảy ra khi trang được truy cập chưa có trong bộ nhớ chính.", 2),
                    f("Bộ nhớ ảo", "Kỹ thuật tạo không gian địa chỉ lớn hơn bộ nhớ vật lý đang có.", 2),
                    f("Thay trang LRU", "Thay trang ít được sử dụng gần đây nhất theo lịch sử truy cập.", 2),
                    f("Phân đoạn", "Chia không gian địa chỉ thành các đoạn có kích thước theo logic chương trình.", 2),
                    f("Thrashing", "Tình trạng hệ thống dành quá nhiều thời gian xử lý lỗi trang thay vì thực thi.", 2),
                    f("Hệ thống tệp", "Cách tổ chức, đặt tên, lưu trữ và truy xuất dữ liệu trên thiết bị.", 3),
                    f("Inode", "Cấu trúc lưu metadata và vị trí khối dữ liệu của tệp trong một số hệ tệp.", 3),
                    f("Thư mục", "Cấu trúc ánh xạ tên tệp đến thông tin định danh tệp.", 3),
                    f("Quyền truy cập tệp", "Quy tắc xác định chủ thể nào được đọc, ghi hoặc thực thi tệp.", 3),
                    f("Ngắt", "Tín hiệu yêu cầu CPU tạm dừng luồng hiện tại để xử lý sự kiện.", 3),
                    f("DMA", "Cơ chế cho thiết bị truyền dữ liệu đến bộ nhớ mà không cần CPU sao chép từng byte.", 3),
                    f("Bộ đệm I/O", "Vùng nhớ tạm giúp cân bằng tốc độ giữa thiết bị và chương trình.", 3),
                    f("Hàng đợi thiết bị", "Danh sách yêu cầu I/O đang chờ được thiết bị xử lý.", 3),
                    f("Lập lịch đĩa SSTF", "Chọn yêu cầu I/O có vị trí gần đầu đọc hiện tại nhất.", 3),
                    f("Đồng bộ tiến trình", "Phối hợp thứ tự thực thi để các tiến trình dùng chung tài nguyên an toàn.", 1),
                    f("Tiến trình zombie", "Tiến trình đã kết thúc nhưng mục thông tin vẫn còn chờ tiến trình cha thu nhận.", 0),
                    f("Định thời biểu", "Quyết định thứ tự và thời điểm cấp CPU cho các tác vụ.", 0),
                    f("Bộ nhớ đệm", "Lưu tạm dữ liệu thường dùng để giảm thời gian truy cập lặp lại.", 2)),

            bank("Kiến trúc máy tính",
                    f("Bit", "Đơn vị dữ liệu nhị phân có thể nhận giá trị 0 hoặc 1.", 0),
                    f("Hệ bù hai", "Cách biểu diễn số nguyên có dấu phổ biến, trong đó số âm được tạo bằng đảo bit và cộng 1.", 0),
                    f("Tràn số nguyên", "Kết quả phép toán vượt miền biểu diễn của số bit được cấp.", 0),
                    f("IEEE 754", "Chuẩn biểu diễn số dấu phẩy động bằng dấu, số mũ và phần trị.", 0),
                    f("ALU", "Khối thực hiện phép toán số học và logic trong bộ xử lý.", 0),
                    f("Thanh ghi", "Bộ nhớ rất nhỏ, tốc độ cao nằm trong bộ xử lý để giữ dữ liệu đang xử lý.", 0),
                    f("Bộ đếm chương trình", "Thanh ghi giữ địa chỉ lệnh tiếp theo cần được lấy hoặc thực thi.", 0),
                    f("Thanh ghi lệnh", "Thanh ghi giữ lệnh hiện tại sau khi được nạp vào bộ xử lý.", 0),
                    f("ISA", "Tập lệnh và quy ước kiến trúc nhìn thấy bởi phần mềm máy.", 0),
                    f("Chu trình lệnh", "Các bước lấy lệnh, giải mã, thực thi và ghi kết quả.", 1),
                    f("Chế độ địa chỉ", "Quy tắc xác định toán hạng hoặc địa chỉ hiệu dụng của lệnh.", 1),
                    f("Điều khiển vi chương trình", "Tạo tín hiệu điều khiển từ các vi lệnh được lưu trong bộ nhớ điều khiển.", 1),
                    f("RISC", "Triết lý thiết kế dùng tập lệnh tương đối đơn giản và thường có dạng đều.", 1),
                    f("CISC", "Triết lý thiết kế cung cấp tập lệnh phong phú, một lệnh có thể thực hiện nhiều thao tác.", 1),
                    f("Đường ống lệnh", "Chia xử lý lệnh thành các giai đoạn để chồng lấp nhiều lệnh.", 2),
                    f("Hazard cấu trúc", "Xung đột do nhiều lệnh cần cùng một tài nguyên phần cứng tại một thời điểm.", 2),
                    f("Hazard dữ liệu", "Phụ thuộc giữa lệnh khiến toán hạng chưa sẵn sàng khi lệnh sau cần dùng.", 2),
                    f("Hazard điều khiển", "Bất định luồng lệnh do nhánh hoặc lệnh thay đổi bộ đếm chương trình.", 2),
                    f("Forwarding", "Chuyển trực tiếp kết quả giữa các giai đoạn đường ống để giảm chờ.", 2),
                    f("Stall", "Chu kỳ chờ được chèn vào đường ống để xử lý phụ thuộc hoặc xung đột.", 2),
                    f("Tính cục bộ theo thời gian", "Dữ liệu hoặc lệnh vừa truy cập có khả năng được truy cập lại sớm.", 2),
                    f("Tính cục bộ theo không gian", "Địa chỉ gần vị trí vừa truy cập có khả năng được truy cập trong tương lai.", 2),
                    f("Cache hit", "Dữ liệu cần truy cập được tìm thấy trong cache.", 2),
                    f("Tỉ lệ hit", "Tỉ lệ truy cập cache thành công trên tổng số lần truy cập.", 2),
                    f("Ánh xạ cache trực tiếp", "Mỗi khối bộ nhớ chính chỉ có thể đặt vào một dòng cache xác định.", 2),
                    f("Độ trễ", "Thời gian cần để hoàn thành một thao tác hoặc nhận được kết quả.", 3),
                    f("Thông lượng", "Số lượng công việc hoàn thành trong một đơn vị thời gian.", 3),
                    f("Ngắt phần cứng", "Sự kiện từ thiết bị yêu cầu CPU phục vụ mà không phải chờ polling liên tục.", 3),
                    f("Bus", "Đường truyền dùng chung để trao đổi dữ liệu, địa chỉ hoặc tín hiệu điều khiển.", 3),
                    f("DMA", "Cơ chế truyền dữ liệu giữa thiết bị và bộ nhớ với ít can thiệp của CPU.", 3),
                    f("Tăng tốc Amdahl", "Giới hạn cải thiện hiệu năng do phần chương trình không thể song song hóa.", 3),
                    f("CPI", "Số chu kỳ xung nhịp trung bình cần để thực hiện một lệnh.", 3),
                    f("Tần số xung nhịp", "Số chu kỳ đồng hồ của bộ xử lý trong một giây.", 3),
                    f("Bộ nhớ chính", "Bộ nhớ làm việc chứa chương trình và dữ liệu đang được CPU sử dụng.", 3),
                    f("Bộ nhớ chỉ đọc", "Bộ nhớ giữ nội dung không mất khi mất nguồn và thường chứa firmware.", 3),
                    f("Parity bit", "Bit bổ sung dùng để phát hiện một số lỗi thay đổi bit trong dữ liệu.", 3),
                    f("Dự đoán nhánh", "Kỹ thuật ước lượng hướng nhánh để giữ đường ống hoạt động liên tục.", 2),
                    f("Mã máy", "Biểu diễn nhị phân của lệnh mà bộ xử lý có thể giải mã trực tiếp.", 1),
                    f("Bộ giải mã lệnh", "Thành phần diễn giải mã lệnh và tạo các tín hiệu điều khiển tương ứng.", 1),
                    f("Phân cấp bộ nhớ", "Tổ chức nhiều tầng bộ nhớ khác nhau về dung lượng, tốc độ và chi phí.", 3)),

            bank("Công nghệ phần mềm",
                    f("Vòng đời phần mềm", "Chuỗi hoạt động từ xác định nhu cầu đến phát triển, vận hành và bảo trì.", 0),
                    f("Mô hình thác nước", "Quy trình tuần tự trong đó mỗi giai đoạn chính thường hoàn thành trước giai đoạn kế tiếp.", 0),
                    f("Phát triển lặp", "Cách tiếp cận xây dựng và cải tiến sản phẩm qua nhiều vòng ngắn.", 0),
                    f("Agile", "Nhóm nguyên tắc ưu tiên cộng tác, phản hồi sớm và thích ứng với thay đổi.", 0),
                    f("Yêu cầu chức năng", "Mô tả dịch vụ hoặc hành vi hệ thống phải cung cấp.", 0),
                    f("Yêu cầu phi chức năng", "Mô tả thuộc tính chất lượng hoặc ràng buộc của hệ thống.", 0),
                    f("Tiêu chí chấp nhận", "Điều kiện có thể kiểm chứng để xác định yêu cầu đã được đáp ứng.", 0),
                    f("User story", "Mô tả ngắn nhu cầu theo góc nhìn người dùng và giá trị mong muốn.", 0),
                    f("Backlog sản phẩm", "Danh sách ưu tiên các tính năng, cải tiến và công việc cần thực hiện.", 0),
                    f("Sprint", "Khoảng thời gian cố định để nhóm Scrum hoàn thành một mục tiêu khả dụng.", 0),
                    f("Sơ đồ use case", "Mô hình hóa tác nhân và các chức năng hệ thống cung cấp cho họ.", 1),
                    f("Sơ đồ lớp", "Mô tả lớp, thuộc tính, thao tác và quan hệ tĩnh giữa các lớp.", 1),
                    f("Sơ đồ tuần tự", "Mô tả thứ tự trao đổi thông điệp giữa các đối tượng theo thời gian.", 1),
                    f("Kiến trúc phần mềm", "Cấu trúc cấp cao của hệ thống cùng các thành phần và quan hệ giữa chúng.", 1),
                    f("Phân tách thành phần", "Chia hệ thống thành các phần có trách nhiệm và giao diện rõ ràng.", 1),
                    f("Độ kết dính cao", "Các phần trong module tập trung cùng phục vụ một trách nhiệm liên quan.", 1),
                    f("Ghép nối thấp", "Các module ít phụ thuộc trực tiếp vào chi tiết nội bộ của nhau.", 1),
                    f("Kiểm thử đơn vị", "Kiểm tra thành phần nhỏ trong phạm vi cô lập.", 2),
                    f("Kiểm thử tích hợp", "Kiểm tra tương tác và giao tiếp giữa các thành phần đã kết hợp.", 2),
                    f("Kiểm thử hệ thống", "Đánh giá hệ thống tích hợp so với yêu cầu đã xác định.", 2),
                    f("Kiểm thử chấp nhận", "Xác nhận sản phẩm đáp ứng nhu cầu và tiêu chí của người dùng hoặc khách hàng.", 2),
                    f("Kiểm thử hồi quy", "Chạy lại kiểm thử để phát hiện lỗi do thay đổi mới gây ra.", 2),
                    f("Kiểm thử hộp đen", "Thiết kế kiểm thử dựa trên đầu vào và đầu ra mà không xét cấu trúc bên trong.", 2),
                    f("Phân vùng tương đương", "Chia miền đầu vào thành các lớp dự kiến có hành vi tương tự.", 2),
                    f("Phân tích giá trị biên", "Ưu tiên kiểm thử các giá trị ở ranh giới miền đầu vào.", 2),
                    f("Tích hợp liên tục", "Tự động tích hợp và kiểm tra thay đổi thường xuyên trong kho mã chung.", 2),
                    f("Quản lý phiên bản", "Theo dõi lịch sử thay đổi và phối hợp chỉnh sửa mã nguồn.", 3),
                    f("Code review", "Đánh giá thay đổi mã bởi người khác trước hoặc sau khi tích hợp.", 3),
                    f("Refactoring", "Cải thiện thiết kế mã mà không thay đổi hành vi bên ngoài.", 3),
                    f("Quản lý cấu hình", "Kiểm soát phiên bản và trạng thái của các thành phần trong sản phẩm.", 3),
                    f("Quản lý rủi ro", "Nhận diện, đánh giá và lập phương án ứng phó với bất định của dự án.", 3),
                    f("Ước lượng công việc", "Dự đoán nỗ lực, thời gian hoặc nguồn lực cần thiết để hoàn thành phạm vi.", 3),
                    f("Nợ kỹ thuật", "Chi phí tương lai phát sinh từ lựa chọn triển khai thuận tiện nhưng kém bền vững.", 3),
                    f("Bảo trì phần mềm", "Sửa lỗi, thích nghi hoặc cải thiện phần mềm sau khi đưa vào sử dụng.", 3),
                    f("Triển khai phần mềm", "Đưa phiên bản đã xây dựng vào môi trường mục tiêu để người dùng sử dụng.", 3),
                    f("Quản lý lỗi", "Ghi nhận, phân loại, ưu tiên và theo dõi lỗi đến khi được xử lý.", 3),
                    f("Độ bao phủ kiểm thử", "Tỉ lệ các phần mã hoặc yêu cầu được thực thi bởi bộ kiểm thử.", 2),
                    f("Mốc phát hành", "Phiên bản được đóng gói và xác định để chuyển giao hoặc triển khai.", 3),
                    f("Đường cơ sở", "Phiên bản đã được phê duyệt làm căn cứ kiểm soát thay đổi tiếp theo.", 3),
                    f("Mô hình chữ V", "Quy trình liên kết từng giai đoạn phát triển với hoạt động kiểm thử tương ứng.", 0)),

            bank("Phân tích thiết kế hệ thống",
                    f("Bên liên quan", "Cá nhân hoặc tổ chức có ảnh hưởng hoặc chịu ảnh hưởng bởi hệ thống.", 0),
                    f("Phạm vi hệ thống", "Ranh giới xác định chức năng thuộc hệ thống và phần nằm ngoài hệ thống.", 0),
                    f("Thu thập yêu cầu", "Quá trình khai thác nhu cầu, quy tắc và ràng buộc từ các bên liên quan.", 0),
                    f("Phỏng vấn", "Kỹ thuật hỏi trực tiếp người liên quan để tìm hiểu quy trình và nhu cầu.", 0),
                    f("Quan sát nghiệp vụ", "Kỹ thuật tìm hiểu công việc bằng cách theo dõi hoạt động thực tế.", 0),
                    f("Yêu cầu chức năng", "Mô tả chức năng hoặc dịch vụ mà hệ thống cần thực hiện.", 0),
                    f("Yêu cầu phi chức năng", "Mô tả chất lượng, hiệu năng, bảo mật hoặc ràng buộc vận hành.", 0),
                    f("Tính khả thi", "Đánh giá giải pháp có thể thực hiện về kỹ thuật, kinh tế, vận hành và thời gian.", 0),
                    f("Đặc tả yêu cầu", "Tài liệu hóa yêu cầu theo cách rõ ràng, nhất quán và có thể kiểm chứng.", 0),
                    f("Truy vết yêu cầu", "Liên kết yêu cầu với nguồn, thiết kế, triển khai và kiểm thử tương ứng.", 0),
                    f("Tác nhân use case", "Vai trò bên ngoài tương tác với hệ thống để đạt mục tiêu.", 1),
                    f("Use case", "Mô tả chuỗi tương tác giữa tác nhân và hệ thống để đạt một mục tiêu.", 1),
                    f("Quan hệ include", "Quan hệ use case bắt buộc tái sử dụng hành vi chung của use case khác.", 1),
                    f("Quan hệ extend", "Quan hệ bổ sung hành vi có điều kiện cho một use case cơ sở.", 1),
                    f("Luồng thay thế", "Nhánh tương tác khác luồng chính, thường mô tả điều kiện hoặc lỗi.", 1),
                    f("Sơ đồ hoạt động", "Mô hình hóa luồng công việc, quyết định và hoạt động của quy trình.", 1),
                    f("Sơ đồ tuần tự", "Mô tả thông điệp giữa các đối tượng theo trình tự thời gian.", 1),
                    f("Quy trình nghiệp vụ", "Chuỗi hoạt động phối hợp để tạo ra kết quả có giá trị cho tổ chức.", 1),
                    f("Sơ đồ luồng dữ liệu", "Biểu diễn tiến trình, luồng dữ liệu, kho dữ liệu và tác nhân ngoài.", 1),
                    f("Từ điển dữ liệu", "Tập hợp định nghĩa thống nhất về các thành phần dữ liệu trong hệ thống.", 1),
                    f("Thực thể", "Đối tượng hoặc khái niệm cần lưu trữ dữ liệu và có thể phân biệt với đối tượng khác.", 1),
                    f("Thuộc tính", "Đặc điểm dữ liệu mô tả một thực thể hoặc mối quan hệ.", 1),
                    f("Khóa chính", "Thuộc tính hoặc nhóm thuộc tính định danh duy nhất mỗi bản ghi.", 1),
                    f("Khóa ngoại", "Thuộc tính tham chiếu đến khóa của bảng khác để biểu diễn liên kết.", 1),
                    f("Cardinality", "Số lượng thể hiện của một thực thể có thể liên kết với thực thể khác.", 1),
                    f("Chuẩn hóa dữ liệu", "Tổ chức quan hệ nhằm giảm dư thừa và bất thường khi cập nhật.", 1),
                    f("Kiến trúc hệ thống", "Cấu trúc các thành phần chính và cách chúng tương tác.", 2),
                    f("Giao diện người dùng", "Điểm tương tác qua đó người dùng nhập thông tin và nhận phản hồi từ hệ thống.", 2),
                    f("Nguyên mẫu giao diện", "Mô hình sớm dùng để khám phá và đánh giá luồng tương tác.", 2),
                    f("API", "Giao diện quy định cách các thành phần phần mềm trao đổi yêu cầu và dữ liệu.", 2),
                    f("Phân rã chức năng", "Chia chức năng lớn thành các chức năng nhỏ, dễ hiểu và quản lý.", 2),
                    f("Ma trận CRUD", "Bảng đối chiếu chức năng với thao tác tạo, đọc, cập nhật và xóa dữ liệu.", 2),
                    f("Kiểm thử chấp nhận", "Xác nhận hệ thống đáp ứng yêu cầu nghiệp vụ và điều kiện bàn giao.", 3),
                    f("Xác nhận yêu cầu", "Đảm bảo yêu cầu phản ánh đúng nhu cầu thực tế của người liên quan.", 3),
                    f("Chuyển đổi dữ liệu", "Di chuyển và biến đổi dữ liệu từ hệ thống cũ sang hệ thống mới.", 3),
                    f("Triển khai chuyển đổi", "Đưa hệ thống mới vào sử dụng theo kế hoạch giảm thiểu gián đoạn.", 3),
                    f("Đào tạo người dùng", "Giúp người sử dụng nắm được thao tác và quy trình trên hệ thống mới.", 3),
                    f("Đánh giá sau triển khai", "Đo mức độ hệ thống đạt mục tiêu và phát hiện vấn đề vận hành.", 3),
                    f("Quản lý thay đổi yêu cầu", "Đánh giá tác động, phê duyệt và theo dõi thay đổi trong phạm vi.", 3),
                    f("Quy tắc nghiệp vụ", "Điều kiện hoặc chính sách chi phối hoạt động và quyết định của tổ chức.", 0))
    );

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;

    public DefaultQuestionSeeder(SubjectRepository subjectRepository,
                                 ChapterRepository chapterRepository,
                                 QuestionRepository questionRepository) {
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public void seedForUser(User user) {
        for (CourseBank bank : COURSE_BANKS) {
            subjectRepository.findByUserIdAndName(user.getId(), bank.subjectName())
                    .ifPresent(subject -> seedCourse(user, subject, bank));
        }
    }

    private void seedCourse(User user, Subject subject, CourseBank bank) {
        if (questionRepository.countByUserIdAndSubjectIdAndStatus(
                user.getId(), subject.getId(), Question.Status.ACTIVE) >= MINIMUM_QUESTIONS_PER_COURSE) {
            return;
        }

        List<Chapter> chapters = chapterRepository.findBySubjectIdOrderByOrderIndexAscIdAsc(subject.getId());
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < bank.facts().size(); i++) {
            Fact fact = bank.facts().get(i);
            Question question = new Question();
            question.setUser(user);
            question.setSubject(subject);
            question.setChapter(chapters.isEmpty() ? null : chapters.get(Math.min(fact.chapterIndex(), chapters.size() - 1)));
            question.setContent("Phát biểu nào mô tả đúng khái niệm \"" + fact.concept() + "\"?");
            question.setExplanation(fact.answer() + "\n\n" + ATTRIBUTION);
            question.setDifficulty(Question.Difficulty.MEDIUM);
            question.setSource(Question.Source.MANUAL);
            question.setStatus(Question.Status.ACTIVE);

            List<String> options = new ArrayList<>(4);
            options.add(fact.answer());
            for (int offset = 1; options.size() < 4 && offset < bank.facts().size(); offset++) {
                String distractor = bank.facts().get((i + offset) % bank.facts().size()).answer();
                if (!options.contains(distractor)) {
                    options.add(distractor);
                }
            }
            Collections.shuffle(options, new Random(user.getId() * 1_000L + i));

            List<QuestionOption> questionOptions = new ArrayList<>(4);
            for (int optionIndex = 0; optionIndex < options.size(); optionIndex++) {
                QuestionOption option = new QuestionOption();
                option.setContent(options.get(optionIndex));
                option.setCorrect(options.get(optionIndex).equals(fact.answer()));
                option.setOptionOrder(optionIndex + 1);
                questionOptions.add(option);
            }
            question.replaceOptions(questionOptions);
            questions.add(question);
        }
        questionRepository.saveAll(questions);
    }

    private static CourseBank bank(String subjectName, Fact... facts) {
        return new CourseBank(subjectName, List.of(facts));
    }

    private static Fact f(String concept, String answer, int chapterIndex) {
        return new Fact(concept, answer, chapterIndex);
    }

    private record CourseBank(String subjectName, List<Fact> facts) {}
    private record Fact(String concept, String answer, int chapterIndex) {}
}
