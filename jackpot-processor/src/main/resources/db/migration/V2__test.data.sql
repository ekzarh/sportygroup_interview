-- V2__test_data.sql
INSERT INTO T_JACKPOT(id, initial_pool, current_pool)
values (20100000, 100.10, 500.25);
INSERT INTO T_JACKPOT_REWARD(id, jackpot_id, user_id, reward_amount, created_at)
values (20101000, 20100000, 20101050, 400.20, '2021-02-26 23:00:00.000+00:00');

INSERT INTO T_FIXED_PERCENTAGE_CONTRIBUTION_PARAMETERS(id, jackpot_id, strategy_type, fixed_percentage)
values (20100010, 20100000, 'FIXED_PERCENTAGE', 0.45);

INSERT INTO T_FIXED_PERCENTAGE_WIN_PARAMETERS(id, jackpot_id, strategy_type, fixed_percentage)
values (20100100, 20100000, 'FIXED_WIN', 0.40);

INSERT INTO T_JACKPOT(id, initial_pool, current_pool)
values (20110000, 50.30, 500.30);

INSERT INTO T_FIXED_PERCENTAGE_CONTRIBUTION_PARAMETERS(id, jackpot_id, strategy_type, fixed_percentage)
values (20110010, 20110000, 'FIXED_PERCENTAGE', 0.30);

INSERT INTO T_FIXED_PERCENTAGE_WIN_PARAMETERS(id, jackpot_id, strategy_type, fixed_percentage)
values (20110100, 20110000, 'FIXED_WIN', 0.10);

INSERT INTO T_JACKPOT(id, initial_pool, current_pool)
values (20120000, 100.00, 200.00);

INSERT INTO T_VARIABLE_DECREASE_CONTRIBUTION_PARAMETERS(id, jackpot_id, strategy_type, start_percentage, decrease_step,
                                                        step_amount, min_percentage)
values (20120020, 20120000, 'VARIABLE_DECREASE', 0.75, 0.05, 100.00, 0.1);

INSERT INTO T_VARIABLE_INCREASE_WIN_PARAMETERS(id, jackpot_id, strategy_type, start_percentage, jackpot_limit)
values (20120200, 20120000, 'VARIABLE_INCREASE_WIN', 0.000001, 50000.00);
