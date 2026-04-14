-- V1: Create initial PillStack schema
-- All tables needed for core functionality: users, auth, medications, push, audit

-- Users table
CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE INDEX idx_app_users_email ON app_users(email);

-- Magic link tokens for passwordless authentication
CREATE TABLE magic_link_tokens (
    token UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_magic_link_tokens_expires_at ON magic_link_tokens(expires_at);

-- Medications
CREATE TABLE medications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    stock INT NOT NULL,
    dosage_schedule_json TEXT NOT NULL
);

CREATE INDEX idx_medications_user_id ON medications(user_id);

-- Push notification subscriptions
CREATE TABLE push_subscriptions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    endpoint VARCHAR(2048) NOT NULL,
    p256dh VARCHAR(512) NOT NULL,
    auth VARCHAR(512) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_push_subscriptions_user_id ON push_subscriptions(user_id);
CREATE INDEX idx_push_subscriptions_endpoint ON push_subscriptions(endpoint);

-- Audit log
CREATE TABLE audit_log_entries (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    slot_name VARCHAR(100)
);

CREATE INDEX idx_audit_log_entries_user_id ON audit_log_entries(user_id);

-- Time slot configuration
CREATE TABLE time_slot_configurations (
    user_id UUID PRIMARY KEY,
    morning_time TIME NOT NULL,
    evening_time TIME NOT NULL
);
