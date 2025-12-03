// Assuming your image is in a package named 'images' within your project
//ImageIcon imageIcon = new ImageIcon(getClass().getResource("/images/your_image_name.png"));
//JLabel label = new JLabel(imageIcon);
// Add the label to your JFrame or JPanel

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package memorycardgame;

import javax.swing.ImageIcon; // load images (png/jpg)
import javax.swing.JButton; // use clikable buttons
import java.util.ArrayList; // create resizable list
import java.util.Collections;  // use the "shuffle list"
import java.util.List; // general type for lists
import javax.swing.JOptionPane; // show pop up dialog boxes

public class Board extends javax.swing.JFrame { // create the main window (Jframe)
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Board.class.getName());
    /**
     * Creates new form Board
     */
    
    // Variables - the Attributes declation
        private ImageIcon[] gameBoardImages = new ImageIcon[16]; // array to store the 16 shuffle images - why pwede ma shuffle data ng array
        private ImageIcon backImage; // store the card back image (face down)
  
        // tracks which two buttons the user clicked
        private JButton firstSelected = null;
        private JButton secondSelected = null;
        
        // logic variables
        private boolean isProcessing = false; // true = busy flipping cards, false = ready to pindot
        private int timeLeft = 60; // game timer starting at 60 seconds
        private javax.swing.Timer gameTimer; // the actual clock ticking in the background
        
        private int pairsFound = 0; // count how many mythic creatures pairs have been matched (goal: 7 pairs of card)
        private boolean isGameActive = false; // true = playing, false = waiting to click the play button
        
        // player turn variables
        private int currentPlayer = 1; // 1 = player 1, 2 = player 2
        private int scoreP1 = 0; // player 1 scpre
        private int scoreP2 = 0; // player 2 score
        
        //special cards
        private ImageIcon bombImage;
        private ImageIcon timeWarpImage;
        
    public Board() {
        initComponents(); // netbeans generated code that draws the buttons and labels
        
        setLocationRelativeTo(null); // center the window on your screen
        
        backImage = loadImage("/picture/backCard.png"); // load the face-down image
        
        //Special Cards
        bombImage = loadImage("/picture/bomb.png");
        timeWarpImage = loadImage("/picture/timeWarp.png");
        
        setupDeck(); // calls the helper method to load monster and shuffle the deck
        
        // Hide Buttons
        setAllButtonsToBack(); // flips all 16 buttons to show the back image
   
    }
    
    // --- HELPER METHODS ---
    
    private ImageIcon loadImage(String path){
 
        System.out.println("Looking for image at: " + path); // debug message
        
        // finds the file inside your "src" folder
        java.net.URL imgURL = getClass().getResource(path);
        
        if(imgURL != null) {
            System.out.println("FOUND: " + path);
            return new ImageIcon(imgURL); // success return the image
        } else {
            System.err.println("ERROR: Could not find file. Check folder location!"); //failure message
            return null;
        }
    }
    
    private void setAllButtonsToBack() {
        // list all 16 buttons on the screen
        JButton[] buttons = {
            jButton1, jButton2, jButton3, jButton4,
            jButton11, jButton12, jButton13, jButton14,
            jButton21, jButton22, jButton23, jButton24,
            jButton31, jButton32, jButton33, jButton34
        };
        
        // loop through every button and set its icon to the back image
        for (JButton btn : buttons) {
           btn.setIcon(backImage);
        }
    }
    
    // core click logic
    private void flipTile(JButton button, int index) {
        
        // checks
        if(isGameActive == false) { // if hindi pa nag sisimula ang game
            JOptionPane.showMessageDialog(this, "Noooo! Please click the play button."); //Click PLAY to start the game!
            return;
        }
                
        if(isProcessing) { // if computer is busy checking a match, ignore clicks
            return;
        }
        
        if(button.getIcon() != backImage) { // if card is already flipped, ignore click
            return;
        }
        
        // flip the card
        ImageIcon clickedImage = gameBoardImages[index]; // get the front image (creature image) for this button
        button.setIcon(clickedImage); // show the image to the player
        
        //Bomb Card
        if(clickedImage.equals(bombImage)) {
            timeLeft = timeLeft - 5;
            button.setEnabled(false); // disable the card
            timerLabel.setText("Time: " + timeLeft); // update the timer screen
            
            playSound("/sound/scream.wav"); // sound effect
            
            // show jump scare pop up
            GamePopup popup = new GamePopup(this, false);
            popup.showJumpScare("/picture/boom_scare.png");
            
            return; // dont match bombs
        }
        
        
        // Time Warp Card
        if(clickedImage.equals(timeWarpImage)) {
            timeLeft = timeLeft + 10;
            button.setEnabled(false);
            System.out.println("TIME WARP! +10 Seconds");
            timerLabel.setText("Time: " + timeLeft);
            
            playSound("/sound/warp.wav");
            
            GamePopup popup = new GamePopup(this,false);
            
            return;      
        }
            
        //Normal Matching Card
        
        // Show the hidden image
        
        if (firstSelected == null) {
            firstSelected = button; // this is the 1st card flipped
        }
        else if (secondSelected == null) {
            secondSelected = button; // this is the 2nd card flipped
            
            isProcessing = true; // hindi maka click ng 3rd card

            // start a timer to wait 0.75 seconds so user can see the cards
            javax.swing.Timer timer = new javax.swing.Timer(750, new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    checkMatch(); // run the matching logic
                    isProcessing = false; // unlock the game
                }
            });
            
            timer.setRepeats(false);
            timer.start();
        }
    }
    
    private void checkMatch() {
        
        if(firstSelected.getIcon() == null || secondSelected.getIcon() == null ) {
            return;
        } // safery check
        
        // get the image filename as string to compare them
        String image1 = firstSelected.getIcon().toString();
        String image2 = secondSelected.getIcon().toString();
        
        if (image1.equals(image2)) {
            // MATCH! Disable buttons
            firstSelected.setEnabled(false);
            secondSelected.setEnabled(false);
            System.out.println("Match Found!");
            
            // give the score to current player
            if(currentPlayer == 1) {
                scoreP1++;
                p1ScoreB.setText("" + scoreP1);
            } else {
                scoreP2++;
                p2ScoreB.setText("" + scoreP2);
            }
            
            pairsFound++; // progress towards winning
            checkWin(); // did they win
            
        } else {
            // NO MATCH. Flip back.
            firstSelected.setIcon(backImage);
            secondSelected.setIcon(backImage);
            
            // pag palitan ng pag laro ng players
            if(currentPlayer == 1) {
                currentPlayer = 2;
            } else {
                currentPlayer = 1;
            }
            
            updateTurnColors(); // changes the score name colors( gree/black )
        }
        
        // Reset selection for next turn
        firstSelected = null;
        secondSelected = null;
    }
    
    private void checkWin() {
        if (pairsFound == 7) { // if all 7 monster pairs are found
            gameTimer.stop(); // stop the clock
            isGameActive = false; // end the game
            
            // display kung sino winner
            String winnerMsg = "";
            if(scoreP1 > scoreP2) {
                winnerMsg = "PLAYER 1 WINS!";
            } else if (scoreP2 > scoreP1) {
                winnerMsg = "PLAYER 2 WINS!";
            } else {
                winnerMsg = "IT'S A DRAW!";
            }
            
            // show game winner
            JOptionPane.showMessageDialog(this, "CONGRATULATIONS! " + winnerMsg + "\nTime Left: " + timeLeft);
        }
    }
    
    private void setupDeck() {
        List<ImageIcon> deck = new ArrayList<>(); // create an empty list
        
        // add the special cards
        deck.add(bombImage);
        deck.add(timeWarpImage);
        
        // load the mythic creatures images        
        ImageIcon syokoy = loadImage("/picture/syokoy.png");
        ImageIcon tikbalang = loadImage("/picture/tikbalang.png");
        ImageIcon kapre = loadImage("/picture/kapre.png");
        ImageIcon diwata = loadImage("/picture/diwata.png");
        ImageIcon nuno = loadImage("/picture/nunosapunso.png");
        ImageIcon sigbin = loadImage("/picture/sigbin.png");
        ImageIcon bungisngis = loadImage("/picture/bungisngis.png");
        
        // add 2 for each mythics creature for pairing
        deck.add(syokoy); deck.add(syokoy);
        deck.add(tikbalang); deck.add(tikbalang);
        deck.add(kapre); deck.add(kapre);
        deck.add(diwata); deck.add(diwata);
        deck.add(nuno); deck.add(nuno);
        deck.add(sigbin); deck.add(sigbin);
        deck.add(bungisngis); deck.add(bungisngis);
        
        // randomize the list
        Collections.shuffle(deck);
        
        // put shuffled list into our game array
        for(int i = 0; i < 16; i++){
            gameBoardImages[i] = deck.get(i);
        }
    }
    
    private void updateTurnColors() {
        if(currentPlayer == 1) {
            p1text.setForeground(java.awt.Color.GREEN);
            p2text.setForeground(java.awt.Color.BLACK);
            p1text.setText("P1(TURN)");
            p2text.setText("P2");
            
        } else {
            p1text.setForeground(java.awt.Color.BLACK);
            p2text.setForeground(java.awt.Color.GREEN);
            p1text.setText("P1");
            p2text.setText("P2 (TURN)");
        }
    }
    
    private void startGameTimer(){
        // create a timer that runs over 1000ms (1 second)
        gameTimer = new javax.swing.Timer(1000, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                timeLeft--; // minus 1 second
                
                timerLabel.setText("Time: " + timeLeft); // update the screen
                
                System.out.println("Time Left: " + timeLeft);
                
                // if time runs out
                if(timeLeft <= 0) {
                    gameTimer.stop();
                    
                    isGameActive = false;
                    JOptionPane.showMessageDialog(rootPane, "Game Over! Time is Up.");
                }
            }
        });
        gameTimer.start(); // start the clock
    }
    
    private void showGameMessage(String message, java.awt.Color color) {
        lblMessage.setText(message);
        lblMessage.setForeground(color);
        
        javax.swing.Timer messageTimer = new javax.swing.Timer(1500, new java.awt.event.ActionListener(){
            public void actionPerformed(java.awt.event.ActionEvent e){
                lblMessage.setText("");
            }
        });
        
        messageTimer.setRepeats(false);
        messageTimer.start();
    }
    
    private void playSound(String soundPath) {
        try{
            java.net.URL url = getClass().getResource(soundPath);
            
            if(url != null) {
                javax.sound.sampled.AudioInputStream audioIn = 
                        javax.sound.sampled.AudioSystem.getAudioInputStream(url);
                
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                
                clip.open(audioIn);
                
                clip.start();
        } else {
                System.err.println("Sound not found: " + soundPath);
            }
            
        } catch (Exception e) {
            System.err.println("errror " + e.getMessage());
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton11 = new javax.swing.JButton();
        jButton12 = new javax.swing.JButton();
        jButton13 = new javax.swing.JButton();
        jButton14 = new javax.swing.JButton();
        jButton21 = new javax.swing.JButton();
        jButton22 = new javax.swing.JButton();
        jButton23 = new javax.swing.JButton();
        jButton24 = new javax.swing.JButton();
        jButton31 = new javax.swing.JButton();
        jButton32 = new javax.swing.JButton();
        jButton33 = new javax.swing.JButton();
        jButton34 = new javax.swing.JButton();
        playButton = new javax.swing.JButton();
        quitButton = new javax.swing.JButton();
        resetbutton = new javax.swing.JButton();
        p1text = new javax.swing.JLabel();
        p2text = new javax.swing.JLabel();
        timerLabel = new javax.swing.JLabel();
        p2ScoreB = new javax.swing.JLabel();
        p1ScoreB = new javax.swing.JLabel();
        lblMessage = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 113, 150, 150));

        jButton2.setToolTipText("");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(236, 113, 150, 150));

        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(404, 113, 150, 150));

        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(572, 113, 150, 150));

        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton11, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 287, 150, 150));

        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton12, new org.netbeans.lib.awtextra.AbsoluteConstraints(236, 287, 150, 150));

        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton13, new org.netbeans.lib.awtextra.AbsoluteConstraints(404, 287, 150, 150));

        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton14, new org.netbeans.lib.awtextra.AbsoluteConstraints(572, 287, 150, 150));

        jButton21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton21ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton21, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 455, 150, 150));

        jButton22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton22ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton22, new org.netbeans.lib.awtextra.AbsoluteConstraints(236, 455, 150, 150));

        jButton23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton23ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton23, new org.netbeans.lib.awtextra.AbsoluteConstraints(404, 455, 150, 150));

        jButton24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton24ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton24, new org.netbeans.lib.awtextra.AbsoluteConstraints(572, 455, 150, 150));

        jButton31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton31ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton31, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 623, 150, 150));

        jButton32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton32ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton32, new org.netbeans.lib.awtextra.AbsoluteConstraints(236, 623, 150, 150));

        jButton33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton33ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton33, new org.netbeans.lib.awtextra.AbsoluteConstraints(404, 623, 150, 150));

        jButton34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton34ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton34, new org.netbeans.lib.awtextra.AbsoluteConstraints(572, 623, 150, 150));

        playButton.setBackground(new java.awt.Color(255, 193, 37));
        playButton.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        playButton.setText("Play");
        playButton.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        playButton.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        playButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                playButtonActionPerformed(evt);
            }
        });
        getContentPane().add(playButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(768, 121, 145, 43));

        quitButton.setBackground(new java.awt.Color(139, 105, 20));
        quitButton.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        quitButton.setText("Quit");
        quitButton.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        quitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                quitButtonActionPerformed(evt);
            }
        });
        getContentPane().add(quitButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(768, 182, 145, 43));

        resetbutton.setBackground(new java.awt.Color(139, 115, 85));
        resetbutton.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        resetbutton.setText("Reset");
        resetbutton.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        resetbutton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                resetbuttonActionPerformed(evt);
            }
        });
        getContentPane().add(resetbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(293, 785, 202, 53));

        p1text.setFont(new java.awt.Font("Georgia", 1, 24)); // NOI18N
        p1text.setForeground(new java.awt.Color(250, 240, 190));
        p1text.setText("P1");
        getContentPane().add(p1text, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 70, -1, 20));

        p2text.setFont(new java.awt.Font("Georgia", 1, 24)); // NOI18N
        p2text.setForeground(new java.awt.Color(250, 240, 190));
        p2text.setText("P2");
        getContentPane().add(p2text, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 70, -1, 20));

        timerLabel.setFont(new java.awt.Font("Palatino Linotype", 1, 50)); // NOI18N
        timerLabel.setForeground(new java.awt.Color(250, 240, 190));
        timerLabel.setText("Time: 60");
        getContentPane().add(timerLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 50, -1, -1));

        p2ScoreB.setFont(new java.awt.Font("Leelawadee UI", 1, 18)); // NOI18N
        p2ScoreB.setForeground(new java.awt.Color(255, 255, 255));
        p2ScoreB.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(250, 240, 190)));
        getContentPane().add(p2ScoreB, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 30, 80, 30));

        p1ScoreB.setFont(new java.awt.Font("Leelawadee UI", 1, 18)); // NOI18N
        p1ScoreB.setForeground(new java.awt.Color(255, 255, 255));
        p1ScoreB.setToolTipText("");
        p1ScoreB.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(250, 240, 190)));
        p1ScoreB.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        getContentPane().add(p1ScoreB, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 30, 80, 30));

        lblMessage.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblMessage.setForeground(new java.awt.Color(153, 0, 0));
        lblMessage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        getContentPane().add(lblMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(414, 95, -1, -1));

        jLabel2.setFont(new java.awt.Font("Bell MT", 1, 60)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("VS");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 20, 80, 70));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/bg.png"))); // NOI18N
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(-3, -4, 960, 850));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton4, 3);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton14, 7);
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jButton23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton23ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton23, 10);
    }//GEN-LAST:event_jButton23ActionPerformed

    private void jButton33ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton33ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton33, 14);
        
    }//GEN-LAST:event_jButton33ActionPerformed

    private void playButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_playButtonActionPerformed
        // TODO add your handling code here:
        if(isGameActive == true) {
            return;
        }
        
        isGameActive = true;
        startGameTimer();
        
        playButton.setEnabled(false);
        
        currentPlayer = 1;
        updateTurnColors();
        
        System.out.println("Game Started!");
    }//GEN-LAST:event_playButtonActionPerformed

    private void quitButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_quitButtonActionPerformed
        // TODO add your handling code here:
       if(gameTimer != null && isGameActive) {
           gameTimer.stop();
       }
       
       int response = JOptionPane.showConfirmDialog(this, 
               "Gusto mo na bang mag surrender",
               "End Game",
               JOptionPane.YES_NO_OPTION);
       
       if(response == JOptionPane.YES_OPTION) {
           isGameActive = false;
           if(gameTimer != null) {
               gameTimer.stop();
           }
           
           timeLeft = 60;
           pairsFound = 0;
           
           scoreP1 = 0;
           scoreP2 = 0;
           currentPlayer = 1;
           p1ScoreB.setText("0");
           p2ScoreB.setText("0");
           
           p1text.setForeground(java.awt.Color.WHITE);
           p2text.setForeground(java.awt.Color.WHITE);
           p1text.setText("P1");
           p2text.setText("P2");
           
           timerLabel.setText("Time: 60");
           firstSelected = null;
           secondSelected = null;
           
           playButton.setEnabled(true);
           
           JButton[] buttons = {
               jButton1, jButton2, jButton3, jButton4,
               jButton11, jButton12, jButton13, jButton14,
               jButton21, jButton22, jButton23, jButton24,
               jButton31, jButton32, jButton33, jButton34 
           };
           
           for(JButton btn : buttons) {
               btn.setIcon(backImage);
               btn.setEnabled(true);
           }
           
           setupDeck();
           
           System.out.println("Game Ended. Back to Start");
       } else {
           if(isGameActive) {
               gameTimer.start();
           }
       }
    }//GEN-LAST:event_quitButtonActionPerformed

    private void resetbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetbuttonActionPerformed
        // TODO add your handling code here:
        if(isGameActive == true) {
            JOptionPane.showMessageDialog(this, "Game is running! Finish the game or click Quit");
            return;
        }
        
        // Reset Logic Variables
        timeLeft = 60;
        pairsFound =  0;
        firstSelected = null;
        secondSelected = null;
        
        // Reset score to zero(0)
        scoreP1 = 0;
        scoreP2 = 0;
        currentPlayer = 1;
        
        p1ScoreB.setText("0");
        p2ScoreB.setText("0");        
        
        //Reset Name Colors to Default (White)
        p1text.setForeground(java.awt.Color.WHITE);
        p2text.setForeground(java.awt.Color.WHITE);
        p1text.setText("P1");
        p2text.setText("P2");
        
        // Reset UI Elements
        timerLabel.setText("Time: 60");
        playButton.setEnabled(true);
        
        // Reset Cards
        JButton[] buttons = {
            jButton1, jButton2, jButton3, jButton4,
            jButton11, jButton12, jButton13, jButton14,
            jButton21, jButton22, jButton23, jButton24,
            jButton31, jButton32, jButton33, jButton34
        };
        
        for(JButton btn : buttons) {
            btn.setIcon(backImage);
            btn.setEnabled(true);
        }
        
        // Shuffle Deck
        setupDeck();
        
        System.out.println("Game Reset. Click Play to Start.");
    }//GEN-LAST:event_resetbuttonActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton2, 1);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton1, 0);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton3, 2);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton11, 4);
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:\
        flipTile(jButton12, 5);
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton13, 6);
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton21ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton21, 8);
    }//GEN-LAST:event_jButton21ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton22, 9);
    }//GEN-LAST:event_jButton22ActionPerformed

    private void jButton24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton24ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton24, 11);
    }//GEN-LAST:event_jButton24ActionPerformed

    private void jButton31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton31ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton31, 12);
    }//GEN-LAST:event_jButton31ActionPerformed

    private void jButton32ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton32ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton32, 13);
    }//GEN-LAST:event_jButton32ActionPerformed

    private void jButton34ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton34ActionPerformed
        // TODO add your handling code here:
        flipTile(jButton34, 15);
    }//GEN-LAST:event_jButton34ActionPerformed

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Board.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Board.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Board.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Board.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Board().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton22;
    private javax.swing.JButton jButton23;
    private javax.swing.JButton jButton24;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton31;
    private javax.swing.JButton jButton32;
    private javax.swing.JButton jButton33;
    private javax.swing.JButton jButton34;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel p1ScoreB;
    private javax.swing.JLabel p1text;
    private javax.swing.JLabel p2ScoreB;
    private javax.swing.JLabel p2text;
    private javax.swing.JButton playButton;
    private javax.swing.JButton quitButton;
    private javax.swing.JButton resetbutton;
    private javax.swing.JLabel timerLabel;
    // End of variables declaration//GEN-END:variables
}
