       IDENTIFICATION DIVISION.
       PROGRAM-ID. EDITSGN.
      * Probe: sign editing with -, +, trailing sign, CR, DB and a
      * floating minus or currency sign.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01  IN-REC.
           05  IN-AMT               PIC S9(5)V99
                                    SIGN LEADING SEPARATE.
       01  OUT-MINUS                PIC -ZZ,ZZ9.99.
       01  OUT-PLUS                 PIC +ZZ,ZZ9.99.
       01  OUT-TRAIL                PIC ZZ,ZZ9.99-.
       01  OUT-CR                   PIC ZZ,ZZ9.99CR.
       01  OUT-DB                   PIC ZZ,ZZ9.99DB.
       01  OUT-FLOAT                PIC ---,--9.99.
       01  OUT-CURR                 PIC $$$,$$9.99.
       PROCEDURE DIVISION.
       MAIN-PARA.
           ACCEPT IN-REC
           MOVE IN-AMT TO OUT-MINUS OUT-PLUS OUT-TRAIL OUT-CR
                          OUT-DB OUT-FLOAT OUT-CURR
           DISPLAY "MINUS [" OUT-MINUS "]"
           DISPLAY "PLUS  [" OUT-PLUS "]"
           DISPLAY "TRAIL [" OUT-TRAIL "]"
           DISPLAY "CR    [" OUT-CR "]"
           DISPLAY "DB    [" OUT-DB "]"
           DISPLAY "FLOAT [" OUT-FLOAT "]"
           DISPLAY "CURR  [" OUT-CURR "]"
           STOP RUN.
