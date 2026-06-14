package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;

public class VentanaObsequioCliente extends JFrame {

    private final V1tObsequioClienteDAO dao = new V1tObsequioClienteDAO();
    private JTextField txtCod,txtFec,txtEstReg;
    private JComboBox<V1mCliente> cmbCli;
    private JComboBox<V1mObsequio> cmbObs;
    private JComboBox<Object> cmbPed;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaObsequioCliente() {
        setTitle("OBSEQUIO CLIENTE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,520); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Obsequio Cliente"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cliente:"),g); cmbCli=new JComboBox<>(); cmbCli.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbCli,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Obsequio:"),g); cmbObs=new JComboBox<>(); cmbObs.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbObs,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Pedido (opcional):"),g); cmbPed=new JComboBox<>(); cmbPed.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbPed,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Fecha (vacío=ahora):"),g); txtFec=new JTextField(22); txtFec.setToolTipText("yyyy-MM-dd HH:mm:ss"); g.gridx=1; pForm.add(txtFec,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","CliCod","ObsCod","PedCod","Fecha","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_ObsequioCliente")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbCli.removeAllItems();for(V1mCliente c:new V1mClienteDAO().listar())cmbCli.addItem(c);cmbObs.removeAllItems();for(V1mObsequio o:new V1mObsequioDAO().listar())cmbObs.addItem(o);cmbPed.removeAllItems();cmbPed.addItem("(Sin pedido)");for(V1tPedidoCab p:new V1tPedidoCabDAO().listar())cmbPed.addItem(p);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tObsequioCliente o:dao.listar())modelo.addRow(new Object[]{o.getObsCliCod(),o.getCliCod(),o.getObsCod(),o.getPedCod(),o.getObsCliFec(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int cli=(int)modelo.getValueAt(f,1),obs=(int)modelo.getValueAt(f,2);
        for(int i=0;i<cmbCli.getItemCount();i++){if(cmbCli.getItemAt(i).getCliCod()==cli){cmbCli.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbObs.getItemCount();i++){if(cmbObs.getItemAt(i).getObsCod()==obs){cmbObs.setSelectedIndex(i);break;}}
        Object pv=modelo.getValueAt(f,3);if(pv==null){cmbPed.setSelectedIndex(0);}else{int pvc=(int)pv;for(int i=1;i<cmbPed.getItemCount();i++){if(((V1tPedidoCab)cmbPed.getItemAt(i)).getPedCod()==pvc){cmbPed.setSelectedIndex(i);break;}}}
        txtFec.setText(sv(modelo.getValueAt(f,4)));txtEstReg.setText(sv(modelo.getValueAt(f,5)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbCli.getItemCount()>0)cmbCli.setSelectedIndex(0);if(cmbObs.getItemCount()>0)cmbObs.setSelectedIndex(0);cmbPed.setSelectedIndex(0);txtFec.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Timestamp parseTs(String s){if(s==null||s.trim().isEmpty())return new Timestamp(System.currentTimeMillis());try{return Timestamp.valueOf(s.trim());}catch(Exception e){aviso("Fecha inválida. Use: yyyy-MM-dd HH:mm:ss");return null;}}
    private Integer pedSel(){Object it=cmbPed.getSelectedItem();if(it instanceof V1tPedidoCab)return ((V1tPedidoCab)it).getPedCod();return null;}
    private void adicionar(){
        if(cmbCli.getSelectedItem()==null||cmbObs.getSelectedItem()==null){aviso("Cliente y Obsequio son obligatorios.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        V1tObsequioCliente o=new V1tObsequioCliente();o.setCliCod(((V1mCliente)cmbCli.getSelectedItem()).getCliCod());o.setObsCod(((V1mObsequio)cmbObs.getSelectedItem()).getObsCod());o.setPedCod(pedSel());o.setObsCliFec(fec);
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        Timestamp fec=parseTs(txtFec.getText()); if(fec==null)return;
        V1tObsequioCliente o=new V1tObsequioCliente();o.setObsCliCod(codSel);o.setCliCod(((V1mCliente)cmbCli.getSelectedItem()).getCliCod());o.setObsCod(((V1mObsequio)cmbObs.getSelectedItem()).getObsCod());o.setPedCod(pedSel());o.setObsCliFec(fec);o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
