import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, BookOpen, CircleHelp, Pencil, Play, Plus, Save, Trash2, X } from 'lucide-react';
import { ApiResponse, Chapter, Lesson, Subject } from '../../../types/api';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';

type LessonDraft = {
  id?: number;
  chapterId: number;
  name: string;
  learningObjective: string;
  videoUrl: string;
  content: string;
  orderIndex: number;
};

type ChapterDraft = {
  id?: number;
  name: string;
  description: string;
  orderIndex: number;
};

function getVideoInfo(value: string): { embedUrl?: string; directUrl?: string } {
  try {
    const url = new URL(value);
    if (url.protocol !== 'https:' && url.protocol !== 'http:') return {};

    const host = url.hostname.replace(/^www\./, '').toLowerCase();
    let videoId = '';
    if (host === 'youtu.be') {
      videoId = url.pathname.slice(1).split('/')[0];
    } else if (host === 'youtube.com' || host === 'm.youtube.com' || host === 'youtube-nocookie.com') {
      if (url.pathname === '/watch') videoId = url.searchParams.get('v') || '';
      else if (/^\/(?:embed|shorts)\//.test(url.pathname)) videoId = url.pathname.split('/')[2] || '';
    }

    if (/^[\w-]{11}$/.test(videoId)) {
      return { embedUrl: `https://www.youtube-nocookie.com/embed/${videoId}` };
    }

    if (/\.(mp4|webm|ogg)$/i.test(url.pathname)) return { directUrl: url.toString() };
    return {};
  } catch {
    return {};
  }
}

export const SubjectDetailPage: React.FC = () => {
  const { subjectId: subjectIdParam } = useParams();
  const navigate = useNavigate();
  const subjectId = Number(subjectIdParam);
  const [subject, setSubject] = useState<Subject | null>(null);
  const [chapters, setChapters] = useState<Chapter[]>([]);
  const [lessonsByChapter, setLessonsByChapter] = useState<Record<number, Lesson[]>>({});
  const [loading, setLoading] = useState(true);
  const [savingChapter, setSavingChapter] = useState(false);
  const [savingLesson, setSavingLesson] = useState(false);
  const [chapterDraft, setChapterDraft] = useState<ChapterDraft | null>(null);
  const [lessonDraft, setLessonDraft] = useState<LessonDraft | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!Number.isInteger(subjectId) || subjectId <= 0) {
      setError('Môn học không hợp lệ');
      setLoading(false);
      return;
    }

    let cancelled = false;
    setLoading(true);
    setError('');
    const loadSubject = async () => {
      try {
        const [subjectResponse, chaptersResponse] = await Promise.all([
          apiClient.get<ApiResponse<Subject>>(`/subjects/${subjectId}`),
          apiClient.get<ApiResponse<Chapter[]>>('/chapters', { params: { subjectId } }),
        ]);
        if (cancelled) return;
        const loadedChapters = chaptersResponse.data.data;
        const lessonEntries = await Promise.all(
          loadedChapters.map(async (chapter) => {
            const response = await apiClient.get<ApiResponse<Lesson[]>>('/lessons', {
              params: { chapterId: chapter.id },
            });
            return [chapter.id, response.data.data] as const;
          }),
        );
        if (cancelled) return;
        setSubject(subjectResponse.data.data);
        setChapters(loadedChapters);
        setLessonsByChapter(
          lessonEntries.reduce<Record<number, Lesson[]>>((result, [chapterId, lessons]) => {
            result[chapterId] = lessons;
            return result;
          }, {}),
        );
      } catch (err) {
        if (!cancelled) setError(extractErrorMessage(err));
      } finally {
        if (!cancelled) setLoading(false);
      }
    };
    void loadSubject();

    return () => {
      cancelled = true;
    };
  }, [subjectId]);

  const startNewChapter = () => {
    setChapterDraft({ name: '', description: '', orderIndex: chapters.length + 1 });
  };

  const startEditChapter = (chapter: Chapter) => {
    setChapterDraft({
      id: chapter.id,
      name: chapter.name,
      description: chapter.description || '',
      orderIndex: chapter.orderIndex,
    });
  };

  const handleSaveChapter = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!subject || !chapterDraft) return;
    setSavingChapter(true);
    setError('');
    const payload = {
      subjectId: subject.id,
      name: chapterDraft.name.trim(),
      description: chapterDraft.description.trim() || null,
      orderIndex: chapterDraft.orderIndex,
    };
    try {
      const response = chapterDraft.id
        ? await apiClient.put<ApiResponse<Chapter>>(`/chapters/${chapterDraft.id}`, payload)
        : await apiClient.post<ApiResponse<Chapter>>('/chapters', payload);
      setChapters((current) => {
        const updated = chapterDraft.id
          ? current.map((chapter) => (chapter.id === chapterDraft.id ? response.data.data : chapter))
          : [...current, response.data.data];
        return updated.sort((a, b) => a.orderIndex - b.orderIndex || a.id - b.id);
      });
      setLessonsByChapter((current) => ({
        ...current,
        [response.data.data.id]: current[response.data.data.id] || [],
      }));
      setChapterDraft(null);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSavingChapter(false);
    }
  };

  const handleDeleteChapter = async (chapter: Chapter) => {
    if (!window.confirm(`Xóa chương "${chapter.name}" và các bài học thuộc chương này?`)) return;
    setError('');
    try {
      await apiClient.delete(`/chapters/${chapter.id}`);
      setChapters((current) => current.filter((item) => item.id !== chapter.id));
      setLessonsByChapter((current) => {
        const updated = { ...current };
        delete updated[chapter.id];
        return updated;
      });
      if (chapterDraft?.id === chapter.id) setChapterDraft(null);
      if (lessonDraft?.chapterId === chapter.id) setLessonDraft(null);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const startNewLesson = (chapterId: number) => {
    const lessons = lessonsByChapter[chapterId] || [];
    setLessonDraft({
      chapterId,
      name: '',
      learningObjective: '',
      videoUrl: '',
      content: '',
      orderIndex: lessons.reduce((max, lesson) => Math.max(max, lesson.orderIndex), 0) + 1,
    });
  };

  const startEditLesson = (lesson: Lesson) => {
    setLessonDraft({
      id: lesson.id,
      chapterId: lesson.chapterId,
      name: lesson.name,
      learningObjective: lesson.learningObjective,
      videoUrl: lesson.videoUrl || '',
      content: lesson.content || '',
      orderIndex: lesson.orderIndex,
    });
  };

  const handleSaveLesson = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!lessonDraft) return;
    setSavingLesson(true);
    setError('');
    const payload = {
      ...lessonDraft,
      videoUrl: lessonDraft.videoUrl.trim() || null,
      content: lessonDraft.content.trim() || null,
    };

    try {
      const response = lessonDraft.id
        ? await apiClient.put<ApiResponse<Lesson>>(`/lessons/${lessonDraft.id}`, payload)
        : await apiClient.post<ApiResponse<Lesson>>('/lessons', payload);
      setLessonsByChapter((current) => {
        const existing = current[lessonDraft.chapterId] || [];
        const updated = lessonDraft.id
          ? existing.map((lesson) => (lesson.id === lessonDraft.id ? response.data.data : lesson))
          : [...existing, response.data.data];
        return {
          ...current,
          [lessonDraft.chapterId]: updated.sort((a, b) => a.orderIndex - b.orderIndex || a.id - b.id),
        };
      });
      setLessonDraft(null);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSavingLesson(false);
    }
  };

  const handleDeleteLesson = async (lesson: Lesson) => {
    if (!window.confirm(`Xóa bài học "${lesson.name}"?`)) return;
    setError('');
    try {
      await apiClient.delete(`/lessons/${lesson.id}`);
      setLessonsByChapter((current) => ({
        ...current,
        [lesson.chapterId]: (current[lesson.chapterId] || []).filter((item) => item.id !== lesson.id),
      }));
      if (lessonDraft?.id === lesson.id) setLessonDraft(null);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const renderLessonForm = (chapterId: number) => {
    if (!lessonDraft || lessonDraft.chapterId !== chapterId) return null;

    return (
      <form onSubmit={handleSaveLesson} className="mt-3 space-y-3 rounded-xl border border-indigo-200 bg-indigo-50/50 p-4">
        <h3 className="font-semibold text-slate-900">{lessonDraft.id ? 'Chỉnh sửa bài học' : 'Thêm bài học'}</h3>
        <input
          required
          maxLength={150}
          value={lessonDraft.name}
          onChange={(event) => setLessonDraft({ ...lessonDraft, name: event.target.value })}
          placeholder="Tên bài học"
          className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        />
        <textarea
          required
          maxLength={50000}
          rows={2}
          value={lessonDraft.learningObjective}
          onChange={(event) => setLessonDraft({ ...lessonDraft, learningObjective: event.target.value })}
          placeholder="Mục tiêu học tập"
          className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        />
        <input
          type="url"
          maxLength={2048}
          value={lessonDraft.videoUrl}
          onChange={(event) => setLessonDraft({ ...lessonDraft, videoUrl: event.target.value })}
          placeholder="URL video YouTube hoặc video .mp4/.webm"
          className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        />
        <textarea
          maxLength={100000}
          rows={6}
          value={lessonDraft.content}
          onChange={(event) => setLessonDraft({ ...lessonDraft, content: event.target.value })}
          placeholder="Nội dung bài học"
          className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        />
        <div className="flex justify-end gap-2">
          <button
            type="button"
            onClick={() => setLessonDraft(null)}
            className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-2 text-sm text-slate-700"
          >
            <X className="h-4 w-4" /> Hủy
          </button>
          <button
            type="submit"
            disabled={savingLesson}
            className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-2 text-sm font-medium text-white disabled:opacity-50"
          >
            <Save className="h-4 w-4" /> {savingLesson ? 'Đang lưu...' : 'Lưu bài học'}
          </button>
        </div>
      </form>
    );
  };

  if (loading) return <div className="p-8 text-center text-slate-500">Đang tải môn học...</div>;

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <Link to="/subjects" className="inline-flex items-center gap-2 text-sm font-medium text-indigo-700 hover:text-indigo-900">
        <ArrowLeft className="h-4 w-4" /> Quay lại môn học
      </Link>

      {error && <div role="alert" className="rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}

      {subject && (
        <>
          <header className="rounded-2xl border border-slate-200 bg-white p-6">
            <p className="text-sm font-medium text-indigo-600">Môn học</p>
            <h1 className="mt-1 text-2xl font-bold text-slate-900">{subject.name}</h1>
            {subject.description && <p className="mt-2 text-slate-600">{subject.description}</p>}
            <p className="mt-3 text-sm text-slate-500">{chapters.length} chương học</p>
          </header>

          <div className="space-y-4">
            <div className="flex flex-wrap items-end justify-between gap-3">
              <div>
                <h2 className="text-xl font-bold text-slate-900">Nội dung môn học</h2>
                <p className="mt-1 text-sm text-slate-500">Các chương, bài học, video và quiz của môn học.</p>
              </div>
              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  onClick={startNewChapter}
                  className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-3 py-2 text-sm font-medium text-white hover:bg-indigo-700"
                >
                  <Plus className="h-4 w-4" /> Thêm chương
                </button>
                <button
                  type="button"
                  onClick={() => navigate(`/exams/new?subjectId=${subject.id}`)}
                  className="inline-flex items-center gap-2 rounded-lg border border-indigo-200 bg-white px-3 py-2 text-sm font-medium text-indigo-700 hover:bg-indigo-50"
                >
                  <CircleHelp className="h-4 w-4" /> Quiz toàn môn
                </button>
              </div>
            </div>

            {chapterDraft && (
            <form onSubmit={handleSaveChapter} className="space-y-3 rounded-xl border border-indigo-200 bg-indigo-50/50 p-4">
              <h3 className="font-semibold text-slate-900">{chapterDraft.id ? 'Chỉnh sửa chương' : 'Thêm chương'}</h3>
              <input
                required
                maxLength={150}
                value={chapterDraft.name}
                onChange={(event) => setChapterDraft({ ...chapterDraft, name: event.target.value })}
                placeholder="Tên chương"
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
              />
              <textarea
                maxLength={2000}
                rows={2}
                value={chapterDraft.description}
                onChange={(event) => setChapterDraft({ ...chapterDraft, description: event.target.value })}
                placeholder="Mô tả chương (không bắt buộc)"
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
              />
              <div className="flex flex-wrap justify-end gap-2">
                <input
                  type="number"
                  min={0}
                  value={chapterDraft.orderIndex}
                  onChange={(event) => setChapterDraft({ ...chapterDraft, orderIndex: Number(event.target.value) })}
                  aria-label="Thứ tự chương"
                  className="w-28 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                />
                <button type="button" onClick={() => setChapterDraft(null)} className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
                  Hủy
                </button>
                <button type="submit" disabled={savingChapter} className="rounded-lg bg-indigo-600 px-3 py-2 text-sm font-medium text-white disabled:opacity-50">
                  {savingChapter ? 'Đang lưu...' : 'Lưu chương'}
                </button>
              </div>
            </form>
            )}

            {chapters.length === 0 ? (
              <div className="rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center text-slate-500">
                Môn học này chưa có chương nào.
              </div>
            ) : (
              chapters.map((chapter) => {
                const lessons = lessonsByChapter[chapter.id] || [];
                return (
                  <section key={chapter.id} className="overflow-hidden rounded-xl border border-slate-200 bg-white">
                    <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 p-5">
                      <span className="flex min-w-0 items-center gap-3">
                        <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-indigo-50 text-indigo-600">
                          <BookOpen className="h-5 w-5" />
                        </span>
                        <span className="min-w-0">
                          <span className="block font-semibold text-slate-900">{chapter.orderIndex}. {chapter.name}</span>
                          {chapter.description && <span className="mt-1 block text-sm text-slate-500">{chapter.description}</span>}
                        </span>
                      </span>
                      <div className="flex items-center gap-2">
                        <span className="mr-1 text-sm text-slate-500">{lessons.length} bài học</span>
                        <button
                          type="button"
                          onClick={() => startEditChapter(chapter)}
                          aria-label={`Sửa chương ${chapter.name}`}
                          className="rounded-lg border border-slate-300 p-2 text-slate-600 hover:bg-slate-50"
                        >
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => void handleDeleteChapter(chapter)}
                          aria-label={`Xóa chương ${chapter.name}`}
                          className="rounded-lg border border-rose-200 p-2 text-rose-600 hover:bg-rose-50"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </div>

                    <div className="space-y-4 p-5">
                        {chapter.studyNotes && (
                          <div className="whitespace-pre-wrap rounded-lg bg-indigo-50 p-4 text-sm leading-6 text-slate-700">
                            {chapter.studyNotes}
                          </div>
                        )}

                        <div className="flex items-center justify-between gap-3">
                          <h3 className="font-semibold text-slate-800">Bài học ({lessons.length})</h3>
                          <button
                            type="button"
                            onClick={() => startNewLesson(chapter.id)}
                            className="inline-flex items-center gap-1 rounded-lg bg-indigo-600 px-3 py-2 text-sm font-medium text-white hover:bg-indigo-700"
                          >
                            <Plus className="h-4 w-4" /> Thêm bài học
                          </button>
                        </div>

                        {lessons.length === 0 ? (
                          <p className="rounded-lg bg-slate-50 p-4 text-sm text-slate-500">Chưa có bài học trong chương này.</p>
                        ) : (
                          <div className="space-y-3">
                            {lessons.map((lesson) => {
                              const videoInfo = lesson.videoUrl ? getVideoInfo(lesson.videoUrl) : {};
                              return (
                                <article key={lesson.id} className="rounded-xl border border-slate-200 p-4">
                                  <div className="flex flex-wrap items-start justify-between gap-3">
                                    <div>
                                      <h4 className="font-semibold text-slate-900">{lesson.orderIndex}. {lesson.name}</h4>
                                      <p className="mt-1 text-sm text-slate-600">{lesson.learningObjective}</p>
                                    </div>
                                    <div className="flex gap-2">
                                      <button
                                        type="button"
                                        onClick={() => startEditLesson(lesson)}
                                        className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
                                      >
                                        <Pencil className="h-3.5 w-3.5" /> Sửa nội dung
                                      </button>
                                      <button
                                        type="button"
                                        onClick={() => void handleDeleteLesson(lesson)}
                                        aria-label={`Xóa bài học ${lesson.name}`}
                                        className="inline-flex items-center gap-1 rounded-lg border border-rose-200 px-2.5 py-1.5 text-xs font-medium text-rose-600 hover:bg-rose-50"
                                      >
                                        <Trash2 className="h-3.5 w-3.5" /> Xóa
                                      </button>
                                    </div>
                                  </div>

                                  <div className="mt-4 grid gap-4 lg:grid-cols-2">
                                    <div className="rounded-lg bg-slate-50 p-4">
                                      <h5 className="flex items-center gap-2 text-sm font-semibold text-slate-800">
                                        <Play className="h-4 w-4 text-indigo-600" /> Video bài học
                                      </h5>
                                      {videoInfo.embedUrl ? (
                                        <div className="mt-3 aspect-video overflow-hidden rounded-lg bg-black">
                                          <iframe
                                            src={videoInfo.embedUrl}
                                            title={`Video: ${lesson.name}`}
                                            className="h-full w-full"
                                            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                                            allowFullScreen
                                          />
                                        </div>
                                      ) : videoInfo.directUrl ? (
                                        <video className="mt-3 w-full rounded-lg" controls src={videoInfo.directUrl}>
                                          Trình duyệt không hỗ trợ phát video.
                                        </video>
                                      ) : lesson.videoUrl ? (
                                        <a
                                          href={lesson.videoUrl}
                                          target="_blank"
                                          rel="noreferrer"
                                          className="mt-2 inline-block break-all text-sm text-indigo-700 underline"
                                        >
                                          Mở video trong tab mới
                                        </a>
                                      ) : (
                                        <p className="mt-2 text-sm text-slate-500">Chưa thêm video.</p>
                                      )}
                                    </div>

                                    <div className="rounded-lg bg-slate-50 p-4">
                                      <h5 className="text-sm font-semibold text-slate-800">Nội dung bài học</h5>
                                      {lesson.content ? (
                                        <p className="mt-2 whitespace-pre-wrap text-sm leading-6 text-slate-700">{lesson.content}</p>
                                      ) : (
                                        <p className="mt-2 text-sm text-slate-500">Chưa thêm nội dung bài học.</p>
                                      )}
                                    </div>
                                  </div>

                                  <div className="mt-4 flex flex-wrap items-center justify-between gap-3 rounded-lg border border-indigo-100 bg-indigo-50/60 p-3">
                                    <div>
                                      <p className="text-sm font-semibold text-slate-800">Quiz bài học</p>
                                      <p className="text-xs text-slate-500">Sử dụng ngân hàng câu hỏi của chương này.</p>
                                    </div>
                                    <button
                                      type="button"
                                      onClick={() => navigate(
                                        `/exams/new?subjectId=${subject.id}&chapterId=${chapter.id}&title=${encodeURIComponent(lesson.name)}`
                                      )}
                                      className="inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-3 py-2 text-sm font-medium text-white hover:bg-indigo-700"
                                    >
                                      <CircleHelp className="h-4 w-4" /> Làm quiz
                                    </button>
                                  </div>
                                </article>
                              );
                            })}
                          </div>
                        )}

                        {renderLessonForm(chapter.id)}
                    </div>
                  </section>
                );
              })
            )}
          </div>
        </>
      )}
    </div>
  );
};
