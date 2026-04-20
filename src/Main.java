import service.QueueManager;
import service.ServiceCounter;
import ui.DisplayBoard;
import ui.TokenPanel;
import ui.CustomerView;
import db.DatabaseManager;

import javax.swing.SwingUtilities;


public class Main
{
    private static final int NUM_COUNTERS = 4;

    public static void main(String[] args)
    {
        System.out.println("=== Smart Token Management System ===");
        System.out.println("Starting up...\n");

        // initialize database
        DatabaseManager db = DatabaseManager.getInstance();
        System.out.println("Database status: " + (db != null ? "OK" : "FAILED"));

        
        QueueManager qm = new QueueManager();

        
        ServiceCounter[] counters = new ServiceCounter[NUM_COUNTERS];

        
        SwingUtilities.invokeLater(() ->
        {
            
            DisplayBoard admin = new DisplayBoard(qm, NUM_COUNTERS);

            
            CustomerView custView = new CustomerView(qm, NUM_COUNTERS);

            
            for (int i = 0; i < NUM_COUNTERS; i++)
            {
                counters[i] = new ServiceCounter(i + 1, qm);
                counters[i].addListener(admin);
                counters[i].addListener(custView);
                counters[i].setDaemon(true);
                counters[i].start();
                System.out.println("Counter-" + (i + 1) + " started.");
            }

            
            new TokenPanel(qm);

            System.out.println("\nSystem ready.");
            System.out.println("Admin Dashboard + Customer View launched.\n");
        });

        
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
        {
            System.out.println("\nShutting down...");
            for (ServiceCounter c : counters)
            {
                if (c != null) c.shutdown();
            }
            qm.wakeAll();
            DatabaseManager.getInstance().close();
            System.out.println("Goodbye!");
        }));
    }
}
