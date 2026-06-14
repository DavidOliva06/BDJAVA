package eatngo.vista;

import eatngo.dao.V1mClienteDAO;
import eatngo.modelo.V1mCliente;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentanaCliente extends JFrame {

    private final V1mClienteDAO dao = new V1mClienteDAO();
    private JTextField txtCod,txtDoc,txtNom,txtApe,txtTel,txtDir,txtEstReg;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaCliente() {
        setTitle("CLIENTE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700,560); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Cliente"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Documento:"),g); txtDoc=new JTextField(20); g.gridx=1; pForm.add(txtDoc,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Nombre:"),g); txtNom=new JTextField(30); g.gridx=1; pForm.add(txtNom,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Apellido:"),g); txtApe=new JTextField(30); g.gridx=1; pForm.add(txtApe,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Telefono:"),g); txtTel=new JTextField(20); g.gridx=1; pForm.add(txtTel,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Direccion:"),g); txtDir=new JTextField(35); g.gridx=1; pForm.add(txtDir,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","Documento","Nombre","Apellido","Tel","Dir","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Cliente")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarTabla(){modelo.setRowCount(0);for(V1mCliente o:dao.listar())modelo.addRow(new Object[]{o.getCliCod(),o.getCliDoc(),o.getCliNom(),o.getCliApe(),o.getCliTel(),o.getCliDir(),o.getEstReg()});}
    private void cargarEnForm(int f){txtCod.setText(sv(modelo.getValueAt(f,0)));txtDoc.setText(sv(modelo.getValueAt(f,1)));txtNom.setText(sv(modelo.getValueAt(f,2)));txtApe.setText(sv(modelo.getValueAt(f,3)));txtTel.setText(sv(modelo.getValueAt(f,4)));txtDir.setText(sv(modelo.getValueAt(f,5)));txtEstReg.setText(sv(modelo.getValueAt(f,6)));codSel=(int)modelo.getValueAt(f,0);}
    private void limpiar(){txtCod.setText("");txtDoc.setText("");txtNom.setText("");txtApe.setText("");txtTel.setText("");txtDir.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private void adicionar(){if(txtNom.getText().trim().isEmpty()){aviso("El nombre es obligatorio.");return;}V1mCliente o=new V1mCliente();o.setCliDoc(txtDoc.getText().trim());o.setCliNom(txtNom.getText().trim());o.setCliApe(txtApe.getText().trim());o.setCliTel(txtTel.getText().trim());o.setCliDir(txtDir.getText().trim());if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}
    private void modificar(){if(codSel<0){aviso("Seleccione un registro.");return;}V1mCliente o=new V1mCliente();o.setCliCod(codSel);o.setCliDoc(txtDoc.getText().trim());o.setCliNom(txtNom.getText().trim());o.setCliApe(txtApe.getText().trim());o.setCliTel(txtTel.getText().trim());o.setCliDir(txtDir.getText().trim());o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
