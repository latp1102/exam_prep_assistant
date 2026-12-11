import React, { ChangeEvent, useEffect, useMemo, useRef, useState } from 'react';
import { apiClient, extractErrorMessage } from '../../../services/apiClient';
import { ApiResponse } from '../../../types/api';

type PlannerRecord = { id: string; [key: string]: string };

interface ProjectInfo {
  name: string;
  domain: string;
  executor: string;
  guide: string;
  mainGoal: string;
  startDate: string;
  projectWeeks: string;
  weeklyHours: string;
  links: string;
}

interface PlannerWorkspace {
  project: ProjectInfo;
  objectives: PlannerRecord[];
  features: PlannerRecord[];
  tasks: PlannerRecord[];
  weekPlans: PlannerRecord[];
  risks: PlannerRecord[];
  weeklyLogs: PlannerRecord[];
  resources: PlannerRecord[];
}

interface PlannerResponse {
  workspace: PlannerWorkspace | null;
  updatedAt: string | null;
}

type SectionKey = Exclude<keyof PlannerWorkspace, 'project'>;
type Field = {
  key: string;
  label: string;
  type?: 'text' | 'date' | 'number' | 'url' | 'textarea';
  required?: boolean;
  options?: string[];
};
type SectionConfig = {
  key: SectionKey;
  label: string;
  description: string;
  fields: Field[];
};

const EMPTY_PROJECT: ProjectInfo = {
  name: '',
  domain: '',
  executor: '',
  guide: '',
  mainGoal: '',
  startDate: '',
  projectWeeks: '15',
  weeklyHours: '',
  links: '',
};

const createEmptyWorkspace = (): PlannerWorkspace => ({
  project: { ...EMPTY_PROJECT },
  objectives: [],
  features: [],
  tasks: [],
  weekPlans: [],
  risks: [],
  weeklyLogs: [],
  resources: [],
});

const SECTIONS: SectionConfig[] = [
  {
    key: 'objectives',
    label: 'Mục tiêu',
    description: 'Kết quả cần đạt, mức ưu tiên, hạn và tiến độ tính năng liên quan.',
    fields: [
      { key: 'code', label: 'Mã', required: true },
      { key: 'title', label: 'Mục tiêu', required: true },
      { key: 'measure', label: 'Kết quả cần đạt / cách đo', type: 'textarea' },
      { key: 'priority', label: 'Ưu tiên', options: ['Cao', 'Trung bình', 'Thấp'] },
      { key: 'dueDate', label: 'Hạn', type: 'date' },
      { key: 'status', label: 'Trạng thái', options: ['Chưa bắt đầu', 'Đang thực hiện', 'Hoàn thành', 'Tạm hoãn'] },
      { key: 'notes', label: 'Ghi chú', type: 'textarea' },
    ],
  },
  {
    key: 'features',
    label: 'Tính năng',
    description: 'Backlog tính năng, user story, tiêu chí nghiệm thu và tiến độ task.',
    fields: [
      { key: 'code', label: 'Mã', required: true },
      { key: 'title', label: 'Tên tính năng', required: true },
      { key: 'module', label: 'Module' },
      { key: 'objectiveCode', label: 'Mã mục tiêu' },
      { key: 'priority', label: 'Ưu tiên', options: ['Bắt buộc', 'Nên có', 'Có thể có', 'Để sau'] },
      { key: 'status', label: 'Trạng thái', options: ['Chưa bắt đầu', 'Đang thiết kế', 'Đang code', 'Đang test', 'Hoàn thành'] },
      { key: 'plannedWeek', label: 'Tuần dự kiến xong', type: 'number' },
      { key: 'description', label: 'Mô tả / User story', type: 'textarea' },
      { key: 'acceptanceCriteria', label: 'Tiêu chí nghiệm thu', type: 'textarea' },
    ],
  },
  {
    key: 'tasks',
    label: 'Task theo tuần',
    description: 'Công việc, hạn, trạng thái, tính năng liên quan và giờ ước tính / thực tế.',
    fields: [
      { key: 'code', label: 'Mã task', required: true },
      { key: 'week', label: 'Tuần', type: 'number' },
      { key: 'title', label: 'Công việc', required: true },
      { key: 'dueDate', label: 'Hạn hoàn thành', type: 'date' },
      { key: 'status', label: 'Trạng thái', options: ['Chưa bắt đầu', 'Đang làm', 'Chờ review', 'Bị chặn', 'Hoàn thành'] },
      { key: 'priority', label: 'Ưu tiên', options: ['Cao', 'Trung bình', 'Thấp'] },
      { key: 'featureCode', label: 'Mã tính năng' },
      { key: 'estimatedHours', label: 'Giờ ước tính', type: 'number' },
      { key: 'actualHours', label: 'Giờ thực tế', type: 'number' },
      { key: 'note', label: 'Ghi chú / Link PR', type: 'textarea' },
    ],
  },
  {
    key: 'weekPlans',
    label: 'Kế hoạch tuần',
    description: 'Mục tiêu, milestone, vướng mắc và tổng hợp tự động từ task theo tuần.',
    fields: [
      { key: 'week', label: 'Tuần', type: 'number', required: true },
      { key: 'startDate', label: 'Từ ngày', type: 'date' },
      { key: 'endDate', label: 'Đến ngày', type: 'date' },
      { key: 'goal', label: 'Mục tiêu tuần', type: 'textarea' },
      { key: 'milestone', label: 'Milestone / Demo', type: 'textarea' },
      { key: 'blockers', label: 'Vướng mắc & tự nhận xét', type: 'textarea' },
    ],
  },
  {
    key: 'risks',
    label: 'Rủi ro',
    description: 'Theo dõi mức độ, trạng thái, hạn xử lý và phương án ứng phó.',
    fields: [
      { key: 'code', label: 'Mã', required: true },
      { key: 'title', label: 'Rủi ro / vấn đề', required: true },
      { key: 'severity', label: 'Mức độ', options: ['Cao', 'Trung bình', 'Thấp'] },
      { key: 'status', label: 'Trạng thái', options: ['Mở', 'Đang xử lý', 'Đã xử lý'] },
      { key: 'dueDate', label: 'Hạn xử lý', type: 'date' },
      { key: 'mitigation', label: 'Phương án xử lý', type: 'textarea' },
      { key: 'recordedAt', label: 'Ngày ghi nhận', type: 'date' },
    ],
  },
  {
    key: 'weeklyLogs',
    label: 'Nhật ký tuần',
    description: 'Lưu ghi chú, bài học, việc tiếp theo và đường dẫn tham khảo.',
    fields: [
      { key: 'date', label: 'Ngày', type: 'date', required: true },
      { key: 'week', label: 'Tuần', type: 'number' },
      { key: 'type', label: 'Loại ghi chú', options: ['Tự review cuối tuần', 'Họp với người hướng dẫn', 'Rút kinh nghiệm', 'Ý tưởng / ghi chú khác'] },
      { key: 'content', label: 'Nội dung / việc đã làm', type: 'textarea' },
      { key: 'lesson', label: 'Bài học & việc cần làm tiếp', type: 'textarea' },
      { key: 'reference', label: 'Link tham khảo', type: 'url' },
    ],
  },
  {
    key: 'resources',
    label: 'Tài nguyên',
    description: 'Quản lý repo, tài liệu, thiết kế, môi trường demo và tài liệu tham khảo.',
    fields: [
      { key: 'name', label: 'Tên tài nguyên', required: true },
      { key: 'type', label: 'Loại', options: ['Repo / Code', 'Tài liệu đặc tả', 'Thiết kế', 'Thư mục chia sẻ', 'Môi trường', 'Công cụ quản lý', 'Tài liệu tham khảo'] },
      { key: 'url', label: 'Link', type: 'url' },
      { key: 'updatedAt', label: 'Cập nhật lần cuối', type: 'date' },
      { key: 'description', label: 'Mô tả', type: 'textarea' },
    ],
  },
];

const getRecords = (workspace: PlannerWorkspace, key: SectionKey) => workspace[key];
const isComplete = (status = '') => status.toLocaleLowerCase('vi') === 'hoàn thành';
const toNumber = (value?: string) => Number(value || 0) || 0;
const makeId = () => `${Date.now()}-${Math.random().toString(36).slice(2, 9)}`;

function calculateEndDate(startDate: string, weeks: string) {
  if (!startDate || !weeks) return '';
  const date = new Date(`${startDate}T00:00:00`);
  const weekCount = Number(weeks);
  if (Number.isNaN(date.getTime()) || !Number.isFinite(weekCount) || weekCount <= 0) return '';
  date.setDate(date.getDate() + weekCount * 7 - 1);
  return date.toLocaleDateString('vi-VN');
}

function getComputedValues(section: SectionKey, record: PlannerRecord, workspace: PlannerWorkspace): string[] {
  if (section === 'objectives') {
    const features = workspace.features.filter((item) => item.objectiveCode === record.code);
    const completed = features.filter((item) => isComplete(item.status)).length;
    return [String(features.length), String(completed), `${features.length ? Math.round((completed / features.length) * 100) : 0}%`];
  }
  if (section === 'features') {
    const tasks = workspace.tasks.filter((item) => item.featureCode === record.code);
    const completed = tasks.filter((item) => isComplete(item.status)).length;
    return [String(tasks.length), String(completed), `${tasks.length ? Math.round((completed / tasks.length) * 100) : 0}%`];
  }
  if (section === 'tasks') {
    const overdue = Boolean(record.dueDate && record.dueDate < new Date().toISOString().slice(0, 10) && !isComplete(record.status));
    return [overdue ? 'Quá hạn' : '', `${toNumber(record.actualHours)} / ${toNumber(record.estimatedHours)} giờ`];
  }
  if (section === 'weekPlans') {
    const tasks = workspace.tasks.filter((item) => item.week === record.week);
    const completed = tasks.filter((item) => isComplete(item.status)).length;
    const overdue = tasks.filter((item) =>
      Boolean(item.dueDate && item.dueDate < new Date().toISOString().slice(0, 10) && !isComplete(item.status))
    ).length;
    return [
      String(tasks.length),
      String(completed),
      `${tasks.length ? Math.round((completed / tasks.length) * 100) : 0}%`,
      String(overdue),
      `${tasks.reduce((sum, item) => sum + toNumber(item.estimatedHours), 0)} / ${tasks.reduce((sum, item) => sum + toNumber(item.actualHours), 0)} giờ`,
      tasks.reduce((sum, item) => sum + toNumber(item.estimatedHours), 0) > toNumber(workspace.project.weeklyHours) && workspace.project.weeklyHours
        ? 'Quá tải'
        : '',
    ];
  }
  return [];
}

const COMPUTED_LABELS: Partial<Record<SectionKey, string[]>> = {
  objectives: ['Số tính năng', 'Tính năng xong', '% xong'],
  features: ['Số task', 'Task xong', '% xong'],
  tasks: ['Cảnh báo', 'Giờ thực tế / ước tính'],
  weekPlans: ['Số task', 'Task xong', '% xong', 'Task quá hạn', 'Giờ ước tính / thực tế', 'Cảnh báo tải'],
};

export const ProjectPlannerPage: React.FC = () => {
  const [workspace, setWorkspace] = useState<PlannerWorkspace>(createEmptyWorkspace);
  const [activeSection, setActiveSection] = useState<'overview' | SectionKey>('overview');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [importing, setImporting] = useState(false);
  const [exporting, setExporting] = useState(false);
  const [dirty, setDirty] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const workspaceRef = useRef(workspace);
  const fileInputRef = useRef<HTMLInputElement>(null);
  workspaceRef.current = workspace;

  useEffect(() => {
    const loadWorkspace = async () => {
      try {
        const response = await apiClient.get<ApiResponse<PlannerResponse>>('/project-planner');
        const saved = response.data.data.workspace;
        if (saved) {
          setWorkspace({ ...createEmptyWorkspace(), ...saved, project: { ...EMPTY_PROJECT, ...saved.project } });
        }
      } catch (err) {
        setError(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    void loadWorkspace();
  }, []);

  const updateProject = (key: keyof ProjectInfo, value: string) => {
    setWorkspace((current) => ({ ...current, project: { ...current.project, [key]: value } }));
    setDirty(true);
    setNotice('');
  };

  const updateRecords = (key: SectionKey, records: PlannerRecord[]) => {
    setWorkspace((current) => ({ ...current, [key]: records }));
    setDirty(true);
    setNotice('');
  };

  const saveWorkspace = async () => {
    const snapshot = workspace;
    setSaving(true);
    setError('');
    setNotice('');
    try {
      await apiClient.put('/project-planner', { workspace: snapshot });
      if (workspaceRef.current === snapshot) {
        setDirty(false);
        setNotice('Đã lưu kế hoạch dự án.');
      } else {
        setDirty(true);
        setNotice('Đã lưu bản trước đó; còn thay đổi mới chưa được lưu.');
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const importWorkbook = async (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file || !window.confirm('Nhập file Excel sẽ thay thế toàn bộ dữ liệu quản lý dự án hiện tại. Tiếp tục?')) return;

    const formData = new FormData();
    formData.append('file', file);
    setImporting(true);
    setError('');
    setNotice('');
    try {
      const response = await apiClient.post<ApiResponse<PlannerResponse>>('/project-planner/import', formData);
      const imported = response.data.data.workspace;
      if (!imported) throw new Error('File Excel không trả về dữ liệu hợp lệ');
      const normalized = { ...createEmptyWorkspace(), ...imported, project: { ...EMPTY_PROJECT, ...imported.project } };
      workspaceRef.current = normalized;
      setWorkspace(normalized);
      setDirty(false);
      setNotice('Đã nhập và lưu dữ liệu từ file Excel.');
    } catch (err) {
      setError(extractErrorMessage(err, 'Không thể nhập file Excel'));
    } finally {
      setImporting(false);
    }
  };

  const exportWorkbook = async () => {
    setExporting(true);
    setError('');
    setNotice('');
    try {
      const response = await apiClient.get<Blob>('/project-planner/export', { responseType: 'blob' });
      const url = URL.createObjectURL(response.data);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'project-planner.xlsx';
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.setTimeout(() => URL.revokeObjectURL(url), 1000);
      setNotice('Đã tải file Excel.');
    } catch (err) {
      setError(extractErrorMessage(err, 'Không thể xuất file Excel'));
    } finally {
      setExporting(false);
    }
  };

  const summary = useMemo(() => {
    const completedTasks = workspace.tasks.filter((task) => isComplete(task.status)).length;
    const overdueTasks = workspace.tasks.filter((task) =>
      Boolean(task.dueDate && task.dueDate < new Date().toISOString().slice(0, 10) && !isComplete(task.status))
    ).length;
    const completedFeatures = workspace.features.filter((feature) => isComplete(feature.status)).length;
    const openRisks = workspace.risks.filter((risk) => risk.status !== 'Đã xử lý').length;
    return { completedTasks, overdueTasks, completedFeatures, openRisks };
  }, [workspace]);

  if (loading) return <div className="p-8 text-center text-sm text-slate-500">Đang tải kế hoạch dự án...</div>;

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-indigo-600">SOLO PROJECT PLANNER</p>
          <h1 className="mt-1 text-2xl font-bold text-slate-900">Quản lý dự án cá nhân</h1>
          <p className="mt-1 text-sm text-slate-500">Theo dõi mục tiêu, backlog, task, tiến độ tuần, rủi ro và tài nguyên.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          <input ref={fileInputRef} type="file" accept=".xlsx" className="hidden" onChange={importWorkbook} />
          <button type="button" onClick={() => fileInputRef.current?.click()} disabled={importing} className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50">
            {importing ? 'Đang nhập...' : 'Nhập Excel'}
          </button>
          <button type="button" onClick={exportWorkbook} disabled={exporting || dirty} title={dirty ? 'Lưu thay đổi trước khi xuất' : undefined} className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-50">
            {exporting ? 'Đang xuất...' : dirty ? 'Lưu trước khi xuất' : 'Xuất Excel'}
          </button>
          <button
            type="button"
            onClick={saveWorkspace}
            disabled={saving || !dirty}
            className="rounded-lg bg-indigo-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {saving ? 'Đang lưu...' : dirty ? 'Lưu thay đổi' : 'Đã lưu'}
          </button>
        </div>
      </header>

      {error && <div role="alert" className="rounded-lg border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
      {notice && <div role="status" className="rounded-lg border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700">{notice}</div>}

      <nav className="flex gap-2 overflow-x-auto border-b border-slate-200 pb-2">
        {[{ key: 'overview' as const, label: 'Tổng quan' }, ...SECTIONS.map(({ key, label }) => ({ key, label }))].map((item) => (
          <button
            type="button"
            key={item.key}
            onClick={() => setActiveSection(item.key)}
            className={`shrink-0 rounded-lg px-3 py-2 text-sm font-medium ${
              activeSection === item.key ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:bg-slate-100'
            }`}
          >
            {item.label}
          </button>
        ))}
      </nav>

      {activeSection === 'overview' ? (
        <div className="space-y-5">
          <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
            <SummaryCard label="Mục tiêu" value={`${workspace.objectives.filter((item) => isComplete(item.status)).length}/${workspace.objectives.length}`} />
            <SummaryCard label="Tính năng hoàn thành" value={`${summary.completedFeatures}/${workspace.features.length}`} />
            <SummaryCard label="Task hoàn thành" value={`${summary.completedTasks}/${workspace.tasks.length}`} />
            <SummaryCard label="Task quá hạn · Rủi ro mở" value={`${summary.overdueTasks} · ${summary.openRisks}`} />
          </div>

          <section className="rounded-xl border border-slate-200 bg-white p-5">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
              <div>
                <h2 className="font-semibold text-slate-900">Thông tin dự án</h2>
                <p className="text-xs text-slate-500">Ngày kết thúc dự kiến được tính từ ngày bắt đầu và số tuần.</p>
              </div>
              <p className="text-sm text-slate-600">Kết thúc dự kiến: <strong>{calculateEndDate(workspace.project.startDate, workspace.project.projectWeeks) || '—'}</strong></p>
            </div>
            <div className="grid gap-3 sm:grid-cols-2">
              <ProjectInput label="Tên dự án" value={workspace.project.name} onChange={(value) => updateProject('name', value)} />
              <ProjectInput label="Lĩnh vực" value={workspace.project.domain} onChange={(value) => updateProject('domain', value)} />
              <ProjectInput label="Người thực hiện" value={workspace.project.executor} onChange={(value) => updateProject('executor', value)} />
              <ProjectInput label="Người hướng dẫn / góp ý" value={workspace.project.guide} onChange={(value) => updateProject('guide', value)} />
              <ProjectInput label="Ngày bắt đầu" type="date" value={workspace.project.startDate} onChange={(value) => updateProject('startDate', value)} />
              <ProjectInput label="Số tuần dự án" type="number" value={workspace.project.projectWeeks} onChange={(value) => updateProject('projectWeeks', value)} />
              <ProjectInput label="Số giờ mỗi tuần" type="number" value={workspace.project.weeklyHours} onChange={(value) => updateProject('weeklyHours', value)} />
              <ProjectInput label="Repo / Figma / tài liệu" value={workspace.project.links} onChange={(value) => updateProject('links', value)} />
              <label className="text-sm text-slate-700 sm:col-span-2">
                <span className="mb-1 block font-medium">Mục tiêu chính</span>
                <textarea value={workspace.project.mainGoal} onChange={(event) => updateProject('mainGoal', event.target.value)} rows={3} className="w-full rounded-lg border border-slate-300 px-3 py-2" />
              </label>
            </div>
          </section>

          <section className="rounded-xl border border-slate-200 bg-white p-5">
            <h2 className="font-semibold text-slate-900">Danh mục chọn trong template</h2>
            <p className="mt-1 text-sm text-slate-500">Các trạng thái và mức ưu tiên trong những sheet khác được chọn từ danh mục cố định, tương ứng với sheet “Dropdown options” trong Excel.</p>
            <div className="mt-3 flex flex-wrap gap-2">
              {['Chưa bắt đầu', 'Đang làm', 'Chờ review', 'Bị chặn', 'Hoàn thành', 'Cao', 'Trung bình', 'Thấp', 'Mở', 'Đang xử lý', 'Đã xử lý'].map((value) => (
                <span key={value} className="rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-600">{value}</span>
              ))}
            </div>
          </section>
        </div>
      ) : (
        <RecordSection
          key={activeSection}
          config={SECTIONS.find((section) => section.key === activeSection)!}
          records={getRecords(workspace, activeSection)}
          workspace={workspace}
          onChange={(records) => updateRecords(activeSection, records)}
        />
      )}
    </div>
  );
};

const SummaryCard: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div className="rounded-xl border border-slate-200 bg-white p-4">
    <p className="text-xs font-medium text-slate-500">{label}</p>
    <p className="mt-2 text-2xl font-bold text-slate-900">{value}</p>
  </div>
);

const ProjectInput: React.FC<{
  label: string;
  value: string;
  onChange: (value: string) => void;
  type?: 'text' | 'date' | 'number';
}> = ({ label, value, onChange, type = 'text' }) => (
  <label className="text-sm text-slate-700">
    <span className="mb-1 block font-medium">{label}</span>
    <input type={type} min={type === 'number' ? 0 : undefined} value={value} onChange={(event) => onChange(event.target.value)} className="w-full rounded-lg border border-slate-300 px-3 py-2" />
  </label>
);

const RecordSection: React.FC<{
  config: SectionConfig;
  records: PlannerRecord[];
  workspace: PlannerWorkspace;
  onChange: (records: PlannerRecord[]) => void;
}> = ({ config, records, workspace, onChange }) => {
  const [editing, setEditing] = useState<PlannerRecord | null>(null);
  const [search, setSearch] = useState('');
  const computedLabels = COMPUTED_LABELS[config.key] || [];
  const visibleRecords = records.filter((record) =>
    Object.values(record).some((value) => value.toLocaleLowerCase('vi').includes(search.toLocaleLowerCase('vi')))
  );

  const openNew = () => setEditing({ id: makeId(), ...Object.fromEntries(config.fields.map((field) => [field.key, ''])) });
  const saveRecord = (event: React.FormEvent) => {
    event.preventDefault();
    if (!editing) return;
    const exists = records.some((record) => record.id === editing.id);
    onChange(exists ? records.map((record) => (record.id === editing.id ? editing : record)) : [...records, editing]);
    setEditing(null);
  };

  return (
    <section className="space-y-4">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-xl font-bold text-slate-900">{config.label}</h2>
          <p className="text-sm text-slate-500">{config.description}</p>
        </div>
        <div className="flex gap-2">
          <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Tìm trong danh sách..." className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
          <button type="button" onClick={openNew} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white hover:bg-indigo-700">+ Thêm</button>
        </div>
      </div>

      {editing && (
        <form onSubmit={saveRecord} className="grid gap-3 rounded-xl border border-indigo-200 bg-indigo-50/50 p-4 sm:grid-cols-2 xl:grid-cols-3">
          <h3 className="font-semibold text-slate-900 sm:col-span-2 xl:col-span-3">{records.some((record) => record.id === editing.id) ? 'Cập nhật' : 'Thêm mới'} · {config.label}</h3>
          {config.fields.map((field) => {
            const options = field.key === 'objectiveCode' && config.key === 'features'
              ? workspace.objectives.map((item) => item.code).filter(Boolean)
              : field.key === 'featureCode' && config.key === 'tasks'
                ? workspace.features.map((item) => item.code).filter(Boolean)
                : field.options;
            return (
              <label key={field.key} className={`text-sm text-slate-700 ${field.type === 'textarea' ? 'sm:col-span-2 xl:col-span-3' : ''}`}>
                <span className="mb-1 block font-medium">{field.label}{field.required ? ' *' : ''}</span>
                {options ? (
                  <select required={field.required} value={editing[field.key] || ''} onChange={(event) => setEditing({ ...editing, [field.key]: event.target.value })} className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2">
                    <option value="">— Chọn —</option>
                    {options.map((option) => <option key={option} value={option}>{option}</option>)}
                  </select>
                ) : field.type === 'textarea' ? (
                  <textarea required={field.required} value={editing[field.key] || ''} onChange={(event) => setEditing({ ...editing, [field.key]: event.target.value })} rows={2} className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2" />
                ) : (
                  <input required={field.required} type={field.type || 'text'} min={field.type === 'number' ? 0 : undefined} value={editing[field.key] || ''} onChange={(event) => setEditing({ ...editing, [field.key]: event.target.value })} className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2" />
                )}
              </label>
            );
          })}
          <div className="flex gap-2 sm:col-span-2 xl:col-span-3">
            <button type="submit" className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white">Lưu dòng</button>
            <button type="button" onClick={() => setEditing(null)} className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm">Hủy</button>
          </div>
        </form>
      )}

      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white">
        {visibleRecords.length === 0 ? (
          <p className="p-8 text-center text-sm text-slate-500">{search ? 'Không tìm thấy dữ liệu phù hợp.' : 'Chưa có dữ liệu. Chọn “Thêm” để bắt đầu.'}</p>
        ) : (
          <table className="min-w-full text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                {config.fields.map((field) => <th key={field.key} className="whitespace-nowrap px-3 py-3 font-semibold">{field.label}</th>)}
                {computedLabels.map((label) => <th key={label} className="whitespace-nowrap px-3 py-3 font-semibold">{label}</th>)}
                <th className="px-3 py-3">Thao tác</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {visibleRecords.map((record) => (
                <tr key={record.id} className="align-top hover:bg-slate-50">
                  {config.fields.map((field) => (
                    <td key={field.key} className="max-w-xs px-3 py-3 text-slate-700">
                      {field.type === 'url' && record[field.key] ? (
                        <a href={record[field.key]} target="_blank" rel="noreferrer" className="break-all text-indigo-600 hover:underline">{record[field.key]}</a>
                      ) : (
                        <span className="whitespace-pre-wrap">{record[field.key] || '—'}</span>
                      )}
                    </td>
                  ))}
                  {getComputedValues(config.key, record, workspace).map((value, index) => (
                    <td key={index} className={`whitespace-nowrap px-3 py-3 ${value === 'Quá hạn' || value === 'Quá tải' ? 'font-semibold text-rose-600' : 'text-slate-600'}`}>{value || '—'}</td>
                  ))}
                  <td className="whitespace-nowrap px-3 py-3">
                    <button type="button" onClick={() => setEditing(record)} className="mr-2 text-indigo-600 hover:underline">Sửa</button>
                    <button type="button" onClick={() => {
                      if (window.confirm(`Xóa dòng dữ liệu này khỏi "${config.label}"?`)) onChange(records.filter((item) => item.id !== record.id));
                    }} className="text-rose-600 hover:underline">Xóa</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      <p className="text-xs text-slate-400">{records.length} dòng dữ liệu · các cột tiến độ, giờ, quá hạn và cảnh báo được tính tự động từ dữ liệu liên quan.</p>
    </section>
  );
};
