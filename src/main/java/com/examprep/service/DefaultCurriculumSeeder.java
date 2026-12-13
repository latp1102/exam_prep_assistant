package com.examprep.service;

import com.examprep.entity.Chapter;
import com.examprep.entity.Lesson;
import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.LessonRepository;
import com.examprep.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DefaultCurriculumSeeder {

    private static final List<CoursePlan> CURRICULA = List.of(
            course("THPT - Toán",
                    chapter("Lớp 10 — Mệnh đề, tập hợp và hàm số", "Sử dụng ngôn ngữ toán học để mô tả quan hệ và mô hình hóa đại lượng.",
                            lesson("Mệnh đề và tập hợp", "Nhận biết mệnh đề, phép toán tập hợp và biểu diễn các tập số."),
                            lesson("Hàm số và đồ thị", "Xác định tập xác định, giá trị và đọc đồ thị hàm số bậc nhất, bậc hai.")),
                    chapter("Lớp 10 — Vectơ và hình học phẳng", "Vận dụng vectơ và các hệ thức lượng để giải quyết bài toán hình học.",
                            lesson("Vectơ và các phép toán", "Biểu diễn vectơ, thực hiện phép cộng, trừ và nhân vectơ với số."),
                            lesson("Hệ thức lượng trong tam giác", "Dùng định lý sin, cosin và công thức diện tích trong tam giác.")),
                    chapter("Lớp 10 — Thống kê và xác suất", "Thu thập, mô tả dữ liệu và tính xác suất trong các tình huống đơn giản.",
                            lesson("Các số đặc trưng của mẫu số liệu", "Tính và diễn giải số trung bình, trung vị, tứ phân vị và độ phân tán."),
                            lesson("Quy tắc đếm và xác suất", "Áp dụng quy tắc cộng, quy tắc nhân và xác suất cổ điển.")),
                    chapter("Lớp 11 — Hàm lượng giác và dãy số", "Mô hình hóa hiện tượng tuần hoàn và nhận biết quy luật của dãy số.",
                            lesson("Hàm số lượng giác", "Xác định chu kỳ, tập giá trị và đồ thị các hàm lượng giác cơ bản."),
                            lesson("Dãy số, cấp số cộng và cấp số nhân", "Mô tả dãy số và giải bài toán về số hạng, tổng các cấp số.")),
                    chapter("Lớp 11 — Giới hạn và đạo hàm", "Dùng giới hạn và đạo hàm để mô tả sự biến thiên của hàm số.",
                            lesson("Giới hạn và tính liên tục", "Tính giới hạn cơ bản và nhận biết tính liên tục tại một điểm."),
                            lesson("Đạo hàm và ý nghĩa", "Tính đạo hàm cơ bản, diễn giải hệ số góc tiếp tuyến và tốc độ biến thiên.")),
                    chapter("Lớp 11 — Hình học không gian", "Lập luận về quan hệ song song, vuông góc trong không gian.",
                            lesson("Đường thẳng và mặt phẳng", "Nhận biết và chứng minh các quan hệ song song trong không gian."),
                            lesson("Quan hệ vuông góc", "Xác định góc, khoảng cách và áp dụng điều kiện vuông góc.")),
                    chapter("Lớp 12 — Ứng dụng đạo hàm", "Khảo sát hàm số và giải các bài toán tối ưu ở mức phổ thông.",
                            lesson("Tính đơn điệu và cực trị", "Dùng dấu đạo hàm để xác định khoảng đơn điệu và điểm cực trị."),
                            lesson("Giá trị lớn nhất, nhỏ nhất và đồ thị", "Khảo sát, phác họa đồ thị và giải bài toán tối ưu đơn giản.")),
                    chapter("Lớp 12 — Nguyên hàm và tích phân", "Liên hệ phép tính tích phân với diện tích và thể tích.",
                            lesson("Nguyên hàm và tích phân", "Tìm nguyên hàm, tính tích phân xác định bằng các phương pháp cơ bản."),
                            lesson("Ứng dụng tích phân", "Tính diện tích hình phẳng và thể tích khối tròn xoay trong trường hợp cơ bản.")),
                    chapter("Lớp 12 — Xác suất và hình học tọa độ", "Vận dụng xác suất có điều kiện và phương pháp tọa độ trong không gian.",
                            lesson("Xác suất có điều kiện", "Nhận biết biến cố độc lập và tính xác suất có điều kiện."),
                            lesson("Tọa độ trong không gian", "Biểu diễn điểm, vectơ, đường thẳng và mặt phẳng trong hệ tọa độ Oxyz."))),
            course("THPT - Ngữ văn",
                    chapter("Lớp 10 — Đọc hiểu văn bản", "Đọc có mục đích và nhận diện đặc trưng thể loại, ngôn ngữ.",
                            lesson("Đọc văn bản tự sự và thơ", "Xác định chủ đề, người kể chuyện, hình ảnh và mạch cảm xúc."),
                            lesson("Đọc văn bản thông tin", "Nhận diện luận điểm, dữ kiện, phương tiện phi ngôn ngữ và độ tin cậy.")),
                    chapter("Lớp 10 — Tiếng Việt và tạo lập văn bản", "Sử dụng tiếng Việt chuẩn xác và tạo lập văn bản theo yêu cầu.",
                            lesson("Từ vựng, ngữ pháp và biện pháp tu từ", "Phân tích tác dụng của lựa chọn từ ngữ và cấu trúc câu."),
                            lesson("Viết bài nghị luận", "Xây dựng luận đề, luận điểm, dẫn chứng và bố cục mạch lạc.")),
                    chapter("Lớp 10 — Giao tiếp và trình bày", "Trao đổi, lắng nghe và trình bày quan điểm có căn cứ.",
                            lesson("Thảo luận về vấn đề xã hội", "Nêu quan điểm, phản hồi ý kiến và sử dụng bằng chứng phù hợp."),
                            lesson("Thuyết trình và nghe hiểu", "Tổ chức bài nói, sử dụng phương tiện hỗ trợ và ghi nhận ý chính.")),
                    chapter("Lớp 11 — Đọc hiểu theo thể loại", "Phân tích sâu hơn đặc điểm nghệ thuật và giá trị của văn bản.",
                            lesson("Đọc thơ và văn bản kịch", "Phân tích hình tượng, giọng điệu, xung đột và hiệu quả biểu đạt."),
                            lesson("Đọc truyện và ký", "Đánh giá nhân vật, điểm nhìn, chi tiết và cấu trúc tự sự.")),
                    chapter("Lớp 11 — Nghị luận và nghiên cứu", "Viết lập luận có cấu trúc và sử dụng nguồn thông tin phù hợp.",
                            lesson("Nghị luận văn học", "Phân tích chi tiết nghệ thuật để làm rõ nhận định về tác phẩm."),
                            lesson("Bài nghiên cứu ngắn", "Đặt câu hỏi, chọn nguồn, ghi chú và trích dẫn nhất quán.")),
                    chapter("Lớp 11 — Thực hành tiếng Việt", "Điều chỉnh ngôn ngữ theo mục đích, đối tượng và ngữ cảnh.",
                            lesson("Liên kết và mạch lạc", "Sử dụng phép liên kết và tổ chức đoạn văn logic."),
                            lesson("Phong cách và sắc thái biểu đạt", "Lựa chọn cách diễn đạt phù hợp với tình huống giao tiếp.")),
                    chapter("Lớp 12 — Đọc hiểu và đánh giá", "Đánh giá nội dung, hình thức và quan điểm trong văn bản.",
                            lesson("Đọc đối chiếu văn bản", "So sánh cách thể hiện chủ đề và quan điểm giữa các văn bản."),
                            lesson("Đánh giá lập luận và thông tin", "Phân biệt luận cứ, ý kiến và thông tin cần kiểm chứng.")),
                    chapter("Lớp 12 — Viết và hoàn thiện văn bản", "Tạo lập văn bản độc lập, có lập luận và bằng chứng xác đáng.",
                            lesson("Viết bài nghị luận tổng hợp", "Kết hợp phân tích và lập luận để bảo vệ một nhận định."),
                            lesson("Biên tập và hoàn thiện", "Rà soát cấu trúc, dẫn chứng, diễn đạt và lỗi tiếng Việt.")),
                    chapter("Lớp 12 — Giao tiếp học thuật", "Trình bày, phản biện và tổng hợp thông tin trong học tập.",
                            lesson("Trình bày quan điểm", "Xây dựng bài nói có luận điểm, dẫn chứng và kết luận rõ ràng."),
                            lesson("Phản biện và tổng hợp", "Đặt câu hỏi, đánh giá phản hồi và tổng hợp nhiều nguồn ý kiến."))),
            course("THPT - Tiếng Anh",
                    chapter("Lớp 10 — Giao tiếp và nền tảng ngôn ngữ", "Phát triển vốn từ, cấu trúc cơ bản và khả năng giao tiếp quen thuộc.",
                            lesson("Từ vựng theo chủ đề đời sống", "Dùng từ vựng về bản thân, trường học, cộng đồng và môi trường."),
                            lesson("Ngữ pháp nền tảng", "Vận dụng các thì cơ bản, dạng từ và cấu trúc câu thông dụng.")),
                    chapter("Lớp 10 — Đọc và nghe", "Khai thác ý chính, chi tiết và thái độ từ văn bản ngắn.",
                            lesson("Đọc tìm ý và thông tin", "Dùng kỹ thuật skimming, scanning để xác định ý chính và chi tiết."),
                            lesson("Nghe hội thoại và thông báo", "Nhận diện chủ đề, mục đích và thông tin cụ thể khi nghe.")),
                    chapter("Lớp 10 — Nói và viết", "Tạo thông điệp ngắn, dễ hiểu và phù hợp tình huống.",
                            lesson("Hội thoại theo tình huống", "Đặt câu hỏi, phản hồi và duy trì hội thoại trong bối cảnh quen thuộc."),
                            lesson("Viết đoạn văn ngắn", "Viết đoạn có câu chủ đề, ý hỗ trợ và liên từ cơ bản.")),
                    chapter("Lớp 11 — Mở rộng vốn từ và cấu trúc", "Mở rộng ngôn ngữ để diễn đạt ý kiến và nguyên nhân.",
                            lesson("Từ vựng học thuật theo chủ đề", "Sử dụng từ vựng về xã hội, khoa học và định hướng nghề nghiệp."),
                            lesson("Câu phức và cấu trúc diễn đạt", "Vận dụng mệnh đề quan hệ, câu điều kiện và câu bị động.")),
                    chapter("Lớp 11 — Đọc hiểu và nghe suy luận", "Suy luận ý nghĩa, thái độ và quan hệ thông tin.",
                            lesson("Đọc văn bản đa dạng", "Xác định lập luận, tham chiếu và nghĩa từ theo ngữ cảnh."),
                            lesson("Nghe phỏng vấn và thảo luận", "Tóm tắt ý kiến, quan điểm và mối quan hệ giữa người nói.")),
                    chapter("Lớp 11 — Viết và thuyết trình", "Tổ chức bài viết và bài nói có luận điểm, ví dụ.",
                            lesson("Viết email và bài luận", "Tổ chức đoạn văn, dùng liên từ và điều chỉnh văn phong."),
                            lesson("Thuyết trình ngắn", "Trình bày luận điểm, minh họa bằng ví dụ và trả lời câu hỏi.")),
                    chapter("Lớp 12 — Ngôn ngữ và giao tiếp nâng cao", "Sử dụng ngôn ngữ linh hoạt trong học tập và môi trường nghề nghiệp.",
                            lesson("Từ vựng và kết hợp từ", "Chọn kết hợp từ tự nhiên và diễn đạt sắc thái chính xác."),
                            lesson("Ngữ pháp trong văn cảnh", "Kết hợp cấu trúc câu để diễn đạt giả định, nhấn mạnh và quan điểm.")),
                    chapter("Lớp 12 — Đọc và nghe học thuật", "Tổng hợp thông tin và đánh giá quan điểm từ nguồn nghe/đọc.",
                            lesson("Đọc lập luận và dữ liệu", "Phân tích luận điểm, bằng chứng và giới hạn của thông tin."),
                            lesson("Nghe bài nói và phỏng vấn", "Ghi chú, tổng hợp ý chính và phân biệt ý kiến với sự kiện.")),
                    chapter("Lớp 12 — Viết và giao tiếp ứng dụng", "Hoàn thiện văn bản và giao tiếp tiếng Anh trong bối cảnh thực tế.",
                            lesson("Viết bài luận có lập luận", "Lập dàn ý, phát triển luận điểm và tự hiệu đính bài viết."),
                            lesson("Phỏng vấn và trao đổi học thuật", "Trình bày năng lực, nêu câu hỏi và phản hồi lịch sự."))),
            course("THPT - Vật lý",
                    chapter("Lớp 10 — Đo lường và chuyển động", "Mô tả chuyển động bằng đại lượng vật lý và dữ liệu đo.",
                            lesson("Đơn vị và sai số phép đo", "Chọn dụng cụ, đơn vị và ước lượng sai số trong phép đo."),
                            lesson("Chuyển động thẳng", "Phân tích đồ thị, vận tốc và gia tốc của chuyển động thẳng.")),
                    chapter("Lớp 10 — Lực và năng lượng", "Giải thích tác dụng của lực và sự chuyển hóa năng lượng.",
                            lesson("Các định luật Newton", "Vẽ sơ đồ lực và vận dụng định luật Newton vào tình huống đơn giản."),
                            lesson("Công, công suất và năng lượng", "Tính công, công suất và phân tích bảo toàn năng lượng.")),
                    chapter("Lớp 10 — Động lượng và chuyển động tròn", "Phân tích tương tác, va chạm và chuyển động theo quỹ đạo cong.",
                            lesson("Động lượng và va chạm", "Áp dụng định luật bảo toàn động lượng trong hệ cô lập."),
                            lesson("Chuyển động tròn", "Liên hệ tốc độ góc, gia tốc hướng tâm và lực hướng tâm.")),
                    chapter("Lớp 11 — Dao động và sóng", "Mô tả dao động tuần hoàn và sự lan truyền sóng.",
                            lesson("Dao động điều hòa", "Đọc đồ thị và liên hệ biên độ, chu kỳ, tần số, pha."),
                            lesson("Sóng cơ và âm", "Giải thích bước sóng, giao thoa cơ bản và đặc trưng âm.")),
                    chapter("Lớp 11 — Điện trường và dòng điện", "Phân tích tương tác điện và mạch điện một chiều.",
                            lesson("Điện tích và điện trường", "Mô tả lực điện, cường độ điện trường và điện thế."),
                            lesson("Dòng điện và mạch điện", "Vận dụng định luật Ohm và quy tắc mạch điện đơn giản.")),
                    chapter("Lớp 11 — Từ trường và cảm ứng", "Nhận biết tác dụng từ và hiện tượng cảm ứng điện từ.",
                            lesson("Từ trường và lực từ", "Xác định chiều lực từ và mô tả từ trường quanh dòng điện."),
                            lesson("Cảm ứng điện từ", "Giải thích suất điện động cảm ứng và nguyên tắc máy phát điện.")),
                    chapter("Lớp 12 — Điện từ trường và dòng điện xoay chiều", "Phân tích sự biến thiên của trường điện từ và mạch xoay chiều.",
                            lesson("Điện từ trường và sóng điện từ", "Mô tả sự lan truyền sóng điện từ và ứng dụng truyền tin."),
                            lesson("Mạch điện xoay chiều", "Phân tích các đại lượng hiệu dụng và công suất mạch xoay chiều.")),
                    chapter("Lớp 12 — Vật lý hạt nhân", "Mô tả cấu tạo hạt nhân, phóng xạ và phản ứng hạt nhân.",
                            lesson("Hạt nhân và độ hụt khối", "Liên hệ năng lượng liên kết với độ bền vững hạt nhân."),
                            lesson("Phóng xạ và phản ứng hạt nhân", "Tính chu kỳ bán rã và phân tích ứng dụng, an toàn bức xạ.")),
                    chapter("Lớp 12 — Quang học và ứng dụng", "Liên hệ mô hình vật lý với thiết bị quang học và công nghệ.",
                            lesson("Sóng ánh sáng", "Mô tả giao thoa, nhiễu xạ và phổ ánh sáng ở mức định tính."),
                            lesson("Lượng tử ánh sáng", "Giải thích một số hiện tượng quang điện và ứng dụng cảm biến."))),
            course("THPT - Hóa học",
                    chapter("Lớp 10 — Nguyên tử và bảng tuần hoàn", "Liên hệ cấu tạo nguyên tử với vị trí và tính chất nguyên tố.",
                            lesson("Cấu tạo nguyên tử", "Mô tả hạt cơ bản, lớp electron và cấu hình electron đơn giản."),
                            lesson("Bảng tuần hoàn", "Dự đoán xu hướng bán kính, độ âm điện và tính kim loại.")),
                    chapter("Lớp 10 — Liên kết và phản ứng hóa học", "Giải thích sự hình thành liên kết và biểu diễn phản ứng.",
                            lesson("Liên kết hóa học", "Phân biệt liên kết ion, cộng hóa trị và liên kết hydrogen."),
                            lesson("Phản ứng oxi hóa - khử", "Xác định số oxi hóa và cân bằng phản ứng đơn giản.")),
                    chapter("Lớp 10 — Tốc độ phản ứng và nhóm halogen", "Mô tả yếu tố ảnh hưởng đến phản ứng và tính chất halogen.",
                            lesson("Tốc độ phản ứng", "Giải thích ảnh hưởng của nồng độ, nhiệt độ, diện tích và xúc tác."),
                            lesson("Halogen và hợp chất", "So sánh tính chất cơ bản và vận dụng kiến thức về chlorine.")),
                    chapter("Lớp 11 — Cân bằng hóa học", "Phân tích trạng thái cân bằng và các yếu tố làm dịch chuyển cân bằng.",
                            lesson("Cân bằng thuận nghịch", "Biểu diễn hằng số cân bằng và giải thích cân bằng động."),
                            lesson("Sự điện li và cân bằng trong dung dịch", "Phân tích acid, base, pH và phản ứng trao đổi ion.")),
                    chapter("Lớp 11 — Nitrogen, sulfur và hợp chất", "Liên hệ tính chất nguyên tố với ứng dụng và tác động môi trường.",
                            lesson("Nitrogen và hợp chất", "Mô tả tính chất, điều chế và ứng dụng của ammonia, muối ammonium."),
                            lesson("Sulfur và hợp chất", "Giải thích tính chất cơ bản của sulfur, sulfur dioxide và sulfuric acid.")),
                    chapter("Lớp 11 — Đại cương hóa học hữu cơ", "Nhận biết cấu trúc và phân loại hợp chất hữu cơ.",
                            lesson("Công thức và cấu tạo hợp chất hữu cơ", "Phân tích công thức phân tử, cấu tạo và đồng phân cơ bản."),
                            lesson("Hydrocarbon", "So sánh cấu tạo và phản ứng đặc trưng của alkane, alkene, alkyne.")),
                    chapter("Lớp 12 — Ester, lipid và carbohydrate", "Liên hệ cấu tạo nhóm chức với tính chất và phản ứng hữu cơ.",
                            lesson("Ester và chất béo", "Nhận biết nhóm chức ester và mô tả phản ứng thủy phân, xà phòng hóa."),
                            lesson("Carbohydrate", "Phân biệt tính chất cơ bản của glucose, fructose, saccharose và tinh bột.")),
                    chapter("Lớp 12 — Hợp chất chứa nitrogen và polymer", "Phân tích hợp chất sinh học và vật liệu polymer.",
                            lesson("Amine, amino acid và protein", "Nhận diện nhóm chức và giải thích một số phản ứng đặc trưng."),
                            lesson("Polymer và vật liệu", "Phân loại polymer, liên hệ cấu trúc với ứng dụng và tái chế.")),
                    chapter("Lớp 12 — Kim loại và hóa học môi trường", "Vận dụng kiến thức điện hóa, kim loại và sử dụng hóa chất an toàn.",
                            lesson("Điện hóa và pin", "Mô tả quá trình oxi hóa - khử trong pin điện hóa và ăn mòn."),
                            lesson("Kim loại và môi trường", "Liên hệ điều chế, sử dụng kim loại với an toàn và tác động môi trường."))),
            course("THPT - Sinh học",
                    chapter("Lớp 10 — Tế bào và thế giới sống", "Mô tả tổ chức sống và cấu trúc tế bào.",
                            lesson("Các cấp tổ chức của thế giới sống", "Phân biệt các cấp tổ chức và đặc điểm chung của sinh vật."),
                            lesson("Cấu trúc tế bào", "So sánh tế bào nhân sơ, nhân thực và chức năng bào quan.")),
                    chapter("Lớp 10 — Trao đổi chất và năng lượng", "Giải thích chuyển hóa vật chất và năng lượng trong tế bào.",
                            lesson("Enzyme và chuyển hóa", "Giải thích vai trò enzyme và các yếu tố ảnh hưởng hoạt tính."),
                            lesson("Quang hợp và hô hấp tế bào", "Mô tả nguyên liệu, sản phẩm và ý nghĩa của hai quá trình.")),
                    chapter("Lớp 10 — Sinh trưởng và vi sinh vật", "Phân tích chu kỳ tế bào và ứng dụng vi sinh vật.",
                            lesson("Chu kỳ tế bào và phân bào", "Trình bày các giai đoạn chu kỳ tế bào và ý nghĩa phân bào."),
                            lesson("Vi sinh vật và ứng dụng", "Mô tả sinh trưởng vi sinh vật và ứng dụng trong đời sống.")),
                    chapter("Lớp 11 — Sinh lý thực vật", "Giải thích các quá trình sống và đáp ứng ở thực vật.",
                            lesson("Dinh dưỡng và vận chuyển ở thực vật", "Mô tả hấp thụ nước, khoáng và vận chuyển trong cây."),
                            lesson("Quang hợp và hô hấp thực vật", "Phân tích yếu tố ảnh hưởng và vai trò sinh thái của các quá trình.")),
                    chapter("Lớp 11 — Sinh lý động vật", "Liên hệ cơ quan và hệ cơ quan với chức năng sống.",
                            lesson("Tiêu hóa, hô hấp và tuần hoàn", "So sánh cơ chế trao đổi chất ở một số nhóm động vật."),
                            lesson("Thần kinh, nội tiết và bài tiết", "Mô tả điều hòa hoạt động và duy trì cân bằng nội môi.")),
                    chapter("Lớp 11 — Sinh trưởng, phát triển và sinh sản", "Phân tích điều hòa phát triển và các hình thức sinh sản.",
                            lesson("Sinh trưởng và phát triển", "Nhận biết giai đoạn phát triển và các yếu tố điều hòa."),
                            lesson("Sinh sản và sức khỏe", "So sánh hình thức sinh sản và liên hệ sức khỏe sinh sản.")),
                    chapter("Lớp 12 — Di truyền học", "Giải thích sự truyền đạt và biến đổi thông tin di truyền.",
                            lesson("Gene, DNA và biểu hiện gene", "Mô tả nhân đôi, phiên mã, dịch mã và điều hòa biểu hiện gene."),
                            lesson("Quy luật di truyền", "Vận dụng quy luật di truyền để giải bài tập cơ bản.")),
                    chapter("Lớp 12 — Di truyền quần thể và tiến hóa", "Phân tích biến đổi tần số allele và cơ chế tiến hóa.",
                            lesson("Di truyền học quần thể", "Tính tần số allele và nhận biết trạng thái cân bằng di truyền."),
                            lesson("Bằng chứng và cơ chế tiến hóa", "Phân tích chọn lọc tự nhiên, đột biến và các yếu tố tiến hóa.")),
                    chapter("Lớp 12 — Sinh thái và môi trường", "Giải thích tương tác sinh thái và đề xuất bảo tồn.",
                            lesson("Quần thể, quần xã và hệ sinh thái", "Phân tích quan hệ sinh thái, dòng năng lượng và chu trình vật chất."),
                            lesson("Đa dạng sinh học và phát triển bền vững", "Đánh giá tác động con người và đề xuất biện pháp bảo tồn."))),
            course("THPT - Lịch sử",
                    chapter("Lớp 10 — Nhận thức lịch sử và văn minh", "Sử dụng tư liệu lịch sử và nhận biết đặc trưng văn minh.",
                            lesson("Sử liệu và phương pháp tìm hiểu lịch sử", "Phân loại tư liệu, đánh giá nguồn và lập luận dựa trên bằng chứng."),
                            lesson("Một số nền văn minh cổ đại", "So sánh thành tựu và điều kiện hình thành các nền văn minh.")),
                    chapter("Lớp 10 — Các cuộc cách mạng và chuyển biến", "Giải thích biến đổi xã hội qua các cuộc cách mạng lớn.",
                            lesson("Cách mạng công nghiệp", "Phân tích nguyên nhân và tác động kinh tế - xã hội."),
                            lesson("Cách mạng tư sản và quốc gia hiện đại", "Liên hệ tư tưởng, biến đổi chính trị và hình thành nhà nước.")),
                    chapter("Lớp 10 — Lịch sử khu vực và Việt Nam", "Nhận biết tiến trình lịch sử khu vực và các nhà nước Việt Nam.",
                            lesson("Văn minh và giao lưu khu vực", "Mô tả giao lưu văn hóa, thương mại và ảnh hưởng giữa các khu vực."),
                            lesson("Nhà nước và xã hội Việt Nam thời kỳ đầu", "Khái quát quá trình hình thành nhà nước và bản sắc văn hóa.")),
                    chapter("Lớp 11 — Thế giới cận đại", "Phân tích chủ nghĩa đế quốc và các biến động đầu thế kỷ XX.",
                            lesson("Chủ nghĩa đế quốc và phong trào giải phóng", "Giải thích cạnh tranh thuộc địa và sự phát triển phong trào dân tộc."),
                            lesson("Chiến tranh thế giới thứ nhất", "Đánh giá nguyên nhân, diễn biến chính và hệ quả chiến tranh.")),
                    chapter("Lớp 11 — Cách mạng và chiến tranh thế giới", "Liên hệ cách mạng, trật tự quốc tế và chiến tranh.",
                            lesson("Cách mạng và nhà nước mới", "Phân tích bối cảnh và tác động của một số cuộc cách mạng thế kỷ XX."),
                            lesson("Chiến tranh thế giới thứ hai", "Lý giải nguyên nhân, bước ngoặt và hậu quả toàn cầu.")),
                    chapter("Lớp 11 — Lịch sử Việt Nam cận đại", "Nhận thức các phong trào và biến đổi xã hội Việt Nam cận đại.",
                            lesson("Việt Nam trước các biến động hiện đại", "Phân tích bối cảnh chính trị, kinh tế và xã hội."),
                            lesson("Phong trào yêu nước và độc lập", "So sánh mục tiêu, lực lượng và phương thức của các phong trào.")),
                    chapter("Lớp 12 — Trật tự thế giới hiện đại", "Phân tích hình thành trật tự quốc tế và các xu hướng toàn cầu.",
                            lesson("Trật tự thế giới sau chiến tranh", "Mô tả sự hình thành các thể chế và quan hệ quốc tế."),
                            lesson("Chiến tranh lạnh và thế giới đa cực", "Đánh giá cạnh tranh, hòa dịu và chuyển biến trật tự thế giới.")),
                    chapter("Lớp 12 — Việt Nam trong thế kỷ XX", "Khái quát tiến trình giành độc lập, thống nhất và xây dựng đất nước.",
                            lesson("Đấu tranh giành độc lập", "Phân tích bối cảnh, lực lượng và các mốc phát triển chính."),
                            lesson("Thống nhất và đổi mới", "Đánh giá thành tựu, khó khăn và chuyển biến trong thời kỳ đổi mới.")),
                    chapter("Lớp 12 — Lịch sử địa phương và di sản", "Khai thác di sản và vận dụng lịch sử vào trách nhiệm công dân.",
                            lesson("Di sản và ký ức lịch sử", "Đánh giá giá trị tư liệu, di tích và trách nhiệm bảo tồn."),
                            lesson("Dự án tìm hiểu lịch sử", "Đặt câu hỏi nghiên cứu, thu thập nguồn và trình bày kết quả."))),
            course("THPT - Địa lý",
                    chapter("Lớp 10 — Địa lý tự nhiên đại cương", "Giải thích các thành phần và quy luật của môi trường tự nhiên.",
                            lesson("Bản đồ và phương pháp biểu hiện", "Đọc bản đồ, tỷ lệ, tọa độ và lựa chọn phương pháp biểu hiện."),
                            lesson("Khí quyển, thủy quyển và địa hình", "Liên hệ các quá trình tự nhiên với phân bố khí hậu và địa hình.")),
                    chapter("Lớp 10 — Dân cư và các ngành kinh tế", "Phân tích phân bố dân cư và tổ chức sản xuất.",
                            lesson("Dân số và đô thị hóa", "Đọc số liệu dân số, cơ cấu và xu hướng đô thị hóa."),
                            lesson("Nông nghiệp, công nghiệp và dịch vụ", "So sánh điều kiện, phân bố và vai trò các ngành kinh tế.")),
                    chapter("Lớp 10 — Môi trường và phát triển bền vững", "Đánh giá mối quan hệ giữa tài nguyên, môi trường và phát triển.",
                            lesson("Tài nguyên và biến đổi môi trường", "Nhận diện áp lực lên tài nguyên và hệ sinh thái."),
                            lesson("Phát triển bền vững", "Đề xuất giải pháp sử dụng tài nguyên có trách nhiệm.")),
                    chapter("Lớp 11 — Địa lý khu vực và quốc gia", "So sánh đặc điểm tự nhiên, dân cư và kinh tế giữa các khu vực.",
                            lesson("Các khu vực kinh tế lớn", "Phân tích vị trí và vai trò của các trung tâm kinh tế."),
                            lesson("Dân cư và đô thị hóa thế giới", "Đánh giá phân bố dân cư và các vấn đề đô thị.")),
                    chapter("Lớp 11 — Toàn cầu hóa và kinh tế thế giới", "Giải thích liên kết kinh tế và sự khác biệt phát triển.",
                            lesson("Toàn cầu hóa và thương mại", "Phân tích luồng thương mại, đầu tư và vai trò tổ chức quốc tế."),
                            lesson("Phát triển và bất bình đẳng", "Đọc chỉ số phát triển và giải thích chênh lệch giữa các quốc gia.")),
                    chapter("Lớp 11 — Địa lý Việt Nam khái quát", "Mô tả vị trí, lãnh thổ và nguồn lực phát triển của Việt Nam.",
                            lesson("Vị trí địa lý và tự nhiên Việt Nam", "Liên hệ vị trí, địa hình và khí hậu với phân hóa tự nhiên."),
                            lesson("Dân cư và các vùng kinh tế", "Phân tích phân bố dân cư và đặc trưng vùng.")),
                    chapter("Lớp 12 — Địa lý tự nhiên Việt Nam", "Phân tích tài nguyên, thiên tai và phân hóa lãnh thổ Việt Nam.",
                            lesson("Địa hình, khí hậu và sông ngòi", "Giải thích quy luật phân hóa và tác động đến đời sống."),
                            lesson("Tài nguyên, thiên tai và bảo tồn", "Đề xuất cách giảm rủi ro và bảo vệ tài nguyên.")),
                    chapter("Lớp 12 — Địa lý dân cư và kinh tế Việt Nam", "Đánh giá biến đổi dân số, ngành và lãnh thổ kinh tế.",
                            lesson("Dân cư, lao động và đô thị", "Phân tích cơ cấu dân số, việc làm và đô thị hóa."),
                            lesson("Chuyển dịch cơ cấu kinh tế", "Giải thích biến đổi ngành, vùng và hội nhập kinh tế.")),
                    chapter("Lớp 12 — Các vùng kinh tế và kỹ năng địa lý", "So sánh thế mạnh vùng và sử dụng dữ liệu địa lý.",
                            lesson("Thế mạnh và liên kết vùng", "Phân tích điều kiện, ngành chủ lực và liên kết các vùng."),
                            lesson("Thực hành bản đồ, biểu đồ và số liệu", "Chọn cách biểu diễn phù hợp và rút ra nhận xét có căn cứ."))),
            course("THPT - Tin học",
                    chapter("Lớp 10 — Máy tính và dữ liệu số", "Sử dụng máy tính, dữ liệu và công cụ số an toàn.",
                            lesson("Hệ thống máy tính và dữ liệu", "Mô tả thành phần máy tính, biểu diễn và lưu trữ dữ liệu."),
                            lesson("Tìm kiếm và đánh giá thông tin", "Tìm, kiểm chứng và trích dẫn thông tin số có trách nhiệm.")),
                    chapter("Lớp 10 — Mạng và an toàn số", "Khai thác mạng máy tính và bảo vệ dữ liệu cá nhân.",
                            lesson("Mạng máy tính và Internet", "Giải thích dịch vụ mạng và nguyên tắc trao đổi dữ liệu."),
                            lesson("An toàn, quyền riêng tư và ứng xử số", "Nhận diện rủi ro, bảo vệ tài khoản và tôn trọng bản quyền.")),
                    chapter("Lớp 10 — Tư duy thuật toán", "Biểu diễn quy trình giải quyết vấn đề bằng thuật toán.",
                            lesson("Phân rã bài toán và thuật toán", "Chia bài toán thành bước và biểu diễn bằng lưu đồ hoặc giả mã."),
                            lesson("Lập trình cơ bản", "Viết chương trình đơn giản với biến, điều kiện và vòng lặp.")),
                    chapter("Lớp 11 — Lập trình và cấu trúc dữ liệu", "Phát triển chương trình có cấu trúc và kiểm thử.",
                            lesson("Hàm và cấu trúc dữ liệu cơ bản", "Tổ chức chương trình bằng hàm và xử lý danh sách dữ liệu."),
                            lesson("Kiểm thử và sửa lỗi", "Thiết kế ca kiểm thử và truy vết lỗi trong chương trình.")),
                    chapter("Lớp 11 — Dữ liệu và cơ sở dữ liệu", "Tổ chức, truy vấn và trực quan hóa dữ liệu.",
                            lesson("Mô hình dữ liệu và bảng", "Thiết kế bảng, khóa và quan hệ cho bài toán nhỏ."),
                            lesson("Truy vấn và phân tích dữ liệu", "Lọc, tổng hợp dữ liệu và trình bày kết quả rõ ràng.")),
                    chapter("Lớp 11 — Mạng và sản phẩm số", "Thiết kế sản phẩm số có cân nhắc tính dễ dùng và an toàn.",
                            lesson("Dịch vụ web và điện toán đám mây", "Mô tả cách hoạt động của dịch vụ web và lưu trữ đám mây."),
                            lesson("Thiết kế và đánh giá sản phẩm số", "Xây dựng nguyên mẫu và đánh giá theo yêu cầu người dùng.")),
                    chapter("Lớp 12 — Khoa học dữ liệu và trí tuệ nhân tạo", "Hiểu quy trình dữ liệu và giới hạn của hệ thống AI.",
                            lesson("Thu thập và làm sạch dữ liệu", "Đánh giá chất lượng dữ liệu và xử lý dữ liệu thiếu, sai lệch."),
                            lesson("Mô hình AI và trách nhiệm", "Mô tả học máy ở mức khái niệm và nhận biết thiên lệch, quyền riêng tư.")),
                    chapter("Lớp 12 — Phát triển ứng dụng", "Tích hợp kiến thức để xây dựng và đánh giá ứng dụng.",
                            lesson("Thiết kế ứng dụng và giao diện", "Mô hình hóa yêu cầu, luồng người dùng và dữ liệu."),
                            lesson("Tích hợp, kiểm thử và triển khai", "Kiểm thử chức năng, ghi nhận lỗi và trình bày sản phẩm.")),
                    chapter("Lớp 12 — Đạo đức và định hướng công nghệ", "Đánh giá ảnh hưởng xã hội và lựa chọn công nghệ có trách nhiệm.",
                            lesson("Đạo đức, pháp luật và bản quyền số", "Áp dụng nguyên tắc bản quyền, bảo vệ dữ liệu và sử dụng AI có trách nhiệm."),
                            lesson("Dự án giải quyết vấn đề", "Xác định vấn đề, xây dựng giải pháp số và đánh giá tác động."))),
            course("THPT - Giáo dục kinh tế và pháp luật",
                    chapter("Lớp 10 — Kinh tế và thị trường", "Nhận biết hoạt động kinh tế và vai trò của các chủ thể.",
                            lesson("Nền kinh tế và các chủ thể", "Phân biệt vai trò hộ gia đình, doanh nghiệp và nhà nước."),
                            lesson("Thị trường và giá cả", "Giải thích cung, cầu và biến động giá trong tình huống thực tế.")),
                    chapter("Lớp 10 — Tài chính cá nhân", "Lập kế hoạch chi tiêu và lựa chọn tài chính có trách nhiệm.",
                            lesson("Thu nhập, chi tiêu và tiết kiệm", "Lập ngân sách cá nhân và xác định mục tiêu tiết kiệm."),
                            lesson("Tiêu dùng thông minh", "So sánh lựa chọn, nhận diện quảng cáo gây hiểu nhầm và rủi ro vay nợ.")),
                    chapter("Lớp 10 — Pháp luật và công dân", "Hiểu vai trò của pháp luật và trách nhiệm công dân.",
                            lesson("Pháp luật trong đời sống", "Phân biệt quy phạm pháp luật và chuẩn mực xã hội."),
                            lesson("Quyền, nghĩa vụ và trách nhiệm", "Nhận diện quyền, nghĩa vụ và cách ứng xử phù hợp.")),
                    chapter("Lớp 11 — Cạnh tranh, cung cầu và doanh nghiệp", "Phân tích cơ chế thị trường và hoạt động kinh doanh.",
                            lesson("Cạnh tranh và cung cầu", "Đánh giá tác động cạnh tranh và biến động cung cầu."),
                            lesson("Sản xuất, kinh doanh và đạo đức", "Lập ý tưởng kinh doanh và xem xét trách nhiệm với các bên liên quan.")),
                    chapter("Lớp 11 — Việc làm và an sinh", "Liên hệ thị trường lao động, việc làm và chính sách xã hội.",
                            lesson("Lao động và việc làm", "Phân tích kỹ năng, cung cầu lao động và lựa chọn nghề nghiệp."),
                            lesson("An sinh và bảo hiểm", "Nhận biết mục tiêu của các chính sách an sinh và bảo hiểm.")),
                    chapter("Lớp 11 — Quyền và nghĩa vụ pháp lý", "Vận dụng quy định pháp luật cơ bản vào tình huống công dân.",
                            lesson("Quyền bình đẳng và quyền tự do", "Phân tích tình huống về bình đẳng và quyền tự do của công dân."),
                            lesson("Quyền sở hữu và hợp đồng", "Nhận diện quyền, nghĩa vụ và hậu quả trong giao dịch phổ biến.")),
                    chapter("Lớp 12 — Phát triển kinh tế và hội nhập", "Đánh giá chính sách phát triển và tác động hội nhập.",
                            lesson("Tăng trưởng và phát triển bền vững", "Phân biệt tăng trưởng với phát triển và xem xét các chỉ báo."),
                            lesson("Hội nhập kinh tế quốc tế", "Phân tích cơ hội, thách thức và trách nhiệm trong hội nhập.")),
                    chapter("Lớp 12 — Pháp luật trong các lĩnh vực đời sống", "Vận dụng hiểu biết pháp luật trong quan hệ gia đình, lao động và kinh doanh.",
                            lesson("Pháp luật về lao động và kinh doanh", "Nhận biết quyền, nghĩa vụ và trách nhiệm trong các quan hệ phổ biến."),
                            lesson("Quyền con người và quyền công dân", "Phân tích cơ chế bảo vệ quyền và cách tìm trợ giúp phù hợp.")),
                    chapter("Lớp 12 — Nhà nước pháp quyền và trách nhiệm công dân", "Thực hành tham gia xã hội có trách nhiệm và tuân thủ pháp luật.",
                            lesson("Nhà nước pháp quyền và bộ máy nhà nước", "Mô tả nguyên tắc tổ chức và trách nhiệm của cơ quan công quyền."),
                            lesson("Tham gia cộng đồng và giải quyết tình huống", "Đề xuất cách ứng xử, phản ánh và tìm hỗ trợ trong tình huống pháp lý."))),
            course("Đại số tuyến tính",
                    chapter("Hệ phương trình tuyến tính và ma trận", "Biểu diễn hệ tuyến tính bằng ma trận và giải bằng phép biến đổi sơ cấp.",
                            lesson("Khử Gauss và dạng bậc thang", "Giải hệ tuyến tính và xác định nghiệm, vô nghiệm hoặc vô số nghiệm."),
                            lesson("Phép toán ma trận và ma trận nghịch đảo", "Thực hiện phép toán ma trận và giải hệ bằng ma trận nghịch đảo.")),
                    chapter("Định thức và không gian vector", "Dùng định thức và cấu trúc không gian vector để phân tích hệ tuyến tính.",
                            lesson("Định thức và ứng dụng", "Tính định thức, nhận biết khả nghịch và áp dụng quy tắc Cramer."),
                            lesson("Không gian con, cơ sở và số chiều", "Kiểm tra độc lập tuyến tính và tìm cơ sở, số chiều.")),
                    chapter("Ánh xạ tuyến tính và trị riêng", "Mô tả biến đổi tuyến tính bằng ma trận và phân tích trị riêng.",
                            lesson("Ánh xạ tuyến tính và ma trận biểu diễn", "Xác định kernel, image và ma trận của ánh xạ."),
                            lesson("Trị riêng, vector riêng và chéo hóa", "Tính trị riêng và đánh giá điều kiện chéo hóa ma trận.")),
                    chapter("Tích vô hướng và ứng dụng", "Vận dụng trực giao và xấp xỉ bình phương tối thiểu.",
                            lesson("Tích vô hướng và trực giao", "Tính hình chiếu và xây dựng cơ sở trực chuẩn."),
                            lesson("Bình phương tối thiểu", "Thiết lập nghiệm xấp xỉ cho hệ thừa phương trình."))),
            course("Toán rời rạc",
                    chapter("Logic và phương pháp chứng minh", "Biểu diễn mệnh đề hình thức và xây dựng chứng minh chặt chẽ.",
                            lesson("Logic mệnh đề và vị từ", "Lập bảng chân trị và kiểm tra tính tương đương, hệ quả."),
                            lesson("Quy tắc suy luận và chứng minh", "Vận dụng phản chứng, quy nạp và chứng minh trực tiếp.")),
                    chapter("Tập hợp, quan hệ và hàm", "Mô hình hóa quan hệ giữa các đối tượng rời rạc.",
                            lesson("Tập hợp và phép toán", "Thực hiện phép toán tập hợp và chứng minh đẳng thức tập hợp."),
                            lesson("Quan hệ tương đương và thứ tự", "Phân loại quan hệ và xây dựng lớp tương đương.")),
                    chapter("Tổ hợp và xác suất rời rạc", "Đếm cấu hình và tính xác suất trên không gian hữu hạn.",
                            lesson("Nguyên lý đếm và tổ hợp", "Áp dụng quy tắc cộng, nhân, hoán vị và tổ hợp."),
                            lesson("Bao hàm - loại trừ và xác suất", "Đếm đối tượng giao nhau và tính xác suất rời rạc.")),
                    chapter("Đồ thị và cây", "Biểu diễn mạng bằng đồ thị và khai thác tính chất cấu trúc.",
                            lesson("Đường đi, liên thông và cây", "Phân tích liên thông, chu trình và cây khung."),
                            lesson("Thuật toán trên đồ thị", "Áp dụng duyệt đồ thị và đường đi ngắn nhất ở mức cơ bản."))),
            course("Cấu trúc dữ liệu và giải thuật",
                    chapter("Phân tích thuật toán", "Đánh giá tính đúng đắn và hiệu quả của thuật toán.",
                            lesson("Độ phức tạp thời gian và bộ nhớ", "Ước lượng độ phức tạp tiệm cận và so sánh giải pháp."),
                            lesson("Chứng minh tính đúng đắn", "Dùng bất biến vòng lặp và quy nạp để lập luận tính đúng.")),
                    chapter("Cấu trúc dữ liệu tuyến tính", "Lựa chọn cấu trúc dữ liệu phù hợp với thao tác cần hỗ trợ.",
                            lesson("Mảng, danh sách liên kết và ngăn xếp", "Cài đặt và so sánh thao tác trên cấu trúc tuyến tính."),
                            lesson("Hàng đợi và hàng đợi ưu tiên", "Vận dụng hàng đợi thường và hàng đợi ưu tiên vào bài toán.")),
                    chapter("Cây và bảng băm", "Tổ chức dữ liệu phân cấp và truy xuất theo khóa.",
                            lesson("Cây tìm kiếm và heap", "Duyệt, tìm kiếm và cập nhật trên cây, heap."),
                            lesson("Bảng băm", "Thiết kế hàm băm và xử lý va chạm.")),
                    chapter("Sắp xếp, tìm kiếm và đồ thị", "Chọn thuật toán phù hợp và phân tích giới hạn.",
                            lesson("Sắp xếp và tìm kiếm", "So sánh các thuật toán sắp xếp, tìm kiếm theo độ phức tạp."),
                            lesson("Đồ thị và quy hoạch động cơ bản", "Mô hình hóa bài toán bằng đồ thị và nhận diện bài toán con."))),
            course("Lập trình hướng đối tượng",
                    chapter("Lớp, đối tượng và đóng gói", "Mô hình hóa trạng thái và hành vi bằng kiểu dữ liệu tự định nghĩa.",
                            lesson("Lớp, đối tượng và phương thức", "Thiết kế lớp, khởi tạo đối tượng và định nghĩa hành vi."),
                            lesson("Đóng gói và bất biến", "Bảo vệ trạng thái đối tượng và kiểm soát truy cập.")),
                    chapter("Kế thừa và đa hình", "Tái sử dụng hành vi mà vẫn giữ hợp đồng và khả năng mở rộng.",
                            lesson("Kế thừa và ghi đè", "Xây dựng phân cấp hợp lý và ghi đè phương thức."),
                            lesson("Đa hình và interface", "Thiết kế chương trình phụ thuộc vào abstraction.")),
                    chapter("Ngoại lệ và cấu trúc dữ liệu", "Xây dựng ứng dụng chịu lỗi và thao tác dữ liệu có cấu trúc.",
                            lesson("Xử lý ngoại lệ", "Phân biệt lỗi, ngoại lệ và tạo luồng xử lý lỗi rõ ràng."),
                            lesson("Generics và collection", "Chọn cấu trúc collection và sử dụng kiểu tổng quát an toàn.")),
                    chapter("Thiết kế và kiểm thử hướng đối tượng", "Áp dụng nguyên tắc thiết kế và kiểm thử đơn vị.",
                            lesson("Nguyên tắc SOLID và mẫu thiết kế", "Nhận biết trách nhiệm lớp và áp dụng mẫu thiết kế phù hợp."),
                            lesson("Kiểm thử đơn vị và refactoring", "Viết kiểm thử cho hành vi và cải thiện cấu trúc không đổi chức năng."))),
            course("Hệ điều hành",
                    chapter("Cấu trúc hệ điều hành và tiến trình", "Mô tả vai trò hệ điều hành và vòng đời tiến trình.",
                            lesson("Kiến trúc và lời gọi hệ thống", "Phân biệt chế độ người dùng, kernel và lời gọi hệ thống."),
                            lesson("Tiến trình và luồng", "Mô tả trạng thái tiến trình và so sánh tiến trình với luồng.")),
                    chapter("Đồng bộ và deadlock", "Phân tích truy cập đồng thời và xử lý tranh chấp tài nguyên.",
                            lesson("Đồng bộ hóa và vùng găng", "Dùng mutex, semaphore và điều kiện để bảo vệ dữ liệu dùng chung."),
                            lesson("Deadlock", "Nhận diện điều kiện deadlock và so sánh phòng tránh, phát hiện.")),
                    chapter("Quản lý bộ nhớ", "Giải thích ánh xạ địa chỉ và cơ chế bộ nhớ ảo.",
                            lesson("Phân trang và phân đoạn", "Phân tích ánh xạ địa chỉ logic sang địa chỉ vật lý."),
                            lesson("Bộ nhớ ảo và thay trang", "Mô tả page fault và so sánh chính sách thay trang.")),
                    chapter("Hệ thống tệp và nhập xuất", "Phân tích cách lưu trữ, bảo vệ và truy cập dữ liệu.",
                            lesson("Hệ thống tệp và quyền truy cập", "Mô tả thư mục, metadata và cơ chế phân quyền."),
                            lesson("Thiết bị, I/O và lập lịch đĩa", "Giải thích bộ đệm, ngắt và các chính sách lập lịch I/O."))),
            course("Kiến trúc máy tính",
                    chapter("Biểu diễn dữ liệu và số học máy tính", "Biểu diễn số và dữ liệu theo định dạng nhị phân.",
                            lesson("Hệ đếm và số nguyên", "Chuyển đổi hệ đếm và biểu diễn số nguyên có dấu."),
                            lesson("Số thực và phép toán", "Giải thích biểu diễn dấu phẩy động và sai số làm tròn.")),
                    chapter("Tập lệnh và bộ xử lý", "Liên hệ tập lệnh với các bước thực thi của bộ xử lý.",
                            lesson("Tập lệnh và chế độ địa chỉ", "Đọc lệnh máy và xác định toán hạng, chế độ địa chỉ."),
                            lesson("Đường đi dữ liệu và điều khiển", "Mô tả chu trình lệnh và tín hiệu điều khiển cơ bản.")),
                    chapter("Đường ống và bộ nhớ", "Phân tích hiệu năng bộ xử lý và phân cấp bộ nhớ.",
                            lesson("Đường ống lệnh", "Nhận biết hazard và các kỹ thuật giảm stall."),
                            lesson("Cache và bộ nhớ chính", "Tính hit/miss cơ bản và giải thích tính cục bộ.")),
                    chapter("Lưu trữ, nhập xuất và đánh giá hiệu năng", "So sánh thiết bị và đo hiệu năng hệ thống.",
                            lesson("Lưu trữ và hệ thống I/O", "Mô tả ổ đĩa, thiết bị ngoại vi và giao tiếp I/O."),
                            lesson("Hiệu năng và song song", "So sánh latency, throughput và lợi ích của xử lý song song."))),
            course("Công nghệ phần mềm",
                    chapter("Quy trình và yêu cầu phần mềm", "Tổ chức phát triển phần mềm theo yêu cầu và ràng buộc.",
                            lesson("Vòng đời và quy trình phát triển", "So sánh quy trình tuần tự, lặp và Agile."),
                            lesson("Thu thập và đặc tả yêu cầu", "Viết yêu cầu chức năng, phi chức năng và tiêu chí chấp nhận.")),
                    chapter("Mô hình hóa và thiết kế", "Chuyển yêu cầu thành kiến trúc và thiết kế có thể kiểm thử.",
                            lesson("Mô hình hóa UML", "Dùng sơ đồ use case, lớp và tuần tự để diễn đạt thiết kế."),
                            lesson("Kiến trúc và thiết kế thành phần", "Phân tách trách nhiệm, giao diện và phụ thuộc.")),
                    chapter("Kiểm thử và đảm bảo chất lượng", "Xây dựng chiến lược kiểm thử nhiều mức.",
                            lesson("Kiểm thử đơn vị, tích hợp và hệ thống", "Chọn mức kiểm thử và thiết kế ca kiểm thử có giá trị."),
                            lesson("Chất lượng và quản lý lỗi", "Theo dõi lỗi, độ bao phủ và tiêu chí phát hành.")),
                    chapter("Quản lý dự án và bảo trì", "Lập kế hoạch, quản lý thay đổi và vận hành sản phẩm.",
                            lesson("Ước lượng và quản lý rủi ro", "Ước lượng công việc, theo dõi tiến độ và giảm rủi ro."),
                            lesson("Bảo trì, cấu hình và triển khai", "Quản lý phiên bản, thay đổi và phát hành phần mềm."))),
            course("Phân tích thiết kế hệ thống",
                    chapter("Khảo sát và đặc tả yêu cầu", "Xác định vấn đề, phạm vi và yêu cầu của các bên liên quan.",
                            lesson("Khảo sát quy trình hiện tại", "Lập bản đồ quy trình và nhận diện điểm nghẽn."),
                            lesson("Yêu cầu và use case", "Thu thập yêu cầu và mô tả luồng chính, luồng thay thế.")),
                    chapter("Mô hình hóa quy trình và dữ liệu", "Biểu diễn luồng thông tin và cấu trúc dữ liệu nghiệp vụ.",
                            lesson("Mô hình quy trình nghiệp vụ", "Mô tả hoạt động, sự kiện và trách nhiệm."),
                            lesson("Mô hình dữ liệu và ERD", "Xác định thực thể, thuộc tính, khóa và quan hệ.")),
                    chapter("Thiết kế kiến trúc và giao diện", "Chuyển mô hình phân tích thành phương án thiết kế.",
                            lesson("Kiến trúc hệ thống và thành phần", "Phân chia lớp, dịch vụ và ranh giới tích hợp."),
                            lesson("Thiết kế giao diện và trải nghiệm", "Tạo luồng màn hình phù hợp nhiệm vụ và người dùng.")),
                    chapter("Kiểm chứng và triển khai hệ thống", "Đánh giá giải pháp và lập kế hoạch chuyển đổi.",
                            lesson("Kiểm thử chấp nhận và xác nhận yêu cầu", "Đối chiếu chức năng với tiêu chí chấp nhận."),
                            lesson("Triển khai, chuyển đổi và đánh giá", "Lập kế hoạch dữ liệu, đào tạo, hỗ trợ và đo hiệu quả.")))
    );

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;

    public DefaultCurriculumSeeder(SubjectRepository subjectRepository,
                                   ChapterRepository chapterRepository,
                                   LessonRepository lessonRepository) {
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional
    public void seedForUser(User user) {
        for (CoursePlan course : CURRICULA) {
            subjectRepository.findByUserIdAndName(user.getId(), course.subjectName())
                    .ifPresent(subject -> seedCourse(subject, course));
        }
    }

    private void seedCourse(Subject subject, CoursePlan course) {
        List<Chapter> existingChapters = chapterRepository
                .findBySubjectIdOrderByOrderIndexAscIdAsc(subject.getId());
        if (!existingChapters.isEmpty()) {
            Map<String, Chapter> chaptersByName = existingChapters.stream()
                    .collect(Collectors.toMap(Chapter::getName, Function.identity()));
            List<Chapter> chaptersToUpdate = new ArrayList<>();
            for (ChapterPlan chapterPlan : course.chapters()) {
                Chapter existingChapter = chaptersByName.get(chapterPlan.name());
                if (existingChapter != null) {
                    String studyNotes = createStudyNotes(chapterPlan);
                    if (studyNotes.equals(existingChapter.getStudyNotes())) {
                        continue;
                    }
                    existingChapter.setStudyNotes(studyNotes);
                    chaptersToUpdate.add(existingChapter);
                }
            }
            if (!chaptersToUpdate.isEmpty()) {
                chapterRepository.saveAll(chaptersToUpdate);
            }
            return;
        }

        int chapterOrder = 1;
        for (ChapterPlan chapterPlan : course.chapters()) {
            Chapter chapter = new Chapter();
            chapter.setSubject(subject);
            chapter.setName(chapterPlan.name());
            chapter.setDescription(chapterPlan.learningObjective());
            chapter.setStudyNotes(createStudyNotes(chapterPlan));
            chapter.setOrderIndex(chapterOrder++);
            Chapter savedChapter = chapterRepository.save(chapter);

            List<Lesson> lessons = new java.util.ArrayList<>();
            int lessonOrder = 1;
            for (LessonPlan lessonPlan : chapterPlan.lessons()) {
                Lesson lesson = new Lesson();
                lesson.setChapter(savedChapter);
                lesson.setName(lessonPlan.name());
                lesson.setLearningObjective(lessonPlan.learningObjective());
                lesson.setOrderIndex(lessonOrder++);
                lessons.add(lesson);
            }
            lessonRepository.saveAll(lessons);
        }
    }

    private String createStudyNotes(ChapterPlan chapterPlan) {
        StringBuilder notes = new StringBuilder()
                .append("Mục tiêu chương:\n")
                .append(chapterPlan.learningObjective())
                .append("\n\nTrọng tâm từng bài:\n");

        for (LessonPlan lesson : chapterPlan.lessons()) {
            notes.append("- ").append(lesson.name()).append(": ")
                    .append(lesson.learningObjective()).append('\n');
        }

        return notes.append("\nGợi ý ôn tập:\n")
                .append("1. Tự trình bày lại mục tiêu của từng bài bằng lời của mình.\n")
                .append("2. Ghi lại khái niệm, quy tắc hoặc phương pháp cần nhớ và tự làm bài tập minh họa.\n")
                .append("3. Ôn lại phần còn chưa chắc rồi tự kiểm tra lần nữa.")
                .toString();
    }

    private static CoursePlan course(String subjectName, ChapterPlan... chapters) {
        return new CoursePlan(subjectName, List.of(chapters));
    }

    private static ChapterPlan chapter(String name, String objective, LessonPlan... lessons) {
        return new ChapterPlan(name, objective, List.of(lessons));
    }

    private static LessonPlan lesson(String name, String objective) {
        return new LessonPlan(name, objective);
    }

    private record CoursePlan(String subjectName, List<ChapterPlan> chapters) {}
    private record ChapterPlan(String name, String learningObjective, List<LessonPlan> lessons) {}
    private record LessonPlan(String name, String learningObjective) {}
}
