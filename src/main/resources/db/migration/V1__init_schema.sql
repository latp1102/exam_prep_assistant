create table if not exists users (
    id bigint auto_increment primary key,
    email varchar(255) not null,
    password_hash varchar(255) not null,
    full_name varchar(150) not null,
    role varchar(20) not null default 'STUDENT',
    status varchar(20) not null default 'ACTIVE',
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_users_email unique (email)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_users_role on users (role);
create index idx_users_status on users (status);

create table if not exists refresh_tokens (
    id bigint auto_increment primary key,
    user_id bigint not null,
    token_hash varchar(255) not null,
    expires_at datetime(6) not null,
    revoked boolean not null default false,
    created_at datetime(6) not null,
    constraint uq_rt_token_hash unique (token_hash),
    constraint fk_rt_user foreign key (user_id) references users (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_rt_user on refresh_tokens (user_id);
create index idx_rt_expires on refresh_tokens (expires_at);

create table if not exists subjects (
    id bigint auto_increment primary key,
    user_id bigint not null,
    name varchar(150) not null,
    description text null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_subject_user_name unique (user_id, name),
    constraint fk_subject_user foreign key (user_id) references users (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_subject_user on subjects (user_id);

create table if not exists chapters (
    id bigint auto_increment primary key,
    subject_id bigint not null,
    name varchar(150) not null,
    description text null,
    order_index int not null default 0,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_chapter_subject_name unique (subject_id, name),
    constraint fk_chapter_subject foreign key (subject_id) references subjects (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_chapter_subject on chapters (subject_id);

create table if not exists materials (
    id bigint auto_increment primary key,
    user_id bigint not null,
    subject_id bigint not null,
    chapter_id bigint null,
    original_filename varchar(255) not null,
    stored_filename varchar(255) not null,
    file_type varchar(100) not null,
    file_size bigint not null,
    storage_path varchar(500) not null,
    extracted_text longtext null,
    status varchar(20) not null default 'PROCESSING',
    error_message varchar(500) null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_mat_stored_filename unique (stored_filename),
    constraint fk_mat_user foreign key (user_id) references users (id) on delete cascade,
    constraint fk_mat_subject foreign key (subject_id) references subjects (id) on delete cascade,
    constraint fk_mat_chapter foreign key (chapter_id) references chapters (id) on delete set null
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_mat_user on materials (user_id);
create index idx_mat_subject on materials (subject_id);
create index idx_mat_chapter on materials (chapter_id);
create index idx_mat_status on materials (status);

create table if not exists questions (
    id bigint auto_increment primary key,
    user_id bigint not null,
    subject_id bigint not null,
    chapter_id bigint null,
    material_id bigint null,
    content text not null,
    explanation text null,
    difficulty varchar(10) not null,
    source varchar(10) not null,
    status varchar(20) not null default 'ACTIVE',
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint fk_q_user foreign key (user_id) references users (id) on delete cascade,
    constraint fk_q_subject foreign key (subject_id) references subjects (id) on delete cascade,
    constraint fk_q_chapter foreign key (chapter_id) references chapters (id) on delete set null,
    constraint fk_q_material foreign key (material_id) references materials (id) on delete set null
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_q_user on questions (user_id);
create index idx_q_subject on questions (subject_id);
create index idx_q_chapter on questions (chapter_id);
create index idx_q_difficulty on questions (difficulty);
create index idx_q_status on questions (status);
create index idx_q_filter on questions (user_id, subject_id, difficulty, status);

create table if not exists question_options (
    id bigint auto_increment primary key,
    question_id bigint not null,
    content text not null,
    is_correct boolean not null default false,
    option_order int not null,
    constraint fk_qo_question foreign key (question_id) references questions (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_qo_question on question_options (question_id);

create table if not exists exams (
    id bigint auto_increment primary key,
    user_id bigint not null,
    subject_id bigint not null,
    title varchar(200) not null,
    difficulty varchar(10) null,
    total_questions int not null,
    duration_minutes int not null,
    status varchar(20) not null default 'IN_PROGRESS',
    score decimal(4,2) null,
    correct_count int not null default 0,
    wrong_count int not null default 0,
    started_at datetime(6) not null,
    submitted_at datetime(6) null,
    created_at datetime(6) not null,
    constraint fk_exam_user foreign key (user_id) references users (id) on delete cascade,
    constraint fk_exam_subject foreign key (subject_id) references subjects (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_exam_user on exams (user_id);
create index idx_exam_status on exams (status);
create index idx_exam_subject on exams (subject_id);
create index idx_exam_started on exams (started_at);

create table if not exists exam_questions (
    id bigint auto_increment primary key,
    exam_id bigint not null,
    question_id bigint not null,
    question_order int not null,
    selected_option_id bigint null,
    is_flagged boolean not null default false,
    is_correct boolean null,
    constraint uq_exam_question unique (exam_id, question_id),
    constraint fk_eq_exam foreign key (exam_id) references exams (id) on delete cascade,
    constraint fk_eq_question foreign key (question_id) references questions (id) on delete restrict,
    constraint fk_eq_selected_option foreign key (selected_option_id) references question_options (id) on delete set null
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_eq_exam on exam_questions (exam_id);
create index idx_eq_question on exam_questions (question_id);

create table if not exists ai_call_logs (
    id bigint auto_increment primary key,
    user_id bigint not null,
    type varchar(30) not null,
    model varchar(50) null,
    status varchar(20) not null,
    latency_ms int null,
    prompt_tokens int null,
    completion_tokens int null,
    error_message varchar(500) null,
    created_at datetime(6) not null,
    constraint fk_ai_user foreign key (user_id) references users (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_ai_user on ai_call_logs (user_id);
create index idx_ai_type on ai_call_logs (type);
create index idx_ai_created on ai_call_logs (created_at);
