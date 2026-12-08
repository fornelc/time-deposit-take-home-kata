-- Sample data for trying the API. Dates are relative to the day it is loaded, so that each
-- deposit starts on a known side of the interest rules.

INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
VALUES (1, 'basic',   CURRENT_DATE - 200,  1000.00),  -- earns interest
       (2, 'basic',   CURRENT_DATE - 10,   5000.00),  -- too new (30 days or less)
       (3, 'student', CURRENT_DATE - 100,  2000.00),  -- earns interest
       (4, 'student', CURRENT_DATE - 400,  3000.00),  -- over a year, no more interest
       (5, 'premium', CURRENT_DATE - 90,  10000.00),  -- earns interest
       (6, 'premium', CURRENT_DATE - 40,   8000.00)   -- too new (45 days or less)
ON CONFLICT ("id") DO NOTHING;

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
VALUES (1, 1, 100.00, CURRENT_DATE - 50),
       (2, 1,  50.00, CURRENT_DATE - 20),
       (3, 5, 500.00, CURRENT_DATE - 30)
ON CONFLICT ("id") DO NOTHING;
