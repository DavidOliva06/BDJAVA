package eatngo.vista;

import eatngo.dao.V1mAlmacenDAO;
import eatngo.dao.V1mFranquiciaDAO;
import eatngo.modelo.V1mAlmacen;
import eatngo.modelo.V1mFranquicia;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaAlmacen extends JFrame {

    private final V1mAlmacenDAO dao = new V1mAlmacenDAO();
    private JTextField txtCod, txtNom, txtEstReg;
    private JComboBox<V1mFranquicia> cmbFra;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaAlmacen() {
        setTitle("ALMACEN"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(620,500); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));

        JPanel pForm=new JPanel(new GridBagLayout()); 
        pForm.setBorder(new TitledBorder("Registro de Almacen"));

        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(4,10,4,10);
        g.anchor=GridBagConstraints.WEST;
        g.gridx=0;g.gridy=0; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=1; pForm.add(new JLabel("Franquicia:"),g); cmbFra=new JComboBox<>(); cmbFra.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbFra,g);
        g.gridx=0;g.gridy=2; pForm.add(new JLabel("Nombre Almacen:"),g); txtNom=new JTextField(28); g.gridx=1; pForm.add(txtNom,g);
        g.gridx=0;g.gridy=3; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","FraCod","Nombre Almacen","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Almacen")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbFra.removeAllItems();for(V1mFranquicia f:new V1mFranquiciaDAO().listar())cmbFra.addItem(f);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1mAlmacen o:dao.listar())modelo.addRow(new Object[]{o.getAlmCod(),o.getFraCod(),o.getAlmNom(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(String.valueOf(modelo.getValueAt(f,0)));
        int fraCod=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbFra.getItemCount();i++){if(cmbFra.getItemAt(i).getFraCod()==fraCod){cmbFra.setSelectedIndex(i);break;}}
        txtNom.setText(String.valueOf(modelo.getValueAt(f,2))); txtEstReg.setText(String.valueOf(modelo.getValueAt(f,3))); codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbFra.getItemCount()>0)cmbFra.setSelectedIndex(0);txtNom.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private void adicionar(){
        if(cmbFra.getSelectedItem()==null||txtNom.getText().trim().isEmpty()){aviso("Franquicia y Nombre son obligatorios.");return;}
        V1mAlmacen o=new V1mAlmacen(); o.setFraCod(((V1mFranquicia)cmbFra.getSelectedItem()).getFraCod()); o.setAlmNom(txtNom.getText().trim());
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        V1mAlmacen o=new V1mAlmacen(); o.setAlmCod(codSel); o.setFraCod(((V1mFranquicia)cmbFra.getSelectedItem()).getFraCod()); o.setAlmNom(txtNom.getText().trim()); o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
