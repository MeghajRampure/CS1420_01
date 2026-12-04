package assign11;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Vector;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/**
 * A TrackPanel displays the controls and interactive TrackEditor for a single track.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 3, 2026
 */
public class TrackPanel extends JPanel implements ActionListener {

    private int trackNumber;
    private SimpleSynthesizer synth;
    private TrackEditor editor;

    private JComboBox<String> instrumentBox;
    private JToggleButton muteButton;
    private JToggleButton noteModeButton;
    private JToggleButton volumeModeButton;
    private JToggleButton copyModeButton;
    private JToggleButton deleteModeButton;
    private JButton clearButton;

    /**
     * Constructs a TrackPanel for the specified track.
     *
     * @param trackNumber assigned to this track
     * @param songLength in ticks
     * @param events the audio events for this track
     * @param synth the synthesizer for playback
     */
    public TrackPanel(int trackNumber, int songLength, ArrayList<AudioEvent> events, SimpleSynthesizer synth) {
        this.trackNumber = trackNumber;
        this.synth = synth;

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());

        topPanel.add(new JLabel("Instrument:"));
        instrumentBox = new JComboBox<String>(new Vector<String>(synth.getInstrumentNames()));
        instrumentBox.addActionListener(this);
        topPanel.add(instrumentBox);

        muteButton = new JToggleButton("Mute");
        muteButton.addActionListener(this);
        topPanel.add(muteButton);

        noteModeButton = new JToggleButton("Note Mode");
        noteModeButton.setSelected(true);
        noteModeButton.addActionListener(this);

        volumeModeButton = new JToggleButton("Volume Mode");
        volumeModeButton.addActionListener(this);

        copyModeButton = new JToggleButton("Copy/Paste Mode");
        copyModeButton.addActionListener(this);

        deleteModeButton = new JToggleButton("Delete Mode");
        deleteModeButton.addActionListener(this);

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(noteModeButton);
        modeGroup.add(volumeModeButton);
        modeGroup.add(copyModeButton);
        modeGroup.add(deleteModeButton);

        topPanel.add(noteModeButton);
        topPanel.add(volumeModeButton);
        topPanel.add(copyModeButton);
        topPanel.add(deleteModeButton);

        clearButton = new JButton("Clear");
        clearButton.addActionListener(this);
        topPanel.add(clearButton);

        add(topPanel, BorderLayout.NORTH);

        editor = new TrackEditor(trackNumber, songLength, events, synth);
        add(editor, BorderLayout.CENTER);
    }

    /**
     * Sets the MIDI instrument for this track and updates the combo box.
     *
     * @param instrument index of the instrument
     */
    public void setInstrument(int instrument) {
        synth.setInstrument(trackNumber, instrument);
        instrumentBox.setSelectedIndex(instrument);
    }

    /**
     * Updates the song length displayed in the editor.
     *
     * @param songLength in ticks
     */
    public void setSongLength(int songLength) {
        editor.setSongLength(songLength);
    }

    /**
     * Handles button clicks and instrument selection changes.
     *
     * @param e the action event
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == muteButton) {
            synth.setMute(trackNumber, muteButton.isSelected());
        }
        else if (source == noteModeButton) {
            editor.setMode(TrackEditor.Mode.NOTE);
        }
        else if (source == volumeModeButton) {
            editor.setMode(TrackEditor.Mode.VOLUME);
        }
        else if (source == copyModeButton) {
            editor.setMode(TrackEditor.Mode.COPY);
        }
        else if (source == deleteModeButton) {
            editor.setMode(TrackEditor.Mode.DELETE);
        }
        else if (source == clearButton) {
            editor.clearTrack();
        }
        else if (source == instrumentBox) {
            synth.setInstrument(trackNumber, instrumentBox.getSelectedIndex());
        }
    }

    private static final long serialVersionUID = 1L;
}