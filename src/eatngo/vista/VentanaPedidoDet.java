package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaPedidoDet extends JFrame {

    private final V1tPedidoDetDAO dao = new V1tPedidoDetDAO();
    private JTextField txtCod,txtCan,txtPre,txtSub,txtEstReg;
    private JComboBox<V1tPedidoCab> cmbPed;
    private JComboBox<V1mArticulo> cmbArt;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaPedidoDet() {
        setTitle("PEDIDO DETALLE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700,540); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Pedido Detalle"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Pedido Cab.:"),g); cmbPed=new JComboBox<>(); cmbPed.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbPed,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Artículo:"),g); cmbArt=new JComboBox<>(); cmbArt.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbArt,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cantidad:"),g); txtCan=new JTextField(12); g.gridx=1; pForm.add(txtCan,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Precio Unitario:"),g); txtPre=new JTextField(12); g.gridx=1; pForm.add(txtPre,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Subtotal:"),g); txtSub=new JTextField(12); g.gridx=1; pForm.add(txtSub,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","PedCod","ArtCod","Cantidad","Precio","Subtotal","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_PedidoDet")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbPed.removeAllItems();for(V1tPedidoCab p:new V1tPedidoCabDAO().listar())cmbPed.addItem(p);cmbArt.removeAllItems();for(V1mArticulo a:new V1mArticuloDAO().listar())cmbArt.addItem(a);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tPedidoDet o:dao.listar())modelo.addRow(new Object[]{o.getPedDetCod(),o.getPedCod(),o.getArtCod(),o.getPedDetCan(),o.getPedDetPre(),o.getPedDetSub(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int ped=(int)modelo.getValueAt(f,1),art=(int)modelo.getValueAt(f,2);
        for(int i=0;i<cmbPed.getItemCount();i++){if(cmbPed.getItemAt(i).getPedCod()==ped){cmbPed.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbArt.getItemCount();i++){if(cmbArt.getItemAt(i).getArtCod()==art){cmbArt.setSelectedIndex(i);break;}}
        txtCan.setText(sv(modelo.getValueAt(f,3)));txtPre.setText(sv(modelo.getValueAt(f,4)));txtSub.setText(sv(modelo.getValueAt(f,5)));txtEstReg.setText(sv(modelo.getValueAt(f,6)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbPed.getItemCount()>0)cmbPed.setSelectedIndex(0);if(cmbArt.getItemCount()>0)cmbArt.setSelectedIndex(0);txtCan.setText("");txtPre.setText("");txtSub.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private int parseIntVal(String s,int def){try{return Integer.parseInt(s.trim());}catch(Exception e){return def;}}
    private void adicionar(){
        if(cmbPed.getSelectedItem()==null||cmbArt.getSelectedItem()==null){aviso("Pedido y Artículo son obligatorios.");return;}
        try{V1tPedidoDet o=new V1tPedidoDet();o.setPedCod(((V1tPedidoCab)cmbPed.getSelectedItem()).getPedCod());o.setArtCod(((V1mArticulo)cmbArt.getSelectedItem()).getArtCod());o.setPedDetCan(parseIntVal(txtCan.getText(),1));o.setPedDetPre(new BigDecimal(txtPre.getText().trim().isEmpty()?"0":txtPre.getText().trim()));o.setPedDetSub(new BigDecimal(txtSub.getText().trim().isEmpty()?"0":txtSub.getText().trim()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        try{V1tPedidoDet o=new V1tPedidoDet();o.setPedDetCod(codSel);o.setPedCod(((V1tPedidoCab)cmbPed.getSelectedItem()).getPedCod());o.setArtCod(((V1mArticulo)cmbArt.getSelectedItem()).getArtCod());o.setPedDetCan(parseIntVal(txtCan.getText(),1));o.setPedDetPre(new BigDecimal(txtPre.getText().trim()));o.setPedDetSub(new BigDecimal(txtSub.getText().trim()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Valor numérico inválido.");}
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
