import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  BarChart3,
  BookOpen,
  ClipboardCheck,
  GraduationCap,
  Menu,
  Sparkles,
  Upload,
  UserRound,
  X,
} from 'lucide-react';
import { useAuth } from '../../../store/AuthContext';

const benefits = [
  { icon: BookOpen, title: 'Chọn nội dung ôn tập', text: 'Chọn môn học và chương phù hợp khi tạo bài thi.' },
  { icon: Sparkles, title: 'Rà soát câu hỏi AI', text: 'Xem trước, chỉnh sửa và duyệt câu hỏi trước khi lưu.' },
  { icon: ClipboardCheck, title: 'Tự chọn bài thi', text: 'Chọn số câu, độ khó và thời lượng cho bài thi thử.' },
  { icon: BarChart3, title: 'Xem lại kết quả', text: 'Kiểm tra điểm số, đáp án và chủ đề cần ôn thêm.' },
];

const steps = [
  {
    icon: Upload,
    title: 'Tải tài liệu học tập',
    text: 'Tải lên tài liệu PDF hoặc DOCX, rồi chọn môn học và chương nếu cần.',
    to: '/materials',
    action: 'Tải tài liệu',
  },
  {
    icon: Sparkles,
    title: 'Tạo và rà soát câu hỏi',
    text: 'AI tạo câu hỏi xem trước để bạn kiểm tra, chỉnh sửa và duyệt lưu.',
    to: '/ai-generator',
    action: 'Tạo câu hỏi',
  },
  {
    icon: ClipboardCheck,
    title: 'Làm bài thi thử',
    text: 'Chọn môn, số câu, độ khó và thời lượng rồi bắt đầu làm bài.',
    to: '/exams/new',
    action: 'Tạo bài thi',
  },
  {
    icon: BarChart3,
    title: 'Xem kết quả và chủ đề cần ôn',
    text: 'Xem điểm, đáp án từng câu và chủ đề cần cải thiện trên dashboard.',
    to: '/dashboard',
    action: 'Xem dashboard',
  },
];

export const LandingPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <div className="landing-page">
      <header className="landing-header">
        <div className="landing-container landing-nav">
          <Link to="/" className="brand" aria-label="Trang chủ">
            <span className="brand-mark"><GraduationCap /></span>
            <span><strong>AI Study</strong><small>Trợ lý ôn thi</small></span>
          </Link>

          <nav className={`landing-menu ${menuOpen ? 'is-open' : ''}`}>
            <Link to="/exams/new">Thi thử</Link>
            <Link to="/#cach-hoat-dong">Cách hoạt động</Link>
            <Link to="/subjects">Kho kiến thức</Link>
          </nav>

          <div className="landing-actions">
            {isAuthenticated ? (
              <Link className="btn btn-primary" to="/dashboard"><UserRound size={17} /> Tài khoản</Link>
            ) : (
              <>
                <Link className="login-link" to="/login">Đăng nhập</Link>
                <Link className="btn btn-primary" to="/register">Đăng ký</Link>
              </>
            )}
          </div>

          <button className="menu-toggle" type="button" onClick={() => setMenuOpen(!menuOpen)} aria-label="Mở menu">
            {menuOpen ? <X /> : <Menu />}
          </button>
        </div>
      </header>

      <main>
        <section className="hero">
          <div className="hero-orb hero-orb-one" />
          <div className="hero-orb hero-orb-two" />
          <div className="landing-container hero-grid">
            <div className="hero-copy">
              <span className="eyebrow"><Sparkles size={16} /> Học thông minh mỗi ngày</span>
              <h1>Luyện thi hiệu quả.<br /><em>Tiến bộ rõ ràng.</em></h1>
              <p>Tải tài liệu học tập, tạo và rà soát câu hỏi, làm bài thi thử rồi xem lại kết quả — tất cả trong một nơi.</p>
              <div className="hero-buttons">
                <Link className="btn btn-primary btn-large" to={isAuthenticated ? '/exams/new' : '/register'}>
                  Bắt đầu luyện thi <ArrowRight size={18} />
                </Link>
                <Link className="btn btn-secondary btn-large" to="/subjects">
                  <BookOpen size={18} /> Khám phá môn học
                </Link>
              </div>
            </div>

            <div className="hero-visual" aria-label="Minh họa quy trình ôn tập">
              <span className="visual-caption">Minh họa quy trình</span>
              <div className="visual-card score-card">
                <span className="visual-step-icon"><Upload /></span>
                <div><strong>Tài liệu học tập</strong><span className="success-pill">PDF · DOCX</span></div>
              </div>
              <div className="visual-card chart-card">
                <div className="chart-heading"><span>Câu hỏi AI</span><Sparkles size={18} /></div>
                <p className="visual-description">Xem trước · Chỉnh sửa · Duyệt lưu</p>
              </div>
              <div className="visual-card subject-card">
                <span className="subject-icon"><ClipboardCheck /></span>
                <div><strong>Bài thi và kết quả</strong><small>Làm bài · Xem lại đáp án</small></div>
                <ArrowRight size={18} />
              </div>
            </div>
          </div>
        </section>

        <section className="steps-section" id="cach-hoat-dong">
          <div className="landing-container">
            <div className="section-heading">
              <span className="section-kicker">Cách hoạt động</span>
              <h2>Ôn tập qua 4 bước</h2>
              <p>Từ tài liệu của bạn đến kết quả bài thi và nội dung cần ôn thêm.</p>
            </div>
            <div className="steps-grid">
              {steps.map((step, index) => {
                const Icon = step.icon;
                return (
                  <article className="step-card" key={step.title}>
                    <div className="step-card-top">
                      <span className="step-icon"><Icon /></span>
                      <span className="step-number">0{index + 1}</span>
                    </div>
                    <h3>{step.title}</h3>
                    <p>{step.text}</p>
                    <Link to={step.to}>{step.action}<ArrowRight size={15} /></Link>
                  </article>
                );
              })}
            </div>
          </div>
        </section>

        <section className="benefits-section">
          <div className="landing-container benefits-grid">
            <div className="benefits-copy">
              <span className="section-kicker">Vì sao chọn AI Study?</span>
              <h2>Một lộ trình học,<br />nhiều bước tiến</h2>
              <p>Từ tạo đề, làm bài đến phân tích kết quả — hệ thống đồng hành cùng bạn ở từng giai đoạn ôn luyện.</p>
              <Link className="text-link" to="/register">Tạo tài khoản miễn phí <ArrowRight size={16} /></Link>
            </div>
            <div className="benefit-list">
              {benefits.map((item) => {
                const Icon = item.icon;
                return (
                  <article className="benefit-card" key={item.title}>
                    <span><Icon /></span>
                    <div><h3>{item.title}</h3><p>{item.text}</p></div>
                  </article>
                );
              })}
            </div>
          </div>
        </section>

        <section className="cta-section">
          <div className="landing-container cta-card">
            <div>
              <span>AI Study Assistant</span>
              <h2>Bắt đầu ôn tập theo cách của bạn</h2>
              <p>Tạo bài thi thử từ ngân hàng câu hỏi và xem lại kết quả sau khi hoàn thành.</p>
            </div>
            <Link className="btn btn-white btn-large" to={isAuthenticated ? '/exams/new' : '/register'}>
              Bắt đầu miễn phí <ArrowRight size={18} />
            </Link>
          </div>
        </section>
      </main>

      <footer className="landing-footer">
        <div className="landing-container footer-grid">
          <div>
            <Link to="/" className="brand footer-brand">
              <span className="brand-mark"><GraduationCap /></span>
              <span><strong>AI Study</strong><small>Trợ lý ôn thi</small></span>
            </Link>
            <p>Nền tảng ôn luyện thông minh dành cho học sinh THPT và Đại học.</p>
          </div>
          <div><h3>Học tập</h3><Link to="/subjects">Môn học</Link><Link to="/exams/new">Thi thử</Link><Link to="/questions">Ngân hàng câu hỏi</Link></div>
          <div><h3>Tài khoản</h3><Link to="/login">Đăng nhập</Link><Link to="/register">Đăng ký</Link><Link to="/profile">Hồ sơ</Link></div>
        </div>
        <div className="landing-container footer-bottom">© 2026 AI Study Assistant</div>
      </footer>
    </div>
  );
};
