package com.musicplayer.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PlaylistPanel extends JPanel {
    private JList<String> songJList;
    private DefaultListModel<String> listModel;

    public PlaylistPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(280, 0)); 
        setBorder(BorderFactory.createTitledBorder("Your Library"));

        listModel = new DefaultListModel<>();
        songJList = new JList<>(listModel);
        songJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songJList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        songJList.setFixedCellHeight(40); 

        JScrollPane scrollPane = new JScrollPane(songJList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    public void updateList(List<String> displayTitles) {
        listModel.clear();
        for (String title : displayTitles) {
            listModel.addElement(title);
        }
    }

    public int getSelectedIndex() {
        return songJList.getSelectedIndex();
    }

    public JList<String> getSongJList() {
        return songJList;
    }
    
    public void addSongListSelectionListener(javax.swing.event.ListSelectionListener listener) {
        songJList.addListSelectionListener(listener);
    }

}
