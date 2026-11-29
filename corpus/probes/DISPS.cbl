       IDENTIFICATION DIVISION.
       PROGRAM-ID. DISPS.
      * Probe: DISPLAY of unedited, signed numeric fields.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-A                 PIC S9(5)V99
                                    SIGN LEADING SEPARATE.
           05  IN-B                 PIC S9(5)V99
                                    SIGN LEADING SEPARATE.
       01  WS-DIFF                  PIC S9(6)V99.
       01  WS-UNITS                 PIC S9(3)    VALUE -7.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           SUBTRACT IN-B FROM IN-A GIVING WS-DIFF
           DISPLAY "A     " IN-A
           DISPLAY "B     " IN-B
           DISPLAY "DIFF  " WS-DIFF
           DISPLAY "UNITS " WS-UNITS
           STOP RUN.
