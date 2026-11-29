       IDENTIFICATION DIVISION.
       PROGRAM-ID. READEND.
      * Probe: a READ ... AT END loop over a line sequential file.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT IN-FILE ASSIGN TO "INFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-REC.
           05  IN-ID                PIC X(4).
           05  IN-AMT               PIC 9(5)V99.
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-COUNT                 PIC 9(5)     VALUE 0.
       01  WS-TOTAL                 PIC 9(7)V99  VALUE 0.
       01  WS-LAST                  PIC X(4)     VALUE SPACES.
       01  OUT-COUNT                PIC ZZ,ZZ9.
       01  OUT-TOTAL                PIC Z,ZZZ,ZZ9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT IN-FILE
           PERFORM UNTIL END-OF-FILE
               READ IN-FILE
                   AT END
                       SET END-OF-FILE TO TRUE
                   NOT AT END
                       ADD 1 TO WS-COUNT
                       ADD IN-AMT TO WS-TOTAL
                       MOVE IN-ID TO WS-LAST
               END-READ
           END-PERFORM
           CLOSE IN-FILE
           MOVE WS-COUNT TO OUT-COUNT
           MOVE WS-TOTAL TO OUT-TOTAL
           DISPLAY "RECORDS " OUT-COUNT
           DISPLAY "TOTAL   " OUT-TOTAL
           DISPLAY "LAST    [" WS-LAST "]"
           STOP RUN.
