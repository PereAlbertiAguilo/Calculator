package calculator;

import java.math.BigDecimal;
import java.math.MathContext;

public enum Operator {
    ADD("+", "a plus b") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            return a.add(b);
        }
    },
    SUBTRACT("-", "a minus b / add negative sign to digit") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            return a.subtract(b);
        }
    },
    MULTIPLY("x", "a times b") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            return a.multiply(b);
        }
    },
    DIVIDE("÷", "a divided by b") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            if (b.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Division by zero");
            }
            return a.divide(b, MathContext.DECIMAL128);
        }
    },
    POWER("^", "a to the power b") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            if (a.compareTo(BigDecimal.ZERO) == 0 && b.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("0^0 undefined");
            }

            if (b.scale() == 0) {
                return a.pow(b.intValueExact(), MathContext.DECIMAL128);
            }

            double result = Math.pow(a.doubleValue(), b.doubleValue());
            return BigDecimal.valueOf(result);
        }
    },
    NTHROOT("ⁿ√", "n th root of b") {
        @Override
        BigDecimal apply(BigDecimal a, BigDecimal b) {
            if (a.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Zero root");
            }
            if (b.compareTo(BigDecimal.ZERO) < 0 && a.remainder(BigDecimal.TWO).compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Even root of negative number");
            }
            if (b.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.valueOf(-Math.pow(-b.doubleValue(), 1.0 / a.doubleValue()));
            } else {
                return BigDecimal.valueOf(Math.pow(b.doubleValue(), 1.0 / a.doubleValue()));
            }
        }
    };

    private final String symbol;
    private final String toolTip;

    Operator(String symbol, String toolTip) {
        this.symbol = symbol;
        this.toolTip = toolTip;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getToolTip() {
        return toolTip;
    }

    abstract BigDecimal apply(BigDecimal a, BigDecimal b);
}
