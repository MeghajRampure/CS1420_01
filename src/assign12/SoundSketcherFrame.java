package assign12;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * The main window for the SoundSketcher application.
 * Displays playback controls, track tabs, and a File menu for saving and loading .song files.
 *
 * @author Meghaj Rampure
 * @version Dec 8, 2026
 */
public class SoundSketcherFrame extends JFrame
        implements ActionListener, ChangeListener {

    private static final int DEFAULT_TEMPO = 300;
    private static final int DEFAULT_SONG_LENGTH = 16;

    private Song song;
    private TrackPanel[] trackPanels;

    private JToggleButton playButton;
    private JToggleButton loopButton;
    private JSlider tempoSlider;
    private JSpinner lengthSpinner;
    private JTabbedPane tabbedPane;

    private JMenuItem saveItem;
    private JMenuItem loadItem;

    /**
     * Constructs the main window for the application.
     * Initializes the menu bar, song, track panels, and GUI components.
     */
    public SoundSketcherFrame() {
        song = new Song(DEFAULT_TEMPO, DEFAULT_SONG_LENGTH);
        trackPanels = new TrackPanel[10];

        setTitle("SoundSketcher");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(800, 800));
        setLayout(new BorderLayout());

        // Set up the File menu bar for saving and loading .song files.
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        saveItem = new JMenuItem("Save");
        saveItem.addActionListener(this);
        fileMenu.add(saveItem);

        loadItem = new JMenuItem("Load");
        loadItem.addActionListener(this);
        fileMenu.add(loadItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        JPanel controlsPanel = new JPanel(new FlowLayout());

        playButton = new JToggleButton("Play");
        playButton.addActionListener(this);
        controlsPanel.add(playButton);

        loopButton = new JToggleButton("Loop: Off");
        loopButton.addActionListener(this);
        controlsPanel.add(loopButton);

        JLabel tempoLabel = new JLabel("Tempo (ticks per minute):");
        controlsPanel.add(tempoLabel);

        tempoSlider = new JSlider(
                JSlider.HORIZONTAL, 20, 600, DEFAULT_TEMPO);
        tempoSlider.setMajorTickSpacing(100);
        tempoSlider.setMinorTickSpacing(20);
        tempoSlider.setPaintTicks(true);
        tempoSlider.setPaintLabels(true);
        tempoSlider.addChangeListener(this);
        controlsPanel.add(tempoSlider);

        JLabel lengthLabel = new JLabel("Song length (ticks):");
        controlsPanel.add(lengthLabel);

        lengthSpinner = new JSpinner(
                new SpinnerNumberModel(DEFAULT_SONG_LENGTH, 4, 1024, 4));
        lengthSpinner.addChangeListener(this);
        controlsPanel.add(lengthSpinner);

        add(controlsPanel, BorderLayout.NORTH);

        // Create the track panels and their tabs.
        tabbedPane = new JTabbedPane();

        for (int trackNum = 0; trackNum < trackPanels.length; trackNum++) {
            trackPanels[trackNum] = new TrackPanel(
                    trackNum,
                    song.getSongLength(),
                    song.getTrack(trackNum),
                    song.getSynthesizer());

            tabbedPane.addTab(
                    "Track " + (trackNum + 1),
                    trackPanels[trackNum]);
        }

        add(tabbedPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Adjusts the tempo slider bounds if needed and updates its value.
     *
     * @param newTempo the tempo value to set on the slider
     */
    private void setTempoSlider(int newTempo) {
        if (newTempo < tempoSlider.getMinimum()) {
            tempoSlider.setMinimum(newTempo);
        }
        else if (newTempo > tempoSlider.getMaximum()) {
            tempoSlider.setMaximum(newTempo);
        }
        tempoSlider.setValue(newTempo);
    }

    /**
     * Handles Play/Pause, Loop toggle button clicks, and File Save/Load menu selections.
     *
     * @param event the action event
     */
    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == playButton) {
            if (playButton.isSelected()) {
                song.play();
                playButton.setText("Pause");
            } else {
                song.stop();
                playButton.setText("Play");
            }
        }
        else if (event.getSource() == loopButton) {
            if (loopButton.isSelected()) {
                song.enableLoop(true);
                loopButton.setText("Loop: On");
            } else {
                song.enableLoop(false);
                loopButton.setText("Loop: Off");
            }
        }
        else if (event.getSource() == saveItem) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                if (!selectedFile.getName().endsWith(".song")) {
                    selectedFile = new File(selectedFile.getAbsolutePath() + ".song");
                }
                SongFiles.writeFile(selectedFile, song);
            }
        }
        else if (event.getSource() == loadItem) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));

            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                SongFiles.readFile(chooser.getSelectedFile(), song);

                setTempoSlider(song.getTempo());
                lengthSpinner.setValue(song.getSongLength());

                for (int i = 0; i < trackPanels.length; i++) {
                    trackPanels[i].setSongLength(song.getSongLength());
                    trackPanels[i].setInstrument(song.getSynthesizer().getInstrument(i));
                }

                repaint();
            }
        }
    }

    /**
     * Handles changes in the tempo slider and length spinner.
     *
     * @param event the change event
     */
    @Override
    public void stateChanged(ChangeEvent event) {
        if (event.getSource() == tempoSlider) {
            song.setTempo(tempoSlider.getValue());
        }
        else if (event.getSource() == lengthSpinner) {
            int newLength = (Integer) lengthSpinner.getValue();

            song.setSongLength(newLength);

            for (int i = 0; i < trackPanels.length; i++) {
                trackPanels[i].setSongLength(newLength);
            }
        }
    }

    private static final long serialVersionUID = 1L;
}