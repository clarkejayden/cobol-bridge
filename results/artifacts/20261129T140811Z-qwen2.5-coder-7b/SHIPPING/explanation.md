### Explanation of the COBOL Program

#### Data Layout

- **Input Record (`IN-REC`)**:
  - `IN-ZONE`: A two-character code representing the shipping zone.
  - `IN-WEIGHT`: A three-digit number with a decimal point representing the weight of the parcel.
  - `IN-CITY`: A twelve-character string representing the city of destination.
  - `IN-EXPRESS`: A single character indicating if the shipping is express ("Y" for express, otherwise not express).

- **Working Fields**:
  - `WS-ZONE-DATA`: A fixed data structure containing predefined zone data.
  - `WS-ZONES`: A redefined structure of `WS-ZONE-DATA` to facilitate searching.
  - `WS-ZONE`: An indexed structure to hold the current zone data during search.
  - `WS-COST`: A five-digit number with a decimal point to store the calculated shipping cost.
  - `WS-DAYS`: A two-digit number to store the number of days for delivery.
  - `WS-LABEL`: A thirty-character string to store the label line.
  - `WS-DIGITS`: A two-digit number to count the number of digits in the city name.
  - `OUT-COST`: A formatted string to display the shipping cost.
  - `OUT-DAYS`: A formatted string to display the number of days for delivery.

#### Business Logic

1. **Input Acceptance**:
   - The program accepts an input record (`IN-REC`).

2. **Weight Validation**:
   - If the weight is greater than 70.1 kg, the program displays "REJECTED: OVER 70 KG" and stops.

3. **Zone Search**:
   - The program searches for the shipping zone in the predefined zone data.
   - If the zone is not found, it displays "UNKNOWN ZONE [zone code]" and stops.

4. **Cost Calculation**:
   - Based on the zone and weight, the program calculates the base cost.
   - Depending on the weight, it applies additional charges:
     - For weights up to 2 kg, no additional charge.
     - For weights up to 20 kg, a 1.5 times base cost plus 0.4 per kg.
     - For weights above 20 kg, a 2 times base cost plus 0.65 per kg.

5. **Express Shipping**:
   - If the shipping is express, the cost is doubled.
   - If the delivery days are more than one, one day is subtracted.

6. **Label Construction**:
   - The program constructs a label line indicating the destination city, zone, and number of days.

7. **Output**:
   - The program displays the label, cost, and delivery days.
   - If the city name contains digits, it displays a warning.

### Output

The program prints the following:

- A label line in the format: "TO [City] / [Zone] / [Days]"
- The shipping cost formatted as `$$,999.99`.
- The number of days for delivery formatted as `99`.
- A warning message if the city name contains digits.

### Example Output

Given an input record:
- `IN-ZONE = "Z1"`
- `IN-WEIGHT = 15.5`
- `IN-CITY = "New York"`
- `IN-EXPRESS = "N"`

The output might be:
```
LABEL  [TO New York / Z1 / 3]
COST   $15.00
DAYS   3
```