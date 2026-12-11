create table project_planner_workspaces (
    id bigint auto_increment primary key,
    user_id bigint not null,
    workspace_data longtext not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    constraint uq_project_planner_user unique (user_id),
    constraint fk_project_planner_user foreign key (user_id) references users (id) on delete cascade
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;
