       IDENTIFICATION DIVISION.
       PROGRAM-ID. STRNG.
      * Probe: STRING with DELIMITED BY, POINTER and ON OVERFLOW.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-FIRST             PIC X(10).
           05  IN-LAST              PIC X(12).
       01  WS-OUT                   PIC X(20)    VALUE SPACES.
       01  WS-PTR                   PIC 99       VALUE 1.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           STRING IN-LAST DELIMITED BY SPACE
                  ", " DELIMITED BY SIZE
                  IN-FIRST DELIMITED BY SPACE
               INTO WS-OUT
               WITH POINTER WS-PTR
               ON OVERFLOW
                   DISPLAY "TRUNCATED"
           END-STRING
           DISPLAY "NAME [" WS-OUT "]"
           DISPLAY "NEXT " WS-PTR
           STOP RUN.
