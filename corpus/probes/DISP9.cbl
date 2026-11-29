       IDENTIFICATION DIVISION.
       PROGRAM-ID. DISP9.
      * Probe: DISPLAY of unedited, unsigned numeric fields.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-QTY               PIC 9(4).
           05  IN-PRICE             PIC 9(3)V99.
       01  WS-TOTAL                 PIC 9(7)V99.
       01  WS-COUNT                 PIC 99       VALUE 0.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           COMPUTE WS-TOTAL = IN-QTY * IN-PRICE
           ADD 1 TO WS-COUNT
           DISPLAY "QTY   " IN-QTY
           DISPLAY "PRICE " IN-PRICE
           DISPLAY "TOTAL " WS-TOTAL
           DISPLAY "COUNT " WS-COUNT
           STOP RUN.
