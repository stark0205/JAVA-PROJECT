package service;

import model.Token;
import exception.QueueException;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// a service counter that runs on its own thread
public class ServiceCounter extends Thread
{
    private final int id;
    private final QueueManager qm;
    private Token cur;
    private volatile boolean running;
    private int served;

    // listener interface for UI updates (Observer pattern)
    public interface CounterListener
    {
        void onServing(int id, Token token);
        void onDone(int id, Token token, long dur);
        void onWaiting(int id);
    }

    // multiple listeners supported (Observer pattern)
    private final List<CounterListener> listeners = new ArrayList<>();

    public ServiceCounter(int id, QueueManager qm)
    {
        super("Counter-" + id);
        this.id      = id;
        this.qm      = qm;
        this.running  = true;
        this.served   = 0;
        this.cur      = null;
    }

    public void addListener(CounterListener l)
    {
        listeners.add(l);
    }

    public int getCounterId()
    {
        return id;
    }

    public Token getCur()
    {
        return cur;
    }

    public boolean isServing()
    {
        return cur != null;
    }

    public int getServed()
    {
        return served;
    }

    public void shutdown()
    {
        running = false;
        this.interrupt();
    }

    // notify all listeners
    private void fireServing(int id, Token token)
    {
        for (CounterListener l : listeners)
        {
            l.onServing(id, token);
        }
    }

    private void fireDone(int id, Token token, long dur)
    {
        for (CounterListener l : listeners)
        {
            l.onDone(id, token, dur);
        }
    }

    private void fireWaiting(int id)
    {
        for (CounterListener l : listeners)
        {
            l.onWaiting(id);
        }
    }

    @Override
    public void run()
    {
        while (running)
        {
            try
            {
                fireWaiting(id);
                cur = null;

                // blocks until a token is available
                Token token = qm.getNext();
                cur = token;

                fireServing(id, token);

                LocalDateTime start = LocalDateTime.now();

                // simulate service time: 3-6 seconds
                long wait = 3000 + (long) (Math.random() * 3000);
                Thread.sleep(wait);

                LocalDateTime end = LocalDateTime.now();
                long dur = Duration.between(start, end).getSeconds();

                served++;

                // record in history
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm:ss a");
                qm.addHistory(new String[]
                {
                    token.getId(),
                    token.getType().getLabel(),
                    token.getPurpose().getLabel(),
                    token.getName(),
                    "Counter-" + id,
                    dur + "s",
                    end.format(fmt)
                });

                fireDone(id, token, dur);
            }
            catch (QueueException e)
            {
                if (!running) break;
                System.err.println("Counter-" + id + " error: " + e.getMessage());
            }
            catch (InterruptedException e)
            {
                if (!running) break;
            }
        }
        cur = null;
        System.out.println("Counter-" + id + " stopped.");
    }
}
