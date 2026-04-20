package service;

import model.Token;
import exception.QueueException;
import db.DatabaseManager;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// manages regular and emergency queues
public class QueueManager
{
    private final LinkedList<Token> regQ;
    private final LinkedList<Token> emgQ;
    private final List<String[]> history;

    public QueueManager()
    {
        this.regQ    = new LinkedList<>();
        this.emgQ    = new LinkedList<>();
        this.history = new ArrayList<>();

        // load persisted history from database
        try
        {
            List<String[]> saved = DatabaseManager.getInstance().getAllTokens();
            history.addAll(saved);
            System.out.println("Loaded " + saved.size() + " records from database.");
        }
        catch (Exception e)
        {
            System.err.println("Could not load history from DB: " + e.getMessage());
        }
    }

    // add token to the right queue based on type
    public synchronized void addToken(Token token)
    {
        if (token.isEmergency())
        {
            emgQ.add(token);
        }
        else
        {
            regQ.add(token);
        }
        notifyAll();
    }

    // overloaded: add with priority (1 = front of queue)
    public synchronized void addToken(Token token, int priority)
    {
        if (priority == 1)
        {
            if (token.isEmergency())
            {
                emgQ.addFirst(token);
            }
            else
            {
                regQ.addFirst(token);
            }
        }
        else
        {
            addToken(token);
        }
        notifyAll();
    }

    // get next token to serve (emergency first), blocks if empty
    public synchronized Token getNext() throws QueueException
    {
        while (emgQ.isEmpty() && regQ.isEmpty())
        {
            try
            {
                wait();
            }
            catch (InterruptedException e)
            {
                throw new QueueException("Counter interrupted while waiting", e);
            }
        }

        if (!emgQ.isEmpty())
        {
            return emgQ.poll();
        }
        return regQ.poll();
    }

    public synchronized int getRegSize()
    {
        return regQ.size();
    }

    public synchronized int getEmgSize()
    {
        return emgQ.size();
    }

    public synchronized int getWaitCount()
    {
        return regQ.size() + emgQ.size();
    }

    public synchronized int getServed()
    {
        return history.size();
    }

    // estimated wait time in seconds
    public synchronized double estWait(double avg)
    {
        return getWaitCount() * avg;
    }

    // snapshot of all waiting tokens (emergency first then regular)
    public synchronized List<Token> getAll()
    {
        List<Token> list = new ArrayList<>();
        list.addAll(emgQ);
        list.addAll(regQ);
        return list;
    }

    // wake up all waiting counter threads (for shutdown)
    public synchronized void wakeAll()
    {
        notifyAll();
    }

    // add a served record to history
    public synchronized void addHistory(String[] record)
    {
        history.add(0, record);
        if (history.size() > 50)
        {
            history.remove(history.size() - 1);
        }

        // persist to database
        try
        {
            DatabaseManager.getInstance().insertToken(record);
        }
        catch (Exception e)
        {
            System.err.println("Could not save to DB: " + e.getMessage());
        }
    }

    // get history of served tokens
    public synchronized List<String[]> getHistory()
    {
        return new ArrayList<>(history);
    }

    // compute average service duration from history
    public synchronized double avgDur()
    {
        if (history.isEmpty())
        {
            return 4.5;
        }
        double total = 0;
        for (String[] row : history)
        {
            String durStr = row[5].replace("s", "");
            total += Double.parseDouble(durStr);
        }
        return total / history.size();
    }
}
