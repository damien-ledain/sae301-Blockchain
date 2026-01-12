package block;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

public class Block {
	 protected String[] dateEtHeure; 
	 protected HBox contener;
	 private long date;

	 	/**
	 	 * Constructor for the Block class.
	 	 * Initializes the block by parsing the timestamp, formatting the date and time, and setting up the visual container with effects.
	 	 * @param timestampString The string representation of the timestamp.
	 	 * @throws NumberFormatException if the timestampString cannot be parsed as a long.
	 	 */
	    public Block(String timestampString) 
	    {
	    	 	date = Long.parseLong(timestampString);

	        long timestamp = Long.parseLong(timestampString);
	        Instant instant = Instant.ofEpochSecond(timestamp);

	        ZonedDateTime dateHeure = instant.atZone(ZoneId.systemDefault());

	        DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	        DateTimeFormatter formatHeure = DateTimeFormatter.ofPattern("HH'h'mm'min'ss'sec'");
	        dateEtHeure = new String[2];
	        dateEtHeure[0] = dateHeure.format(formatDate);
	        dateEtHeure[1] = dateHeure.format(formatHeure);
	        
	        contener = new HBox();
	        
	        contener.setMinHeight(100);
	        contener.setPrefWidth(700);
	        
	        DropShadow shadow = new DropShadow();
		    shadow.setRadius(25);
		    shadow.setSpread(0.1);
		    shadow.setOffsetX(0);
		    shadow.setOffsetY(8);
		    shadow.setColor(Color.rgb(0, 0, 0, 0.4));
		    contener.setEffect(shadow);
		    
		    contener.setAlignment(Pos.CENTER);

	    }
	    
	    /**
	     * Retrieves the formatted date and time.
	     * Returns an array where the first element is the date and the second is the time.
	     * @return A String array containing the formatted date and time.
	     */
	    public String[] getDateEtHeure() {
	        return dateEtHeure;
	    }
	    
	    /**
	     * Retrieves the visual container of the block.
	     * @return The HBox containing the block's UI elements.
	     */
	    public HBox getContenerBlock()
	    {
	    	return contener;
	    }
	    
	    /**
	     * Retrieves the raw timestamp of the block.
	     * @return The timestamp as a long value.
	     */
	    public long getDate()
	    {
	    		return date;
	    }
}