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
    user_id       BIGINT                   NOT NULL,
    jackpot_id    BIGINT                   NOT NULL,
    reward_amount DECIMAL(16, 2)           NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CHECK(reward_amount >= 0),
    CONSTRAINT fk_jackpot_reward_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_JACKPOT_CONTRIBUTION
(
    id                     BIGINT PRIMARY KEY,
    user_id                BIGINT                   NOT NULL,
    jackpot_id             BIGINT                   NOT NULL,
    stake_amount           DECIMAL(16, 2)           NOT NULL,
    contribution_amount    DECIMAL(16, 2)           NOT NULL,
    current_jackpot_amount DECIMAL(16, 2)           NOT NULL,
    created_at             TIMESTAMP WITH TIME ZONE NOT NULL,
    CHECK(stake_amount > 0),
    CHECK(contribution_amount > 0),
    CHECK(current_jackpot_amount > 0),
    CONSTRAINT fk_jackpot_contribution_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_FIXED_PERCENTAGE_CONTRIBUTION_PARAMETERS
(
    id               BIGINT PRIMARY KEY,
    jackpot_id       BIGINT        NOT NULL,
    strategy_type    VARCHAR(20)   NOT NULL,
    fixed_percentage DECIMAL(4, 3) NOT NULL,
    CHECK(fixed_percentage > 0 AND fixed_percentage <= 1),
    CONSTRAINT fk_fix_contr_param_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_VARIABLE_DECREASE_CONTRIBUTION_PARAMETERS
(
    id               BIGINT PRIMARY KEY,
    jackpot_id       BIGINT         NOT NULL,
    strategy_type    VARCHAR(20)    NOT NULL,
    start_percentage DECIMAL(4, 3)  NOT NULL,
    decrease_step    DECIMAL(4, 3)  NOT NULL,
    step_amount      DECIMAL(16, 2) NOT NULL,
    min_percentage   DECIMAL(4, 3)  NOT NULL,
    CHECK(start_percentage >= 0 AND start_percentage <= 1),
    CHECK(decrease_step > 0 AND decrease_step <= 1),
    CHECK(step_amount > 0),
    CHECK(min_percentage > 0 AND min_percentage <= 1),
    CONSTRAINT fk_var_dec_contr_param_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_FIXED_PERCENTAGE_WIN_PARAMETERS
(
    id               BIGINT PRIMARY KEY,
    jackpot_id       BIGINT        NOT NULL,
    strategy_type    VARCHAR(30)   NOT NULL,
    fixed_percentage DECIMAL(7, 6) NOT NULL,
    CHECK(fixed_percentage > 0 AND fixed_percentage <= 1),
    CONSTRAINT fk_fix_win_param_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);

CREATE TABLE T_VARIABLE_INCREASE_WIN_PARAMETERS
(
    id               BIGINT PRIMARY KEY,
    jackpot_id       BIGINT         NOT NULL,
    strategy_type    VARCHAR(30)    NOT NULL,
    start_percentage DECIMAL(7, 6)  NOT NULL,
    jackpot_limit    DECIMAL(16, 2) NOT NULL,
    CHECK(start_percentage <= 1),
    CONSTRAINT fk_inc_win_param_jackpot
        FOREIGN KEY (jackpot_id)
            REFERENCES T_JACKPOT (id)
);