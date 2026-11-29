This COBOL program processes a single input record containing an age (IN-AGE) and a membership indicator (IN-MEMBER). It determines a fee (OUT-FEE) based on the age and membership status using an EVALUATE statement with multiple WHEN clauses. The program then displays the calculated fee and a group label based on the age.

The input record layout consists of two fields: IN-AGE (PIC 9(3)) and IN-MEMBER (PIC X). IN-AGE is a three-digit numeric value representing the person's age, while IN-MEMBER is a single character field indicating membership status ('Y' for member, any other value for non-member).

The business logic is implemented using an EVALUATE statement that evaluates multiple conditions simultaneously. It first checks if the person is a child (age 0-12), teen (age 13-19), or senior (age 65+). If the person is a teen and a member, the fee is set to 5. If the person is a teen but not a member, the fee is set to 8. If the person is a senior or any other age and a member, the fee is set to 6. If the person is any other age and not a member, the fee is set to 15. If none of the above conditions are met, the fee is set to 10.

After determining the fee, the program moves the value to OUT-FEE and displays it in a formatted manner (ZZ9). It then evaluates the age again to determine the appropriate group label (GROUP CHILD, GROUP TEEN, GROUP SENIOR, or GROUP ADULT) and displays it.

Finally, the program stops execution.

In summary, this COBOL program takes an age and membership status as input, calculates a fee based on predefined rules, and displays the fee along with a group label based on the age.