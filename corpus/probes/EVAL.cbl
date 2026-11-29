       IDENTIFICATION DIVISION.
       PROGRAM-ID. EVAL.
      * Probe: EVALUATE TRUE ALSO TRUE with 88-level ranges, ANY and
      * OTHER.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-AGE               PIC 9(3).
               88  CHILD                         VALUE 0 THRU 12.
               88  TEEN                          VALUE 13 THRU 19.
               88  SENIOR                        VALUE 65 THRU 120.
           05  IN-MEMBER            PIC X.
               88  MEMBER                        VALUE "Y".
       01  WS-FEE                   PIC 9(3).
       01  OUT-FEE                  PIC ZZ9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           EVALUATE TRUE ALSO TRUE
               WHEN CHILD ALSO ANY
                   MOVE 0 TO WS-FEE
               WHEN TEEN ALSO MEMBER
                   MOVE 5 TO WS-FEE
               WHEN TEEN ALSO ANY
                   MOVE 8 TO WS-FEE
               WHEN SENIOR ALSO ANY
                   MOVE 6 TO WS-FEE
               WHEN ANY ALSO MEMBER
                   MOVE 10 TO WS-FEE
               WHEN OTHER
                   MOVE 15 TO WS-FEE
           END-EVALUATE
           MOVE WS-FEE TO OUT-FEE
           DISPLAY "FEE " OUT-FEE
           EVALUATE TRUE
               WHEN CHILD
                   DISPLAY "GROUP CHILD"
               WHEN TEEN
                   DISPLAY "GROUP TEEN"
               WHEN SENIOR
                   DISPLAY "GROUP SENIOR"
               WHEN OTHER
                   DISPLAY "GROUP ADULT"
           END-EVALUATE
           STOP RUN.
