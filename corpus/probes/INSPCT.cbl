       IDENTIFICATION DIVISION.
       PROGRAM-ID. INSPCT.
      * Probe: INSPECT TALLYING, REPLACING and CONVERTING.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-TEXT              PIC X(20).
               88  SAMPLE-TEXT      VALUE "BANANA AND APPLE"
                                          "   LEADING SPACES".
       01  WS-COUNT-A               PIC 99       VALUE 0.
       01  WS-LEAD                  PIC 99       VALUE 0.
       01  WS-WORK                  PIC X(20).
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           INSPECT IN-TEXT TALLYING WS-COUNT-A FOR ALL "A"
           INSPECT IN-TEXT TALLYING WS-LEAD FOR LEADING SPACE
           MOVE IN-TEXT TO WS-WORK
           INSPECT WS-WORK REPLACING ALL "A" BY "*"
           INSPECT WS-WORK CONVERTING "BN" TO "XY"
           DISPLAY "A COUNT " WS-COUNT-A
           DISPLAY "LEADING " WS-LEAD
           DISPLAY "RESULT  [" WS-WORK "]"
           STOP RUN.
