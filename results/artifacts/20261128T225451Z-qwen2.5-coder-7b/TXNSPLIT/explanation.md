### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`TXN-REC`)**:
  - `TXN-ID`: A 6-character identifier for the transaction.
  - `TXN-TYPE`: A single character indicating the type of transaction (`D` for debit, `C` for credit).
  - `TXN-AMOUNT`: A numeric field representing the transaction amount, with a leading sign.
  - `TXN-ACCT`: A 6-digit account number, with `0` indicating no account.

- **Working Fields**:
  - `WS-EOF`: A flag indicating the end of file.
  - `WS-GOOD`: A counter for accepted transactions.
  - `WS-BAD`: A counter for rejected transactions.
  - `WS-NET`: A numeric field representing the net movement (credits minus debits).
  - `WS-REASON`: A field to store the reason for rejection.
  - `BAD-LINE`: A record structure for rejected transactions, containing the transaction ID, reason, and amount.

- **Output Records**:
  - `GOOD-REC`: A 23-character record for accepted transactions.
  - `BAD-REC`: A 42-character record for rejected transactions.

#### Business Logic

1. **Initialization**:
   - Open the input file (`TXN-FILE`) and output files (`GOOD-FILE` and `BAD-FILE`).
   - Initialize counters (`WS-GOOD`, `WS-BAD`) and net movement (`WS-NET`).

2. **Processing Loop**:
   - Read each transaction from `TXN-FILE` until the end of file is reached.
   - For each transaction, call the `CHECK-TXN` subroutine to validate it.

3. **Validation**:
   - The `CHECK-TXN` subroutine checks if the transaction is valid based on the following criteria:
     - The transaction type must be either a debit (`D`) or a credit (`C`).
     - The transaction amount must be positive.
     - The account number must be valid (non-zero).

4. **Processing Valid Transactions**:
   - If the transaction is valid, increment the `WS-GOOD` counter.
   - Update the net movement (`WS-NET`) based on whether the transaction is a credit or debit.
   - Write the transaction to `GOOD-FILE`.

5. **Processing Invalid Transactions**:
   - If the transaction is invalid, increment the `WS-BAD` counter.
   - Store the transaction ID, reason for rejection, and amount in `BAD-LINE`.
   - Write the rejected transaction to `BAD-FILE`.

6. **Final Output**:
   - After processing all transactions, close the files.
   - Display the counts of accepted and rejected transactions.
   - Display the net movement.

#### Output

The program prints the following:
- The number of accepted transactions.
- The number of rejected transactions.
- The net movement (credits minus debits).

### Example Output

```
ACCEPTED  123
REJECTED  45
NET       1234.56
```

This output indicates that 123 transactions were accepted, 45 were rejected, and the net movement was $1234.56.