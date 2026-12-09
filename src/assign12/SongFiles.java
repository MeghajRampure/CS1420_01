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
 * Utility class containing static methods for reading and writing .song files,
 * filtering duplicate AudioEvents, and sorting events chronologically.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 8, 2026
 */
public class SongFiles {

    /**
     * Comparator that orders AudioEvents chronologically by execution time,
     * breaking ties using the natural ordering of AudioEvents.
     */
    public static class ChronologicalOrder implements Comparator<AudioEvent> {

        /**
         * Compares two AudioEvents by time from least to greatest, breaking ties
         * with AudioEvent's natural compareTo ordering.
         *
         * @param first  the first AudioEvent
         * @param second the second AudioEvent
         * @return negative if first comes before second, positive if after, 0 if equal
         */
        @Override
        public int compare(AudioEvent first, AudioEvent second) {
            int timeDiff = first.getTime() - second.getTime();
            if (timeDiff != 0) {
                return timeDiff;
            }
            return first.compareTo(second);
        }
    }

    /**
     * Creates a new list of AudioEvents with duplicate NoteEvents (same pitch and
     * time) and duplicate VolumeEvents (same time) removed, without modifying
     * the input list.
     *
     * @param events the input list of AudioEvents
     * @return a new ArrayList containing unique AudioEvents
     */
    public static ArrayList<AudioEvent> filterEvents(ArrayList<AudioEvent> events) {
        ArrayList<AudioEvent> uniqueEvents = new ArrayList<AudioEvent>();
        HashMap<Integer, ArrayList<AudioEvent>> eventsByTime = new HashMap<Integer, ArrayList<AudioEvent>>();

        for (AudioEvent event : events) {
            int time = event.getTime();
            ArrayList<AudioEvent> eventsAtTime = eventsByTime.get(time);

            if (eventsAtTime == null) {
                eventsAtTime = new ArrayList<AudioEvent>();
                eventsAtTime.add(event);
                eventsByTime.put(time, eventsAtTime);
                uniqueEvents.add(event);
            }
            else if (!containsDuplicate(eventsAtTime, event)) {
                eventsAtTime.add(event);
                uniqueEvents.add(event);
            }
        }

        return uniqueEvents;
    }

    /**
     * Writes a Song to a .song file in chronological order with duplicates removed.
     *
     * @param file the destination file
     * @param song the song to save
     */
    public static void writeFile(File file, Song song) {
        try (FileWriter writer = new FileWriter(file)) {
            StringBuilder output = new StringBuilder();
            output.append(song.getTempo()).append("\n");
            output.append(song.getSongLength()).append("\n");

            for (int trackNumber = 0; trackNumber < 10; trackNumber++) {
                ArrayList<AudioEvent> events = filterEvents(song.getTrack(trackNumber));
                Collections.sort(events, new ChronologicalOrder());

                output.append("track").append(trackNumber).append("\n");
                output.append(trackNumber).append("\n");
                output.append(song.getInstrument(trackNumber)).append("\n");
                output.append(events.size()).append("\n");

                for (AudioEvent event : events) {
                    output.append(eventToText(event));
                }
            }

            writer.write(output.toString());
        }
        catch (IOException exception) {
            JOptionPane.showMessageDialog(null,
                    "The song could not be saved. Please check the file location.",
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
        try (Scanner input = new Scanner(file)) {
            int tempo = input.nextInt();
            int songLength = input.nextInt();

            song.setTempo(tempo);
            song.setSongLength(songLength);

            for (int trackNumber = 0; trackNumber < 10; trackNumber++) {
                String trackLabel = input.next();
                if (!trackLabel.equals("track" + trackNumber)) {
                    throw new InputMismatchException();
                }

                int fileTrackNumber = input.nextInt();
                if (fileTrackNumber != trackNumber) {
                    throw new InputMismatchException();
                }

                int instrument = input.nextInt();
                int numberOfEvents = input.nextInt();

                song.setInstrument(trackNumber, instrument);

                ArrayList<AudioEvent> track = song.getTrack(trackNumber);
                track.clear();

                for (int eventIndex = 0; eventIndex < numberOfEvents; eventIndex++) {
                    track.add(readNextEvent(input, trackNumber));
                }
            }
        }
        catch (IOException | InputMismatchException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(null,
                    "This song file could not be loaded. Make sure it is a valid .song file.",
                    "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //////////////////////////////////////////////////////////////////////
    // Private helper methods
    //////////////////////////////////////////////////////////////////////

    /**
     * Checks whether a list of events occurring at the same time already contains
     * a duplicate of the candidate event.
     *
     * @param eventsAtTime list of events at the same timestamp
     * @param candidate    the event to check for duplication
     * @return true if a duplicate exists in the list, false otherwise
     */
    private static boolean containsDuplicate(ArrayList<AudioEvent> eventsAtTime, AudioEvent candidate) {
        for (AudioEvent existing : eventsAtTime) {
            if (candidate instanceof NoteEvent && existing instanceof NoteEvent) {
                NoteEvent candidateNote = (NoteEvent) candidate;
                NoteEvent existingNote = (NoteEvent) existing;
                if (candidateNote.getPitch() == existingNote.getPitch()
                        && candidateNote.getTime() == existingNote.getTime()) {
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
     * Formats a single AudioEvent into its 4-line .song text representation.
     *
     * @param event the AudioEvent to format
     * @return formatted multi-line String ending with a newline
     */
    private static String eventToText(AudioEvent event) {
        StringBuilder sb = new StringBuilder();
        if (event instanceof NoteEvent) {
            NoteEvent note = (NoteEvent) event;
            sb.append("note\n");
            sb.append(note.getTime()).append("\n");
            sb.append(note.getDuration()).append("\n");
            sb.append(note.getPitch()).append("\n");
        }
        else if (event instanceof VolumeEvent) {
            VolumeEvent volume = (VolumeEvent) event;
            sb.append("volume\n");
            sb.append(volume.getTime()).append("\n");
            sb.append(volume.getValue()).append("\n");
            sb.append("0\n");
        }
        return sb.toString();
    }

    /**
     * Reads one 4-line AudioEvent block from the Scanner and constructs the
     * corresponding NoteEvent or VolumeEvent.
     *
     * @param input       the Scanner positioned at the event type token
     * @param trackNumber the track number for the constructed event
     * @return the parsed AudioEvent
     * @throws InputMismatchException if the event type is neither "note" nor "volume"
     */
    private static AudioEvent readNextEvent(Scanner input, int trackNumber) {
        String eventType = input.next();
        int time = input.nextInt();
        int value = input.nextInt();
        int pitch = input.nextInt();

        if (eventType.equals("note")) {
            return new NoteEvent(time, trackNumber, value, pitch);
        }
        else if (eventType.equals("volume")) {
            return new VolumeEvent(time, trackNumber, value);
        }
        else {
            throw new InputMismatchException();
        }
    }
}