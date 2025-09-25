-- Momsitter Database DDL
-- PostgreSQL 15

-- 데이터베이스 생성
CREATE DATABASE momsitter
    WITH OWNER momsitter
    ENCODING 'UTF8';

-- 사용자 테이블
CREATE TABLE USERS (
    user_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    birth_date VARCHAR(8) NOT NULL,
    gender VARCHAR(1) NOT NULL CHECK (gender IN ('M', 'W')),
    login_id VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL,
    customer_type VARCHAR(2) NOT NULL CHECK (customer_type IN ('S', 'P', 'SP')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 아이 돌봄 정보 테이블
CREATE TABLE CHILD_CARES (
    care_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    child_name VARCHAR(100) NOT NULL,
    child_birth_date VARCHAR(8) NOT NULL,
    child_gender VARCHAR(1) NOT NULL CHECK (child_gender IN ('M', 'W')),
    special_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(user_id) ON DELETE CASCADE
);

-- 시터 프로필 테이블
CREATE TABLE SITTER_PROFILES (
    profile_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    introduction TEXT NOT NULL,
    experience TEXT NOT NULL,
    hourly_rate INTEGER NOT NULL CHECK (hourly_rate >= 10000),
    available_areas TEXT NOT NULL,
    certifications TEXT,
    careable_ages TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(user_id) ON DELETE CASCADE
);

-- 리프레시 토큰 테이블
CREATE TABLE REFRESH_TOKENS (
    token_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    device_id VARCHAR(100) NOT NULL,
    refresh_token TEXT NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES USERS(user_id) ON DELETE CASCADE,
    UNIQUE(user_id, device_id)
);

-- 인덱스 생성
CREATE INDEX idx_users_login_id ON USERS(login_id);
CREATE INDEX idx_users_email ON USERS(email);
CREATE INDEX idx_child_cares_user_id ON CHILD_CARES(user_id);
CREATE INDEX idx_sitter_profiles_user_id ON SITTER_PROFILES(user_id);
CREATE INDEX idx_refresh_tokens_user_id ON REFRESH_TOKENS(user_id);
CREATE INDEX idx_refresh_tokens_token ON REFRESH_TOKENS(refresh_token);
CREATE INDEX idx_refresh_tokens_expires_at ON REFRESH_TOKENS(expires_at);

-- 코멘트 추가
COMMENT ON TABLE USERS IS '사용자 정보 테이블';
COMMENT ON COLUMN USERS.customer_type IS 'S: 시터, P: 부모, SP: 시터+부모';
COMMENT ON COLUMN USERS.birth_date IS 'YYYYMMDD 형식';
COMMENT ON COLUMN USERS.gender IS 'M: 남자, W: 여자';

COMMENT ON TABLE CHILD_CARES IS '아이 돌봄 정보 테이블';
COMMENT ON COLUMN CHILD_CARES.child_birth_date IS 'YYYYMMDD 형식';
COMMENT ON COLUMN CHILD_CARES.child_gender IS 'M: 남자, W: 여자';

COMMENT ON TABLE SITTER_PROFILES IS '시터 프로필 테이블';
COMMENT ON COLUMN SITTER_PROFILES.hourly_rate IS '시간당 요금(원), 최소 10000원';
COMMENT ON COLUMN SITTER_PROFILES.available_areas IS 'CSV 형식 (예: 강남구,서초구)';
COMMENT ON COLUMN SITTER_PROFILES.certifications IS 'CSV 형식 (예: 보육교사 2급,응급처치)';
COMMENT ON COLUMN SITTER_PROFILES.careable_ages IS 'CSV 형식 (예: 0-2세,3-5세)';

COMMENT ON TABLE REFRESH_TOKENS IS '리프레시 토큰 테이블';