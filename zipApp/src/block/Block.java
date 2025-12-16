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
	    
	    public String[] getDateEtHeure() {
	        return dateEtHeure;
	    }
	    
	    public HBox getContenerBlock()
	    {
	    	return contener;
	    }
	    
	    public long getDate()
	    {
	    		return date;
	    }
}
