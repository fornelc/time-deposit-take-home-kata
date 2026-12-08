-- Names are quoted so that PostgreSQL keeps the camelCase used in the brief.

CREATE TABLE "timeDeposits" (
    "id"                      INTEGER        PRIMARY KEY,
    "planType"                VARCHAR(255)   NOT NULL,
    "openedDate"              DATE           NOT NULL,
    "lastInterestAppliedDate" DATE,
    "balance"                 NUMERIC(19, 2) NOT NULL
);

CREATE TABLE "withdrawals" (
    "id"            INTEGER        PRIMARY KEY,
    "timeDepositId" INTEGER        NOT NULL REFERENCES "timeDeposits" ("id"),
    "amount"        NUMERIC(19, 2) NOT NULL,
    "date"          DATE           NOT NULL
);
