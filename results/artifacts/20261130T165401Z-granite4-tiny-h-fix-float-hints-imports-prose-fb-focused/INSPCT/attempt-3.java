import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            line = "";
        }
        line = line.concat(" ".repeat(20 - line.length()));

        char[] inText = line.toCharArray();
        char inTextChar;
        int wsCountA = 0;
        int wsLead = 0;
        char[] wsWork = new char[20];

        for (int i = 0; i < inText.length; i++) {
            inTextChar = inText[i];
            if (i == 0) {
                wsLead = countLeadingSpaces(inText, i);
            }
            if (inTextChar == 'A') {
                wsCountA++;
            }
        }

        System.arraycopy(inText, 0, wsWork, 0, inText.length);

        int aCount = countOccurrences(wsWork, 'A');
        wsWork = replaceAll(wsWork, 'A', '*');
        wsWork = convert(wsWork, "BN", "XY");

        String result = String.format("%02d", wsCountA);
        System.out.println("A COUNT " + result);
        System.out.println("LEADING " + formatLeadingSpaces(wsLead));
        System.out.println("RESULT  [" + new String(wsWork) + "]");
    }

    private static int countLeadingSpaces(char[] inText, int startIndex) {
        int count = 0;
        for (int i = startIndex; i < inText.length; i++) {
            if (inText[i] == ' ') {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    private static int countOccurrences(char[] text, char c) {
        int count = 0;
        for (char ch : text) {
            if (ch == c) {
                count++;
            }
        }
        return count;
    }

    private static char[] replaceAll(char[] text, char oldChar, char newChar) {
        for (int i = 0; i < text.length; i++) {
            if (text[i] == oldChar) {
                text[i] = newChar;
            }
        }
        return text;
    }

    private static char[] convert(char[] text, String oldSub, String newSub) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < text.length) {
            if (i + oldSub.length() <= text.length && text[i] == oldSub.charAt(0) &&
                    new String(text, i, oldSub.length()).equals(oldSub)) {
                sb.append(newSub);
                i += oldSub.length();
            } else {
                sb.append(text[i]);
                i++;
            }
        }
        return sb.toString().toCharArray();
    }

    private static String formatLeadingSpaces(int wsLead) {
        return String.format("%02d", wsLead);
    }
}
