       IDENTIFICATION DIVISION.
       PROGRAM-ID. SIZEERR.
      * Probe: ON SIZE ERROR leaves the target unchanged.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-A                 PIC 9(3).
           05  IN-B                 PIC 9(3).
       01  WS-SUM                   PIC 9(3)     VALUE 0.
       01  WS-PROD                  PIC 9(4)     VALUE 0.
       01  OUT-N                    PIC ZZZZ9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           ADD IN-A IN-B GIVING WS-SUM
               ON SIZE ERROR
                   DISPLAY "SUM OVERFLOW"
               NOT ON SIZE ERROR
                   DISPLAY "SUM OK"
           END-ADD
           MULTIPLY IN-A BY IN-B GIVING WS-PROD
               ON SIZE ERROR
                   DISPLAY "PRODUCT OVERFLOW"
           END-MULTIPLY
           MOVE WS-SUM TO OUT-N
           DISPLAY "SUM     " OUT-N
           MOVE WS-PROD TO OUT-N
           DISPLAY "PRODUCT " OUT-N
           STOP RUN.
