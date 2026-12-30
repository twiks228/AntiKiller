import dev.antikiller.Physics;
import dev.antikiller.Transactions;

/** Запуск: javac -d out src/main/java/dev/antikiller/Physics.java src/main/java/dev/antikiller/Transactions.java src/test/PhysicsTest.java && java -cp out PhysicsTest */
public class PhysicsTest {
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("OK " + name);
    }
    /** Сколько тиков до флага Fly при заданной траектории. -1: не пойман. */
    static int fly(double first, java.util.function.DoubleUnaryOperator next) {
        double last = first, buf = 0;
        for (int i = 1; i <= 100; i++) {
            double dy = next.applyAsDouble(last);
            buf = Physics.buffer(buf, dy - (Physics.airDy(last) + 0.03), 0.005);
            if (buf > 0.3) return i;
            last = dy;
        }
        return -1;
    }
    public static void main(String[] args) {
        var t = new Transactions();
        t.sent(1, 0); t.sent(2, 0); t.sent(3, 0);
        check(t.received(9) == -1, "foreign pong ignored");
        check(t.received(1) == 0, "ordered pong");
        check(t.received(3) == 1, "skipped pong detected");
        t.sent(4, 0);
        check(t.timedOut(31_000, 30_000), "timeout");
        check(fly(0.42, Physics::airDy) == -1, "vanilla jump passes");
        check(fly(0, x -> 0) > 0, "hover caught");
        check(fly(-0.05, x -> -0.05) > 0, "slow fall caught");
        check(fly(0.2, x -> 0.2) > 0, "ascend caught");
        double h = 0;
        for (int i = 0; i < 200; i++)
            h = Physics.maxHorizontal(h, 0.6 * 0.91, Physics.groundAccel(0.13, 0.6));
        check(h > 0.27 && h < 0.30, "sprint speed " + h);
    }
}
