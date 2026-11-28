       IDENTIFICATION DIVISION.
       PROGRAM-ID. SALESRPT.
      *----------------------------------------------------------------
      * Sales report with a control break on region. Reads a minimum
      * amount from standard input; sales below it are left out. A
      * subtotal line is written to REPORT whenever the region
      * changes, then a grand total. Prints the number of breaks.
      *----------------------------------------------------------------
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT SALES-FILE ASSIGN TO "SALESFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT RPT-FILE ASSIGN TO "REPORT"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  SALES-FILE.
       01  SALE-REC.
           05  SALE-REGION          PIC X(4).
               88  VALID-REGION     VALUE "NORT" "SOUT" "EAST" "WEST".
           05  SALE-REP             PIC X(6).
           05  SALE-AMOUNT          PIC 9(5)V99.
       FD  RPT-FILE.
       01  RPT-REC                  PIC X(36).
       WORKING-STORAGE SECTION.
       01  PARM-REC.
           05  PARM-MIN             PIC 9(5)V99.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-PREV-REGION           PIC X(4)     VALUE SPACES.
       01  WS-REGION-TOTAL          PIC 9(7)V99  VALUE 0.
       01  WS-REGION-COUNT          PIC 9(4)     VALUE 0.
       01  WS-GRAND-TOTAL           PIC 9(9)V99  VALUE 0.
       01  WS-BREAKS                PIC 9(4)     VALUE 0.
       01  WS-SKIPPED               PIC 9(4)     VALUE 0.
       01  RPT-LINE.
           05  RL-LABEL             PIC X(6).
           05  RL-REGION            PIC X(4).
           05  FILLER               PIC X        VALUE SPACE.
           05  RL-COUNT             PIC ZZZ9.
           05  FILLER               PIC X        VALUE SPACE.
           05  RL-AMOUNT            PIC ZZZ,ZZZ,ZZ9.99.
       01  OUT-N                    PIC ZZZ9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT PARM-REC
           OPEN INPUT SALES-FILE
                OUTPUT RPT-FILE
           PERFORM UNTIL END-OF-FILE
               READ SALES-FILE
                   AT END SET END-OF-FILE TO TRUE
                   NOT AT END PERFORM TAKE-SALE
               END-READ
           END-PERFORM
           IF WS-PREV-REGION NOT = SPACES
               PERFORM REGION-BREAK
           END-IF
           MOVE "TOTAL " TO RL-LABEL
           MOVE SPACES TO RL-REGION
           MOVE 0 TO RL-COUNT
           MOVE WS-GRAND-TOTAL TO RL-AMOUNT
           WRITE RPT-REC FROM RPT-LINE
           CLOSE SALES-FILE RPT-FILE
           MOVE WS-BREAKS TO OUT-N
           DISPLAY "REGIONS " OUT-N
           MOVE WS-SKIPPED TO OUT-N
           DISPLAY "SKIPPED " OUT-N
           STOP RUN.

       TAKE-SALE.
           IF NOT VALID-REGION OR SALE-AMOUNT < PARM-MIN
               ADD 1 TO WS-SKIPPED
           ELSE
               IF SALE-REGION NOT = WS-PREV-REGION
                   IF WS-PREV-REGION NOT = SPACES
                       PERFORM REGION-BREAK
                   END-IF
                   MOVE SALE-REGION TO WS-PREV-REGION
               END-IF
               ADD 1 TO WS-REGION-COUNT
               ADD SALE-AMOUNT TO WS-REGION-TOTAL
               ADD SALE-AMOUNT TO WS-GRAND-TOTAL
           END-IF.

       REGION-BREAK.
           ADD 1 TO WS-BREAKS
           MOVE "REGION" TO RL-LABEL
           MOVE WS-PREV-REGION TO RL-REGION
           MOVE WS-REGION-COUNT TO RL-COUNT
           MOVE WS-REGION-TOTAL TO RL-AMOUNT
           WRITE RPT-REC FROM RPT-LINE
           MOVE 0 TO WS-REGION-COUNT
           MOVE 0 TO WS-REGION-TOTAL.
