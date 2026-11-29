       IDENTIFICATION DIVISION.
       PROGRAM-ID. ROUNDING.
      * Probe: truncation versus ROUNDED in COMPUTE and DIVIDE.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-A                 PIC 9(4)V999.
           05  IN-B                 PIC 9(2)V9.
               88  B-ZERO                        VALUE 0.
       01  WS-TRUNC                 PIC 9(6)V99.
       01  WS-ROUND                 PIC 9(6)V99.
       01  WS-DIV-T                 PIC 9(6)V99.
       01  WS-DIV-R                 PIC 9(6)V99.
       01  OUT-AMT                  PIC ZZZ,ZZ9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           COMPUTE WS-TRUNC = IN-A * 1.075
           COMPUTE WS-ROUND ROUNDED = IN-A * 1.075
           MOVE WS-TRUNC TO OUT-AMT
           DISPLAY "TAXED TRUNCATED " OUT-AMT
           MOVE WS-ROUND TO OUT-AMT
           DISPLAY "TAXED ROUNDED   " OUT-AMT
           IF B-ZERO
               DISPLAY "DIVIDE BY ZERO"
           ELSE
               DIVIDE IN-A BY IN-B GIVING WS-DIV-T
               DIVIDE IN-A BY IN-B GIVING WS-DIV-R ROUNDED
               MOVE WS-DIV-T TO OUT-AMT
               DISPLAY "RATIO TRUNCATED " OUT-AMT
               MOVE WS-DIV-R TO OUT-AMT
               DISPLAY "RATIO ROUNDED   " OUT-AMT
           END-IF
           STOP RUN.
