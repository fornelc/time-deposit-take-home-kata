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
