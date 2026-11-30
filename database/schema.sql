CREATE DATABASE IF NOT EXISTS flowsuite_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE flowsuite_db;

CREATE TABLE organizations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(220) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE memberships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    UNIQUE KEY uq_membership_org_user (organization_id, user_id),
    CONSTRAINT fk_membership_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_membership_user
        FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    price DECIMAL(10, 2) NOT NULL,
    max_seats INT NOT NULL,
    max_projects INT NOT NULL,
    api_limit INT NOT NULL,
    advanced_analytics BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

CREATE TABLE subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL UNIQUE,
    plan_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    renewal_date TIMESTAMP NULL,
    CONSTRAINT fk_subscription_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_subscription_plan
        FOREIGN KEY (plan_id) REFERENCES plans (id)
) ENGINE=InnoDB;

CREATE TABLE projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL DEFAULT '',
    description TEXT,
    start_date DATE,
    due_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'Planning',
    priority VARCHAR(30) NOT NULL DEFAULT 'Medium',
    progress INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_project_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    INDEX idx_project_org_status (organization_id, status)
) ENGINE=InnoDB;

CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    assignee_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    priority VARCHAR(30) NOT NULL DEFAULT 'Medium',
    status VARCHAR(30) NOT NULL DEFAULT 'To Do',
    start_date DATE,
    due_date DATE,
    CONSTRAINT fk_task_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_task_project
        FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_task_assignee
        FOREIGN KEY (assignee_id) REFERENCES users (id),
    INDEX idx_task_org_status (organization_id, status)
) ENGINE=InnoDB;

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    company_name VARCHAR(200),
    email VARCHAR(320),
    phone VARCHAR(50),
    address TEXT,
    notes TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT fk_customer_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    INDEX idx_customer_org_name (organization_id, name)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    description TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_org
        FOREIGN KEY (organization_id) REFERENCES organizations (id),
    INDEX idx_audit_org_timestamp (organization_id, timestamp)
) ENGINE=InnoDB;
