       IDENTIFICATION DIVISION.
       PROGRAM-ID. EDITZ.
      * Probe: zero suppression, comma insertion and check protection.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-AMT               PIC 9(6)V99.
           05  IN-N                 PIC 9(3).
       01  OUT-AMT                  PIC ZZZ,ZZ9.99.
       01  OUT-N                    PIC ZZ9.
       01  OUT-BLANK                PIC ZZZ.
       01  OUT-STARS                PIC ***,**9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           MOVE IN-AMT TO OUT-AMT
           MOVE IN-N TO OUT-N
           MOVE IN-N TO OUT-BLANK
           MOVE IN-AMT TO OUT-STARS
           DISPLAY "AMOUNT [" OUT-AMT "]"
           DISPLAY "COUNT  [" OUT-N "]"
           DISPLAY "BLANK  [" OUT-BLANK "]"
           DISPLAY "STARS  [" OUT-STARS "]"
           STOP RUN.
