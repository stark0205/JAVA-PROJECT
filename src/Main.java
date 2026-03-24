import service.QueueManager;
import service.ServiceCounter;
import ui.DisplayBoard;
import ui.TokenPanel;
import ui.CustomerView;

import javax.swing.SwingUtilities;

// entry point for the token management system
public class Main
{
    private static final int NUM_COUNTERS = 4;

    public static void main(String[] args)
    {
        System.out.println("=== Smart Token Management System ===");
        System.out.println("Starting up...\n");

        // initialize shared queue manager
        QueueManager qm = new QueueManager();

        // create counter threads
        ServiceCounter[] counters = new ServiceCounter[NUM_COUNTERS];

        // launch GUI
        SwingUtilities.invokeLater(() ->
        {
            // admin dashboard (full controls, stats, history)
            DisplayBoard admin = new DisplayBoard(qm, NUM_COUNTERS);

            // customer view (read-only, shows queue and serving status)
            CustomerView custView = new CustomerView(qm, NUM_COUNTERS);

            // create and start counters, register both views as listeners
            for (int i = 0; i < NUM_COUNTERS; i++)
            {
                counters[i] = new ServiceCounter(i + 1, qm);
                counters[i].addListener(admin);     // admin observes
                counters[i].addListener(custView);   // customer view observes
                counters[i].setDaemon(true);
                counters[i].start();
                System.out.println("Counter-" + (i + 1) + " started.");
            }

            // token generation panel
            new TokenPanel(qm);

            System.out.println("\nSystem ready.");
            System.out.println("Admin Dashboard + Customer View launched.\n");
        });

        // shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
        {
            System.out.println("\nShutting down...");
            for (ServiceCounter c : counters)
            {
                if (c != null) c.shutdown();
            }
            qm.wakeAll();
            System.out.println("Goodbye!");
        }));
    }
}
