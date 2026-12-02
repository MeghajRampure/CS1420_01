package assign11;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.JPanel;

/**
 * A TrackEditor is the interactive GUI component for drawing a sequence of
 * note events or volume changes in a track.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 1, 2026
 */
public class TrackEditor extends JPanel implements MouseListener, MouseMotionListener {

	public static enum Mode{NOTE, VOLUME, COPY};
	private Mode mode;

	private int trackNumber;
	private SimpleSynthesizer synth;
	private ArrayList<AudioEvent> events;     // The AudioEvents for this track
	private ArrayList<NoteEvent> notesToCopy; // Stores notes during a copy operation

	private int columns, rows; // The number of columns and rows in the grid
	private boolean drawing;   // Set to true during drawing operations
	private int currentRow, currentColumn; // Used by drawing operations
	private int noteDuration;  // The duration of a note being drawn

	// For defining an area of the grid to copy
	private int copyFromRow, copyFromColumn; // Top and left of area
	private int copyToRow, copyToColumn;     // Bottom and right of area

	// This pitch range matches a piano. You can change these values if desired.
	private static final int lowestPitch = 21;
	private static final int highestPitch = 108;

	/**
	 * Create a new TrackEditor with the default configuration.
	 *
	 * @param trackNumber assigned to this track in the MIDI system
	 * @param songLength for sequencing note events
	 * @param events the audio events for this track
	 * @param synth for making sounds
	 */
	public TrackEditor(int trackNumber, int songLength, ArrayList<AudioEvent> events, SimpleSynthesizer synth) {
		columns = songLength;
		rows = highestPitch - lowestPitch + 1;

		this.trackNumber = trackNumber;
		this.synth = synth;
		this.events = events;
		notesToCopy = new ArrayList<NoteEvent>();
		drawing = false;
		mode = Mode.NOTE;

		setBackground(Color.WHITE);


		addMouseListener(this);
		addMouseMotionListener(this);
	}

	/**
	 * Removes all events from the track.
	 */
	public void clearTrack() {
		events.clear();
		repaint();
	}

	/**
	 * Set the song duration in ticks.
	 *
	 * @param songLength in ticks
	 */
	public void setSongLength(int songLength) {
		columns = songLength;
		if (columns < 1)
			columns = 1;
		repaint();
	}

	/**
	 * Set the editor to the specified mode.
	 *
	 * @param mode - either Mode.NOTE, Mode.VOLUME, or Mode.COPY
	 */
	public void setMode(Mode mode) {
		this.mode = mode;
		// Set volume back to default in case it was changed in volume mode
		synth.setVolume(trackNumber, 100);
	}

	/**
	 * This method is called by the system when a component needs to be painted.
	 * Which can be at one of three times: --when the component first appears --when
	 * the size of the component changes (including resizing by the user) --when
	 * repaint() is called
	 *
	 * Partially overrides the paintComponent method of JPanel.
	 *
	 * @param g -- graphics context onto which we can draw
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		/*
		 * These should be a very light color so that other colors can be easily seen.
		 * To make a light color, set red, green, and blue components to all be between 230 and 255.
		 * The volume stays constant between volume events, so follow the procedure described here.
		 */
		int previousVolume = 100; // the volume begins with value 100 by default
		int previousTime = 0; // the beginning of the song
		for (AudioEvent event : events) {
			if (event instanceof VolumeEvent) {
				VolumeEvent volumeEvent = (VolumeEvent) event;

				int left = colToPixel(previousTime);
				int right = colToPixel(volumeEvent.getTime());
				int top = rowToPixel(volumeToRow(previousVolume));
				int bottom = getHeight();

				g.fillRect(left, top, right - left, bottom - top);

				previousVolume = volumeEvent.getValue();
				previousTime = volumeEvent.getTime();
			}
		}
		// TODO Draw one more rectangle for the last volume event. Use the instructions for the
		int left = colToPixel(previousTime);
		int right = getWidth();
		int top = rowToPixel(volumeToRow(previousVolume));

		g.fillRect(left, top, right - left, getHeight() - top);


		// TODO Draw the grid using a different, darker color (black is a good choice for this)
		g.setColor(Color.BLACK);

		for (int row = 0; row <= rows; row++) {
			int y = rowToPixel(row);
			g.drawLine(0, y, getWidth(), y);
		}

		for (int col = 0; col <= columns; col++) {
			int x = colToPixel(col);
			g.drawLine(x, 0, x, getHeight());
		}


		// TODO Draw some thicker lines every few rows to make it easier to use.
		for (int row = 0; row <= rows; row += 12) {
			int y = rowToPixel(row);
			g.fillRect(0, y, getWidth(), 2);
		}


		// TODO Draw some thicker lines every few columns to make it easier to use.
		for (int col = 0; col <= columns; col += 4) {
			int x = colToPixel(col);
			g.fillRect(x, 0, 2, getHeight());
		}


		// Draw preview only if something is currently being drawn by the mouse
		if (drawing) {
			if (mode == Mode.VOLUME) {
				g.setColor(new Color(100, 180, 240));

				int x = colToPixel(currentColumn);
				int y = rowToPixel(currentRow);
				int width = colToPixel(currentColumn + 1) - x;

				g.fillRect(x, y, width, getHeight() - y);
			}
			else if (mode == Mode.NOTE && noteDuration > 0) {
				g.setColor(new Color(100, 180, 240));

				int x = colToPixel(currentColumn);
				int y = rowToPixel(currentRow);
				int width = colToPixel(currentColumn + noteDuration) - x;
				int height = rowToPixel(currentRow + 1) - y;

				g.fillRect(x, y, width, height);
			}
			else if (mode == Mode.COPY) {
				g.setColor(new Color(100, 100, 240, 100));

				int firstRow = Math.min(copyFromRow, copyToRow);
				int lastRow = Math.max(copyFromRow, copyToRow);
				int firstCol = Math.min(copyFromColumn, copyToColumn);
				int lastCol = Math.max(copyFromColumn, copyToColumn);

				int x = colToPixel(firstCol);
				int y = rowToPixel(firstRow);
				int width = colToPixel(lastCol + 1) - x;
				int height = rowToPixel(lastRow + 1) - y;

				g.fillRect(x, y, width, height);
			}
		}


		// Draw note events
		g.setColor(new Color(70, 130, 220));

		for (AudioEvent event : events) {
			if (event instanceof NoteEvent) {
				NoteEvent note = (NoteEvent) event;

				int x = colToPixel(note.getTime());
				int y = rowToPixel(pitchToRow(note.getPitch()));
				int width = colToPixel(note.getTime() + note.getDuration()) - x;
				int height = rowToPixel(pitchToRow(note.getPitch()) + 1) - y;

				g.fillRect(x, y, width, height);
			}
		}

		for(AudioEvent event : events) {
			if(event instanceof NoteEvent) {
				NoteEvent note = (NoteEvent)event;
				g.setColor(Color.BLUE);

				int row = pitchToRow(note.getPitch());
				int column = note.getTime();

				int x = colToPixel(column);
				int y = rowToPixel(row);
				int width = colToPixel(column + note.getDuration()) - x;
				int height = getHeight() / rows;

				g.fillRect(x, y, width, height);

			}
		}

	} // end of paintComponent

	/**
	 * Responds when the mouse is clicked.
	 *
	 * @param e the mouse event
	 */
	@Override
	public void mouseClicked(MouseEvent e) {

	}

	/**
	 * Responds when a mouse button is pressed.
	 *
	 * @param event the mouse event
	 */
	@Override
	public void mousePressed(MouseEvent event) {
		if (event.getButton() == MouseEvent.BUTTON1) {
			drawing = true;

			currentRow = pixelToRow(event.getY());
			currentColumn = pixelToCol(event.getX());

			if (currentRow >= rows)
				currentRow = rows - 1;
			if (currentColumn >= columns)
				currentColumn = columns - 1;

			if (mode == Mode.NOTE) {
				noteDuration = 1;
				synth.noteOn(trackNumber, rowToPitch(currentRow));
			}
			else if (mode == Mode.VOLUME) {
				synth.setVolume(trackNumber, rowToVolume(currentRow));
				synth.noteOn(trackNumber, 60);
			}
			else if (mode == Mode.COPY) {
				copyFromRow = currentRow;
				copyToRow = currentRow;
				copyFromColumn = currentColumn;
				copyToColumn = currentColumn;
				notesToCopy.clear();
			}

			repaint();
		}
	}

	/**
	 * Responds when a mouse button is released.
	 *
	 * @param event the mouse event
	 */
	@Override
	public void mouseReleased(MouseEvent event) {
		if (drawing) {
			if (mode == Mode.NOTE) {
				synth.noteOff(trackNumber, rowToPitch(currentRow));

				if (noteDuration > 0) {
					NoteEvent note = new NoteEvent(
							currentColumn, trackNumber, noteDuration,
							rowToPitch(currentRow)
					);
					events.add(note);
					Collections.sort(events);
				}
			}
			else if (mode == Mode.VOLUME) {
				synth.noteOff(trackNumber, 60);

				VolumeEvent volume = new VolumeEvent(
						currentColumn, trackNumber, rowToVolume(currentRow)
				);
				events.add(volume);
				Collections.sort(events);
			}
			else if (mode == Mode.COPY) {
				notesToCopy.clear();

				int firstRow = copyFromRow;
				int lastRow = copyToRow;
				int firstColumn = copyFromColumn;
				int lastColumn = copyToColumn;

				if (firstRow > lastRow) {
					firstRow = copyToRow;
					lastRow = copyFromRow;
				}

				if (firstColumn > lastColumn) {
					firstColumn = copyToColumn;
					lastColumn = copyFromColumn;
				}

				for (AudioEvent audioEvent : events) {
					if (audioEvent instanceof NoteEvent) {
						NoteEvent note = (NoteEvent) audioEvent;
						int row = pitchToRow(note.getPitch());

						if (note.getTime() >= firstColumn &&
								note.getTime() <= lastColumn &&
								row >= firstRow && row <= lastRow) {
							notesToCopy.add(note);
						}
					}
				}
			}

			drawing = false;
			repaint();

		}

	}

	/**
	 * Responds when the mouse is dragged.
	 *
	 * @param e the mouse event
	 */
	@Override
	public void mouseDragged(MouseEvent e) {

	}

	/**
	 * Responds when the mouse is moved.
	 *
	 * @param event the mouse event
	 */
	@Override
	public void mouseMoved(MouseEvent event) {
		// Nothing needs to happen here.
	}

	/**
	 * Responds when the mouse enters the component.
	 *
	 * @param event the mouse event
	 */
	@Override
	public void mouseEntered(MouseEvent event) {
		// Nothing needs to happen here.
	}

	/**
	 * Responds when the mouse exits the component.
	 *
	 * @param event the mouse event
	 */
	@Override
	public void mouseExited(MouseEvent event) {
		// Nothing needs to happen here.
	}




	//////////////////////////////////////////////////////////////////////
	// Private helper methods
	//////////////////////////////////////////////////////////////////////

	/**
	 * Convert a row index in the grid to a pitch number.
	 *
	 * @param rowNumber - to convert
	 * @return pitch corresponding to that row
	 */
	private int rowToPitch(int rowNumber) {
		return highestPitch - rowNumber;
	}

	/**
	 * Convert a pitch number to a row index in the grid.
	 *
	 * @param pitch - to convert
	 * @return row index corresponding to that pitch
	 */
	private int pitchToRow(int pitch) {
		return highestPitch - pitch;
	}

	/**
	 *  Convert a row index in the grid to a volume value.
	 *
	 * @param rowNumber - to convert
	 * @return volume value corresponding to that row
	 */
	private int rowToVolume(int rowNumber) {
		return 127 - rowNumber * 127 / rows;
	}

	/**
	 * Convert a volume value to a row index in the grid.
	 *
	 * @param volume - to convert
	 * @return row index corresponding to that volume
	 */
	private int volumeToRow(int volume) {
		return rows - volume * rows / 127;
	}

	/**
	 * Converts a row index to pixel y value of the TOP edge of the row.
	 *
	 * @param row - index
	 * @return pixel y value of the top edge
	 */
	private int rowToPixel(int row) {
		return row * getHeight() / rows;
	}

	/**
	 * Converts a column index to pixel x value of the LEFT edge of the column.
	 *
	 * @param col - column index
	 * @return pixel x value of the left side
	 */
	private int colToPixel(int col) {
		return col * getWidth() / columns;
	}

	/**
	 * Converts a pixel y value to a row index.
	 *
	 * @param pixelY - pixel y value
	 * @return index of row containing that pixel
	 */
	private int pixelToRow(int pixelY) {
		return rows * pixelY / getHeight();
	}

	/**
	 * Converts a pixel x value to a column index.
	 *
	 * @param pixelX - pixel x value
	 * @return index of column containing that pixel
	 */
	private int pixelToCol(int pixelX) {
		return columns * pixelX / getWidth();
	}

	// Required by a serializable class (ignore for now)
	private static final long serialVersionUID = 1L;
}