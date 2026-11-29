       IDENTIFICATION DIVISION.
       PROGRAM-ID. SHIPPING.
      *----------------------------------------------------------------
      * Held-out program: looks up a shipping zone, prices a parcel
      * by weight band and builds a label line.
      * Not used while tuning prompts or the harness.
      *----------------------------------------------------------------
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-ZONE              PIC X(2).
               88  KNOWN-ZONE       VALUE "Z1" "Z2" "Z3".
           05  IN-WEIGHT            PIC 9(3)V9.
               88  LIGHT                         VALUE 0 THRU 2.
               88  MEDIUM                        VALUE 2.1 THRU 20.
               88  HEAVY                         VALUE 20.1 THRU 70.
               88  TOO-HEAVY                     VALUE 70.1 THRU 999.9.
           05  IN-CITY              PIC X(12).
           05  IN-EXPRESS           PIC X.
               88  EXPRESS                       VALUE "Y".
       01  WS-ZONE-DATA.
           05  FILLER               PIC X(8)     VALUE "Z1004501".
           05  FILLER               PIC X(8)     VALUE "Z2007502".
           05  FILLER               PIC X(8)     VALUE "Z3012003".
       01  WS-ZONES REDEFINES WS-ZONE-DATA.
           05  WS-ZONE              OCCURS 3 TIMES INDEXED BY WS-ZX.
               10  WS-Z-CODE        PIC X(2).
               10  WS-Z-BASE        PIC 9(2)V99.
               10  WS-Z-DAYS        PIC 9(2).
       01  WS-COST                  PIC 9(5)V99.
       01  WS-DAYS                  PIC 9(2).
       01  WS-LABEL                 PIC X(30)    VALUE SPACES.
       01  WS-DIGITS                PIC 9(2)     VALUE 0.
       01  OUT-COST                 PIC $$,$$9.99.
       01  OUT-DAYS                 PIC Z9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           IF TOO-HEAVY
               DISPLAY "REJECTED: OVER 70 KG"
               STOP RUN
           END-IF
           SET WS-ZX TO 1
           SEARCH WS-ZONE
               AT END
                   DISPLAY "UNKNOWN ZONE " IN-ZONE
                   STOP RUN
               WHEN WS-Z-CODE (WS-ZX) = IN-ZONE
                   MOVE WS-Z-DAYS (WS-ZX) TO WS-DAYS
                   EVALUATE TRUE
                       WHEN IN-WEIGHT <= 2
                           MOVE WS-Z-BASE (WS-ZX) TO WS-COST
                       WHEN IN-WEIGHT <= 20
                           COMPUTE WS-COST ROUNDED =
                               WS-Z-BASE (WS-ZX) * 1.5 + IN-WEIGHT * 0.4
                       WHEN OTHER
                           COMPUTE WS-COST ROUNDED =
                               WS-Z-BASE (WS-ZX) * 2 + IN-WEIGHT * 0.65
                   END-EVALUATE
           END-SEARCH
           IF EXPRESS
               COMPUTE WS-COST = WS-COST * 2
               IF WS-DAYS > 1
                   SUBTRACT 1 FROM WS-DAYS
               END-IF
           END-IF
           INSPECT IN-CITY TALLYING WS-DIGITS FOR ALL "0" "1" "2" "3"
               "4" "5" "6" "7" "8" "9"
           STRING "TO " DELIMITED BY SIZE
                  IN-CITY DELIMITED BY "  "
                  " / " DELIMITED BY SIZE
                  IN-ZONE DELIMITED BY SIZE
               INTO WS-LABEL
           END-STRING
           MOVE WS-COST TO OUT-COST
           MOVE WS-DAYS TO OUT-DAYS
           DISPLAY "LABEL  [" WS-LABEL "]"
           DISPLAY "COST   " OUT-COST
           DISPLAY "DAYS   " OUT-DAYS
           IF WS-DIGITS > 0
               DISPLAY "WARNING: DIGITS IN CITY " WS-DIGITS
           END-IF
           STOP RUN.
