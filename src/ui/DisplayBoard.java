package ui;

import model.Token;
import service.QueueManager;
import service.ServiceCounter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// main GUI dashboard showing counter status, queue, and stats
public class DisplayBoard extends JFrame implements ServiceCounter.CounterListener
{
    // colors
    private static final Color BG       = new Color(24, 26, 32);
    private static final Color PANEL_BG = new Color(32, 36, 46);
    private static final Color CARD_BG  = new Color(42, 47, 60);
    private static final Color ACCENT   = new Color(80, 140, 255);
    private static final Color EMG_CLR  = new Color(255, 85, 85);
    private static final Color REG_CLR  = new Color(80, 200, 120);
    private static final Color TEXT     = new Color(230, 234, 240);
    private static final Color TEXT_DIM = new Color(150, 158, 175);
    private static final Color SRV_CLR  = new Color(255, 200, 60);

    private final QueueManager qm;
    private final int numCtrs;

    // UI components for each counter
    private JLabel[] tokenLbl;
    private JLabel[] statusLbl;
    private JPanel[] cards;

    // queue and stats labels
    private JPanel waitPanel;
    private JLabel lblTotal, lblReg, lblEmg;
    private JLabel lblServed, lblAvg, lblEst;
    private JLabel lblClock;

    // history table
    private DefaultTableModel histModel;

    public DisplayBoard(QueueManager qm, int numCtrs)
    {
        this.qm      = qm;
        this.numCtrs  = numCtrs;

        setTitle("Admin Dashboard — Token Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));

        buildHeader();
        buildCenter();
        buildFooter();

        // auto refresh every 1 second
        Timer timer = new Timer(1000, e -> refreshUI());
        timer.start();

        setVisible(true);
    }

    private void buildHeader()
    {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("TOKEN MANAGEMENT SYSTEM");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        lblClock = new JLabel();
        lblClock.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblClock.setForeground(new Color(220, 230, 255));
        header.add(lblClock, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void buildCenter()
    {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // counter cards
        JPanel ctrPanel = new JPanel(new GridLayout(1, numCtrs, 10, 0));
        ctrPanel.setBackground(BG);

        tokenLbl  = new JLabel[numCtrs];
        statusLbl = new JLabel[numCtrs];
        cards     = new JPanel[numCtrs];

        for (int i = 0; i < numCtrs; i++)
        {
            cards[i] = makeCard(i + 1);
            ctrPanel.add(cards[i]);
        }

        center.add(ctrPanel, BorderLayout.NORTH);

        // lower section: tabs (queue + history) and stats
        JPanel lower = new JPanel(new GridLayout(1, 2, 10, 0));
        lower.setBackground(BG);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(PANEL_BG);
        tabs.setForeground(TEXT);
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Live Queue", buildQueue());
        tabs.addTab("History", buildHist());

        lower.add(tabs);
        lower.add(buildStats());

        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel makeCard(int id)
    {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 65, 80), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lbl = new JLabel("COUNTER " + id);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(ACCENT);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lbl);
        card.add(Box.createVerticalStrut(10));

        tokenLbl[id - 1] = new JLabel("---");
        tokenLbl[id - 1].setFont(new Font("SansSerif", Font.BOLD, 28));
        tokenLbl[id - 1].setForeground(TEXT);
        tokenLbl[id - 1].setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(tokenLbl[id - 1]);
        card.add(Box.createVerticalStrut(8));

        statusLbl[id - 1] = new JLabel("WAITING");
        statusLbl[id - 1].setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLbl[id - 1].setForeground(TEXT_DIM);
        statusLbl[id - 1].setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(statusLbl[id - 1]);

        return card;
    }

    private JPanel buildQueue()
    {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PANEL_BG);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 65, 80), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lbl = new JLabel("  WAITING QUEUE");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(ACCENT);
        wrapper.add(lbl, BorderLayout.NORTH);

        waitPanel = new JPanel();
        waitPanel.setLayout(new BoxLayout(waitPanel, BoxLayout.Y_AXIS));
        waitPanel.setBackground(PANEL_BG);

        JScrollPane scroll = new JScrollPane(waitPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL_BG);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel buildHist()
    {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PANEL_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"Token", "Type", "Purpose", "Customer", "Counter", "Duration", "Time"};
        histModel = new DefaultTableModel(cols, 0)
        {
            @Override
            public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        };

        JTable table = new JTable(histModel);
        table.setBackground(CARD_BG);
        table.setForeground(TEXT);
        table.setGridColor(new Color(55, 60, 75));
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(50, 55, 70));
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));

        // center align all cells
        DefaultTableCellRenderer ctr = new DefaultTableCellRenderer();
        ctr.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < cols.length; i++)
        {
            table.getColumnModel().getColumn(i).setCellRenderer(ctr);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL_BG);
        wrapper.add(scroll, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel buildStats()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 65, 80), 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lbl = new JLabel("STATISTICS");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        lbl.setForeground(ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(14));

        lblTotal  = makeLabel("Total Waiting: 0");
        lblReg    = makeLabel("Regular Queue: 0");
        lblEmg    = makeLabel("Emergency Queue: 0");
        lblServed = makeLabel("Total Served: 0");
        lblAvg    = makeLabel("Avg Service: --");
        lblEst    = makeLabel("Est. Wait: --");

        panel.add(lblTotal);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblReg);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblEmg);
        panel.add(Box.createVerticalStrut(14));
        panel.add(new JSeparator()
        {{
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            setForeground(new Color(60, 65, 80));
        }});
        panel.add(Box.createVerticalStrut(14));
        panel.add(lblServed);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblAvg);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblEst);

        return panel;
    }

    private JLabel makeLabel(String text)
    {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void buildFooter()
    {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(PANEL_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        JLabel lbl = new JLabel("Smart Token Management System © 2026");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(TEXT_DIM);
        footer.add(lbl);

        add(footer, BorderLayout.SOUTH);
    }

    // refreshes everything on screen
    private void refreshUI()
    {
        lblClock.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  hh:mm:ss a")));

        lblTotal.setText("Total Waiting: " + qm.getWaitCount());
        lblReg.setText("Regular Queue: " + qm.getRegSize());
        lblEmg.setText("Emergency Queue: " + qm.getEmgSize());
        lblServed.setText("Total Served: " + qm.getServed());

        double avg = qm.avgDur();
        lblAvg.setText(String.format("Avg Service: %.1fs", avg));
        double est = qm.estWait(avg);
        lblEst.setText(String.format("Est. Wait: %.0fs", est));

        refreshQueue();
        refreshHist();
    }

    private void refreshQueue()
    {
        waitPanel.removeAll();

        List<Token> waiting = qm.getAll();
        if (waiting.isEmpty())
        {
            JLabel empty = new JLabel("   No tokens waiting");
            empty.setFont(new Font("SansSerif", Font.ITALIC, 12));
            empty.setForeground(TEXT_DIM);
            waitPanel.add(empty);
        }
        else
        {
            int pos = 1;
            for (Token t : waiting)
            {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
                row.setBackground(PANEL_BG);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

                JLabel posLbl = new JLabel(String.format("#%d", pos++));
                posLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                posLbl.setForeground(TEXT_DIM);
                row.add(posLbl);

                JLabel idLbl = new JLabel(t.getId());
                idLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                idLbl.setForeground(TEXT);
                row.add(idLbl);

                JLabel badge = new JLabel(" " + t.getType().getLabel() + " ");
                badge.setFont(new Font("SansSerif", Font.BOLD, 10));
                badge.setOpaque(true);
                badge.setBackground(t.isEmergency() ? EMG_CLR : REG_CLR);
                badge.setForeground(Color.WHITE);
                badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
                row.add(badge);

                JLabel nameLbl = new JLabel(t.getName());
                nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
                nameLbl.setForeground(TEXT_DIM);
                row.add(nameLbl);

                JLabel purLbl = new JLabel(t.getPurpose().getLabel());
                purLbl.setFont(new Font("SansSerif", Font.ITALIC, 11));
                purLbl.setForeground(new Color(160, 170, 200));
                row.add(purLbl);

                waitPanel.add(row);
            }
        }
        waitPanel.revalidate();
        waitPanel.repaint();
    }

    private void refreshHist()
    {
        List<String[]> hist = qm.getHistory();
        histModel.setRowCount(0);
        for (String[] row : hist)
        {
            histModel.addRow(row);
        }
    }

    // counter listener callbacks

    @Override
    public void onServing(int id, Token token)
    {
        SwingUtilities.invokeLater(() ->
        {
            int idx = id - 1;
            tokenLbl[idx].setText(token.getId());
            statusLbl[idx].setText("SERVING — " + token.getType().getLabel());
            statusLbl[idx].setForeground(
                    token.isEmergency() ? EMG_CLR : SRV_CLR);
            cards[idx].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            token.isEmergency() ? EMG_CLR : SRV_CLR, 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
            ));
        });
    }

    @Override
    public void onDone(int id, Token token, long dur)
    {
        // nothing to do
    }

    @Override
    public void onWaiting(int id)
    {
        SwingUtilities.invokeLater(() ->
        {
            int idx = id - 1;
            tokenLbl[idx].setText("---");
            statusLbl[idx].setText("WAITING");
            statusLbl[idx].setForeground(TEXT_DIM);
            cards[idx].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(60, 65, 80), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        });
    }
}
