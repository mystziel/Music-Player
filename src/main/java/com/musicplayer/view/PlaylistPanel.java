package com.musicplayer.view;

import com.musicplayer.model.Music;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.util.List;

public class PlaylistPanel extends JPanel {
    private JList<Object> songJList;
    private DefaultListModel<Object> listModel;
    private JTextField searchField;
    private JComboBox<String> sortSelector;

    public PlaylistPanel() {
        setLayout(new BorderLayout(10, 12));
        setPreferredSize(new Dimension(340, 0));
        setBackground(new Color(18, 18, 20));
        setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel titleLabel = new JLabel("Library Collections");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        searchField = new JTextField();
        searchField.setBackground(new Color(30, 30, 35));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 55)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JPanel sortRow = new JPanel(new BorderLayout(5, 0));
        sortRow.setOpaque(false);
        JLabel sortLbl = new JLabel("Filter:");
        sortLbl.setForeground(Color.GRAY);

        String[] sortOptions = {"Shuffle", "Alphabetical A-Z", "Genre Folders", "Artist Folders", "Favorites Only"};
        sortSelector = new JComboBox<>(sortOptions);
        sortSelector.setBackground(new Color(30, 30, 35));
        sortSelector.setForeground(Color.WHITE);
        sortRow.add(sortLbl, BorderLayout.WEST);
        sortRow.add(sortSelector, BorderLayout.CENTER);

        JPanel headerContainer = new JPanel(new GridLayout(3, 1, 0, 8));
        headerContainer.setBackground(new Color(18, 18, 20));
        headerContainer.add(titleLabel);
        headerContainer.add(searchField);
        headerContainer.add(sortRow);
        add(headerContainer, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        songJList = new JList<>(listModel);
        songJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songJList.setBackground(new Color(18, 18, 20));
        songJList.setCellRenderer(new MusicCardRenderer());

        JScrollPane scrollPane = new JScrollPane(songJList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void updateList(List<Object> items) {
        listModel.clear();
        for (Object item : items) listModel.addElement(item);
    }

    public Object getSelectedValue() { return songJList.getSelectedValue(); }
    public JTextField getSearchField() { return searchField; }
    public JComboBox<String> getSortSelector() { return sortSelector; }
    public void addSongSelectionListener(ListSelectionListener l) {
        songJList.addListSelectionListener(l);
    }

    public static class FolderItem {
        private final String name;
        private final String type;
        public FolderItem(String name, String type) { this.name = name; this.type = type; }
        public String getName() { return name; }
        public String getType() { return type; }
    }

    public static class BackItem {}

    private static class MusicCardRenderer extends JPanel implements ListCellRenderer<Object> {
        private final JLabel nameLbl = new JLabel();
        private final JLabel metadataLbl = new JLabel();

        public MusicCardRenderer() {
            setLayout(new GridLayout(2, 1, 2, 2));
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            setOpaque(true);
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
            metadataLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            add(nameLbl);
            add(metadataLbl);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Object> list, Object val, int idx, boolean isSel, boolean focus) {
            if (val instanceof Music) {
                Music m = (Music) val;
                nameLbl.setText(m.getTitle());
                metadataLbl.setText(m.getArtist() + " • [" + m.getGenre() + "] (" + m.getYear() + ")");
            } else if (val instanceof FolderItem) {
                FolderItem folder = (FolderItem) val;
                nameLbl.setText("📁 " + folder.getName());
                metadataLbl.setText("Playlist Folder Collection (" + folder.getType() + ")");
            } else if (val instanceof BackItem) {
                nameLbl.setText("↩ Back");
                metadataLbl.setText("");
            }

            if (isSel) {
                setBackground(new Color(139, 92, 246));
                nameLbl.setForeground(Color.WHITE);
                metadataLbl.setForeground(new Color(220, 220, 230));
            } else {
                setBackground(new Color(26, 26, 30));
                nameLbl.setForeground(Color.WHITE);
                metadataLbl.setForeground(new Color(140, 140, 150));
            }
            return this;
        }
    }
}