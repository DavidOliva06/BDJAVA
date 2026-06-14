package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;

public class VentanaTurnoRepartidor extends JFrame {

    private final V1tTurnoRepartidorDAO dao = new V1tTurnoRepartidorDAO();
    private JTextField txtCod,txtFec,txtKmIni,txtKmFin,txtEstReg;
    private JComboBox<V1mRepartidor> cmbRep;
    private JComboBox<V1mScooter> cmbSco;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaTurnoRepartidor() {
        setTitle("TURNO REPARTIDOR"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700,540); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Turno Repartidor"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Repartidor:"),g); cmbRep=new JComboBox<>(); cmbRep.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbRep,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Scooter:"),g); cmbSco=new JComboBox<>(); cmbSco.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbSco,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fecha (yyyy-MM-dd):"),g); txtFec=new JTextField(15); g.gridx=1; pForm.add(txtFec,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("KmInicio:"),g); txtKmIni=new JTextField(12); g.gridx=1; pForm.add(txtKmIni,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("KmFin (opcional):"),g); txtKmFin=new JTextField(12); g.gridx=1; pForm.add(txtKmFin,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","RepCod","ScoCod","Fecha","KmIni","KmFin","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_TurnoRepartidor")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbRep.removeAllItems();for(V1mRepartidor r:new V1mRepartidorDAO().listar())cmbRep.addItem(r);cmbSco.removeAllItems();for(V1mScooter s:new V1mScooterDAO().listar())cmbSco.addItem(s);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tTurnoRepartidor o:dao.listar())modelo.addRow(new Object[]{o.getTurRepCod(),o.getRepCod(),o.getScoCod(),o.getTurRepFec(),o.getTurRepKmIni(),o.getTurRepKmFin(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int rep=(int)modelo.getValueAt(f,1),sco=(int)modelo.getValueAt(f,2);
        for(int i=0;i<cmbRep.getItemCount();i++){if(cmbRep.getItemAt(i).getRepCod()==rep){cmbRep.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbSco.getItemCount();i++){if(cmbSco.getItemAt(i).getScoCod()==sco){cmbSco.setSelectedIndex(i);break;}}
        txtFec.setText(sv(modelo.getValueAt(f,3))); txtKmIni.setText(sv(modelo.getValueAt(f,4))); txtKmFin.setText(sv(modelo.getValueAt(f,5))); txtEstReg.setText(sv(modelo.getValueAt(f,6)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbRep.getItemCount()>0)cmbRep.setSelectedIndex(0);if(cmbSco.getItemCount()>0)cmbSco.setSelectedIndex(0);txtFec.setText("");txtKmIni.setText("");txtKmFin.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Date parseDate(String s){if(s==null||s.trim().isEmpty())return new Date(System.currentTimeMillis());try{return Date.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd");return null;}}
    private void adicionar(){
        if(cmbRep.getSelectedItem()==null||cmbSco.getSelectedItem()==null){aviso("Repartidor y Scooter son obligatorios.");return;}
        Date fec=parseDate(txtFec.getText()); if(fec==null)return;
        try{V1tTurnoRepartidor o=new V1tTurnoRepartidor();o.setRepCod(((V1mRepartidor)cmbRep.getSelectedItem()).getRepCod());o.setScoCod(((V1mScooter)cmbSco.getSelectedItem()).getScoCod());o.setTurRepFec(fec);o.setTurRepKmIni(new BigDecimal(txtKmIni.getText().trim().isEmpty()?"0":txtKmIni.getText().trim()));if(!txtKmFin.getText().trim().isEmpty())o.setTurRepKmFin(new BigDecimal(txtKmFin.getText().trim()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}catch(Exception ex){aviso("Km inválido.");}
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        Date fec=parseDate(txtFec.getText()); if(fec==null)return;
        try{V1tTurnoRepartidor o=new V1tTurnoRepartidor();o.setTurRepCod(codSel);o.setRepCod(((V1mRepartidor)cmbRep.getSelectedItem()).getRepCod());o.setScoCod(((V1mScooter)cmbSco.getSelectedItem()).getScoCod());o.setTurRepFec(fec);o.setTurRepKmIni(new BigDecimal(txtKmIni.getText().trim()));if(!txtKmFin.getText().trim().isEmpty())o.setTurRepKmFin(new BigDecimal(txtKmFin.getText().trim()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Km inválido.");}
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
