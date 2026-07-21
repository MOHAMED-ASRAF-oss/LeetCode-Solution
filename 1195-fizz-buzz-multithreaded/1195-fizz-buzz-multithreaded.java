import java.util.function.IntConsumer;
import java.util.concurrent.Semaphore;

class FizzBuzz {
    private int n;
    private final Semaphore fizzSem = new Semaphore(0);
    private final Semaphore buzzSem = new Semaphore(0);
    private final Semaphore fizzbuzzSem = new Semaphore(0);
    private final Semaphore numberSem = new Semaphore(1); // number goes first

    public FizzBuzz(int n) {
        this.n = n;
    }

    private void releaseNext(int nextNum) {
        if (nextNum > n) {
            // wake everyone so they can exit their loops
            fizzSem.release();
            buzzSem.release();
            fizzbuzzSem.release();
            numberSem.release();
            return;
        }
        if (nextNum % 15 == 0) fizzbuzzSem.release();
        else if (nextNum % 3 == 0) fizzSem.release();
        else if (nextNum % 5 == 0) buzzSem.release();
        else numberSem.release();
    }

    public void fizz(Runnable printFizz) throws InterruptedException {
        for (int i = 3; i <= n; i += 3) {
            if (i % 15 == 0) continue;
            fizzSem.acquire();
            printFizz.run();
            releaseNext(i + 1);
        }
    }

    public void buzz(Runnable printBuzz) throws InterruptedException {
        for (int i = 5; i <= n; i += 5) {
            if (i % 15 == 0) continue;
            buzzSem.acquire();
            printBuzz.run();
            releaseNext(i + 1);
        }
    }

    public void fizzbuzz(Runnable printFizzBuzz) throws InterruptedException {
        for (int i = 15; i <= n; i += 15) {
            fizzbuzzSem.acquire();
            printFizzBuzz.run();
            releaseNext(i + 1);
        }
    }

    public void number(IntConsumer printNumber) throws InterruptedException {
        for (int i = 1; i <= n; i++) {
            if (i % 3 == 0 || i % 5 == 0) continue;
            numberSem.acquire();
            printNumber.accept(i);
            releaseNext(i + 1);
        }
    }
}