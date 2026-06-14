package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class VentanaReparto extends JFrame {

    private final V1tRepartoDAO dao = new V1tRepartoDAO();
    private JTextField txtCod,txtFecSal,txtFecLle,txtKmIni,txtKmFin,txtEstReg;
    private JComboBox<V1tPedidoCab> cmbPed;
    private JComboBox<V1tTurnoRepartidor> cmbTur;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaReparto() {
        setTitle("REPARTO"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720,560); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Reparto"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Pedido Cab.:"),g); cmbPed=new JComboBox<>(); cmbPed.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbPed,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Turno Repartidor:"),g); cmbTur=new JComboBox<>(); cmbTur.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbTur,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fec. Salida (opc.):"),g); txtFecSal=new JTextField(22); txtFecSal.setToolTipText("yyyy-MM-dd HH:mm:ss"); g.gridx=1; pForm.add(txtFecSal,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fec. Entrega (opc.):"),g); txtFecLle=new JTextField(22); txtFecLle.setToolTipText("yyyy-MM-dd HH:mm:ss"); g.gridx=1; pForm.add(txtFecLle,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("KmInicio (opc.):"),g); txtKmIni=new JTextField(12); g.gridx=1; pForm.add(txtKmIni,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("KmFin (opc.):"),g); txtKmFin=new JTextField(12); g.gridx=1; pForm.add(txtKmFin,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","PedCod","TurRepCod","FecSalida","FecEntrega","KmIni","KmFin","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_Reparto")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbPed.removeAllItems();for(V1tPedidoCab p:new V1tPedidoCabDAO().listar())cmbPed.addItem(p);cmbTur.removeAllItems();for(V1tTurnoRepartidor t:new V1tTurnoRepartidorDAO().listar())cmbTur.addItem(t);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tReparto o:dao.listar())modelo.addRow(new Object[]{o.getRepPedCod(),o.getPedCod(),o.getTurRepCod(),o.getRepPedFecSal(),o.getRepPedFecEnt(),o.getRepPedKmIni(),o.getRepPedKmFin(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int ped=(int)modelo.getValueAt(f,1),tur=(int)modelo.getValueAt(f,2);
        for(int i=0;i<cmbPed.getItemCount();i++){if(cmbPed.getItemAt(i).getPedCod()==ped){cmbPed.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbTur.getItemCount();i++){if(cmbTur.getItemAt(i).getTurRepCod()==tur){cmbTur.setSelectedIndex(i);break;}}
        txtFecSal.setText(sv(modelo.getValueAt(f,3)));txtFecLle.setText(sv(modelo.getValueAt(f,4)));txtKmIni.setText(sv(modelo.getValueAt(f,5)));txtKmFin.setText(sv(modelo.getValueAt(f,6)));txtEstReg.setText(sv(modelo.getValueAt(f,7)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbPed.getItemCount()>0)cmbPed.setSelectedIndex(0);if(cmbTur.getItemCount()>0)cmbTur.setSelectedIndex(0);txtFecSal.setText("");txtFecLle.setText("");txtKmIni.setText("");txtKmFin.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Timestamp parseTs(String s){if(s==null||s.trim().isEmpty())return null;try{return Timestamp.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss");return null;}}
    private BigDecimal bdOpt(String s){if(s==null||s.trim().isEmpty())return null;try{return new BigDecimal(s.trim());}catch(Exception e){return null;}}
    private void adicionar(){
        if(cmbPed.getSelectedItem()==null||cmbTur.getSelectedItem()==null){aviso("Pedido y Turno son obligatorios.");return;}
        V1tReparto o=new V1tReparto();o.setPedCod(((V1tPedidoCab)cmbPed.getSelectedItem()).getPedCod());o.setTurRepCod(((V1tTurnoRepartidor)cmbTur.getSelectedItem()).getTurRepCod());
        o.setRepPedFecSal(parseTs(txtFecSal.getText()));o.setRepPedFecEnt(parseTs(txtFecLle.getText()));o.setRepPedKmIni(bdOpt(txtKmIni.getText()));o.setRepPedKmFin(bdOpt(txtKmFin.getText()));
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        V1tReparto o=new V1tReparto();o.setRepPedCod(codSel);o.setPedCod(((V1tPedidoCab)cmbPed.getSelectedItem()).getPedCod());o.setTurRepCod(((V1tTurnoRepartidor)cmbTur.getSelectedItem()).getTurRepCod());
        o.setRepPedFecSal(parseTs(txtFecSal.getText()));o.setRepPedFecEnt(parseTs(txtFecLle.getText()));o.setRepPedKmIni(bdOpt(txtKmIni.getText()));o.setRepPedKmFin(bdOpt(txtKmFin.getText()));o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
