# Assumptions

## Running the update more than once

- **Unclear:** whether updating twice for the same date, or twice in one month, should pay twice.
- **Assumed:** every call pays one month of interest, whatever date is given.
- **Why:** the calculator never reads `lastInterestAppliedDate`, and its behaviour must not change.

## Interest that rounds to zero

- **Unclear:** whether `lastInterestAppliedDate` should change when the balance does not.
- **Assumed:** yes. The date is recorded whenever the unrounded interest is above zero.
- **Why:** this is what the existing code does.

## Withdrawals and balances

- **Unclear:** whether withdrawals should be subtracted from a balance when interest is calculated.
- **Assumed:** no. The stored balance already reflects them, and they are returned as history only.
- **Why:** the calculator takes no withdrawals, and the two endpoints do not create any.

## Precision of money

- **Unclear:** how many decimal places the `Decimal` columns hold.
- **Assumed:** two (`NUMERIC(19, 2)`), so balances are stored in whole cents. A calculated balance
  such as `123.96000000000001` is rounded half-up when it is saved.
- **Why:** there is a single currency, and the calculator rounds interest to two decimals.

## Response of the balance update

- **Unclear:** what the update endpoint should return.
- **Assumed:** nothing (`204 No Content`). The new balances are read with the retrieval endpoint.
- **Why:** the brief asks it to update balances, not to report them.

## Two updates at the same moment

- **Unclear:** what should happen when an update starts while another is running.
- **Assumed:** the second waits for the first and then pays on the new balances.
- **Why:** every call pays one month, so two calls must not end up paying once.

## What "today" means

- **Unclear:** which time zone decides today's date when the update gets no date.
- **Assumed:** the time zone of the server.
- **Why:** the brief mentions no time zone, and a deposit has only dates.
