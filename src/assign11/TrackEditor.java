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
 * A TrackEditor is the interactive GUI component for drawing, copying, or deleting
 * a sequence of note events or volume changes in a track.
 *
 * @author CS 1420 course staff and Meghaj Rampure
 * @version Dec 3, 2026
 */
public class TrackEditor extends JPanel implements MouseListener, MouseMotionListener {

	public static enum Mode { NOTE, VOLUME, COPY, DELETE };
	private Mode mode;

	private int trackNumber;
	private SimpleSynthesizer synth;
	private ArrayList<AudioEvent> events;     // The AudioEvents for this track
	private ArrayList<NoteEvent> notesToCopy; // Stores notes during a copy operation

	private int columns, rows; // The number of columns and rows in the grid
	private boolean drawing;   // Set to true during drawing operations
	private int currentRow, currentColumn; // Used by drawing operations
	private int noteDuration;  // The duration of a note being drawn

	// For defining an area of the grid to copy or delete
	private int selectFromRow, selectFromColumn; // Top and left of area
	private int selectToRow, selectToColumn;     // Bottom and right of area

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
		columns = Math.max(1, songLength);
		rows = highestPitch - lowestPitch + 1;

		this.trackNumber = trackNumber;
		this.synth = synth;
		this.events = (events != null) ? events : new ArrayList<AudioEvent>();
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
		columns = Math.max(1, songLength);
		repaint();
	}

	/**
	 * Set the editor to the specified mode.
	 *
	 * @param mode - either Mode.NOTE, Mode.VOLUME, Mode.COPY, or Mode.DELETE
	 */
	public void setMode(Mode mode) {
		this.mode = mode;
		// Set volume back to default in case it was changed in volume mode
		synth.setVolume(trackNumber, 100);
	}

	/**
	 * This method is called by the system when a component needs to be painted.
	 *
	 * @param g -- graphics context onto which we can draw
	 */
	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		// Draw volume bars in a very light color (RGB 230-255)
		g.setColor(new Color(235, 242, 255));
		int previousVolume = 100; // the volume begins with value 100 by default
		int previousTime = 0;     // the beginning of the song
		for (AudioEvent event : events) {
			if (event instanceof VolumeEvent) {
				VolumeEvent volumeEvent = (VolumeEvent) event;

				int left = colToPixel(previousTime);
				int right = colToPixel(volumeEvent.getTime());
				int top = rowToPixel(volumeToRow(previousVolume));
				int bottom = getHeight();

				if (right > left) {
					g.fillRect(left, top, right - left, bottom - top);
				}

				previousVolume = volumeEvent.getValue();
				previousTime = volumeEvent.getTime();
			}
		}

		// Draw one more rectangle for the last volume event extending to the right edge
		int left = colToPixel(previousTime);
		int right = getWidth();
		int top = rowToPixel(volumeToRow(previousVolume));
		if (right > left) {
			g.fillRect(left, top, right - left, getHeight() - top);
		}

		// Draw the grid lines
		g.setColor(Color.BLACK);
		for (int row = 0; row <= rows; row++) {
			int y = rowToPixel(row);
			g.drawLine(0, y, getWidth(), y);
		}
		for (int col = 0; col <= columns; col++) {
			int x = colToPixel(col);
			g.drawLine(x, 0, x, getHeight());
		}

		// Draw thicker horizontal lines every 12 rows (1 octave)
		for (int row = 0; row <= rows; row += 12) {
			int y = rowToPixel(row);
			g.fillRect(0, y, getWidth(), 2);
		}

		// Draw thicker vertical lines every 4 columns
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
			else if (mode == Mode.COPY || mode == Mode.DELETE) {
				if (mode == Mode.COPY) {
					g.setColor(new Color(100, 100, 240, 100)); // translucent blue for copy
				} else {
					g.setColor(new Color(240, 80, 80, 110));   // translucent red for delete
				}

				int firstRow = Math.min(selectFromRow, selectToRow);
				int lastRow = Math.max(selectFromRow, selectToRow);
				int firstCol = Math.min(selectFromColumn, selectToColumn);
				int lastCol = Math.max(selectFromColumn, selectToColumn);

				int x = colToPixel(firstCol);
				int y = rowToPixel(firstRow);
				int width = colToPixel(lastCol + 1) - x;
				int height = rowToPixel(lastRow + 1) - y;

				g.fillRect(x, y, width, height);
			}
		}

		// Draw committed note events
		g.setColor(new Color(70, 130, 220));
		for (AudioEvent event : events) {
			if (event instanceof NoteEvent) {
				NoteEvent note = (NoteEvent) event;

				int row = pitchToRow(note.getPitch());
				int x = colToPixel(note.getTime());
				int y = rowToPixel(row);
				int width = colToPixel(note.getTime() + note.getDuration()) - x;
				int height = rowToPixel(row + 1) - y;

				g.fillRect(x, y, width, height);
			}
		}
	}

	/**
	 * Responds when a non-left mouse button is clicked (deletes notes or pastes copied notes).
	 *
	 * @param e the mouse event
	 */
	@Override
	public void mouseClicked(MouseEvent e) {
		if (e.getButton() == MouseEvent.BUTTON1)
			return;

		int clickRow = clampRow(pixelToRow(e.getY()));
		int clickCol = clampCol(pixelToCol(e.getX()));

		if (mode == Mode.NOTE) {
			int targetPitch = rowToPitch(clickRow);
			for (int i = 0; i < events.size(); i++) {
				if (events.get(i) instanceof NoteEvent) {
					NoteEvent note = (NoteEvent) events.get(i);
					if (note.getTime() <= clickCol && clickCol < note.getTime() + note.getDuration()
							&& note.getPitch() == targetPitch) {
						events.remove(i);
						break;
					}
				}
			}
			repaint();
		}
		else if (mode == Mode.COPY) {
			int timeOffset = clickCol - selectFromColumn;
			int pitchOffset = rowToPitch(clickRow) - rowToPitch(selectFromRow);

			for (NoteEvent original : notesToCopy) {
				int newTime = original.getTime() + timeOffset;
				int newPitch = original.getPitch() + pitchOffset;
				int newDuration = original.getDuration();

				if (newTime >= 0 && newTime < columns && newPitch >= lowestPitch && newPitch <= highestPitch) {
					if (newTime + newDuration > columns) {
						newDuration = columns - newTime;
					}
					events.add(new NoteEvent(newTime, trackNumber, newDuration, newPitch));
				}
			}
			Collections.sort(events);
			repaint();
		}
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

			currentRow = clampRow(pixelToRow(event.getY()));
			currentColumn = clampCol(pixelToCol(event.getX()));

			if (mode == Mode.NOTE) {
				noteDuration = 1;
				synth.noteOn(trackNumber, rowToPitch(currentRow));
			}
			else if (mode == Mode.VOLUME) {
				synth.setVolume(trackNumber, rowToVolume(currentRow));
				synth.noteOn(trackNumber, 60);
			}
			else if (mode == Mode.COPY || mode == Mode.DELETE) {
				selectFromRow = currentRow;
				selectToRow = currentRow;
				selectFromColumn = currentColumn;
				selectToColumn = currentColumn;
				if (mode == Mode.COPY) {
					notesToCopy.clear();
				}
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
				int pitch = rowToPitch(currentRow);
				synth.noteOff(trackNumber, pitch);

				int safeDuration = Math.max(1, Math.min(noteDuration, columns - currentColumn));
				NoteEvent note = new NoteEvent(
						currentColumn, trackNumber, safeDuration, pitch
				);
				events.add(note);
				Collections.sort(events);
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

				int firstRow = Math.min(selectFromRow, selectToRow);
				int lastRow = Math.max(selectFromRow, selectToRow);
				int firstColumn = Math.min(selectFromColumn, selectToColumn);
				int lastColumn = Math.max(selectFromColumn, selectToColumn);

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
			else if (mode == Mode.DELETE) {
				int firstRow = Math.min(selectFromRow, selectToRow);
				int lastRow = Math.max(selectFromRow, selectToRow);
				int firstColumn = Math.min(selectFromColumn, selectToColumn);
				int lastColumn = Math.max(selectFromColumn, selectToColumn);

				// Iterate backwards so removing items does not skip elements
				for (int i = events.size() - 1; i >= 0; i--) {
					AudioEvent audioEvent = events.get(i);
					if (audioEvent instanceof NoteEvent) {
						NoteEvent note = (NoteEvent) audioEvent;
						int row = pitchToRow(note.getPitch());
						int noteStart = note.getTime();
						int noteEnd = note.getTime() + note.getDuration() - 1;

						boolean rowInSelection = (row >= firstRow && row <= lastRow);
						boolean colOverlapsSelection = (noteEnd >= firstColumn && noteStart <= lastColumn);

						if (rowInSelection && colOverlapsSelection) {
							events.remove(i);
						}
					}
				}
			}

			drawing = false;
			repaint();
		}
	}

	/**
	 * Responds when the mouse is dragged to adjust note duration/pitch, volume, or selection bounds.
	 *
	 * @param e the mouse event
	 */
	@Override
	public void mouseDragged(MouseEvent e) {
		if (!drawing)
			return;

		int mouseRow = clampRow(pixelToRow(e.getY()));
		int mouseCol = clampCol(pixelToCol(e.getX()));

		if (mode == Mode.NOTE) {
			noteDuration = Math.max(1, mouseCol - currentColumn + 1);
			if (mouseRow != currentRow) {
				synth.noteOff(trackNumber, rowToPitch(currentRow));
				synth.noteOn(trackNumber, rowToPitch(mouseRow));
				currentRow = mouseRow;
			}
		}
		else if (mode == Mode.VOLUME) {
			if (mouseRow != currentRow) {
				synth.setVolume(trackNumber, rowToVolume(mouseRow));
				synth.noteOn(trackNumber, 60);
				currentRow = mouseRow;
			}
		}
		else if (mode == Mode.COPY || mode == Mode.DELETE) {
			selectToRow = mouseRow;
			selectToColumn = mouseCol;
		}

		repaint();
	}

	@Override
	public void mouseMoved(MouseEvent event) {
	}

	@Override
	public void mouseEntered(MouseEvent event) {
	}

	@Override
	public void mouseExited(MouseEvent event) {
	}

	//////////////////////////////////////////////////////////////////////
	// Private helper methods
	//////////////////////////////////////////////////////////////////////

	private int clampRow(int row) {
		if (row < 0)
			return 0;
		if (row >= rows)
			return rows - 1;
		return row;
	}

	private int clampCol(int col) {
		if (col < 0)
			return 0;
		if (col >= columns)
			return columns - 1;
		return col;
	}

	private int rowToPitch(int rowNumber) {
		return highestPitch - rowNumber;
	}

	private int pitchToRow(int pitch) {
		return highestPitch - pitch;
	}

	private int rowToVolume(int rowNumber) {
		int vol = 127 - rowNumber * 127 / rows;
		return Math.max(0, Math.min(127, vol));
	}

	private int volumeToRow(int volume) {
		return rows - volume * rows / 127;
	}

	private int rowToPixel(int row) {
		return row * getHeight() / rows;
	}

	private int colToPixel(int col) {
		return col * getWidth() / columns;
	}

	private int pixelToRow(int pixelY) {
		if (getHeight() <= 0)
			return 0;
		return rows * pixelY / getHeight();
	}

	private int pixelToCol(int pixelX) {
		if (getWidth() <= 0)
			return 0;
		return columns * pixelX / getWidth();
	}

	private static final long serialVersionUID = 1L;
}