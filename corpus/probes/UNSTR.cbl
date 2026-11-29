       IDENTIFICATION DIVISION.
       PROGRAM-ID. UNSTR.
      * Probe: UNSTRING into fields with TALLYING.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-LINE              PIC X(30).
               88  SAMPLE-LINE      VALUE "AB,CD,EF" "ONE,,THREE"
                                          "X,Y,Z,W" "NO COMMAS HERE".
       01  WS-A                     PIC X(8).
       01  WS-B                     PIC X(8).
       01  WS-C                     PIC X(8).
       01  WS-N                     PIC 9        VALUE 0.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           MOVE SPACES TO WS-A WS-B WS-C
           UNSTRING IN-LINE DELIMITED BY ","
               INTO WS-A WS-B WS-C
               TALLYING IN WS-N
           END-UNSTRING
           DISPLAY "A [" WS-A "]"
           DISPLAY "B [" WS-B "]"
           DISPLAY "C [" WS-C "]"
           DISPLAY "FIELDS " WS-N
           STOP RUN.
