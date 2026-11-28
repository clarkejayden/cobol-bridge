       IDENTIFICATION DIVISION.
       PROGRAM-ID. TXNSPLIT.
      *----------------------------------------------------------------
      * Validates a transaction file. Valid transactions are copied
      * unchanged to GOODFILE; rejects go to BADFILE with a reason.
      * Prints counts and the net movement (credits minus debits).
      *----------------------------------------------------------------
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT TXN-FILE ASSIGN TO "TXNFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT GOOD-FILE ASSIGN TO "GOODFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT BAD-FILE ASSIGN TO "BADFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  TXN-FILE.
           COPY TXNREC.
       FD  GOOD-FILE.
       01  GOOD-REC                 PIC X(23).
       FD  BAD-FILE.
       01  BAD-REC                  PIC X(42).
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-GOOD                  PIC 9(5)     VALUE 0.
       01  WS-BAD                   PIC 9(5)     VALUE 0.
       01  WS-NET                   PIC S9(9)V99 VALUE 0.
       01  WS-REASON                PIC X(20).
       01  BAD-LINE.
           05  BL-ID                PIC X(6).
           05  FILLER               PIC X        VALUE SPACE.
           05  BL-REASON            PIC X(20).
           05  FILLER               PIC X        VALUE SPACE.
           05  BL-AMOUNT            PIC -Z,ZZZ,ZZ9.99.
       01  OUT-COUNT                PIC ZZ,ZZ9.
       01  OUT-NET                  PIC -ZZZ,ZZZ,ZZ9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT TXN-FILE
                OUTPUT GOOD-FILE BAD-FILE
           PERFORM UNTIL END-OF-FILE
               READ TXN-FILE
                   AT END SET END-OF-FILE TO TRUE
                   NOT AT END PERFORM CHECK-TXN
               END-READ
           END-PERFORM
           CLOSE TXN-FILE GOOD-FILE BAD-FILE
           MOVE WS-GOOD TO OUT-COUNT
           DISPLAY "ACCEPTED " OUT-COUNT
           MOVE WS-BAD TO OUT-COUNT
           DISPLAY "REJECTED " OUT-COUNT
           MOVE WS-NET TO OUT-NET
           DISPLAY "NET      " OUT-NET
           STOP RUN.

       CHECK-TXN.
           MOVE SPACES TO WS-REASON
           EVALUATE TRUE
               WHEN NOT TXN-DEBIT AND NOT TXN-CREDIT
                   MOVE "BAD TYPE" TO WS-REASON
               WHEN TXN-AMOUNT NOT > 0
                   MOVE "AMOUNT NOT POSITIVE" TO WS-REASON
               WHEN NO-ACCOUNT
                   MOVE "NO ACCOUNT" TO WS-REASON
           END-EVALUATE
           IF WS-REASON = SPACES
               ADD 1 TO WS-GOOD
               IF TXN-CREDIT
                   ADD TXN-AMOUNT TO WS-NET
               ELSE
                   SUBTRACT TXN-AMOUNT FROM WS-NET
               END-IF
               WRITE GOOD-REC FROM TXN-REC
           ELSE
               ADD 1 TO WS-BAD
               MOVE TXN-ID TO BL-ID
               MOVE WS-REASON TO BL-REASON
               MOVE TXN-AMOUNT TO BL-AMOUNT
               WRITE BAD-REC FROM BAD-LINE
           END-IF.
