package assign11;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * A TrackPanel displays the controls, live instrument search, and interactive
 * TrackEditor for a single track.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 3, 2026
 */
public class TrackPanel extends JPanel implements ActionListener {

    /**
     * Pairs a MIDI instrument name with its original 0-based MIDI index so
     * filtering the combo box never shifts the underlying instrument ID.
     */
    private static class InstrumentItem {
        private final int index;
        private final String name;

        public InstrumentItem(int index, String name) {
            this.index = index;
            this.name = name;
        }

        public int getIndex() {
            return index;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private int trackNumber;
    private SimpleSynthesizer synth;
    private TrackEditor editor;

    private List<InstrumentItem> allInstruments;
    private JTextField instrumentSearchField;
    private JComboBox<InstrumentItem> instrumentBox;
    private boolean updatingComboBox;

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
        this.updatingComboBox = false;

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());

        // Build full list of instruments with their original MIDI indices
        allInstruments = new ArrayList<InstrumentItem>();
        List<String> names = synth.getInstrumentNames();
        for (int i = 0; i < names.size(); i++) {
            allInstruments.add(new InstrumentItem(i, names.get(i)));
        }

        topPanel.add(new JLabel("Search:"));
        instrumentSearchField = new JTextField(10);
        instrumentSearchField.setToolTipText("Type to filter instruments (e.g., Piano, Guitar, Synth)");
        instrumentSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterInstruments();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterInstruments();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterInstruments();
            }
        });
        topPanel.add(instrumentSearchField);

        topPanel.add(new JLabel("Instrument:"));
        instrumentBox = new JComboBox<InstrumentItem>(
                allInstruments.toArray(new InstrumentItem[0]));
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
     * Filters the instrument dropdown options based on the search text while
     * keeping the currently active MIDI instrument selected if it matches.
     */
    private void filterInstruments() {
        String query = instrumentSearchField.getText().trim().toLowerCase();
        InstrumentItem previousSelection = (InstrumentItem) instrumentBox.getSelectedItem();

        DefaultComboBoxModel<InstrumentItem> filteredModel = new DefaultComboBoxModel<InstrumentItem>();
        for (InstrumentItem item : allInstruments) {
            if (query.isEmpty() || item.toString().toLowerCase().contains(query)) {
                filteredModel.addElement(item);
            }
        }

        updatingComboBox = true;
        instrumentBox.setModel(filteredModel);

        if (filteredModel.getSize() > 0) {
            if (previousSelection != null && filteredModel.getIndexOf(previousSelection) != -1) {
                instrumentBox.setSelectedItem(previousSelection);
            } else {
                instrumentBox.setSelectedIndex(0);
                InstrumentItem firstMatch = (InstrumentItem) instrumentBox.getSelectedItem();
                if (firstMatch != null) {
                    synth.setInstrument(trackNumber, firstMatch.getIndex());
                }
            }
            // Automatically open the dropdown while typing so results are immediately clickable
            if (instrumentSearchField.isFocusOwner()) {
                instrumentBox.showPopup();
            }
        }
        updatingComboBox = false;
    }

    /**
     * Sets the MIDI instrument for this track and updates the combo box.
     *
     * @param instrument index of the instrument
     */
    public void setInstrument(int instrument) {
        if (instrument < 0 || instrument >= allInstruments.size()) {
            return;
        }

        synth.setInstrument(trackNumber, instrument);

        // Clear any active search filter so the target instrument is guaranteed visible
        if (!instrumentSearchField.getText().isEmpty()) {
            instrumentSearchField.setText("");
        }

        updatingComboBox = true;
        instrumentBox.setSelectedItem(allInstruments.get(instrument));
        updatingComboBox = false;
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
        else if (source == instrumentBox && !updatingComboBox) {
            InstrumentItem selected = (InstrumentItem) instrumentBox.getSelectedItem();
            if (selected != null) {
                synth.setInstrument(trackNumber, selected.getIndex());
            }
        }
    }

    private static final long serialVersionUID = 1L;
}