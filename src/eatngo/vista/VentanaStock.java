package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaStock extends JFrame {

    private final V1tStockDAO dao = new V1tStockDAO();
    private JComboBox<V1mAlmacen> cmbAlm;
    private JComboBox<V1mIngrediente> cmbIng;
    private JTextField txtAct,txtMin,txtSeg,txtMax,txtEstReg;
    private JTable tabla; private DefaultTableModel modelo;
    private int selAlm=-1, selIng=-1;

    public VentanaStock() {
        setTitle("STOCK"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700,540); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Stock"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Almacen:"),g); cmbAlm=new JComboBox<>(); cmbAlm.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbAlm,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Ingrediente:"),g); cmbIng=new JComboBox<>(); cmbIng.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbIng,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Stock Actual:"),g); txtAct=new JTextField(12); g.gridx=1; pForm.add(txtAct,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Stock Mínimo:"),g); txtMin=new JTextField(12); g.gridx=1; pForm.add(txtMin,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Stock Seguridad:"),g); txtSeg=new JTextField(12); g.gridx=1; pForm.add(txtSeg,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Stock Máximo:"),g); txtMax=new JTextField(12); g.gridx=1; pForm.add(txtMax,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"AlmCod","IngCod","Actual","Mínimo","Seguridad","Máximo","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Stock")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbAlm.removeAllItems();for(V1mAlmacen a:new V1mAlmacenDAO().listar())cmbAlm.addItem(a);cmbIng.removeAllItems();for(V1mIngrediente i:new V1mIngredienteDAO().listar())cmbIng.addItem(i);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tStock o:dao.listar())modelo.addRow(new Object[]{o.getAlmCod(),o.getIngCod(),o.getStoAct(),o.getStoMin(),o.getStoSeg(),o.getStoMax(),o.getEstReg()});}
    private void cargarEnForm(int f){
        int alm=(int)modelo.getValueAt(f,0),ing=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbAlm.getItemCount();i++){if(cmbAlm.getItemAt(i).getAlmCod()==alm){cmbAlm.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbIng.getItemCount();i++){if(cmbIng.getItemAt(i).getIngCod()==ing){cmbIng.setSelectedIndex(i);break;}}
        txtAct.setText(sv(modelo.getValueAt(f,2))); txtMin.setText(sv(modelo.getValueAt(f,3))); txtSeg.setText(sv(modelo.getValueAt(f,4))); txtMax.setText(sv(modelo.getValueAt(f,5))); txtEstReg.setText(sv(modelo.getValueAt(f,6)));
        selAlm=alm; selIng=ing;
    }
    private void limpiar(){if(cmbAlm.getItemCount()>0)cmbAlm.setSelectedIndex(0);if(cmbIng.getItemCount()>0)cmbIng.setSelectedIndex(0);txtAct.setText("0");txtMin.setText("0");txtSeg.setText("0");txtMax.setText("0");txtEstReg.setText("");selAlm=-1;selIng=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private BigDecimal bd(String s){try{return new BigDecimal(s.trim().isEmpty()?"0":s.trim());}catch(Exception e){return BigDecimal.ZERO;}}
    private void adicionar(){if(cmbAlm.getSelectedItem()==null||cmbIng.getSelectedItem()==null){aviso("Almacen e Ingrediente son obligatorios.");return;}V1tStock o=new V1tStock();o.setAlmCod(((V1mAlmacen)cmbAlm.getSelectedItem()).getAlmCod());o.setIngCod(((V1mIngrediente)cmbIng.getSelectedItem()).getIngCod());o.setStoAct(bd(txtAct.getText()));o.setStoMin(bd(txtMin.getText()));o.setStoSeg(bd(txtSeg.getText()));o.setStoMax(bd(txtMax.getText()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar (¿ya existe esa combinación?).");}
    private void modificar(){if(selAlm<0||selIng<0){aviso("Seleccione un registro.");return;}V1tStock o=new V1tStock();o.setAlmCod(selAlm);o.setIngCod(selIng);o.setStoAct(bd(txtAct.getText()));o.setStoMin(bd(txtMin.getText()));o.setStoSeg(bd(txtSeg.getText()));o.setStoMax(bd(txtMax.getText()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}
    private void eliminar(){if(selAlm<0||selIng<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(selAlm,selIng)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(selAlm<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(selAlm,selIng)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(selAlm<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(selAlm,selIng)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
