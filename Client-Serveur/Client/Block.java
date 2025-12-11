import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class Block {

    protected String[] dateEtHeure; 
    protected long date;

    public Block(String timestampString) 
    {
        date = Long.parseLong(timestampString);

        Instant instant = Instant.ofEpochSecond(date);
        ZonedDateTime dateHeure = instant.atZone(ZoneId.systemDefault());

        DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatHeure = DateTimeFormatter.ofPattern("HH'h'mm'min'ss'sec'");

        dateEtHeure = new String[2];
        dateEtHeure[0] = dateHeure.format(formatDate);
        dateEtHeure[1] = dateHeure.format(formatHeure);
    }

    public String[] getDateEtHeure() {
        return dateEtHeure;
    }

    public long getDate() {
        return date;
    }
}
