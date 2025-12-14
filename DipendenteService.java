import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DipendenteService {

    private static final String QUERY =
            "SELECT d.id, d.nome, d.cognome, d.email, d.stipendio, d.data_assunzione, " +
            "r.nome AS reparto, r.sede " +
            "FROM dipendenti d " +
            "JOIN reparti r ON d.reparto_id = r.id " +
            "WHERE r.sede = ?";

    public List<Dipendente> getDipendentiByCitta(String citta) {

        if (citta == null || citta.trim().isEmpty()) {
            throw new IllegalArgumentException("Errore di input");
        }

        List<Dipendente> dipendenti = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY)) {

            ps.setString(1, citta.trim());

            ResultSet rs = ps.executeQuery();

            if (!rs.isBeforeFirst()) {
                throw new RuntimeException("Errore di output");
            }

            while (rs.next()) {

                BigDecimal stipendio = rs.getBigDecimal("stipendio");

                if (stipendio.compareTo(new BigDecimal("3400")) > 0) {
                    throw new RuntimeException("Errore imprevisto durante l'elaborazione dei dati.");
                }

                Dipendente d = new Dipendente(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("cognome"),
                        rs.getString("email"),
                        stipendio,
                        rs.getDate("data_assunzione").toLocalDate(),
                        rs.getString("reparto"),
                        rs.getString("sede")
                );

                dipendenti.add(d);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Errore di connessione");
        }

        return dipendenti;
    }
}
