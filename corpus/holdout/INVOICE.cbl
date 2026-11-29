       IDENTIFICATION DIVISION.
       PROGRAM-ID. INVOICE.
      *----------------------------------------------------------------
      * Held-out program: prices three invoice lines, applies a
      * customer discount and a rounded tax, and prints the invoice.
      * Not used while tuning prompts or the harness.
      *----------------------------------------------------------------
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-CUSTOMER          PIC X(8).
           05  IN-CLASS             PIC X.
               88  CLASS-TRADE                   VALUE "T".
               88  CLASS-STAFF                   VALUE "S".
               88  CLASS-RETAIL                  VALUE "R".
           05  IN-LINE              OCCURS 3 TIMES.
               10  IN-QTY           PIC 9(3).
               10  IN-PRICE         PIC 9(4)V99.
           05  IN-CREDIT            PIC 9(5)V99.
       01  WS-I                     PIC 9        VALUE 0.
       01  WS-LINE-AMT              PIC 9(7)V99.
       01  WS-GROSS                 PIC 9(8)V99  VALUE 0.
       01  WS-DISC-PCT              PIC V99.
       01  WS-DISCOUNT              PIC 9(7)V99.
       01  WS-TAX                   PIC 9(7)V99.
       01  WS-DUE                   PIC S9(8)V99.
       01  OUT-LINE.
           05  FILLER               PIC X(5)     VALUE "LINE ".
           05  OL-NO                PIC 9.
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  OL-QTY               PIC ZZ9.
           05  FILLER               PIC X(3)     VALUE " X ".
           05  OL-PRICE             PIC Z,ZZ9.99.
           05  FILLER               PIC X(3)     VALUE " = ".
           05  OL-AMT               PIC Z,ZZZ,ZZ9.99.
       01  OUT-MONEY                PIC ZZ,ZZZ,ZZ9.99.
       01  OUT-DUE                  PIC ZZ,ZZZ,ZZ9.99CR.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           DISPLAY "INVOICE FOR " IN-CUSTOMER
           PERFORM VARYING WS-I FROM 1 BY 1 UNTIL WS-I > 3
               IF IN-QTY (WS-I) > 0
                   COMPUTE WS-LINE-AMT = IN-QTY (WS-I) * IN-PRICE (WS-I)
                   ADD WS-LINE-AMT TO WS-GROSS
                   MOVE WS-I TO OL-NO
                   MOVE IN-QTY (WS-I) TO OL-QTY
                   MOVE IN-PRICE (WS-I) TO OL-PRICE
                   MOVE WS-LINE-AMT TO OL-AMT
                   DISPLAY OUT-LINE
               END-IF
           END-PERFORM
           EVALUATE TRUE
               WHEN CLASS-TRADE
                   MOVE .15 TO WS-DISC-PCT
               WHEN CLASS-STAFF
                   MOVE .25 TO WS-DISC-PCT
               WHEN OTHER
                   MOVE 0 TO WS-DISC-PCT
           END-EVALUATE
           COMPUTE WS-DISCOUNT ROUNDED = WS-GROSS * WS-DISC-PCT
           COMPUTE WS-TAX ROUNDED = (WS-GROSS - WS-DISCOUNT) * 0.0825
           COMPUTE WS-DUE = WS-GROSS - WS-DISCOUNT + WS-TAX - IN-CREDIT
           MOVE WS-GROSS TO OUT-MONEY
           DISPLAY "GROSS     " OUT-MONEY
           MOVE WS-DISCOUNT TO OUT-MONEY
           DISPLAY "DISCOUNT  " OUT-MONEY
           MOVE WS-TAX TO OUT-MONEY
           DISPLAY "TAX       " OUT-MONEY
           MOVE IN-CREDIT TO OUT-MONEY
           DISPLAY "CREDIT    " OUT-MONEY
           MOVE WS-DUE TO OUT-DUE
           DISPLAY "DUE       " OUT-DUE
           STOP RUN.
