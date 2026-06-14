package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class VentanaPedidoCab extends JFrame {

    private final V1tPedidoCabDAO dao = new V1tPedidoCabDAO();
    private JTextField txtCod,txtFec,txtDir,txtCar,txtMon,txtTot,txtEstReg;
    private JComboBox<V1mFranquicia> cmbFra;
    private JComboBox<Object> cmbCli;
    private JComboBox<GzzCanalPedido> cmbCan;
    private JComboBox<GzzModalidadPedido> cmbMod;
    private JComboBox<GzzEstadoPedido> cmbEst;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaPedidoCab() {
        setTitle("PEDIDO CABECERA"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(750,640); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Pedido Cabecera"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(2,8,2,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Franquicia:"),g); cmbFra=new JComboBox<>(); cmbFra.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbFra,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cliente (opcional):"),g); cmbCli=new JComboBox<>(); cmbCli.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbCli,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Canal Pedido:"),g); cmbCan=new JComboBox<>(); cmbCan.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbCan,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Modalidad:"),g); cmbMod=new JComboBox<>(); cmbMod.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbMod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Pedido:"),g); cmbEst=new JComboBox<>(); cmbEst.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbEst,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fecha (vacío=ahora):"),g); txtFec=new JTextField(22); g.gridx=1; pForm.add(txtFec,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Dir. Entrega:"),g); txtDir=new JTextField(30); g.gridx=1; pForm.add(txtDir,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cargo Domicilio:"),g); txtCar=new JTextField(12); g.gridx=1; pForm.add(txtCar,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Monto Mínimo:"),g); txtMon=new JTextField(12); g.gridx=1; pForm.add(txtMon,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Total:"),g); txtTot=new JTextField(12); g.gridx=1; pForm.add(txtTot,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","Fra","Cli","Canal","Modal","EstPed","Fecha","Dir","Cargo","MonMin","Total","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_PedidoCab")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){
        cmbFra.removeAllItems();for(V1mFranquicia f:new V1mFranquiciaDAO().listar())cmbFra.addItem(f);
        cmbCli.removeAllItems();cmbCli.addItem("(Sin cliente)");for(V1mCliente c:new V1mClienteDAO().listar())cmbCli.addItem(c);
        cmbCan.removeAllItems();for(GzzCanalPedido c:new GzzCanalPedidoDAO().listar())cmbCan.addItem(c);
        cmbMod.removeAllItems();for(GzzModalidadPedido m:new GzzModalidadPedidoDAO().listar())cmbMod.addItem(m);
        cmbEst.removeAllItems();for(GzzEstadoPedido e:new GzzEstadoPedidoDAO().listar())cmbEst.addItem(e);
    }
    private void cargarTabla(){modelo.setRowCount(0);for(V1tPedidoCab o:dao.listar())modelo.addRow(new Object[]{o.getPedCod(),o.getFraCod(),o.getCliCod(),o.getCanPedCod(),o.getModPedCod(),o.getEstPedCod(),o.getPedFec(),o.getPedDirEnt(),o.getPedCarDom(),o.getPedMonMin(),o.getPedTot(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int fra=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbFra.getItemCount();i++){if(cmbFra.getItemAt(i).getFraCod()==fra){cmbFra.setSelectedIndex(i);break;}}
        Object cliV=modelo.getValueAt(f,2);
        if(cliV==null){cmbCli.setSelectedIndex(0);}else{int cv=(int)cliV;for(int i=1;i<cmbCli.getItemCount();i++){if(((V1mCliente)cmbCli.getItemAt(i)).getCliCod()==cv){cmbCli.setSelectedIndex(i);break;}}}
        int can=(int)modelo.getValueAt(f,3),mod=(int)modelo.getValueAt(f,4),est=(int)modelo.getValueAt(f,5);
        for(int i=0;i<cmbCan.getItemCount();i++){if(cmbCan.getItemAt(i).getCanPedCod()==can){cmbCan.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbMod.getItemCount();i++){if(cmbMod.getItemAt(i).getModPedCod()==mod){cmbMod.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbEst.getItemCount();i++){if(cmbEst.getItemAt(i).getEstPedCod()==est){cmbEst.setSelectedIndex(i);break;}}
        txtFec.setText(sv(modelo.getValueAt(f,6)));txtDir.setText(sv(modelo.getValueAt(f,7)));txtCar.setText(sv(modelo.getValueAt(f,8)));txtMon.setText(sv(modelo.getValueAt(f,9)));txtTot.setText(sv(modelo.getValueAt(f,10)));txtEstReg.setText(sv(modelo.getValueAt(f,11)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbFra.getItemCount()>0)cmbFra.setSelectedIndex(0);cmbCli.setSelectedIndex(0);if(cmbCan.getItemCount()>0)cmbCan.setSelectedIndex(0);if(cmbMod.getItemCount()>0)cmbMod.setSelectedIndex(0);if(cmbEst.getItemCount()>0)cmbEst.setSelectedIndex(0);txtFec.setText("");txtDir.setText("");txtCar.setText("");txtMon.setText("");txtTot.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Timestamp parseTs(String s){if(s==null||s.trim().isEmpty())return new Timestamp(System.currentTimeMillis());try{return Timestamp.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss");return null;}}
    private Integer cliSel(){Object it=cmbCli.getSelectedItem();if(it instanceof V1mCliente)return ((V1mCliente)it).getCliCod();return null;}
    private void adicionar(){
        if(cmbFra.getSelectedItem()==null||cmbCan.getSelectedItem()==null||cmbMod.getSelectedItem()==null||cmbEst.getSelectedItem()==null){aviso("Franquicia, Canal, Modalidad y Estado son obligatorios.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tPedidoCab o=new V1tPedidoCab();o.setFraCod(((V1mFranquicia)cmbFra.getSelectedItem()).getFraCod());o.setCliCod(cliSel());o.setCanPedCod(((GzzCanalPedido)cmbCan.getSelectedItem()).getCanPedCod());o.setModPedCod(((GzzModalidadPedido)cmbMod.getSelectedItem()).getModPedCod());o.setEstPedCod(((GzzEstadoPedido)cmbEst.getSelectedItem()).getEstPedCod());o.setPedFec(fec);o.setPedDirEnt(txtDir.getText().trim());o.setPedCarDom(new BigDecimal(txtCar.getText().trim().isEmpty()?"0":txtCar.getText().trim()));o.setPedMonMin(new BigDecimal(txtMon.getText().trim().isEmpty()?"0":txtMon.getText().trim()));o.setPedTot(new BigDecimal(txtTot.getText().trim().isEmpty()?"0":txtTot.getText().trim()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        try{V1tPedidoCab o=new V1tPedidoCab();o.setPedCod(codSel);o.setFraCod(((V1mFranquicia)cmbFra.getSelectedItem()).getFraCod());o.setCliCod(cliSel());o.setCanPedCod(((GzzCanalPedido)cmbCan.getSelectedItem()).getCanPedCod());o.setModPedCod(((GzzModalidadPedido)cmbMod.getSelectedItem()).getModPedCod());o.setEstPedCod(((GzzEstadoPedido)cmbEst.getSelectedItem()).getEstPedCod());o.setPedFec(fec);o.setPedDirEnt(txtDir.getText().trim());o.setPedCarDom(new BigDecimal(txtCar.getText().trim()));o.setPedMonMin(new BigDecimal(txtMon.getText().trim()));o.setPedTot(new BigDecimal(txtTot.getText().trim()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar (tiene detalles asociados).");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
