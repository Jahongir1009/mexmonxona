import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class Main extends JFrame {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<Integer> roomBox = new JComboBox<>();
    private final JTextField nameF = new JTextField(), phoneF = new JTextField(), daysF = new JTextField("1");
    private final JTextField numF = new JTextField(), priceF = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Standart", "Komfort", "Lyuks", "VIP"});
    private final JLabel costLbl = new JLabel("Jami: 0 so'm"), statsLbl = new JLabel();
    private final DecimalFormat df = new DecimalFormat("#,###");

    public Main() {
        rooms.add(new Room(101, "Standart", 250000));
        rooms.add(new Room(102, "Standart", 250000));
        rooms.add(new Room(201, "Komfort", 400000));
        rooms.add(new Room(202, "Lyuks", 650000));

        setTitle("Grand Hotel — Xonalarni Band Qilish Tizimi");
        setSize(950, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(30, 58, 138));
        top.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("GRAND HOTEL — BOSHQARUV TIZIMI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        statsLbl.setForeground(Color.WHITE);
        top.add(title, BorderLayout.WEST);
        top.add(statsLbl, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Xona №", "Turi", "Kunlik Narx", "Holati", "Mijoz", "Muddat", "Jami Summa"}, 0);
        table = new JTable(model);
        table.setRowHeight(28);
        JButton relBtn = btn("Tanlangan Xonani Bo'shatish", new Color(220, 38, 38));
        relBtn.addActionListener(e -> releaseRoom());
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBorder(new EmptyBorder(0, 10, 10, 0));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(relBtn, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 10));
        right.setPreferredSize(new Dimension(290, 0));
        right.setBorder(new EmptyBorder(0, 0, 10, 10));

        JPanel p1 = new JPanel(new GridLayout(6, 2, 5, 5));
        p1.setBorder(BorderFactory.createTitledBorder("Xonani Band Qilish"));
        JButton calcB = btn("Hisoblash", new Color(71, 85, 105));
        JButton bookB = btn("Band Qilish", new Color(16, 185, 129));
        calcB.addActionListener(e -> calcCost());
        bookB.addActionListener(e -> bookRoom());
        p1.add(new JLabel("Bo'sh xona:")); p1.add(roomBox);
        p1.add(new JLabel("Mijoz F.I.Sh:")); p1.add(nameF);
        p1.add(new JLabel("Telefon:")); p1.add(phoneF);
        p1.add(new JLabel("Kunlar soni:")); p1.add(daysF);
        p1.add(costLbl); p1.add(new JLabel());
        p1.add(calcB); p1.add(bookB);

        JPanel p2 = new JPanel(new GridLayout(4, 2, 5, 5));
        p2.setBorder(BorderFactory.createTitledBorder("Xona Qo'shish / Narx"));
        JButton addB = btn("Saqlash", new Color(30, 58, 138));
        addB.addActionListener(e -> addRoom());
        p2.add(new JLabel("Xona №:")); p2.add(numF);
        p2.add(new JLabel("Xona turi:")); p2.add(typeBox);
        p2.add(new JLabel("Kunlik narx:")); p2.add(priceF);
        p2.add(new JLabel()); p2.add(addB);

        right.add(p1); right.add(p2);
        add(right, BorderLayout.EAST);
        refresh();
    }

    private JButton btn(String t, Color c) {
        JButton b = new JButton(t);
        b.setBackground(c); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        return b;
    }

    private void calcCost() {
        try {
            Room r = findRoom((Integer) roomBox.getSelectedItem());
            int d = Integer.parseInt(daysF.getText().trim());
            if (r != null && d > 0) costLbl.setText("Jami: " + df.format(r.getPricePerNight() * d) + " so'm");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Kunlarni to'g'ri kiriting!"); }
    }

    private void bookRoom() {
        try {
            Integer num = (Integer) roomBox.getSelectedItem();
            String n = nameF.getText().trim(), p = phoneF.getText().trim();
            int d = Integer.parseInt(daysF.getText().trim());
            if (num == null || n.isEmpty() || p.isEmpty() || d <= 0) throw new Exception();
            Reservation res = new Reservation(findRoom(num), new Customer(n, p), d);
            reservations.add(res);
            nameF.setText(""); phoneF.setText(""); daysF.setText("1"); costLbl.setText("Jami: 0 so'm");
            refresh();
            JOptionPane.showMessageDialog(this, "Band qilindi! Jami: " + df.format(res.calculateTotalCost()) + " so'm");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Ma'lumotlarni to'g'ri kiriting!"); }
    }

    private void releaseRoom() {
        int r = table.getSelectedRow();
        if (r == -1) { JOptionPane.showMessageDialog(this, "Jadvaldan band xonani tanlang!"); return; }
        int num = (int) model.getValueAt(r, 0);
        reservations.removeIf(res -> { if (res.getRoom().getRoomNumber() == num) { res.cancel(); return true; } return false; });
        refresh();
    }

    private void addRoom() {
        try {
            int num = Integer.parseInt(numF.getText().trim());
            double pr = Double.parseDouble(priceF.getText().trim());
            if (num <= 0 || pr <= 0) throw new Exception();
            Room ex = findRoom(num);
            if (ex != null) ex.setPricePerNight(pr);
            else rooms.add(new Room(num, (String) typeBox.getSelectedItem(), pr));
            numF.setText(""); priceF.setText(""); refresh();
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Raqam va narxni to'g'ri kiriting!"); }
    }

    private void refresh() {
        model.setRowCount(0); roomBox.removeAllItems();
        int free = 0, busy = 0;
        for (Room r : rooms) {
            if (r.isBooked()) {
                busy++;
                Reservation res = reservations.stream().filter(x -> x.getRoom().getRoomNumber() == r.getRoomNumber()).findFirst().orElse(null);
                model.addRow(new Object[]{r.getRoomNumber(), r.getRoomType(), df.format(r.getPricePerNight()) + " so'm",
                        "BAND", res != null ? res.getCustomer() : "-", res != null ? res.getNights() + " kun" : "-",
                        res != null ? df.format(res.calculateTotalCost()) + " so'm" : "-"});
            } else {
                free++; roomBox.addItem(r.getRoomNumber());
                model.addRow(new Object[]{r.getRoomNumber(), r.getRoomType(), df.format(r.getPricePerNight()) + " so'm", "BO'SH", "—", "—", "—"});
            }
        }
        statsLbl.setText("Jami: " + rooms.size() + " | Bo'sh: " + free + " | Band: " + busy);
    }

    private Room findRoom(int num) {
        return rooms.stream().filter(r -> r.getRoomNumber() == num).findFirst().orElse(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
