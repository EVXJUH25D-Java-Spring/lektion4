package se.deved.lektion4.todo;

// Detta är ett CUSTOM EXCEPTION - ett eget feltyp som vi kan kasta och fånga.
// Vi använder den för att tydligt signalera "vi hittade inte en todo med det ID:t"
// Genom att ha en egen exception-klass kan controllern fånga just det felet
// och returnera rätt HTTP-statuskod (404 Not Found).
// extends Exception betyder att den ärver från Java's Exception-klass.
public class TodoNotFoundException extends Exception {
    // Konstruktorn tar emot ett meddelande som förklarar vad som gick fel
    // super(message) skickar meddelandet vidare till Exception-klassens konstruktor
    public TodoNotFoundException(String message) {
        super(message);
    }
}
