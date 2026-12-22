package sto.ui;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import sto.database.Database;
import sto.repo.TableRepository;
import sto.security.AuthService;
import sto.model.UserSession;
import sto.service.CartService;
public class TableView {
    private final MainFrame frame;
    public TableView(MainFrame frame){
        this.frame=frame;
    }
    public JPanel table(String name,String[] cols,boolean edit,String where,boolean services)throws Exception{
        boolean cars = name.equals("Cars");
        String sql = cars
                ? "SELECT Cars.*, (SELECT Clients.full_name FROM Clients "
                  + "WHERE Clients.id = Cars.client_id) AS \"ФИО владельца\" FROM Cars" + where
                : "SELECT id," + String.join(",", cols) + " FROM " + name + where;
        JTable t=new JTable(frame.repo.model(sql));
        if (cars) {
            t.moveColumn(t.getColumnCount() - 1, 2);
        }
        TableRowSorter<TableModel> sorter=new TableRowSorter<>(t.getModel());
        t.setRowSorter(sorter);
        JPanel p=new JPanel(new BorderLayout());
        JPanel bar=new JPanel();
        JTextField search=new JTextField(18);
        bar.add(new JLabel("Поиск:"));
        bar.add(search);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            void update(){
                sorter.setRowFilter(RowFilter.regexFilter("(?iu)"+java.util.regex.Pattern.quote(search.getText())));
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e){
                update();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e){
                update();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e){
                update();
            }
        }
        );
        UiSupport.Task refresh=()->{
            t.setModel(frame.repo.model(sql));
            sorter.setModel(t.getModel());
            if (cars) {
                t.moveColumn(t.getColumnCount() - 1, 2);
            }
        }
        ;
        if (edit) {
            bar.add(frame.ui.button("Добавить", () -> {
                edit(name, cols, null, t);
                refresh.run();
            }));

            bar.add(frame.ui.button("Изменить", () -> {
                edit(name, cols, frame.ui.selected(t), t);
                refresh.run();
            }));

            if (Set.of("Clients", "Cars").contains(name)) {
                bar.add(frame.ui.button("Удалить", () -> {
                    int id = frame.ui.selected(t);

                    int answer = JOptionPane.showConfirmDialog(
                            frame,
                            "Удалить выбранную запись?",
                            "Подтверждение удаления",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (answer == JOptionPane.YES_OPTION) {
                        frame.repo.delete(name, id);
                        refresh.run();
                    }
                }));
            }
        }
        if(services){
            bar.add(frame.ui.button("В корзину",()->{
                int id=frame.ui.selected(t);String q=JOptionPane.showInputDialog(frame,"Количество","1");if(q!=null)frame.cart.items.merge(id,CartService.quantity(q),Integer::sum);
            }
            ));
            bar.add(frame.ui.button("Корзина / заказ",()->frame.cartView.checkout()));
        }
        bar.add(frame.ui.button("Обновить",refresh));
        p.add(bar,BorderLayout.NORTH);
        p.add(new JScrollPane(t));
        return p;
    }
    void edit(String name,String[] cols,Integer id,JTable t)throws Exception{
        JPanel f=new JPanel(new GridLayout(0,2,6,6));
        JComponent[] fields = new JComponent[cols.length];

        Map<String, String[]> carModels = new LinkedHashMap<>();
        carModels.put("Toyota", new String[]{"Camry", "Corolla", "RAV4"});
        carModels.put("Kia", new String[]{"Rio", "Ceed", "Sportage"});
        carModels.put("BMW", new String[]{"X3", "X5", "X6"});
        carModels.put("Hyundai", new String[]{"Solaris", "Creta", "Tucson"});
        carModels.put("Lada", new String[]{"Granta", "Vesta", "Niva"});
        carModels.put("Volkswagen", new String[]{"Polo", "Golf", "Tiguan"});
        carModels.put("Mercedes-Benz", new String[]{"C-Class", "E-Class", "S-Class"});
        carModels.put("Audi", new String[]{"A4", "A6", "Q5"});

        JComboBox<String> brandBox =
                new JComboBox<>(carModels.keySet().toArray(new String[0]));
        JComboBox<String> modelBox = new JComboBox<>();

        brandBox.setEditable(true);
        modelBox.setEditable(true);

        Runnable updateModels = () -> {
            String brand = String.valueOf(brandBox.getSelectedItem());
            String[] models = carModels.getOrDefault(brand, new String[0]);
            modelBox.setModel(new DefaultComboBoxModel<>(models));
        };

        brandBox.addActionListener(e -> updateModels.run());
        updateModels.run();
        for(int i=0;i<cols.length;i++){
            f.add(new JLabel(cols[i]));
            Object v = id == null ? null : t.getModel().getValueAt(
                    t.convertRowIndexToModel(t.getSelectedRow()), i + 1);
            if (name.equals("Cars") && cols[i].equals("brand")) {
                if (v != null) {
                    brandBox.setSelectedItem(v.toString());
                }
                updateModels.run();
                fields[i] = brandBox;
            } else if (name.equals("Cars") && cols[i].equals("model")) {
                if (v != null) {
                    modelBox.setSelectedItem(v.toString());
                }
                fields[i] = modelBox;
            } else {
                fields[i] = new JTextField(v == null ? "" : v.toString(), 22);
            }
            f.add(fields[i]);
        }
        if(JOptionPane.showConfirmDialog(frame,f,"Запись: "+name,JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        Object[] a=new Object[cols.length+(id==null?0:1)];
        for(int i=0;i<cols.length;i++){
            String v;
            if (fields[i] instanceof JComboBox<?> combo) {
                Object value = combo.getEditor().getItem();
                v = value == null ? "" : value.toString().trim();
            } else {
                v = ((JTextField) fields[i]).getText().trim();
            }
            if(v.isEmpty()&&!Set.of("email","description").contains(cols[i]))throw new IllegalArgumentException("Заполните "+cols[i]);
            if(Set.of("price","base_salary").contains(cols[i])){
                double d=Double.parseDouble(v);
                if(!Double.isFinite(d)||d<0)throw new IllegalArgumentException("Некорректная цена");
                a[i]=d;
            }
            else if(Set.of("client_id","position_id","year").contains(cols[i]))a[i]=Integer.parseInt(v);
            else a[i]=v;
        }
        frame.repo.save(name,cols,id,a);
    }
}
