package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class VentanaRepostaje extends JFrame {

    private final V1tRepostajeDAO dao = new V1tRepostajeDAO();
    private JTextField txtCod,txtFec,txtKm,txtCan,txtCos,txtBol,txtEstReg;
    private JComboBox<V1mScooter> cmbSco;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaRepostaje() {
        setTitle("REPOSTAJE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,560); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Repostaje"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Scooter:"),g); cmbSco=new JComboBox<>(); cmbSco.setPreferredSize(new Dimension(260,25)); g.gridx=1; pForm.add(cmbSco,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fecha (vacío=ahora):"),g); txtFec=new JTextField(22); g.gridx=1; pForm.add(txtFec,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Km Odómetro:"),g); txtKm=new JTextField(12); g.gridx=1; pForm.add(txtKm,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cantidad (litros, opcional):"),g); txtCan=new JTextField(12); g.gridx=1; pForm.add(txtCan,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Costo:"),g); txtCos=new JTextField(12); g.gridx=1; pForm.add(txtCos,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("N° Boleta (opcional):"),g); txtBol=new JTextField(20); g.gridx=1; pForm.add(txtBol,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","ScoCod","Fecha","Km","Litros","Costo","Boleta","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Repostaje")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbSco.removeAllItems();for(V1mScooter s:new V1mScooterDAO().listar())cmbSco.addItem(s);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tRepostaje o:dao.listar())modelo.addRow(new Object[]{o.getRepGasCod(),o.getScoCod(),o.getRepGasFec(),o.getRepGasKm(),o.getRepGasCan(),o.getRepGasCos(),o.getRepGasBol(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int sco=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbSco.getItemCount();i++){if(cmbSco.getItemAt(i).getScoCod()==sco){cmbSco.setSelectedIndex(i);break;}}
        txtFec.setText(sv(modelo.getValueAt(f,2))); txtKm.setText(sv(modelo.getValueAt(f,3))); txtCan.setText(sv(modelo.getValueAt(f,4))); txtCos.setText(sv(modelo.getValueAt(f,5))); txtBol.setText(sv(modelo.getValueAt(f,6))); txtEstReg.setText(sv(modelo.getValueAt(f,7)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbSco.getItemCount()>0)cmbSco.setSelectedIndex(0);txtFec.setText("");txtKm.setText("");txtCan.setText("");txtCos.setText("");txtBol.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Timestamp parseTs(String s){if(s==null||s.trim().isEmpty())return new Timestamp(System.currentTimeMillis());try{return Timestamp.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss");return null;}}
    private BigDecimal bdOpt(String s){if(s==null||s.trim().isEmpty())return null;try{return new BigDecimal(s.trim());}catch(Exception e){return null;}}
    private void adicionar(){
        if(cmbSco.getSelectedItem()==null||txtKm.getText().trim().isEmpty()||txtCos.getText().trim().isEmpty()){aviso("Scooter, Km y Costo son obligatorios.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tRepostaje o=new V1tRepostaje();o.setScoCod(((V1mScooter)cmbSco.getSelectedItem()).getScoCod());o.setRepGasFec(fec);o.setRepGasKm(new BigDecimal(txtKm.getText().trim()));o.setRepGasCan(bdOpt(txtCan.getText()));o.setRepGasCos(new BigDecimal(txtCos.getText().trim()));o.setRepGasBol(txtBol.getText().trim().isEmpty()?null:txtBol.getText().trim());if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tRepostaje o=new V1tRepostaje();o.setRepGasCod(codSel);o.setScoCod(((V1mScooter)cmbSco.getSelectedItem()).getScoCod());o.setRepGasFec(fec);o.setRepGasKm(new BigDecimal(txtKm.getText().trim()));o.setRepGasCan(bdOpt(txtCan.getText()));o.setRepGasCos(new BigDecimal(txtCos.getText().trim()));o.setRepGasBol(txtBol.getText().trim().isEmpty()?null:txtBol.getText().trim());o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
