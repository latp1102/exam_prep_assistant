create table lessons (
    id bigint auto_increment primary key,
    chapter_id bigint not null,
    name varchar(150) not null,
    learning_objective text not null,
    order_index int not null default 0,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_lesson_chapter_name unique (chapter_id, name),
    constraint fk_lesson_chapter foreign key (chapter_id) references chapters (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_lesson_chapter on lessons (chapter_id);
