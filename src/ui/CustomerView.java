package ui;

import model.Token;
import service.QueueManager;
import service.ServiceCounter;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// read-only customer-facing display (Observer pattern)
public class CustomerView extends JFrame implements ServiceCounter.CounterListener
{
    // colors
    private static final Color BG       = new Color(20, 22, 28);
    private static final Color PANEL_BG = new Color(30, 34, 42);
    private static final Color CARD_BG  = new Color(40, 44, 56);
    private static final Color ACCENT   = new Color(80, 140, 255);
    private static final Color EMG_CLR  = new Color(255, 85, 85);
    private static final Color REG_CLR  = new Color(80, 200, 120);
    private static final Color TEXT     = new Color(230, 234, 240);
    private static final Color TEXT_DIM = new Color(150, 158, 175);
    private static final Color SRV_CLR  = new Color(255, 200, 60);

    private final QueueManager qm;
    private final int numCtrs;

    private JLabel[] tokenLbl;
    private JLabel[] statusLbl;
    private JPanel[] cards;
    private JPanel queuePanel;
    private JLabel lblPos;

    // search
    private JTextField searchField;
    private JLabel searchResult;

    public CustomerView(QueueManager qm, int numCtrs)
    {
        this.qm      = qm;
        this.numCtrs  = numCtrs;

        setTitle("Customer Display");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocation(50, 50);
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
        header.setBackground(new Color(50, 120, 220));
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("NOW SERVING");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // token search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        JLabel searchLbl = new JLabel("Find your token:");
        searchLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchLbl.setForeground(new Color(200, 220, 255));
        searchPanel.add(searchLbl);

        searchField = new JTextField(8);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setBackground(new Color(40, 90, 180));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 150, 240)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        searchPanel.add(searchField);

        searchResult = new JLabel("");
        searchResult.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchResult.setForeground(new Color(255, 220, 100));
        searchPanel.add(searchResult);

        header.add(searchPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void buildCenter()
    {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(10, 16, 5, 16));

        // counter cards - big and prominent
        JPanel ctrPanel = new JPanel(new GridLayout(1, numCtrs, 12, 0));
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

        // waiting queue panel
        JPanel queueWrapper = new JPanel(new BorderLayout());
        queueWrapper.setBackground(PANEL_BG);
        queueWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 60, 75), 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel qTitle = new JLabel("WAITING QUEUE");
        qTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        qTitle.setForeground(ACCENT);
        queueWrapper.add(qTitle, BorderLayout.NORTH);

        queuePanel = new JPanel();
        queuePanel.setLayout(new BoxLayout(queuePanel, BoxLayout.Y_AXIS));
        queuePanel.setBackground(PANEL_BG);

        JScrollPane scroll = new JScrollPane(queuePanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL_BG);
        queueWrapper.add(scroll, BorderLayout.CENTER);

        // position label at bottom
        lblPos = new JLabel("Waiting: 0");
        lblPos.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblPos.setForeground(TEXT_DIM);
        lblPos.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        queueWrapper.add(lblPos, BorderLayout.SOUTH);

        center.add(queueWrapper, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel makeCard(int id)
    {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 60, 75), 1),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel lbl = new JLabel("COUNTER " + id);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbl.setForeground(ACCENT);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lbl);
        card.add(Box.createVerticalStrut(14));

        tokenLbl[id - 1] = new JLabel("---");
        tokenLbl[id - 1].setFont(new Font("SansSerif", Font.BOLD, 36));
        tokenLbl[id - 1].setForeground(TEXT);
        tokenLbl[id - 1].setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(tokenLbl[id - 1]);
        card.add(Box.createVerticalStrut(10));

        statusLbl[id - 1] = new JLabel("WAITING");
        statusLbl[id - 1].setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLbl[id - 1].setForeground(TEXT_DIM);
        statusLbl[id - 1].setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(statusLbl[id - 1]);

        return card;
    }

    private void buildFooter()
    {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(PANEL_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel lbl = new JLabel("Please wait for your token number to be displayed above");
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lbl.setForeground(TEXT_DIM);
        footer.add(lbl);

        add(footer, BorderLayout.SOUTH);
    }

    private void refreshUI()
    {
        // update queue
        queuePanel.removeAll();
        List<Token> waiting = qm.getAll();
        lblPos.setText("Waiting: " + waiting.size());

        if (waiting.isEmpty())
        {
            JLabel empty = new JLabel("   No tokens in queue");
            empty.setFont(new Font("SansSerif", Font.ITALIC, 13));
            empty.setForeground(TEXT_DIM);
            queuePanel.add(empty);
        }
        else
        {
            int pos = 1;
            for (Token t : waiting)
            {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
                row.setBackground(PANEL_BG);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

                JLabel posLbl = new JLabel(String.format("#%d", pos++));
                posLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
                posLbl.setForeground(TEXT_DIM);
                row.add(posLbl);

                JLabel idLbl = new JLabel(t.getId());
                idLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
                idLbl.setForeground(TEXT);
                row.add(idLbl);

                JLabel badge = new JLabel(" " + t.getType().getLabel() + " ");
                badge.setFont(new Font("SansSerif", Font.BOLD, 11));
                badge.setOpaque(true);
                badge.setBackground(t.isEmergency() ? EMG_CLR : REG_CLR);
                badge.setForeground(Color.WHITE);
                badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
                row.add(badge);

                JLabel nameLbl = new JLabel(t.getName());
                nameLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                nameLbl.setForeground(TEXT_DIM);
                row.add(nameLbl);

                queuePanel.add(row);
            }
        }
        queuePanel.revalidate();
        queuePanel.repaint();

        // handle search
        handleSearch(waiting);
    }

    private void handleSearch(List<Token> waiting)
    {
        String query = searchField.getText().trim().toUpperCase();
        if (query.isEmpty())
        {
            searchResult.setText("");
            return;
        }

        // check if being served at a counter
        // (checked via onServing callback labels)
        for (int i = 0; i < numCtrs; i++)
        {
            if (tokenLbl[i].getText().equalsIgnoreCase(query))
            {
                searchResult.setText("→ Serving at Counter " + (i + 1));
                searchResult.setForeground(SRV_CLR);
                return;
            }
        }

        // check waiting queue
        int pos = 1;
        for (Token t : waiting)
        {
            if (t.getId().equalsIgnoreCase(query))
            {
                searchResult.setText("→ Position #" + pos + " in queue");
                searchResult.setForeground(new Color(100, 200, 255));
                return;
            }
            pos++;
        }

        // check history
        List<String[]> hist = qm.getHistory();
        for (String[] row : hist)
        {
            if (row[0].equalsIgnoreCase(query))
            {
                searchResult.setText("→ Already served at " + row[4]);
                searchResult.setForeground(REG_CLR);
                return;
            }
        }

        searchResult.setText("→ Not found");
        searchResult.setForeground(EMG_CLR);
    }

    // counter listener callbacks

    @Override
    public void onServing(int id, Token token)
    {
        SwingUtilities.invokeLater(() ->
        {
            int idx = id - 1;
            tokenLbl[idx].setText(token.getId());
            statusLbl[idx].setText("SERVING — " + token.getName());
            statusLbl[idx].setForeground(
                    token.isEmergency() ? EMG_CLR : SRV_CLR);
            cards[idx].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            token.isEmergency() ? EMG_CLR : SRV_CLR, 2),
                    BorderFactory.createEmptyBorder(19, 14, 19, 14)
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
            statusLbl[idx].setText("AVAILABLE");
            statusLbl[idx].setForeground(TEXT_DIM);
            cards[idx].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(55, 60, 75), 1),
                    BorderFactory.createEmptyBorder(20, 15, 20, 15)
            ));
        });
    }
}
