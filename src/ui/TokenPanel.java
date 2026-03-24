package ui;

import model.Token;
import model.TokenType;
import model.ServicePurpose;
import service.QueueManager;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// panel for generating new tokens
public class TokenPanel extends JFrame
{
    // colors
    private static final Color BG       = new Color(24, 26, 32);
    private static final Color PANEL_BG = new Color(32, 36, 46);
    private static final Color ACCENT   = new Color(80, 140, 255);
    private static final Color EMG_CLR  = new Color(255, 85, 85);
    private static final Color REG_CLR  = new Color(80, 200, 120);
    private static final Color TEXT     = new Color(230, 234, 240);
    private static final Color TEXT_DIM = new Color(150, 158, 175);

    private final QueueManager qm;

    private JTextField txtName;
    private JRadioButton rbReg, rbEmg;
    private JComboBox<String> purBox;

    public TokenPanel(QueueManager qm)
    {
        this.qm = qm;

        setTitle("Generate Token");
        setSize(380, 540);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        buildUI();
        setVisible(true);
    }

    private void buildUI()
    {
        // header
        JPanel header = new JPanel();
        header.setBackground(ACCENT);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("NEW TOKEN");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(BG);
        form.setBorder(BorderFactory.createEmptyBorder(24, 30, 10, 30));

        // customer name
        JLabel lblName = new JLabel("Customer Name");
        lblName.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblName.setForeground(TEXT_DIM);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblName);
        form.add(Box.createVerticalStrut(6));

        txtName = new JTextField(20);
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtName.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtName.setBackground(PANEL_BG);
        txtName.setForeground(TEXT);
        txtName.setCaretColor(TEXT);
        txtName.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 65, 80)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtName.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(txtName);
        form.add(Box.createVerticalStrut(20));

        // token type
        JLabel lblType = new JLabel("Token Type");
        lblType.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblType.setForeground(TEXT_DIM);
        lblType.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblType);
        form.add(Box.createVerticalStrut(8));

        rbReg = makeRadio("Regular",   REG_CLR, true);
        rbEmg = makeRadio("Emergency", EMG_CLR, false);

        ButtonGroup group = new ButtonGroup();
        group.add(rbReg);
        group.add(rbEmg);

        form.add(rbReg);
        form.add(Box.createVerticalStrut(6));
        form.add(rbEmg);
        form.add(Box.createVerticalStrut(18));

        // service purpose dropdown
        JLabel lblPur = new JLabel("Service Purpose");
        lblPur.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPur.setForeground(TEXT_DIM);
        lblPur.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblPur);
        form.add(Box.createVerticalStrut(6));

        String[] purposes = new String[ServicePurpose.values().length];
        for (int i = 0; i < ServicePurpose.values().length; i++)
        {
            purposes[i] = ServicePurpose.values()[i].getLabel();
        }
        purBox = new JComboBox<>(purposes);
        purBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        purBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        purBox.setBackground(PANEL_BG);
        purBox.setForeground(TEXT);
        purBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(purBox);
        form.add(Box.createVerticalStrut(22));

        // generate button
        JButton btnGen = new JButton("GENERATE TOKEN");
        btnGen.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnGen.setForeground(Color.WHITE);
        btnGen.setBackground(ACCENT);
        btnGen.setFocusPainted(false);
        btnGen.setBorderPainted(false);
        btnGen.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnGen.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnGen.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                genToken();
            }
        });

        form.add(btnGen);
        add(form, BorderLayout.CENTER);
    }

    private void genToken()
    {
        String name = txtName.getText().trim();
        if (name.isEmpty())
        {
            name = "Walk-in";
        }

        TokenType type = rbEmg.isSelected() ? TokenType.EMERGENCY : TokenType.REGULAR;
        ServicePurpose purpose = ServicePurpose.values()[purBox.getSelectedIndex()];
        Token token = new Token(type, name, purpose);

        // add to queue
        qm.addToken(token);

        // show confirmation
        Color clr = token.isEmergency() ? EMG_CLR : REG_CLR;
        showDialog(token, clr);

        // reset form
        txtName.setText("");
        rbReg.setSelected(true);
        purBox.setSelectedIndex(0);
    }

    private void showDialog(Token token, Color clr)
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblToken = new JLabel(token.getId());
        lblToken.setFont(new Font("SansSerif", Font.BOLD, 36));
        lblToken.setForeground(clr);
        lblToken.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblType = new JLabel(token.getType().getLabel() + " Token");
        lblType.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblType.setForeground(TEXT_DIM);
        lblType.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblName = new JLabel("Customer: " + token.getName());
        lblName.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblName.setForeground(TEXT);
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTime = new JLabel("Generated at " + token.getTimeStr());
        lblTime.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTime.setForeground(TEXT_DIM);
        lblTime.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblToken);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblType);
        panel.add(Box.createVerticalStrut(4));

        JLabel lblPur = new JLabel(token.getPurpose().getLabel());
        lblPur.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPur.setForeground(TEXT);
        lblPur.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblPur);
        panel.add(Box.createVerticalStrut(4));

        panel.add(lblName);
        panel.add(Box.createVerticalStrut(4));
        panel.add(lblTime);

        JOptionPane.showMessageDialog(this, panel,
                "Token Generated", JOptionPane.PLAIN_MESSAGE);
    }

    private JRadioButton makeRadio(String text, Color clr, boolean selected)
    {
        JRadioButton rb = new JRadioButton(text, selected);
        rb.setFont(new Font("SansSerif", Font.BOLD, 13));
        rb.setForeground(clr);
        rb.setBackground(BG);
        rb.setFocusPainted(false);
        rb.setAlignmentX(Component.LEFT_ALIGNMENT);
        return rb;
    }
}
