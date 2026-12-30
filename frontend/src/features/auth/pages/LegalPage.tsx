import React from 'react';
import { ArrowLeft, GraduationCap } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';

const TermsContent = () => (
  <>
    <p className="text-slate-600">Điều khoản này mô tả cách sử dụng AI Study Assistant, một ứng dụng hỗ trợ quản lý tài liệu học tập, luyện thi và lập kế hoạch cá nhân.</p>
    <section>
      <h2 className="text-base font-semibold text-slate-900">1. Tài khoản</h2>
      <p>Bạn cần cung cấp thông tin chính xác, giữ an toàn thông tin đăng nhập và chịu trách nhiệm với hoạt động phát sinh từ tài khoản của mình. Không chia sẻ tài khoản hoặc tìm cách truy cập dữ liệu của người khác.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">2. Nội dung học tập</h2>
      <p>Bạn giữ quyền đối với tài liệu và nội dung do mình đưa lên. Bạn cần có quyền sử dụng tài liệu đó và không tải lên nội dung trái pháp luật hoặc dữ liệu cá nhân của người khác khi chưa được phép. Ứng dụng xử lý nội dung trong phạm vi cần thiết để lưu trữ, trích xuất văn bản và cung cấp các tính năng học tập mà bạn yêu cầu.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">3. Tính năng AI</h2>
      <p>Câu hỏi, lời giải và gợi ý do AI tạo có thể chưa chính xác hoặc thiếu ngữ cảnh. Hãy kiểm tra lại trước khi dùng cho việc học hoặc đánh giá. Nội dung AI chỉ hỗ trợ ôn tập, không bảo đảm kết quả thi. Khi bạn chủ động dùng tính năng AI, phần nội dung liên quan có thể được gửi tới nhà cung cấp AI đang cấu hình cho hệ thống.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">4. Sử dụng hợp lệ</h2>
      <p>Không sử dụng dịch vụ để vi phạm pháp luật, xâm phạm quyền của người khác, phát tán mã độc, gây cản trở hoạt động hoặc thử vượt qua biện pháp bảo vệ của hệ thống. Quản trị viên có thể khóa tài khoản khi phát hiện hành vi vi phạm hoặc rủi ro bảo mật.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">5. Thay đổi dịch vụ và điều khoản</h2>
      <p>Các tính năng có thể được cập nhật để sửa lỗi, cải thiện hoặc đáp ứng yêu cầu vận hành. Khi nội dung điều khoản thay đổi đáng kể, phiên bản mới sẽ được đăng tại trang này.</p>
    </section>
  </>
);

const PrivacyContent = () => (
  <>
    <p className="text-slate-600">Chính sách này giải thích dữ liệu AI Study Assistant xử lý khi bạn tạo tài khoản và sử dụng các tính năng học tập.</p>
    <section>
      <h2 className="text-base font-semibold text-slate-900">1. Dữ liệu được xử lý</h2>
      <ul className="list-disc space-y-2 pl-5">
        <li>Thông tin tài khoản như email, họ tên, vai trò và trạng thái tài khoản.</li>
        <li>Dữ liệu bạn tạo trong ứng dụng: môn học, chương, bài học, câu hỏi, câu trả lời và kết quả thi.</li>
        <li>Tài liệu PDF/DOCX bạn tải lên cùng văn bản được trích xuất để tìm kiếm hoặc tạo câu hỏi.</li>
        <li>Nội dung Project Planner và nhật ký hoạt động quản trị, bảo mật cần cho vận hành hệ thống.</li>
      </ul>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">2. Mục đích sử dụng</h2>
      <p>Dữ liệu được dùng để xác thực tài khoản, lưu tiến độ học tập, tạo đề thi, tính kết quả, cá nhân hóa gợi ý dựa trên lịch sử làm bài và bảo vệ hệ thống. Mật khẩu đăng ký được lưu dưới dạng băm, không lưu dưới dạng văn bản thuần.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">3. Dịch vụ bên ngoài</h2>
      <p>Nếu bạn chọn đăng nhập Google hoặc Facebook, thông tin xác thực được gửi tới backend để xác minh với nhà cung cấp tương ứng. Khi bạn yêu cầu tạo câu hỏi, giải thích đáp án hoặc dùng trợ lý AI, nội dung cần thiết cho yêu cầu đó có thể được gửi tới Gemini hoặc OpenAI, tùy cấu hình hệ thống. Việc xử lý tiếp theo tại các nhà cung cấp này tuân theo chính sách riêng của họ.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">4. Lưu trữ và bảo vệ</h2>
      <p>Dữ liệu được lưu trong cơ sở dữ liệu và vùng lưu trữ của hệ thống để cung cấp dịch vụ. Ứng dụng giới hạn dữ liệu học tập theo tài khoản và dùng cơ chế xác thực để bảo vệ API. Token phiên đăng nhập được lưu trong bộ nhớ cục bộ của trình duyệt; hãy đăng xuất khi dùng thiết bị chung.</p>
      <p>Dữ liệu được giữ trong thời gian cần thiết cho hoạt động của tài khoản và hệ thống. Bản hiện tại chưa có chức năng tự xóa toàn bộ tài khoản và dữ liệu; hãy liên hệ quản trị viên hệ thống nếu cần hỗ trợ xử lý yêu cầu dữ liệu.</p>
    </section>
    <section>
      <h2 className="text-base font-semibold text-slate-900">5. Quyền kiểm soát của bạn</h2>
      <p>Bạn có thể cập nhật một số thông tin hồ sơ và xóa tài liệu hoặc nội dung học tập thông qua các chức năng đang có trong ứng dụng. Bạn có thể ngừng dùng tính năng AI; các yêu cầu AI mới sẽ không được gửi khi bạn không gọi tính năng đó.</p>
    </section>
  </>
);

export const LegalPage: React.FC = () => {
  const { pathname } = useLocation();
  const isPrivacy = pathname === '/privacy';
  const title = isPrivacy ? 'Chính sách bảo mật' : 'Điều khoản dịch vụ';

  return (
    <main className="min-h-screen bg-slate-50 px-4 py-8 sm:py-12">
      <article className="mx-auto max-w-3xl rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-10">
        <Link to="/login" className="mb-8 inline-flex items-center gap-2 text-sm font-medium text-indigo-600 hover:text-indigo-800">
          <ArrowLeft size={16} /> Quay lại đăng nhập
        </Link>
        <div className="mb-6 flex items-center gap-3">
          <span className="grid h-11 w-11 place-items-center rounded-xl bg-indigo-100 text-indigo-600"><GraduationCap size={24} /></span>
          <div>
            <p className="text-sm font-semibold text-indigo-600">AI Study Assistant</p>
            <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
          </div>
        </div>
        <div className="space-y-6 text-sm leading-7 text-slate-700">
          {isPrivacy ? <PrivacyContent /> : <TermsContent />}
        </div>
        <div className="mt-8 border-t border-slate-100 pt-5 text-xs leading-5 text-slate-500">
          Nội dung này mô tả cách ứng dụng hiện tại hoạt động. Nếu bạn triển khai dịch vụ cho người dùng thực tế, hãy cập nhật thông tin đơn vị vận hành và đầu mối liên hệ phù hợp.
        </div>
      </article>
    </main>
  );
};

export default LegalPage;
