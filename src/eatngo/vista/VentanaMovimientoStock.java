package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class VentanaMovimientoStock extends JFrame {

    private final V1tMovimientoStockDAO dao = new V1tMovimientoStockDAO();
    private JTextField txtCod, txtFec, txtCan, txtObs, txtEstReg;
    private JComboBox<V1mAlmacen> cmbAlm;
    private JComboBox<V1mIngrediente> cmbIng;
    private JComboBox<GzzTipoMovimientoStock> cmbTipMov;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaMovimientoStock() {
        setTitle("MOVIMIENTO STOCK"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720,560); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Movimiento Stock"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Almacen:"),g); cmbAlm=new JComboBox<>(); cmbAlm.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbAlm,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Ingrediente:"),g); cmbIng=new JComboBox<>(); cmbIng.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbIng,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Tipo Movimiento:"),g); cmbTipMov=new JComboBox<>(); cmbTipMov.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbTipMov,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fecha (vacío=ahora):"),g); txtFec=new JTextField(22); txtFec.setToolTipText("yyyy-MM-dd HH:mm:ss"); g.gridx=1; pForm.add(txtFec,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cantidad:"),g); txtCan=new JTextField(12); g.gridx=1; pForm.add(txtCan,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Observacion:"),g); txtObs=new JTextField(28); g.gridx=1; pForm.add(txtObs,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","AlmCod","IngCod","TipMov","Fecha","Cantidad","Obs","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_MovimientoStock")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbAlm.removeAllItems();for(V1mAlmacen a:new V1mAlmacenDAO().listar())cmbAlm.addItem(a);cmbIng.removeAllItems();for(V1mIngrediente i:new V1mIngredienteDAO().listar())cmbIng.addItem(i);cmbTipMov.removeAllItems();for(GzzTipoMovimientoStock t:new GzzTipoMovimientoStockDAO().listar())cmbTipMov.addItem(t);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tMovimientoStock o:dao.listar())modelo.addRow(new Object[]{o.getMovStoCod(),o.getAlmCod(),o.getIngCod(),o.getTipMovCod(),o.getMovStoFec(),o.getMovStoCan(),o.getMovStoObs(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int alm=(int)modelo.getValueAt(f,1),ing=(int)modelo.getValueAt(f,2),tip=(int)modelo.getValueAt(f,3);
        for(int i=0;i<cmbAlm.getItemCount();i++){if(cmbAlm.getItemAt(i).getAlmCod()==alm){cmbAlm.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbIng.getItemCount();i++){if(cmbIng.getItemAt(i).getIngCod()==ing){cmbIng.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbTipMov.getItemCount();i++){if(cmbTipMov.getItemAt(i).getTipMovCod()==tip){cmbTipMov.setSelectedIndex(i);break;}}
        txtFec.setText(sv(modelo.getValueAt(f,4))); txtCan.setText(sv(modelo.getValueAt(f,5))); txtObs.setText(sv(modelo.getValueAt(f,6))); txtEstReg.setText(sv(modelo.getValueAt(f,7)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbAlm.getItemCount()>0)cmbAlm.setSelectedIndex(0);if(cmbIng.getItemCount()>0)cmbIng.setSelectedIndex(0);if(cmbTipMov.getItemCount()>0)cmbTipMov.setSelectedIndex(0);txtFec.setText("");txtCan.setText("");txtObs.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Timestamp parseTs(String s){if(s==null||s.trim().isEmpty())return new Timestamp(System.currentTimeMillis());try{return Timestamp.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss");return null;}}
    private void adicionar(){
        if(cmbAlm.getSelectedItem()==null||cmbIng.getSelectedItem()==null||cmbTipMov.getSelectedItem()==null){aviso("Almacen, Ingrediente y Tipo son obligatorios.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tMovimientoStock o=new V1tMovimientoStock();o.setAlmCod(((V1mAlmacen)cmbAlm.getSelectedItem()).getAlmCod());o.setIngCod(((V1mIngrediente)cmbIng.getSelectedItem()).getIngCod());o.setTipMovCod(((GzzTipoMovimientoStock)cmbTipMov.getSelectedItem()).getTipMovCod());o.setMovStoFec(fec);o.setMovStoCan(new BigDecimal(txtCan.getText().trim()));o.setMovStoObs(txtObs.getText().trim());if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}catch(Exception ex){aviso("Cantidad inválida.");}
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tMovimientoStock o=new V1tMovimientoStock();o.setMovStoCod(codSel);o.setAlmCod(((V1mAlmacen)cmbAlm.getSelectedItem()).getAlmCod());o.setIngCod(((V1mIngrediente)cmbIng.getSelectedItem()).getIngCod());o.setTipMovCod(((GzzTipoMovimientoStock)cmbTipMov.getSelectedItem()).getTipMovCod());o.setMovStoFec(fec);o.setMovStoCan(new BigDecimal(txtCan.getText().trim()));o.setMovStoObs(txtObs.getText().trim());o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Cantidad inválida.");}
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
