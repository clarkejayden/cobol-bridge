       IDENTIFICATION DIVISION.
       PROGRAM-ID. REDEF.
      * Probe: REDEFINES to split a number into parts and to test
      * text as a number.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-DATE              PIC 9(8).
           05  IN-CODE              PIC X(4).
       01  WS-DATE                  PIC 9(8).
       01  WS-DATE-R REDEFINES WS-DATE.
           05  WS-YYYY              PIC 9(4).
           05  WS-MM                PIC 99.
           05  WS-DD                PIC 99.
       01  WS-CODE                  PIC X(4).
       01  WS-CODE-N REDEFINES WS-CODE
                                    PIC 9(4).
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           MOVE IN-DATE TO WS-DATE
           DISPLAY "YEAR  " WS-YYYY
           DISPLAY "MONTH " WS-MM
           DISPLAY "DAY   " WS-DD
           MOVE IN-CODE TO WS-CODE
           IF WS-CODE-N IS NUMERIC
               DISPLAY "CODE NUMBER " WS-CODE-N
           ELSE
               DISPLAY "CODE TEXT   " WS-CODE
           END-IF
           STOP RUN.
