package eatngo.vista;

import eatngo.dao.V1mFranquiciaDAO;
import eatngo.modelo.V1mFranquicia;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaFranquicia extends JFrame {

    private final V1mFranquiciaDAO dao = new V1mFranquiciaDAO();
    private JTextField txtCod,txtNom,txtDir,txtCiu,txtReg,txtTel,txtEstReg;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaFranquicia() {
        setTitle("FRANQUICIA"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700,560); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Franquicia"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Nombre:"),g); txtNom=new JTextField(35); g.gridx=1; pForm.add(txtNom,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Direccion:"),g); txtDir=new JTextField(35); g.gridx=1; pForm.add(txtDir,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Ciudad:"),g); txtCiu=new JTextField(25); g.gridx=1; pForm.add(txtCiu,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Region:"),g); txtReg=new JTextField(25); g.gridx=1; pForm.add(txtReg,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Telefono:"),g); txtTel=new JTextField(15); g.gridx=1; pForm.add(txtTel,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","Nombre","Dir","Ciudad","Region","Tel","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Franquicia")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarTabla(){modelo.setRowCount(0);for(V1mFranquicia o:dao.listar())modelo.addRow(new Object[]{o.getFraCod(),o.getFraNom(),o.getFraDir(),o.getFraCiu(),o.getFraReg(),o.getFraTel(),o.getEstReg()});}
    private void cargarEnForm(int f){txtCod.setText(String.valueOf(modelo.getValueAt(f,0)));txtNom.setText(sv(modelo.getValueAt(f,1)));txtDir.setText(sv(modelo.getValueAt(f,2)));txtCiu.setText(sv(modelo.getValueAt(f,3)));txtReg.setText(sv(modelo.getValueAt(f,4)));txtTel.setText(sv(modelo.getValueAt(f,5)));txtEstReg.setText(sv(modelo.getValueAt(f,6)));codSel=(int)modelo.getValueAt(f,0);}
    private void limpiar(){txtCod.setText("");txtNom.setText("");txtDir.setText("");txtCiu.setText("");txtReg.setText("");txtTel.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}

    private void adicionar(){
        if(txtNom.getText().trim().isEmpty()||txtDir.getText().trim().isEmpty()||txtCiu.getText().trim().isEmpty()){aviso("Nombre, Direccion y Ciudad son obligatorios.");return;}
        V1mFranquicia o=new V1mFranquicia(); o.setFraNom(txtNom.getText().trim()); o.setFraDir(txtDir.getText().trim()); o.setFraCiu(txtCiu.getText().trim()); o.setFraReg(txtReg.getText().trim()); o.setFraTel(txtTel.getText().trim());
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        V1mFranquicia o=new V1mFranquicia(); o.setFraCod(codSel); o.setFraNom(txtNom.getText().trim()); o.setFraDir(txtDir.getText().trim()); o.setFraCiu(txtCiu.getText().trim()); o.setFraReg(txtReg.getText().trim()); o.setFraTel(txtTel.getText().trim()); o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
