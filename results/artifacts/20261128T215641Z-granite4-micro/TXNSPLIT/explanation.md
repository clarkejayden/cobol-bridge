This COBOL program, named TXNSPLIT, processes a transaction file and separates valid transactions into GOODFILE, while rejecting invalid ones into BADFILE. It also calculates the net movement (credits minus debits) and prints the counts and net value.

Data Layout:
- Input record: TXNREC with fields TXN-ID (6 chars), TXN-TYPE (1 char), TXN-AMOUNT (7 digits with 2 decimal places), and TXN-ACCT (6 digits).
- Working fields: WS-EOF (indicator), WS-GOOD (good transaction count), WS-BAD (bad transaction count), WS-NET (net movement), WS-REASON (error reason), BAD-LINE (bad transaction details), OUT-COUNT (counts), and OUT-NET (net).

Business Logic:
1. Open the input file TXN-FILE and output files GOOD-FILE and BAD-FILE.
2. Read each transaction from TXN-FILE until the end of file is reached.
3. For each transaction:
   a. If the transaction type is neither debit nor credit, set the reason to "BAD TYPE".
   b. If the amount is not positive, set the reason to "AMOUNT NOT POSITIVE".
   c. If there is no account, set the reason to "NO ACCOUNT".
   d. If no reason is set, it's a valid transaction:
      - Increment the good transaction count.
      - If it's a credit, add the amount to the net; otherwise, subtract it.
      - Write the transaction to GOOD-REC.
   e. If a reason is set, it's an invalid transaction:
      - Increment the bad transaction count.
      - Write the transaction details to BAD-REC.
4. Close the files.
5. Move the good and bad transaction counts to OUT-COUNT and the net movement to OUT-NET.
6. Display the counts and net value.

The program prints:
- "ACCEPTED" followed by the count of valid transactions.
- "REJECTED" followed by the count of invalid transactions.
- "NET" followed by the net movement of credits minus debits.