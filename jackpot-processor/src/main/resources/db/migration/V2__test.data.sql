-- V2__test_data.sql
INSERT INTO T_JACKPOT(id, initial_pool, current_pool)
values (20100000, 100.10, 500.25);
INSERT INTO T_JACKPOT_REWARD(id, jackpot_id, user_id, reward_amount, created_at)
values (20101000, 20100000, 20101050, 400.20, '2021-02-26 23:00:00.000+00:00');