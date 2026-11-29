       IDENTIFICATION DIVISION.
       PROGRAM-ID. MOVEX.
      * Probe: MOVE between fields of different sizes: alphanumeric
      * padding and truncation, JUSTIFIED RIGHT, numeric truncation.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-NAME              PIC X(10).
           05  IN-NUM               PIC 9(6).
       01  WS-SHORT                 PIC X(4).
       01  WS-LONG                  PIC X(14).
       01  WS-RIGHT                 PIC X(12)    JUSTIFIED RIGHT.
       01  WS-SMALL                 PIC 9(3).
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           MOVE IN-NAME TO WS-SHORT WS-LONG WS-RIGHT
           MOVE IN-NUM TO WS-SMALL
           DISPLAY "SHORT [" WS-SHORT "]"
           DISPLAY "LONG  [" WS-LONG "]"
           DISPLAY "RIGHT [" WS-RIGHT "]"
           DISPLAY "SMALL " WS-SMALL
           STOP RUN.
