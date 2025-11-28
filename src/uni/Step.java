package uni;

public class Step {
    int index;
    char inputChar;
    Character keyChar;
    Integer shift;
    Character resultChar;

    Step(int index, char inputChar, Character keyChar, Integer shift, Character resultChar) {
        this.index = index;
        this.inputChar = inputChar;
        this.keyChar = keyChar;
        this.shift = shift;
        this.resultChar = resultChar;
    }
    String shiftStr() { return shift == null ? "" : shift.toString(); }
}
