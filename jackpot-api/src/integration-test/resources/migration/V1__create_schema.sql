-- V1__create_schema.sql

CREATE TABLE t_sample
(
    id   BIGINT PRIMARY KEY,
    name VARCHAR(255)
);

CREATE TABLE T_JACKPOT
(
    id           BIGINT PRIMARY KEY,
    initial_pool DECIMAL(16, 2),
    current_pool DECIMAL(16, 2)
);

CREATE TABLE T_JACKPOT_REWARD
(
    id            BIGINT PRIMARY KEY,
    user_id       BIGINT,
    jackpot_id    BIGINT,
    reward_amount DECIMAL(16, 2),
    created_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_jackpot_reward_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);