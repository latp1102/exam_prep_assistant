import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  BarChart3,
  BookOpen,
  ChevronDown,
  ClipboardCheck,
  GraduationCap,
  Menu,
  Sparkles,
  Target,
  Trophy,
  UserRound,
  X,
} from 'lucide-react';
import { useAuth } from '../../../store/AuthContext';

const grades = [
  { grade: 'Lớp 6', color: 'from-sky-400 to-cyan-500', subjects: 'Toán, Văn, Anh, Khoa học' },
  { grade: 'Lớp 7', color: 'from-blue-400 to-indigo-500', subjects: 'Toán, Văn, Anh, Lịch sử' },
  { grade: 'Lớp 8', color: 'from-violet-400 to-purple-500', subjects: 'Toán, Lý, Hóa, Sinh' },
  { grade: 'Lớp 9', color: 'from-fuchsia-400 to-pink-500', subjects: 'Ôn thi vào 10, toàn bộ môn' },
  { grade: 'Lớp 10', color: 'from-amber-400 to-orange-500', subjects: 'Chương trình THPT mới' },
  { grade: 'Lớp 11', color: 'from-emerald-400 to-teal-500', subjects: 'Luyện thi học kỳ, trắc nghiệm' },
  { grade: 'Lớp 12', color: 'from-rose-400 to-red-500', subjects: 'Luyện thi THPT Quốc gia' },
];

const benefits = [
  { icon: Target, title: 'Định hướng rõ ràng', text: 'Xác định mục tiêu và lộ trình học theo từng môn.' },
  { icon: BarChart3, title: 'Thống kê tiến bộ', text: 'Biết điểm mạnh, điểm yếu qua từng lần luyện tập.' },
  { icon: Sparkles, title: 'AI đề xuất chủ đề', text: 'Gợi ý nội dung cần ôn dựa trên kết quả làm bài.' },
  { icon: Trophy, title: 'Chấm điểm tức thì', text: 'Nhận kết quả, đáp án và lời giải chi tiết ngay sau bài thi.' },
];

export const LandingPage: React.FC = () => {
  const { isAuthenticated } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);
  const [gradeMenuOpen, setGradeMenuOpen] = useState(false);

  return (
    <div className="landing-page">
      <header className="landing-header">
        <div className="landing-container landing-nav">
          <Link to="/" className="brand" aria-label="Trang chủ">
            <span className="brand-mark"><GraduationCap /></span>
            <span><strong>AI Study</strong><small>Trợ lý ôn thi</small></span>
          </Link>

          <nav className={`landing-menu ${menuOpen ? 'is-open' : ''}`}>
            <Link to="/exams/new">Luyện thi THPT</Link>
            <Link to="/exams/new">Đề thi thử</Link>
            <div className="grade-menu">
              <button type="button" onClick={() => setGradeMenuOpen(!gradeMenuOpen)}>
                Khối lớp <ChevronDown size={15} />
              </button>
              {gradeMenuOpen && (
                <div className="grade-dropdown">
                  {grades.map((item) => <Link key={item.grade} to="/subjects">{item.grade}</Link>)}
                </div>
              )}
            </div>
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
              <p>Kho đề đa dạng, bài luyện theo từng chủ đề và phân tích kết quả bằng AI — tất cả trong một nơi.</p>
              <div className="hero-buttons">
                <Link className="btn btn-primary btn-large" to={isAuthenticated ? '/exams/new' : '/register'}>
                  Bắt đầu luyện thi <ArrowRight size={18} />
                </Link>
                <Link className="btn btn-secondary btn-large" to="/subjects">
                  <BookOpen size={18} /> Khám phá môn học
                </Link>
              </div>
              <div className="hero-stats">
                <div><strong>7+</strong><span>Khối lớp</span></div>
                <div><strong>500+</strong><span>Câu hỏi</span></div>
                <div><strong>24/7</strong><span>AI hỗ trợ</span></div>
              </div>
            </div>

            <div className="hero-visual" aria-label="Mô phỏng bài thi">
              <div className="visual-card score-card">
                <div className="score-ring"><span>8.5</span><small>Điểm</small></div>
                <div><strong>Kết quả bài thi</strong><span className="success-pill">Đạt mục tiêu</span></div>
              </div>
              <div className="visual-card chart-card">
                <div className="chart-heading"><span>Tiến độ 7 ngày</span><strong>+18%</strong></div>
                <div className="mini-chart">
                  {[32, 48, 42, 68, 56, 82, 92].map((height, index) => (
                    <i key={index} style={{ height: `${height}%` }} />
                  ))}
                </div>
              </div>
              <div className="visual-card subject-card">
                <span className="subject-icon"><ClipboardCheck /></span>
                <div><strong>Đề thi Toán</strong><small>40 câu · 90 phút</small></div>
                <ArrowRight size={18} />
              </div>
            </div>
          </div>
        </section>

        <section className="grades-section" id="khoi-lop">
          <div className="landing-container">
            <div className="section-heading">
              <span className="section-kicker">Chương trình học</span>
              <h2>Luyện tập theo khối lớp</h2>
              <p>Chọn khối lớp để bắt đầu hành trình ôn tập phù hợp.</p>
            </div>
            <div className="grade-grid">
              {grades.map((item) => (
                <Link className="grade-card" key={item.grade} to="/subjects">
                  <span className={`grade-art bg-${item.color}`}>
                    <span>{item.grade.replace('Lớp ', '')}</span>
                  </span>
                  <div className="grade-content">
                    <h3>{item.grade}</h3>
                    <p>{item.subjects}</p>
                    <span>Xem chương trình <ArrowRight size={15} /></span>
                  </div>
                </Link>
              ))}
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
              <h2>Sẵn sàng nâng cao điểm số?</h2>
              <p>Tạo đề thi, luyện tập theo chủ đề và theo dõi tiến bộ ngay hôm nay.</p>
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
            <p>Nền tảng ôn luyện thông minh dành cho học sinh THCS và THPT.</p>
          </div>
          <div><h3>Học tập</h3><Link to="/subjects">Môn học</Link><Link to="/exams/new">Thi thử</Link><Link to="/questions">Ngân hàng câu hỏi</Link></div>
          <div><h3>Tài khoản</h3><Link to="/login">Đăng nhập</Link><Link to="/register">Đăng ký</Link><Link to="/profile">Hồ sơ</Link></div>
        </div>
        <div className="landing-container footer-bottom">© 2026 AI Study Assistant</div>
      </footer>
    </div>
  );
};
