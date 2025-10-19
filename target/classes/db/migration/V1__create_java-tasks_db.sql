CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    login VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    user_name VARCHAR(100) NOT NULL,
    email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS tasks (
    task_id BIGSERIAL PRIMARY KEY,
    task_text VARCHAR(255) DEFAULT 'New task',
    action_date TIMESTAMP,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_complete BOOLEAN DEFAULT FALSE,
    user_id BIGINT NOT NULL REFERENCES users(user_id),
    is_delete BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGSERIAL  PRIMARY KEY,
    text VARCHAR(255) NOT NULL,
    date_create TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    task_id BIGINT NOT NULL REFERENCES tasks(task_id),
    user_id BIGINT NOT NULL REFERENCES users(user_id),
    is_read BOOLEAN DEFAULT FALSE
);

