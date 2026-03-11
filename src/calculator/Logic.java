package calculator;

import java.math.BigDecimal;

public class Logic {

    private StringBuilder leftOperand = new StringBuilder();
    private StringBuilder rightOperand = new StringBuilder();

    private Operator operator;

    private enum State {
        EMPTY,
        HAS_LEFT,
        HAS_OPERATOR,
        HAS_RIGHT,
    };

    private State state = State.EMPTY;

    public void backspace() {
        switch (state) {
            case HAS_LEFT -> {
                if (leftOperand.length() > 0) {
                    leftOperand.deleteCharAt(leftOperand.length() - 1);
                }
                if (leftOperand.length() == 0) {
                    state = State.EMPTY;
                }
            }
            case HAS_OPERATOR -> {
                state = State.HAS_LEFT;
            }
            case HAS_RIGHT -> {
                if (rightOperand.length() > 0) {
                    rightOperand.deleteCharAt(rightOperand.length() - 1);
                }
                if (rightOperand.length() == 0) {
                    state = State.HAS_OPERATOR;
                }
            }
        }
    }

    public void inputDecimal() {
        switch (state) {
            case EMPTY -> {
                leftOperand.setLength(0);
                leftOperand.append("0.");
                state = State.HAS_LEFT;
            }
            case HAS_LEFT -> {
                leftOperand.append(".");
            }
            case HAS_OPERATOR -> {
                rightOperand.setLength(0);
                rightOperand.append("0.");
                state = State.HAS_RIGHT;
            }
            case HAS_RIGHT -> {
                rightOperand.append(".");
            }
        }
    }

    public void inputDigit(int num) {
        switch (state) {
            case EMPTY -> {
                leftOperand.append(num);
                state = State.HAS_LEFT;
            }
            case HAS_LEFT -> {
                leftOperand.append(num);
            }
            case HAS_OPERATOR -> {
                rightOperand.append(num);
                state = State.HAS_RIGHT;
            }
            case HAS_RIGHT -> {
                rightOperand.append(num);
            }
        }
    }

    public void inputOperation(Operator op) {
        if (op == Operator.SUBTRACT) {
            switch (state) {
                case EMPTY -> {
                    leftOperand.setLength(0);
                    leftOperand.append("-");
                    state = State.HAS_LEFT;
                    return;
                }
                case HAS_OPERATOR -> {
                    rightOperand.setLength(0);
                    rightOperand.append("-");
                    state = State.HAS_RIGHT;
                    return;
                }
            }
        }
        switch (state) {
            case HAS_LEFT -> {
                operator = op;
                state = State.HAS_OPERATOR;
            }
            case HAS_RIGHT -> {
                String res = getResult();
                clear();
                if (!res.endsWith("Error")) {
                    leftOperand.setLength(0);
                    leftOperand.append(res);
                    operator = op;
                    state = State.HAS_OPERATOR;
                }
            }
        }
    }

    public String getResult() {
        try {
            if (state != State.HAS_RIGHT) {
                throw new SyntaxException("Invalid operation");
            }

            BigDecimal left = new BigDecimal(leftOperand.toString());
            BigDecimal right = new BigDecimal(rightOperand.toString());

            clear();
            state = State.HAS_LEFT;

            BigDecimal res = operator.apply(left, right);
            leftOperand.append(res.stripTrailingZeros().toPlainString());

        } catch (ArithmeticException ex) {
            clear();
            return "Math Error";
        } catch (SyntaxException | NumberFormatException ex) {
            clear();
            return "Syntax Error";
        }
        return leftOperand.toString();
    }

    public String getDisplayText() {
        return switch (state) {
            case EMPTY ->
                "";
            case HAS_LEFT ->
                leftOperand.toString();
            case HAS_OPERATOR ->
                leftOperand.toString() + " " + operator.getSymbol();
            case HAS_RIGHT ->
                leftOperand.toString() + " " + operator.getSymbol() + " " + rightOperand.toString();
            default -> throw new AssertionError();
        };
    }

    public Operator[] getOperators() {
        return Operator.values();
    }

    public void clear() {
        state = State.EMPTY;
        leftOperand.setLength(0);
        rightOperand.setLength(0);
    }
}

class SyntaxException extends Exception {

    public SyntaxException(String msg) {
        super(msg);
    }
}
