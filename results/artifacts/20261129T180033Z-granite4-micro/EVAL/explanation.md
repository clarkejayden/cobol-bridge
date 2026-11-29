The COBOL program determines a fee and group classification based on age and membership status. Here's a concise explanation:

Data Layout:
- IN-REC: Contains IN-AGE (numeric, 3 digits) and IN-MEMBER (character, 1).
- IN-AGE has 88-level ranges: CHILD (0-12), TEEN (13-19), SENIOR (65-120).
- IN-MEMBER has 88-level range: MEMBER ("Y").

Business Logic:
1. Accept IN-AGE and IN-MEMBER from input record.
2. Evaluate conditions:
   - If CHILD and ANY, fee is 0.
   - If TEEN and MEMBER, fee is 5.
   - If TEEN and ANY, fee is 8.
   - If SENIOR and ANY, fee is 6.
   - If ANY and MEMBER, fee is 10.
   - Otherwise, fee is 15.
3. Move the fee to OUT-FEE.
4. Display the fee.
5. Evaluate conditions to determine group:
   - If CHILD, display "GROUP CHILD".
   - If TEEN, display "GROUP TEEN".
   - If SENIOR, display "GROUP SENIOR".
   - Otherwise, display "GROUP ADULT".

Output:
- The fee (0-15) is displayed.
- The group classification ("GROUP CHILD", "GROUP TEEN", "GROUP SENIOR", or "GROUP ADULT") is displayed.