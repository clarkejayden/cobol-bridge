      *----------------------------------------------------------------
      * TXNREC: account transaction record, used by TXNSPLIT.
      *----------------------------------------------------------------
       01  TXN-REC.
           05  TXN-ID               PIC X(6).
           05  TXN-TYPE             PIC X.
               88  TXN-DEBIT        VALUE "D".
               88  TXN-CREDIT       VALUE "C".
           05  TXN-AMOUNT           PIC S9(7)V99
                                    SIGN LEADING SEPARATE.
           05  TXN-ACCT             PIC 9(6).
               88  NO-ACCOUNT       VALUE 0.
