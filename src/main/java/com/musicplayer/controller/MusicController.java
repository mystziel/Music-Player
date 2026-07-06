package com.musicplayer.controller;

import com.musicplayer.dao.MusicDAO;
import com.musicplayer.dao.FavoriteDAO;
import com.musicplayer.model.Music;
import com.musicplayer.player.MP3Player;
import com.musicplayer.view.MainFrame;
import com.musicplayer.view.PlaylistPanel;

import javax.swing.Timer;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class MusicController {
    private final MainFrame view;
    private final MP3Player player;
    private final MusicDAO musicDAO;
    private final FavoriteDAO favoriteDAO;

    private List<Music> databaseCache;
    private List<Music> processedLibraryList;
    private Music currentMusicTrack;

    private boolean isLoopActive = false;
    private boolean lyricsPaneVisible = false;
    private boolean isUserDraggingSlider = false;
    private Timer progressPollTimer;
    private String activeFolderFilter = null;

    public MusicController(MainFrame view) {
        this.view = view;
        this.player = new MP3Player();
        this.musicDAO = new MusicDAO();
        this.favoriteDAO = new FavoriteDAO();

        seedDatabaseIfEmpty();
        reloadAndRefreshView();
        initCoreActionBindings();
        initTimelinePolling();

        this.view.getPlayerPanel().setVisible(false);
    }

    private void reloadAndRefreshView() {
        databaseCache = musicDAO.getAllMusic();
        applyQueriesAndSorting();
    }

    private List<String> parseAllArtists(String artistStr) {
        if (artistStr == null) return Collections.emptyList();
        String[] split = artistStr.split("(?i)\\s+(ft\\.|feat\\.|&)\\s+|\\s*,\\s*");
        List<String> artists = new ArrayList<>();
        for (String s : split) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                artists.add(trimmed);
            }
        }
        return artists;
    }

    private void applyQueriesAndSorting() {
        String filterText = view.getPlaylistPanel().getSearchField().getText().toLowerCase().trim();
        List<Music> filteredTracks = databaseCache.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(filterText) || m.getArtist().toLowerCase().contains(filterText))
                .collect(Collectors.toList());

        String sortType = (String) view.getPlaylistPanel().getSortSelector().getSelectedItem();
        if (sortType == null) return;

        List<Object> displayList = new ArrayList<>();

        if ("Genre Folders".equals(sortType)) {
            if (activeFolderFilter == null) {
                Set<String> uniqueGenres = filteredTracks.stream()
                        .map(Music::getGenre)
                        .collect(Collectors.toCollection(TreeSet::new));
                for (String g : uniqueGenres) {
                    displayList.add(new PlaylistPanel.FolderItem(g, "Genre"));
                }
            } else {
                displayList.add(new PlaylistPanel.BackItem());
                List<Music> tracksInGenre = filteredTracks.stream()
                        .filter(m -> m.getGenre().equalsIgnoreCase(activeFolderFilter))
                        .sorted(Comparator.comparing(Music::getTitle))
                        .collect(Collectors.toList());
                displayList.addAll(tracksInGenre);
            }
        } else if ("Artist Folders".equals(sortType)) {
            if (activeFolderFilter == null) {
                Set<String> uniqueArtists = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
                for (Music m : filteredTracks) {
                    uniqueArtists.addAll(parseAllArtists(m.getArtist()));
                }
                for (String artist : uniqueArtists) {
                    displayList.add(new PlaylistPanel.FolderItem(artist, "Artist"));
                }
            } else {
                displayList.add(new PlaylistPanel.BackItem());
                List<Music> tracksByArtist = filteredTracks.stream()
                        .filter(m -> parseAllArtists(m.getArtist()).stream()
                                .anyMatch(a -> a.equalsIgnoreCase(activeFolderFilter)))
                        .sorted(Comparator.comparing(Music::getTitle))
                        .collect(Collectors.toList());
                displayList.addAll(tracksByArtist);
            }
        } else {
            activeFolderFilter = null;
            if ("Alphabetical A-Z".equals(sortType)) {
                filteredTracks.sort((m1, m2) -> m1.getTitle().compareToIgnoreCase(m2.getTitle()));
            } else if ("Favorites Only".equals(sortType)) {
                List<Long> favoriteIds = favoriteDAO.getFavoriteIds();
                filteredTracks = filteredTracks.stream()
                        .filter(m -> favoriteIds.contains(m.getId()))
                        .collect(Collectors.toList());
                filteredTracks.sort((m1, m2) -> m1.getTitle().compareToIgnoreCase(m2.getTitle()));
            } else {
                Collections.shuffle(filteredTracks);
            }
            displayList.addAll(filteredTracks);
        }

        processedLibraryList = displayList.stream()
                .filter(obj -> obj instanceof Music)
                .map(obj -> (Music) obj)
                .collect(Collectors.toList());

        view.getPlaylistPanel().updateList(displayList);
    }

    private void initTimelinePolling() {
        progressPollTimer = new Timer(250, e -> {
            if (currentMusicTrack != null && !isUserDraggingSlider) {
                int percent = player.getProgressPercentage();
                int currentSec = player.getCurrentTimeSeconds();
                int totalSec = player.getTotalDurationSeconds();

                view.getPlayerPanel().getProgressSlider().setValue(percent);

                String timeLabelText = String.format("%02d:%02d / %02d:%02d",
                        currentSec / 60, currentSec % 60,
                        totalSec / 60, totalSec % 60);
                view.getPlayerPanel().getTimeStringLabel().setText(timeLabelText);

                if (percent >= 99 || (totalSec > 0 && currentSec >= totalSec)) {
                    if (isLoopActive) {
                        transitionToNewMusicTrack(currentMusicTrack);
                    } else {
                        navigateTrack(1);
                    }
                }
            }
        });
    }

    private void initCoreActionBindings() {
        view.getPlaylistPanel().addSongSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Object selected = view.getPlaylistPanel().getSelectedValue();
                if (selected == null) return;

                if (selected instanceof PlaylistPanel.FolderItem) {
                    PlaylistPanel.FolderItem folder = (PlaylistPanel.FolderItem) selected;
                    activeFolderFilter = folder.getName();
                    applyQueriesAndSorting();
                } else if (selected instanceof PlaylistPanel.BackItem) {
                    activeFolderFilter = null;
                    applyQueriesAndSorting();
                } else if (selected instanceof Music) {
                    transitionToNewMusicTrack((Music) selected);
                }
            }
        });

        view.getPlaylistPanel().getSortSelector().addActionListener(e -> {
            activeFolderFilter = null;
            applyQueriesAndSorting();
        });

        view.getPlaylistPanel().getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyQueriesAndSorting(); }
            public void removeUpdate(DocumentEvent e) { applyQueriesAndSorting(); }
            public void changedUpdate(DocumentEvent e) { applyQueriesAndSorting(); }
        });

        view.getPlayerPanel().addTogglePlayPauseListener(e -> {
            if (currentMusicTrack == null && !processedLibraryList.isEmpty()) {
                transitionToNewMusicTrack(processedLibraryList.get(0));
                return;
            }
            if (currentMusicTrack != null) {
                if (player.isPlaying()) {
                    player.pause();
                    view.getPlayerPanel().setPlayingUIState(false);
                    progressPollTimer.stop();
                } else {
                    player.play(currentMusicTrack.getAudioPath());
                    view.getPlayerPanel().setPlayingUIState(true);
                    progressPollTimer.start();
                }
            }
        });

        view.getPlayerPanel().addNextListener(e -> navigateTrack(1));
        view.getPlayerPanel().addPrevListener(e -> navigateTrack(-1));

        view.getPlayerPanel().addFavListener(e -> {
            if (currentMusicTrack != null) {
                favoriteDAO.toggleFavorite(currentMusicTrack.getId());
                boolean isFav = favoriteDAO.getFavoriteIds().contains(currentMusicTrack.getId());
                view.getPlayerPanel().setFavButtonUI(isFav);

                String sortType = (String) view.getPlaylistPanel().getSortSelector().getSelectedItem();
                if ("Favorites Only".equals(sortType)) {
                    applyQueriesAndSorting();
                }
            }
        });

        view.getPlayerPanel().addLoopListener(e -> {
            isLoopActive = !isLoopActive;
            view.getPlayerPanel().setLoopButtonUI(isLoopActive);
        });

        view.getPlayerPanel().addLyricsToggleListener(e -> {
            lyricsPaneVisible = !lyricsPaneVisible;
            view.getPlayerPanel().setLyricsPanelVisible(lyricsPaneVisible);
            view.revalidate();
            view.repaint();
        });

        view.getPlayerPanel().getProgressSlider().addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { isUserDraggingSlider = true; }
            @Override
            public void mouseReleased(MouseEvent e) {
                if (currentMusicTrack != null) {
                    int finalValue = view.getPlayerPanel().getProgressSlider().getValue();
                    player.seek(finalValue);
                }
                isUserDraggingSlider = false;
            }
        });

        view.getPlayerPanel().getProgressSlider().addChangeListener(e -> {
            if (isUserDraggingSlider && currentMusicTrack != null) {
                int percent = view.getPlayerPanel().getProgressSlider().getValue();
                int totalSec = player.getTotalDurationSeconds();
                int currentSec = (int) ((percent / 100.0) * totalSec);

                String timeLabelText = String.format("%02d:%02d / %02d:%02d",
                        currentSec / 60, currentSec % 60,
                        totalSec / 60, totalSec % 60);
                view.getPlayerPanel().getTimeStringLabel().setText(timeLabelText);
            }
        });
    }

    private void transitionToNewMusicTrack(Music target) {
        player.stop();
        progressPollTimer.stop();
        view.getPlayerPanel().getProgressSlider().setValue(0);
        view.getPlayerPanel().getTimeStringLabel().setText("00:00 / 00:00");

        currentMusicTrack = target;

        String lyricsText = fetchLocalLyricsLines(currentMusicTrack.getLyricsPath());
        boolean isFav = favoriteDAO.getFavoriteIds().contains(currentMusicTrack.getId());

        view.getPlayerPanel().setTrackerVisible(true);
        view.getPlayerPanel().updateActiveDisplay(currentMusicTrack, lyricsText, isFav);

        view.getPlayerPanel().setVisible(true);
        view.revalidate();
        view.repaint();

        player.play(currentMusicTrack.getAudioPath());
        progressPollTimer.start();
    }

    private void navigateTrack(int offset) {
        List<Music> playlistContext = processedLibraryList.isEmpty() ? databaseCache : processedLibraryList;
        if (playlistContext.isEmpty()) return;

        int currentIdx = playlistContext.indexOf(currentMusicTrack);
        int targetIdx = currentIdx + offset;

        if (targetIdx >= playlistContext.size()) targetIdx = 0;
        if (targetIdx < 0) targetIdx = playlistContext.size() - 1;

        transitionToNewMusicTrack(playlistContext.get(targetIdx));
    }

    private String fetchLocalLyricsLines(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) return "[Instrumental Track - No Lyrics]";
            return new String(Files.readAllBytes(Paths.get(path)));
        } catch (Exception e) {
            return "Lyrics unavailable.";
        }
    }

    private void seedDatabaseIfEmpty() {
        if (musicDAO.getAllMusic().isEmpty()) {
            musicDAO.saveMusic(new Music("Leave Me Alone [2012 Remaster]", "Michael Jackson", 1987, "Pop", "src/main/resources/music_audio/Song 1.mp3", "src/main/resources/music_image/Song 1.jpg", "src/main/resources/music_lyrics/Song 1.txt"));
            musicDAO.saveMusic(new Music("Another Part of Me [2012 Remaster]", "Michael Jackson", 1987, "Pop", "src/main/resources/music_audio/Song 2.mp3", "src/main/resources/music_image/Song 2.jpg", "src/main/resources/music_lyrics/Song 2.txt"));
            musicDAO.saveMusic(new Music("Smooth Criminal [2012 Remaster]", "Michael Jackson", 1987, "Pop", "src/main/resources/music_audio/Song 3.mp3", "src/main/resources/music_image/Song 3.png", "src/main/resources/music_lyrics/Song 3.txt"));
            musicDAO.saveMusic(new Music("Smooth Criminal [2012 Remaster]", "Michael Jackson ft. Stevie Wonder", 1987, "Pop", "src/main/resources/music_audio/Song 4.mp3", "src/main/resources/music_image/Song 4.png", "src/main/resources/music_lyrics/Song 4.txt"));
            musicDAO.saveMusic(new Music("Man in the Mirror [2012 Remaster]", "Michael Jackson", 1987, "Pop", "src/main/resources/music_audio/Song 5.mp3", "src/main/resources/music_image/Song 5.png", "src/main/resources/music_lyrics/Song 5.txt"));
            musicDAO.saveMusic(new Music("Die With A Smile", "Lady Gaga & Bruno Mars", 2024, "Pop", "src/main/resources/music_audio/Song 6.mp3", "src/main/resources/music_image/Song 6.png", "src/main/resources/music_lyrics/Song 6.txt"));
            musicDAO.saveMusic(new Music("The Lazy Song", "Bruno Mars", 2010, "Pop", "src/main/resources/music_audio/Song 7.mp3", "src/main/resources/music_image/Song 7.png", "src/main/resources/music_lyrics/Song 7.txt"));
            musicDAO.saveMusic(new Music("Count on Me", "Bruno Mars", 2010, "Pop", "src/main/resources/music_audio/Song 8.mp3", "src/main/resources/music_image/Song 8.png", "src/main/resources/music_lyrics/Song 8.txt"));
            musicDAO.saveMusic(new Music("Marry You", "Bruno Mars", 2010, "Pop", "src/main/resources/music_audio/Song 9.mp3", "src/main/resources/music_image/Song 9.png", "src/main/resources/music_lyrics/Song 9.txt"));
            musicDAO.saveMusic(new Music("Abracadabra", "Lady Gaga", 2024, "Pop", "src/main/resources/music_audio/Song 10.mp3", "src/main/resources/music_image/Song 10.png", "src/main/resources/music_lyrics/Song 10.txt"));
            musicDAO.saveMusic(new Music("Sour Candy", "Lady Gaga & BLACKPINK", 2020, "Pop", "src/main/resources/music_audio/Song 11.mp3", "src/main/resources/music_image/Song 11.png", "src/main/resources/music_lyrics/Song 11.txt"));
        }
    }
}