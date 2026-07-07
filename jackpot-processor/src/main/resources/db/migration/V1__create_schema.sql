-- V1__create_schema.sql
CREATE TABLE T_JACKPOT
(
    id           BIGINT PRIMARY KEY,
    initial_pool DECIMAL(16, 2) NOT NULL,
    current_pool DECIMAL(16, 2) NOT NULL
);

CREATE TABLE T_JACKPOT_REWARD
(
    id            BIGINT PRIMARY KEY,
    user_id       BIGINT NOT NULL,
    jackpot_id    BIGINT NOT NULL,
    reward_amount DECIMAL(16, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_jackpot_reward_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_JACKPOT_CONTRIBUTION
(
    id            BIGINT PRIMARY KEY,
    user_id       BIGINT NOT NULL,
    jackpot_id    BIGINT NOT NULL,
    stake_amount DECIMAL(16, 2) NOT NULL,
    contribution_amount DECIMAL(16, 2) NOT NULL,
    current_jackpot_amount DECIMAL(16, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_jackpot_contribution_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_FIXED_PERCENTAGE_CONTRIBUTION_PARAMETERS
(
    id            BIGINT PRIMARY KEY,
    jackpot_id    BIGINT NOT NULL,
    strategy_type VARCHAR(20) NOT NULL,
    fixed_percentage DECIMAL(4, 3) NOT NULL
);

CREATE TABLE T_VARIABLE_DECREASE_CONTRIBUTION_PARAMETERS
(
    id            BIGINT PRIMARY KEY,
    jackpot_id    BIGINT NOT NULL,
    strategy_type VARCHAR(20) NOT NULL,
    start_percentage DECIMAL(4, 3) NOT NULL,
    decrease_step DECIMAL(4, 3) NOT NULL,
    step_amount DECIMAL(16, 2) NOT NULL,
    min_percentage DECIMAL(4, 3) NOT NULL
);