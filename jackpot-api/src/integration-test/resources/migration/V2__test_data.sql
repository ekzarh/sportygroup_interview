-- V2__test_data.sql
INSERT INTO T_JACKPOT(id, initial_pool, current_pool)
values (10100000, 100.10, 500.25);
INSERT INTO T_JACKPOT_REWARD(id, jackpot_id, user_id, reward_amount, created_at)
values (10101000, 10100000, 10101050, 400.20, '2020-02-26 23:00:00.000+00:00');