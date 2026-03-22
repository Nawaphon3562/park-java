/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package park;

import javax.swing.*;
import javax.swing.Timer; 
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.awt.Font;
import javax.swing.UIManager;
import java.io.BufferedReader; 
import java.io.File;
import java.io.FileReader; 
import java.io.FileWriter; 
import java.io.IOException; 
import java.awt.event.*;
import java.io.*;
import java.util.TimerTask;
/**
 *
 * @author User
 */
public class Parking extends javax.swing.JFrame {
    
    private HashMap<String, Date> parkingRecords = new HashMap<>();
    private int parkedCount = 0; 
    private int takeOutCount = 0;  
    private Timer saveTimer ;
    private Timer timer;
    public Parking() {
        initComponents();
        showTime();
        
        
        ImageIcon icon = new ImageIcon("car123.png");
        jLabel4.setIcon(icon);
        loadData(); 
        showTime();
        jLabel2.setText("จำนวนรถที่จอด: " + parkedCount +" คัน");
        jLabel3.setText("จำนวนรถที่ออก: " + takeOutCount+" คัน");
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData(); 
                super.windowClosing(e); 
            }
        });      
            saveTimer = new Timer(1000, new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            saveData(); 
        }
    });
    saveTimer.start();
    }
    private void showTime() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String currentTime = sdf.format(new Date()); 
                jLabel1.setText(currentTime); 
            }
        });
        timer.start(); 
    }

    private long calculateParkingFee(Date entryTime, Date exitTime) {
        long durationInMillis = exitTime.getTime() - entryTime.getTime();
        long durationInMinutes = TimeUnit.MILLISECONDS.toMinutes(durationInMillis);

        if (durationInMinutes <= 60) {
            return 30; 
        } else if (durationInMinutes <= 90) {
            return 50; 
        } else {
            long extraHours = (durationInMinutes - 90) / 60 + 1;
            return 50 + (extraHours * 50); 
        }
    }
    private void loadData() {
     File file = new File("parking_data.txt");
     if (file.exists()) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            if ((line = reader.readLine()) != null) {
                parkedCount = Integer.parseInt(line);
            }
            if ((line = reader.readLine()) != null) {
                takeOutCount = Integer.parseInt(line);
            }
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String licensePlate = parts[0];
                    long timeInMillis = Long.parseLong(parts[1]);
                    parkingRecords.put(licensePlate, new Date(timeInMillis));
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
            parkedCount = 0;
            takeOutCount = 0;
        }
     } else {
        parkedCount = 0;
        takeOutCount = 0;
     }
    }
    private void saveData() {
     try (FileWriter writer = new FileWriter("parking_data.txt")) {
        writer.write(parkedCount + "\n");
        writer.write(takeOutCount + "\n");
        for (String licensePlate : parkingRecords.keySet()) {
            writer.write(licensePlate + "," + parkingRecords.get(licensePlate).getTime() + "\n");
        }
     } catch (IOException e) {
        e.printStackTrace();
     }
    }
    private void updateLabels() {
        jLabel2.setText("จำนวนรถที่จอด: " + parkedCount +" คัน");
        jLabel3.setText("จำนวนรถที่ออก: " + takeOutCount+" คัน");
    }

    private void resetData() {
    
     parkedCount = 0;
     takeOutCount = 0;
     parkingRecords.clear(); 
    }
    private void checkCar() {

     UIManager.put("OptionPane.messageFont", new Font("AngsanaUPC", Font.BOLD, 18));
     UIManager.put("TextField.font", new Font("AngsanaUPC", Font.PLAIN, 18)); // ฟอนต์สำหรับ TextField ใน InputDialog
     String licensePlate = JOptionPane.showInputDialog(this, "กรุณากรอกเลขทะเบียนรถ:");
     SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
     Date currentTime = new Date(); 

     String info = "";

     if (licensePlate != null && !licensePlate.isEmpty()) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream("parking_data.txt"), "UTF-8"))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber > 2) {
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        String parkedLicensePlate = parts[0];
                        long timeInMillis = Long.parseLong(parts[1]);
                        if (parkedLicensePlate.equalsIgnoreCase(licensePlate)) {
                            Date timeIn = new Date(timeInMillis);
                            long durationInMillis = currentTime.getTime() - timeIn.getTime();
                            long durationInMinutes = TimeUnit.MILLISECONDS.toMinutes(durationInMillis);
                            info = "ทะเบียนรถ: " + parkedLicensePlate + ", เวลาเข้า: " + dateFormat.format(timeIn) + ", จอดมานาน: " + durationInMinutes + " นาที";
                            break;
                        }
                    }
                }
            }

            if (info.isEmpty()) {
                info = "ไม่พบข้อมูลทะเบียนรถ: " + licensePlate;
            }
        } catch (IOException e) {
            info = "เกิดข้อผิดพลาดในการอ่านไฟล์: " + e.getMessage();
        }
     } else {
        info = "กรุณากรอกเลขทะเบียนรถที่ถูกต้อง";
     }
     JOptionPane.showMessageDialog(this, info, "ข้อมูลรถที่จอดอยู่", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));
        jPanel1.setForeground(new java.awt.Color(51, 51, 255));

        jPanel2.setBackground(new java.awt.Color(102, 204, 255));

        jLabel1.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("TIME");

        jLabel2.setFont(new java.awt.Font("AngsanaUPC", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("จำนวนรถที่ จอด");

        jLabel3.setFont(new java.awt.Font("AngsanaUPC", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 51, 51));
        jLabel3.setText("จำนวนรถที่ Take out");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(153, 255, 255));

        jTextField1.setFont(new java.awt.Font("AngsanaUPC", 1, 18)); // NOI18N
        jTextField1.setText("กรุณาใส่เลขทะเบียนรถ");
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jTextField2.setFont(new java.awt.Font("AngsanaUPC", 1, 18)); // NOI18N
        jTextField2.setText("กรุณาใส่เลขทะเบียนรถ");
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(51, 255, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jButton1.setText("Take park");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(51, 255, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jButton2.setText("Take out");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(51, 255, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jButton3.setText("Check");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setBackground(new java.awt.Color(255, 0, 0));
        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton4.setText("RESET");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setBackground(new java.awt.Color(51, 255, 51));
        jButton5.setFont(new java.awt.Font("AngsanaUPC", 1, 14)); // NOI18N
        jButton5.setText("ข้อมูลรถทั้งหมด");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("AngsanaUPC", 1, 18)); // NOI18N
        jLabel5.setText("ค้นหาข้อมูลรถ");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(77, 77, 77)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jTextField1)
                                .addComponent(jTextField2))
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addGap(32, 32, 32)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addGap(31, 31, 31)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton3)
                    .addComponent(jButton5))
                .addGap(18, 18, 18)
                .addComponent(jButton4)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        String licensePlate = jTextField1.getText();     
        UIManager.put("OptionPane.messageFont", new Font("AngsanaUPC", Font.BOLD, 18));
        if (!licensePlate.isEmpty() && !licensePlate.equals("กรุณาใส่เลขทะเบียนรถ") && !parkingRecords.containsKey(licensePlate)) {
         parkingRecords.put(licensePlate, new Date());
         JOptionPane.showMessageDialog(this, "บันทึกเวลารถทะเบียน " + licensePlate + " เรียบร้อยแล้ว");
         parkedCount++; 
         updateLabels();
         jTextField1.setText("กรุณาใส่เลขทะเบียนรถ");
    
        } else if (licensePlate.equals("กรุณาใส่เลขทะเบียนรถ") || licensePlate.isEmpty()) {
         JOptionPane.showMessageDialog(this, "กรุณากรอกทะเบียนรถ");
         jTextField1.setText("กรุณาใส่เลขทะเบียนรถ");
        } else {
         JOptionPane.showMessageDialog(this, "รถทะเบียนนี้ได้จอดแล้ว");
         jTextField1.setText("กรุณาใส่เลขทะเบียนรถ");
        }
        
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        String licensePlate = jTextField2.getText();
        UIManager.put("OptionPane.messageFont", new Font("AngsanaUPC", Font.BOLD, 18));
        if (!licensePlate.isEmpty() && !licensePlate.equals("กรุณาใส่เลขทะเบียนรถ")) {
         if (parkingRecords.containsKey(licensePlate)) {
            Date entryTime = parkingRecords.get(licensePlate);
            Date exitTime = new Date();
            long fee = calculateParkingFee(entryTime, exitTime);
            JOptionPane.showMessageDialog(this, "รถทะเบียน " + licensePlate + " ค่าจอดรถคือ: " + fee + " บาท");
            jTextField2.setText("กรุณาใส่เลขทะเบียนรถ");
           
            parkingRecords.remove(licensePlate); // ลบข้อมูลการจอดเมื่อออกแล้ว
            parkedCount--;
            takeOutCount++; // เพิ่มจำนวนรถที่ออก
            updateLabels();
         } else {
            JOptionPane.showMessageDialog(this, "ไม่พบข้อมูลรถทะเบียน " + licensePlate);
            jTextField2.setText("กรุณาใส่เลขทะเบียนรถ");
        }
        } else {
              JOptionPane.showMessageDialog(this, "กรุณากรอกทะเบียนรถ");
              jTextField2.setText("กรุณาใส่เลขทะเบียนรถ");
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
      ParkingInfoWindow infoWindow = new ParkingInfoWindow("parking_data.txt");
      infoWindow.setVisible(true);

     
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
     resetData();  
     UIManager.put("OptionPane.messageFont", new Font("AngsanaUPC", Font.BOLD, 18));
     JOptionPane.showMessageDialog(this, "รีเช็ตข้อมูลทั้งหมดเรียบร้อยเเล้ว" );
     jLabel2.setText("จำนวนรถที่จอด: " + parkedCount +" คัน");
     jLabel3.setText("จำนวนรถที่ออก: " + takeOutCount+" คัน");
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
      checkCar();        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Parking.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Parking.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Parking.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Parking.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Parking().setVisible(true);
                
                
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
