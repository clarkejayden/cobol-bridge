       IDENTIFICATION DIVISION.
       PROGRAM-ID. HEADCNT.
      *----------------------------------------------------------------
      * Head count by department. Reads the employee file (same
      * copybook as PAYRUN), tallies active and on-leave staff per
      * department in a table found with SEARCH, and writes one
      * summary line per department, with the average hourly rate of
      * its active staff, to DEPTSUM.
      *----------------------------------------------------------------
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT EMP-FILE ASSIGN TO "EMPFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT SUM-FILE ASSIGN TO "DEPTSUM"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  EMP-FILE.
           COPY EMPREC.
       FD  SUM-FILE.
       01  SUM-REC                  PIC X(40).
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  DEPT-NAMES.
           05  FILLER               PIC X(3)     VALUE "ENG".
           05  FILLER               PIC X(3)     VALUE "OPS".
           05  FILLER               PIC X(3)     VALUE "FIN".
           05  FILLER               PIC X(3)     VALUE "HR ".
       01  DEPT-TABLE REDEFINES DEPT-NAMES.
           05  DEPT-CODE            PIC X(3)     OCCURS 4 TIMES
                                    INDEXED BY DX.
       01  DEPT-COUNTS.
           05  DEPT-ENTRY           OCCURS 4 TIMES.
               10  DC-ACTIVE        PIC 9(4)     VALUE 0.
               10  DC-LEAVE         PIC 9(4)     VALUE 0.
               10  DC-RATE-SUM      PIC 9(7)V99  VALUE 0.
       01  WS-UNKNOWN               PIC 9(4)     VALUE 0.
       01  WS-OTHER                 PIC 9(4)     VALUE 0.
       01  WS-AVG                   PIC 9(3)V99  VALUE 0.
       01  WS-I                     PIC 9        VALUE 0.
       01  SUM-LINE.
           05  SL-DEPT              PIC X(3).
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  SL-ACTIVE            PIC ZZZ9.
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  SL-LEAVE             PIC ZZZ9.
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  SL-AVG               PIC ZZ9.99.
           05  FILLER               PIC X(1)     VALUE SPACE.
           05  SL-NOTE              PIC X(10).
       01  OUT-N                    PIC ZZZ9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT EMP-FILE
           PERFORM UNTIL END-OF-FILE
               READ EMP-FILE
                   AT END SET END-OF-FILE TO TRUE
                   NOT AT END PERFORM TALLY-EMPLOYEE
               END-READ
           END-PERFORM
           CLOSE EMP-FILE
           OPEN OUTPUT SUM-FILE
           PERFORM WRITE-DEPT VARYING WS-I FROM 1 BY 1
               UNTIL WS-I > 4
           CLOSE SUM-FILE
           MOVE WS-UNKNOWN TO OUT-N
           DISPLAY "UNKNOWN DEPT " OUT-N
           MOVE WS-OTHER TO OUT-N
           DISPLAY "OTHER STATUS " OUT-N
           STOP RUN.

       TALLY-EMPLOYEE.
           SET DX TO 1
           SEARCH DEPT-CODE
               AT END
                   ADD 1 TO WS-UNKNOWN
               WHEN DEPT-CODE (DX) = EMP-DEPT
                   EVALUATE TRUE
                       WHEN EMP-ACTIVE
                           ADD 1 TO DC-ACTIVE (DX)
                           ADD EMP-RATE TO DC-RATE-SUM (DX)
                       WHEN EMP-LEAVE
                           ADD 1 TO DC-LEAVE (DX)
                       WHEN OTHER
                           ADD 1 TO WS-OTHER
                   END-EVALUATE
           END-SEARCH.

       WRITE-DEPT.
           MOVE DEPT-CODE (WS-I) TO SL-DEPT
           MOVE DC-ACTIVE (WS-I) TO SL-ACTIVE
           MOVE DC-LEAVE (WS-I) TO SL-LEAVE
           IF DC-ACTIVE (WS-I) = 0
               MOVE 0 TO SL-AVG
               MOVE "NO STAFF" TO SL-NOTE
           ELSE
               COMPUTE WS-AVG ROUNDED =
                   DC-RATE-SUM (WS-I) / DC-ACTIVE (WS-I)
               MOVE WS-AVG TO SL-AVG
               MOVE SPACES TO SL-NOTE
           END-IF
           WRITE SUM-REC FROM SUM-LINE.
