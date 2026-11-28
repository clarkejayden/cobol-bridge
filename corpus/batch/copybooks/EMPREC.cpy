      *----------------------------------------------------------------
      * EMPREC: employee master record, shared by PAYRUN and HEADCNT.
      *----------------------------------------------------------------
       01  EMP-REC.
           05  EMP-ID               PIC X(5).
           05  EMP-NAME             PIC X(15).
           05  EMP-DEPT             PIC X(3).
               88  KNOWN-DEPT       VALUE "ENG" "OPS" "FIN" "HR ".
           05  EMP-RATE             PIC 9(3)V99.
           05  EMP-HOURS            PIC 9(3)V9.
           05  EMP-STATUS           PIC X.
               88  EMP-ACTIVE       VALUE "A".
               88  EMP-LEAVE        VALUE "L".
