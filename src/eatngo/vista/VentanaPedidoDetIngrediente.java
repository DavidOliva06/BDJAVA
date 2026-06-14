package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaPedidoDetIngrediente extends JFrame {

    private final V1tPedidoDetIngredienteDAO dao = new V1tPedidoDetIngredienteDAO();
    private JComboBox<V1tPedidoDet> cmbDet;
    private JComboBox<V1mIngrediente> cmbIng;
    private JTextField txtPre,txtEstReg;
    private JTable tabla; private DefaultTableModel modelo;
    private int selDet=-1, selIng=-1;

    public VentanaPedidoDetIngrediente() {
        setTitle("PEDIDO DET. INGREDIENTE"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,500); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro Pedido Det. Ingrediente"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(4,10,4,10); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Pedido Det.:"),g); cmbDet=new JComboBox<>(); cmbDet.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbDet,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Ingrediente:"),g); cmbIng=new JComboBox<>(); cmbIng.setPreferredSize(new Dimension(300,25)); g.gridx=1; pForm.add(cmbIng,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Precio Ingrediente:"),g); txtPre=new JTextField(12); g.gridx=1; pForm.add(txtPre,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"PedDetCod","IngCod","PrecioIng","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_PedidoDetIngrediente")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbDet.removeAllItems();for(V1tPedidoDet d:new V1tPedidoDetDAO().listar())cmbDet.addItem(d);cmbIng.removeAllItems();for(V1mIngrediente i:new V1mIngredienteDAO().listar())cmbIng.addItem(i);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tPedidoDetIngrediente o:dao.listar())modelo.addRow(new Object[]{o.getPedDetCod(),o.getIngCod(),o.getPedDetIngPre(),o.getEstReg()});}
    private void cargarEnForm(int f){
        int det=(int)modelo.getValueAt(f,0),ing=(int)modelo.getValueAt(f,1);
        for(int i=0;i<cmbDet.getItemCount();i++){if(cmbDet.getItemAt(i).getPedDetCod()==det){cmbDet.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbIng.getItemCount();i++){if(cmbIng.getItemAt(i).getIngCod()==ing){cmbIng.setSelectedIndex(i);break;}}
        txtPre.setText(sv(modelo.getValueAt(f,2)));txtEstReg.setText(sv(modelo.getValueAt(f,3)));
        selDet=det; selIng=ing;
    }
    private void limpiar(){if(cmbDet.getItemCount()>0)cmbDet.setSelectedIndex(0);if(cmbIng.getItemCount()>0)cmbIng.setSelectedIndex(0);txtPre.setText("");txtEstReg.setText("");selDet=-1;selIng=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private void adicionar(){
        if(cmbDet.getSelectedItem()==null||cmbIng.getSelectedItem()==null){aviso("Detalle e Ingrediente son obligatorios.");return;}
        try{V1tPedidoDetIngrediente o=new V1tPedidoDetIngrediente();o.setPedDetCod(((V1tPedidoDet)cmbDet.getSelectedItem()).getPedDetCod());o.setIngCod(((V1mIngrediente)cmbIng.getSelectedItem()).getIngCod());o.setPedDetIngPre(new BigDecimal(txtPre.getText().trim().isEmpty()?"0":txtPre.getText().trim()));if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar (¿ya existe esa combinación?).");}catch(Exception ex){aviso("Precio inválido.");}
    }
    private void modificar(){
        if(selDet<0||selIng<0){aviso("Seleccione un registro.");return;}
        try{V1tPedidoDetIngrediente o=new V1tPedidoDetIngrediente();o.setPedDetCod(selDet);o.setIngCod(selIng);o.setPedDetIngPre(new BigDecimal(txtPre.getText().trim()));o.setEstReg(txtEstReg.getText());if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");}catch(Exception ex){aviso("Precio inválido.");}
    }
    private void eliminar(){if(selDet<0||selIng<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(selDet,selIng)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(selDet<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(selDet,selIng)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(selDet<0||selIng<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(selDet,selIng)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
