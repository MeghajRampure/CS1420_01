package assign12;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

import javax.swing.JOptionPane;

/**
 * Utility class with static methods to save and load .song files,
 * remove duplicate events, and sort events in chronological order.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 8, 2026
 */
public class SongFiles {

    /**
     * Comparator that orders AudioEvents chronologically by execution time
     * (smallest time first), breaking ties with AudioEvent's compareTo method.
     */
    public static class ChronologicalOrder implements Comparator<AudioEvent> {

        /**
         * Compares two AudioEvents by time from least to greatest.
         *
         * @param first  the first AudioEvent
         * @param second the second AudioEvent
         * @return negative if first comes before second, positive if after, 0 if equal
         */
        @Override
        public int compare(AudioEvent first, AudioEvent second) {
            if (first.getTime() < second.getTime()) {
                return -1;
            }
            if (first.getTime() > second.getTime()) {
                return 1;
            }
            return first.compareTo(second);
        }
    }

    /**
     * Creates and returns a new list of AudioEvents with duplicate events removed.
     * Does not modify the original input list.
     *
     * @param events the original list of AudioEvents
     * @return a new ArrayList containing no duplicate events
     */
    public static ArrayList<AudioEvent> filterEvents(ArrayList<AudioEvent> events) {
        ArrayList<AudioEvent> result = new ArrayList<AudioEvent>();
        HashMap<Integer, ArrayList<AudioEvent>> map = new HashMap<Integer, ArrayList<AudioEvent>>();

        for (int i = 0; i < events.size(); i++) {
            AudioEvent current = events.get(i);
            int time = current.getTime();

            ArrayList<AudioEvent> listAtTime = map.get(time);

            if (listAtTime == null) {
                listAtTime = new ArrayList<AudioEvent>();
                listAtTime.add(current);
                map.put(time, listAtTime);
                result.add(current);
            }
            else {
                if (!isDuplicate(listAtTime, current)) {
                    listAtTime.add(current);
                    result.add(current);
                }
            }
        }

        return result;
    }

    /**
     * Writes a Song to a .song file in chronological order with duplicates removed.
     *
     * @param file the destination .song file
     * @param song the Song object to save
     */
    public static void writeFile(File file, Song song) {
        try {
            FileWriter writer = new FileWriter(file);

            writer.write(song.getTempo() + "\n");
            writer.write(song.getSongLength() + "\n");

            for (int trackNumber = 0; trackNumber < 10; trackNumber++) {
                ArrayList<AudioEvent> cleanEvents = filterEvents(song.getTrack(trackNumber));
                Collections.sort(cleanEvents, new ChronologicalOrder());

                writer.write("track" + trackNumber + "\n");
                writer.write(trackNumber + "\n");
                writer.write(song.getSynthesizer().getInstrument(trackNumber) + "\n");
                writer.write(cleanEvents.size() + "\n");

                for (int i = 0; i < cleanEvents.size(); i++) {
                    writeSingleEvent(writer, cleanEvents.get(i));
                }
            }

            writer.close();
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not save the file. Please check the file location.",
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reads a .song file and updates the given Song object with the loaded data.
     *
     * @param file the .song file to read
     * @param song the Song object to populate
     */
    public static void readFile(File file, Song song) {
        try {
            Scanner input = new Scanner(file);

            int tempo = input.nextInt();
            int songLength = input.nextInt();
            song.setTempo(tempo);
            song.setSongLength(songLength);

            for (int trackNumber = 0; trackNumber < 10; trackNumber++) {
                String label = input.next();
                if (!label.equals("track" + trackNumber)) {
                    input.close();
                    throw new InputMismatchException();
                }

                int fileTrackNum = input.nextInt();
                if (fileTrackNum != trackNumber) {
                    input.close();
                    throw new InputMismatchException();
                }

                int instrument = input.nextInt();
                int eventCount = input.nextInt();

                song.getSynthesizer().setInstrument(trackNumber, instrument);

                ArrayList<AudioEvent> track = song.getTrack(trackNumber);
                track.clear();

                for (int i = 0; i < eventCount; i++) {
                    AudioEvent event = readSingleEvent(input, trackNumber);
                    track.add(event);
                }
            }

            input.close();
        }
        catch (IOException | InputMismatchException | IllegalStateException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not load the file. Make sure it is a valid .song file.",
                    "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //////////////////////////////////////////////////////////////////////
    // Private helper methods
    //////////////////////////////////////////////////////////////////////

    /**
     * Checks whether an event already exists in the list of events at the same time.
     *
     * @param listAtTime list of events at the same timestamp
     * @param candidate  the event to check for duplication
     * @return true if a duplicate is found, false otherwise
     */
    private static boolean isDuplicate(ArrayList<AudioEvent> listAtTime, AudioEvent candidate) {
        for (int i = 0; i < listAtTime.size(); i++) {
            AudioEvent existing = listAtTime.get(i);

            if (candidate instanceof NoteEvent && existing instanceof NoteEvent) {
                NoteEvent note1 = (NoteEvent) candidate;
                NoteEvent note2 = (NoteEvent) existing;
                if (note1.getPitch() == note2.getPitch() && note1.getTime() == note2.getTime()) {
                    return true;
                }
            }
            else if (candidate instanceof VolumeEvent && existing instanceof VolumeEvent) {
                if (candidate.getTime() == existing.getTime()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Writes one AudioEvent (4 lines) to the file using the given FileWriter.
     *
     * @param writer the open FileWriter
     * @param event  the AudioEvent to write
     * @throws IOException if writing fails
     */
    private static void writeSingleEvent(FileWriter writer, AudioEvent event) throws IOException {
        if (event instanceof NoteEvent) {
            NoteEvent note = (NoteEvent) event;
            writer.write("note\n");
            writer.write(note.getTime() + "\n");
            writer.write(note.getDuration() + "\n");
            writer.write(note.getPitch() + "\n");
        }
        else if (event instanceof VolumeEvent) {
            VolumeEvent volume = (VolumeEvent) event;
            writer.write("volume\n");
            writer.write(volume.getTime() + "\n");
            writer.write(volume.getValue() + "\n");
            writer.write("0\n");
        }
    }

    /**
     * Reads one AudioEvent (4 lines) from the Scanner and constructs it.
     *
     * @param input       the open Scanner
     * @param trackNumber the track number for the event
     * @return the constructed NoteEvent or VolumeEvent
     * @throws InputMismatchException if the event type is invalid
     */
    private static AudioEvent readSingleEvent(Scanner input, int trackNumber) {
        String type = input.next();
        int time = input.nextInt();
        int value = input.nextInt();
        int pitch = input.nextInt();

        if (type.equals("note")) {
            return new NoteEvent(time, trackNumber, value, pitch);
        }
        else if (type.equals("volume")) {
            return new VolumeEvent(time, trackNumber, value);
        }
        else {
            throw new InputMismatchException();
        }
    }
}