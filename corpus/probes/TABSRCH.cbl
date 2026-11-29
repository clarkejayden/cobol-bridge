       IDENTIFICATION DIVISION.
       PROGRAM-ID. TABSRCH.
      * Probe: a table built with REDEFINES, searched with SEARCH.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-CODE              PIC X(2).
               88  KNOWN-CODE       VALUE "NY" "NJ" "CA" "TX".
       01  WS-TABLE-DATA.
           05  FILLER               PIC X(6)     VALUE "NY0400".
           05  FILLER               PIC X(6)     VALUE "NJ0663".
           05  FILLER               PIC X(6)     VALUE "CA0725".
           05  FILLER               PIC X(6)     VALUE "TX0625".
       01  WS-TABLE REDEFINES WS-TABLE-DATA.
           05  WS-ENTRY             OCCURS 4 TIMES INDEXED BY WS-IX.
               10  WS-STATE         PIC X(2).
               10  WS-RATE          PIC 9V999.
       01  OUT-RATE                 PIC 9.999.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           SET WS-IX TO 1
           SEARCH WS-ENTRY
               AT END
                   DISPLAY "NOT FOUND [" IN-CODE "]"
               WHEN WS-STATE (WS-IX) = IN-CODE
                   MOVE WS-RATE (WS-IX) TO OUT-RATE
                   DISPLAY "STATE " WS-STATE (WS-IX) " RATE " OUT-RATE
           END-SEARCH
           STOP RUN.
