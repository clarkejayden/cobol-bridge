       IDENTIFICATION DIVISION.
       PROGRAM-ID. PAYRUN.
      *----------------------------------------------------------------
      * Weekly pay run. Reads the employee file, pays active staff
      * (time and a half over 40 hours), writes one pay line per paid
      * employee to PAYFILE and prints run totals.
      *----------------------------------------------------------------
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT EMP-FILE ASSIGN TO "EMPFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT PAY-FILE ASSIGN TO "PAYFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  EMP-FILE.
           COPY EMPREC.
       FD  PAY-FILE.
       01  PAY-REC                  PIC X(48).
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-READ                  PIC 9(5)     VALUE 0.
       01  WS-PAID                  PIC 9(5)     VALUE 0.
       01  WS-SKIPPED               PIC 9(5)     VALUE 0.
       01  WS-OT-HOURS              PIC 9(3)V9   VALUE 0.
       01  WS-GROSS                 PIC 9(7)V99  VALUE 0.
       01  WS-TOTAL                 PIC 9(9)V99  VALUE 0.
       01  PAY-LINE.
           05  PL-ID                PIC X(5).
           05  FILLER               PIC X        VALUE SPACE.
           05  PL-NAME              PIC X(15).
           05  FILLER               PIC X        VALUE SPACE.
           05  PL-DEPT              PIC X(3).
           05  FILLER               PIC X        VALUE SPACE.
           05  PL-GROSS             PIC Z,ZZZ,ZZ9.99.
           05  FILLER               PIC X        VALUE SPACE.
           05  PL-FLAG              PIC X(9).
       01  OUT-COUNT                PIC ZZ,ZZ9.
       01  OUT-TOTAL                PIC ZZZ,ZZZ,ZZ9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT EMP-FILE
                OUTPUT PAY-FILE
           PERFORM UNTIL END-OF-FILE
               READ EMP-FILE
                   AT END
                       SET END-OF-FILE TO TRUE
                   NOT AT END
                       ADD 1 TO WS-READ
                       PERFORM PAY-EMPLOYEE
               END-READ
           END-PERFORM
           CLOSE EMP-FILE PAY-FILE
           MOVE WS-READ TO OUT-COUNT
           DISPLAY "RECORDS READ " OUT-COUNT
           MOVE WS-PAID TO OUT-COUNT
           DISPLAY "PAID         " OUT-COUNT
           MOVE WS-SKIPPED TO OUT-COUNT
           DISPLAY "SKIPPED      " OUT-COUNT
           MOVE WS-TOTAL TO OUT-TOTAL
           DISPLAY "TOTAL GROSS  " OUT-TOTAL
           STOP RUN.

       PAY-EMPLOYEE.
           IF NOT EMP-ACTIVE OR NOT KNOWN-DEPT
               ADD 1 TO WS-SKIPPED
           ELSE
               IF EMP-HOURS > 40
                   COMPUTE WS-OT-HOURS = EMP-HOURS - 40
                   COMPUTE WS-GROSS ROUNDED =
                       EMP-RATE * 40 + EMP-RATE * 1.5 * WS-OT-HOURS
                   MOVE "OVERTIME" TO PL-FLAG
               ELSE
                   COMPUTE WS-GROSS ROUNDED = EMP-RATE * EMP-HOURS
                   MOVE SPACES TO PL-FLAG
               END-IF
               ADD 1 TO WS-PAID
               ADD WS-GROSS TO WS-TOTAL
               MOVE EMP-ID TO PL-ID
               MOVE EMP-NAME TO PL-NAME
               MOVE EMP-DEPT TO PL-DEPT
               MOVE WS-GROSS TO PL-GROSS
               WRITE PAY-REC FROM PAY-LINE
           END-IF.
