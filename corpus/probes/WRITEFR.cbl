       IDENTIFICATION DIVISION.
       PROGRAM-ID. WRITEFR.
      * Probe: WRITE ... FROM a report line with FILLER and edited
      * fields.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT IN-FILE ASSIGN TO "INFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT OUT-FILE ASSIGN TO "OUTFILE"
               ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-REC.
           05  IN-ID                PIC X(4).
           05  IN-QTY               PIC 9(3).
           05  IN-PRICE             PIC 9(3)V99.
       FD  OUT-FILE.
       01  OUT-REC                  PIC X(30).
       WORKING-STORAGE SECTION.
       01  WS-EOF                   PIC X        VALUE "N".
           88  END-OF-FILE                       VALUE "Y".
       01  WS-COUNT                 PIC 9(5)     VALUE 0.
       01  WS-LINE.
           05  L-ID                 PIC X(4).
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  L-QTY                PIC ZZ9.
           05  FILLER               PIC X(2)     VALUE SPACES.
           05  L-VALUE              PIC ZZZ,ZZ9.99.
       01  OUT-COUNT                PIC ZZ,ZZ9.
       PROCEDURE DIVISION.
       MAIN-PARA.
           OPEN INPUT IN-FILE
                OUTPUT OUT-FILE
           PERFORM UNTIL END-OF-FILE
               READ IN-FILE
                   AT END
                       SET END-OF-FILE TO TRUE
                   NOT AT END
                       MOVE IN-ID TO L-ID
                       MOVE IN-QTY TO L-QTY
                       COMPUTE L-VALUE = IN-QTY * IN-PRICE
                       WRITE OUT-REC FROM WS-LINE
                       ADD 1 TO WS-COUNT
               END-READ
           END-PERFORM
           CLOSE IN-FILE OUT-FILE
           MOVE WS-COUNT TO OUT-COUNT
           DISPLAY "WRITTEN " OUT-COUNT
           STOP RUN.
