package test;

import java.util.concurrent.*;
import java.util.function.*;

public class MyFuture<V> implements Future<V> {
    private V value;
    private boolean isSet = false;
    private boolean isCancelled = false;
    private final Object lock = new Object();

    private Runnable onSetAction;
    private Runnable onCancelAction;

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        synchronized (lock) {
            if (isSet) return false; // Already set, can't cancel
            isCancelled = true;
            if (onCancelAction != null) {
                onCancelAction.run();
            }
            lock.notifyAll();  // Wake up threads blocked on get()
            return true;
        }
    }

    @Override
    public boolean isCancelled() {
        synchronized (lock) {
            return isCancelled;
        }
    }

    @Override
    public boolean isDone() {
        synchronized (lock) {
            return isSet || isCancelled;
        }
    }

    @Override
    public V get() throws InterruptedException, ExecutionException {
        synchronized (lock) {
            while (!isSet && !isCancelled) {
                lock.wait();
            }
            if (isCancelled) throw new CancellationException();
            return value;
        }
    }

    public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        synchronized (lock) {
            if (!isSet && !isCancelled) {
                long deadline = System.nanoTime() + unit.toNanos(timeout);
                long remainingTime = deadline - System.nanoTime();
                while (remainingTime > 0 && !isSet && !isCancelled) {
                    lock.wait(remainingTime / 1000000, (int)(remainingTime % 1000000));
                    remainingTime = deadline - System.nanoTime();
                }
            }
            if (isCancelled) throw new CancellationException();
            if (!isSet) throw new TimeoutException();
            return value;
        }
    }

    public synchronized void set(V value) {
        synchronized (lock) {
            if (isSet || isCancelled) throw new IllegalStateException("Cannot set value again or after cancellation");
            this.value = value;
            isSet = true;
            if (onSetAction != null) {
                onSetAction.run();
            }
            lock.notifyAll();  // Notify threads blocked on get()
        }
    }

    public synchronized <U> MyFuture<U> thenApply(Function<V, U> func) {
        MyFuture<U> nextFuture = new MyFuture<>();
        onSetAction = () -> {
            try {
                nextFuture.set(func.apply(value));
            } catch (Exception e) {
                // handle exception if needed
            }
        };
        return nextFuture;
    }

    public synchronized MyFuture<Void> thenAccept(Consumer<V> consumer) {
        MyFuture<Void> nextFuture = new MyFuture<>();
        onSetAction = () -> {
            try {
                consumer.accept(value);
                nextFuture.set(null);
            } catch (Exception e) {
                // handle exception if needed
            }
        };
        return nextFuture;
    }
}
