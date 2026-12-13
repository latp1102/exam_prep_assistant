create table audit_logs (
    id bigint auto_increment primary key,
    actor_user_id bigint null,
    actor_email varchar(255) not null,
    action varchar(60) not null,
    target_type varchar(60) not null,
    target_id bigint null,
    details varchar(1000) null,
    created_at datetime(6) not null
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_audit_created on audit_logs (created_at);
create index idx_audit_actor on audit_logs (actor_user_id);
create index idx_audit_action on audit_logs (action);
