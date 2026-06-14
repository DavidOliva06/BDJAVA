package eatngo.vista;

import eatngo.dao.*;
import eatngo.modelo.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class VentanaReglaObsequio extends JFrame {

    private final V1tReglaObsequioDAO dao = new V1tReglaObsequioDAO();
    private JTextField txtCod,txtCanMin,txtMonMin,txtEstReg;
    private JComboBox<V1mObsequio> cmbObs;
    private JComboBox<GzzTipoReglaObsequio> cmbTipReg;
    private JComboBox<Object> cmbTipArt;
    private JTable tabla; private DefaultTableModel modelo; private int codSel=-1;

    public VentanaReglaObsequio() {
        setTitle("REGLA OBSEQUIO"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(680,540); setLocationRelativeTo(null); setResizable(false);
        initUI(); cargarCombos(); cargarTabla(); setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(5,5));
        JPanel pForm=new JPanel(new GridBagLayout()); pForm.setBorder(new TitledBorder("Registro de Regla de Obsequio"));
        GridBagConstraints g=new GridBagConstraints(); g.insets=new Insets(3,8,3,8); g.anchor=GridBagConstraints.WEST;
        int y=0;
        g.gridx=0;g.gridy=y; pForm.add(new JLabel("Codigo:"),g); txtCod=new JTextField(8); txtCod.setEditable(false); txtCod.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtCod,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Obsequio:"),g); cmbObs=new JComboBox<>(); cmbObs.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbObs,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Tipo Regla:"),g); cmbTipReg=new JComboBox<>(); cmbTipReg.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbTipReg,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Tipo Artículo (opc.):"),g); cmbTipArt=new JComboBox<>(); cmbTipArt.setPreferredSize(new Dimension(280,25)); g.gridx=1; pForm.add(cmbTipArt,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Cant. Mínima (opc.):"),g); txtCanMin=new JTextField(12); g.gridx=1; pForm.add(txtCanMin,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Monto Mínimo (opc.):"),g); txtMonMin=new JTextField(12); g.gridx=1; pForm.add(txtMonMin,g);
        g.gridx=0;g.gridy=++y; pForm.add(new JLabel("Estado Registro"),g); txtEstReg=new JTextField(4); txtEstReg.setEditable(false); txtEstReg.setBackground(new Color(220,220,220)); g.gridx=1; pForm.add(txtEstReg,g);
        add(pForm,BorderLayout.NORTH);

        modelo=new DefaultTableModel(new String[]{"Cod","ObsCod","TipRegCod","TipArtCod","CanMin","MonMin","EstReg"},0){public boolean isCellEditable(int r,int c){return false;}};
        tabla=new JTable(modelo); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tabla.getSelectedRow()>=0)cargarEnForm(tabla.getSelectedRow());});
        JPanel pTabla=new JPanel(new BorderLayout()); pTabla.setBorder(new TitledBorder("Tabla_ReglaObsequio")); pTabla.add(new JScrollPane(tabla)); add(pTabla,BorderLayout.CENTER);

        JPanel pBtn=new JPanel(new GridLayout(2,4,5,5)); pBtn.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        JButton bAd=new JButton("Adicionar"),bMod=new JButton("Modificar"),bEl=new JButton("Eliminar"),bCan=new JButton("Cancelar"),bIn=new JButton("Inactivar"),bRe=new JButton("Reactivar"),bAct=new JButton("Actualizar"),bSal=new JButton("Salir");
        for(JButton b:new JButton[]{bAd,bMod,bEl,bCan,bIn,bRe,bAct,bSal}) pBtn.add(b); add(pBtn,BorderLayout.SOUTH);
        bAd.addActionListener(e->adicionar()); bMod.addActionListener(e->modificar()); bEl.addActionListener(e->eliminar()); bCan.addActionListener(e->limpiar()); bIn.addActionListener(e->inactivar()); bRe.addActionListener(e->reactivar()); bAct.addActionListener(e->cargarTabla()); bSal.addActionListener(e->dispose());
    }

    private void cargarCombos(){cmbObs.removeAllItems();for(V1mObsequio o:new V1mObsequioDAO().listar())cmbObs.addItem(o);cmbTipReg.removeAllItems();for(GzzTipoReglaObsequio t:new GzzTipoReglaObsequioDAO().listar())cmbTipReg.addItem(t);cmbTipArt.removeAllItems();cmbTipArt.addItem("(Ninguno)");for(GzzTipoArticulo ta:new GzzTipoArticuloDAO().listar())cmbTipArt.addItem(ta);}
    private void cargarTabla(){modelo.setRowCount(0);for(V1tReglaObsequio o:dao.listar())modelo.addRow(new Object[]{o.getRegObsCod(),o.getObsCod(),o.getTipRegObsCod(),o.getTipArtCod(),o.getRegObsCanMin(),o.getRegObsMonMin(),o.getEstReg()});}
    private void cargarEnForm(int f){
        txtCod.setText(sv(modelo.getValueAt(f,0)));
        int obs=(int)modelo.getValueAt(f,1),tip=(int)modelo.getValueAt(f,2);
        for(int i=0;i<cmbObs.getItemCount();i++){if(cmbObs.getItemAt(i).getObsCod()==obs){cmbObs.setSelectedIndex(i);break;}}
        for(int i=0;i<cmbTipReg.getItemCount();i++){if(cmbTipReg.getItemAt(i).getTipRegObsCod()==tip){cmbTipReg.setSelectedIndex(i);break;}}
        Object ta=modelo.getValueAt(f,3);if(ta==null){cmbTipArt.setSelectedIndex(0);}else{int tv=(int)ta;for(int i=1;i<cmbTipArt.getItemCount();i++){if(((GzzTipoArticulo)cmbTipArt.getItemAt(i)).getTipArtCod()==tv){cmbTipArt.setSelectedIndex(i);break;}}}
        txtCanMin.setText(sv(modelo.getValueAt(f,4)));txtMonMin.setText(sv(modelo.getValueAt(f,5)));txtEstReg.setText(sv(modelo.getValueAt(f,6)));
        codSel=(int)modelo.getValueAt(f,0);
    }
    private void limpiar(){txtCod.setText("");if(cmbObs.getItemCount()>0)cmbObs.setSelectedIndex(0);if(cmbTipReg.getItemCount()>0)cmbTipReg.setSelectedIndex(0);cmbTipArt.setSelectedIndex(0);txtCanMin.setText("");txtMonMin.setText("");txtEstReg.setText("");codSel=-1;tabla.clearSelection();}
    private String sv(Object o){return o==null?"":String.valueOf(o);}
    private Integer intOpt(String s){if(s==null||s.trim().isEmpty())return null;try{return Integer.parseInt(s.trim());}catch(Exception e){return null;}}
    private BigDecimal bdOpt(String s){if(s==null||s.trim().isEmpty())return null;try{return new BigDecimal(s.trim());}catch(Exception e){return null;}}
    private Integer tipArtSel(){Object it=cmbTipArt.getSelectedItem();if(it instanceof GzzTipoArticulo)return ((GzzTipoArticulo)it).getTipArtCod();return null;}
    private void adicionar(){
        if(cmbObs.getSelectedItem()==null||cmbTipReg.getSelectedItem()==null){aviso("Obsequio y Tipo Regla son obligatorios.");return;}
        V1tReglaObsequio o=new V1tReglaObsequio();o.setObsCod(((V1mObsequio)cmbObs.getSelectedItem()).getObsCod());o.setTipRegObsCod(((GzzTipoReglaObsequio)cmbTipReg.getSelectedItem()).getTipRegObsCod());o.setTipArtCod(tipArtSel());o.setRegObsCanMin(intOpt(txtCanMin.getText()));o.setRegObsMonMin(bdOpt(txtMonMin.getText()));
        if(dao.insertar(o)){ok("Registro agregado.");cargarTabla();limpiar();}else err("Error al agregar.");
    }
    private void modificar(){
        if(codSel<0){aviso("Seleccione un registro.");return;}
        V1tReglaObsequio o=new V1tReglaObsequio();o.setRegObsCod(codSel);o.setObsCod(((V1mObsequio)cmbObs.getSelectedItem()).getObsCod());o.setTipRegObsCod(((GzzTipoReglaObsequio)cmbTipReg.getSelectedItem()).getTipRegObsCod());o.setTipArtCod(tipArtSel());o.setRegObsCanMin(intOpt(txtCanMin.getText()));o.setRegObsMonMin(bdOpt(txtMonMin.getText()));o.setEstReg(txtEstReg.getText());
        if(dao.actualizar(o)){ok("Registro modificado.");cargarTabla();limpiar();}else err("Error al modificar.");
    }
    private void eliminar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)if(dao.eliminar(codSel)){ok("Eliminado.");cargarTabla();limpiar();}else err("No se puede eliminar.");}
    private void inactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.inactivar(codSel)){ok("Inactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void reactivar(){if(codSel<0){aviso("Seleccione un registro.");return;}if(dao.reactivar(codSel)){ok("Reactivado.");cargarTabla();limpiar();}else err("Error.");}
    private void ok(String m){JOptionPane.showMessageDialog(this,m);} private void aviso(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.WARNING_MESSAGE);} private void err(String m){JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE);}
}
