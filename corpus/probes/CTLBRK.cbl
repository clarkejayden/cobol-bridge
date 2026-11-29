       IDENTIFICATION DIVISION.
       PROGRAM-ID. CTLBRK.
      * Probe: a control break: a subtotal whenever the key changes,
      * then a grand total.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT IN-FILE ASSIGN TO "INFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-REC.
           05  IN-DEPT              PIC X(2).
               88  KNOWN-DEPT                    VALUE "AA" "BB" "CC".
           05  IN-AMT               PIC 9(4)V99.
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-FIRST                 PIC X        VALUE "Y".
       01  WS-PREV                  PIC X(2)     VALUE SPACES.
       01  WS-SUB                   PIC 9(6)V99  VALUE 0.
       01  WS-GRAND                 PIC 9(7)V99  VALUE 0.
       01  OUT-SUB                  PIC ZZZ,ZZ9.99.
       01  OUT-GRAND                PIC Z,ZZZ,ZZ9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT IN-FILE
           PERFORM UNTIL END-OF-FILE
               READ IN-FILE
                   AT END
                       SET END-OF-FILE TO TRUE
                   NOT AT END
                       PERFORM PROCESS-REC
               END-READ
           END-PERFORM
           CLOSE IN-FILE
           IF WS-FIRST = "N"
               PERFORM PRINT-SUB
           END-IF
           MOVE WS-GRAND TO OUT-GRAND
           DISPLAY "GRAND      " OUT-GRAND
           STOP RUN.

       PROCESS-REC.
           IF IN-DEPT NOT = WS-PREV AND WS-FIRST = "N"
               PERFORM PRINT-SUB
           END-IF
           MOVE "N" TO WS-FIRST
           MOVE IN-DEPT TO WS-PREV
           ADD IN-AMT TO WS-SUB WS-GRAND.

       PRINT-SUB.
           MOVE WS-SUB TO OUT-SUB
           DISPLAY "DEPT " WS-PREV " " OUT-SUB
           MOVE 0 TO WS-SUB.
