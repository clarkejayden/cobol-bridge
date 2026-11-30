The COBOL program named EDITZ accepts a single input record containing an amount (IN-AMT) and a count (IN-N). It then performs formatting and displays the values.

Data layout:
- IN-REC: Contains IN-AMT (PIC 9(6)V99) and IN-N (PIC 9(3))
- OUT-AMT: Formatted version of IN-AMT (PIC ZZZ,ZZ9.99)
- OUT-N: Formatted version of IN-N (PIC ZZ9)
- OUT-BLANK: Blank formatted version of IN-N (PIC ZZZ)
- OUT-STARS: Stars formatted version of IN-AMT (PIC ***,**9.99)

Business logic:
1. Accept the input record containing IN-AMT and IN-N.
2. Move the values from IN-REC to the corresponding output fields.
   - OUT-AMT: Apply zero suppression and comma insertion to IN-AMT.
   - OUT-N: Apply zero suppression and comma insertion to IN-N.
   - OUT-BLANK: Blank formatted version of IN-N.
   - OUT-STARS: Stars formatted version of IN-AMT, with stars replacing the last two digits and decimal point.
3. Display the formatted values:
   - AMOUNT [OUT-AMT]
   - COUNT  [OUT-N]
   - BLANK  [OUT-BLANK]
   - STARS  [OUT-STARS]

The program prints the formatted values of the input amount and count, with zero suppression and appropriate formatting for each output field.