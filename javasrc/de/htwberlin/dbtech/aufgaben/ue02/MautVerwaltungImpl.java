package de.htwberlin.dbtech.aufgaben.ue02;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import de.htwberlin.dbtech.exceptions.DataException;

/**
 * Die Klasse realisiert die Mautverwaltung.
 * 
 * @author Patrick Dohmeier
 */
public class MautVerwaltungImpl implements IMautVerwaltung {

	private static final Logger L = LoggerFactory.getLogger(MautVerwaltungImpl.class);
	private Connection connection;

	@Override
	public void setConnection(Connection connection) {
		this.connection = connection;
	}

	private Connection getConnection() {
		if (connection == null) {
			throw new DataException("Connection not set");
		}
		return connection;
	}

	@Override
	public String getStatusForOnBoardUnit(long fzg_id) {
		// TODO Auto-generated method stub

		PreparedStatement preparedstatement = null;
		ResultSet resultSet = null;
		String query = "SELECT STATUS FROM FAHRZEUGGERAT WHERE FZG_ID = ?";
		String res = "";
		try {

			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setLong(1, fzg_id);
			resultSet = preparedstatement.executeQuery();
			if (resultSet.next()) {
				res = resultSet.getString("STATUS");
			}
		} catch (SQLException exp) {
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}
		return res;
	}

	@Override
	public int getUsernumber(int maut_id) {
		// TODO Auto-generated method stub

		PreparedStatement preparedstatement = null;
		ResultSet resultSet = null;
		String query = """
             SELECT n.nutzer_id
             FROM mauterhebung m
             JOIN fahrzeuggerat fg ON m.fzg_id = fg.fzg_id
             JOIN fahrzeug f ON fg.fz_id = f.fz_id
             JOIN nutzer n ON f.nutzer_id = n.nutzer_id
             WHERE m.maut_id = ?
             """;
		int nutzer_ID = 0;

		try {

			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setInt(1,maut_id);

			resultSet =preparedstatement.executeQuery();
			if(resultSet.next()){
				nutzer_ID = resultSet.getInt("nutzer_id");
			}
		} catch(SQLException exp){
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}

		return nutzer_ID; // return 0 geht auch
	}

	@Override
	public void registerVehicle(long fz_id, int sskl_id, int nutzer_id, String kennzeichen, String fin, int achsen,
			int gewicht, String zulassungsland) {
		// TODO Auto-generated method stub

		PreparedStatement preparedstatement = null;
		String query = "INSERT INTO FAHRZEUG (FZ_ID, SSKL_ID, NUTZER_ID, KENNZEICHEN, FIN, ACHSEN, GEWICHT, ANMELDEDATUM, ZULASSUNGSLAND) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try {
			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setLong(1, fz_id);
			preparedstatement.setInt(2, sskl_id);
			preparedstatement.setInt(3, nutzer_id);
			preparedstatement.setString(4, kennzeichen);
			preparedstatement.setString(5, fin);
			preparedstatement.setInt(6, achsen);
			preparedstatement.setInt(7, gewicht);
			preparedstatement.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
			preparedstatement.setString(9, zulassungsland);
			preparedstatement.executeUpdate();
		} catch (SQLException exp) {
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}

	}

	@Override
	public void updateStatusForOnBoardUnit(long fzg_id, String status) {
		// TODO Auto-generated method stub

		PreparedStatement preparedstatement = null;
		String query = "UPDATE FAHRZEUGGERAT SET STATUS = ? WHERE FZG_ID = ?";
		try {
			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setString(1, status);
			preparedstatement.setLong(2, fzg_id);
			preparedstatement.executeUpdate();
		} catch (SQLException exp) {
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}

	}

	@Override
	public void deleteVehicle(long fz_id) {
		// TODO Auto-generated method stub

		PreparedStatement preparedstatement = null;
		String query = "DELETE FROM FAHRZEUG WHERE FZ_ID = ?";
		try {
			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setLong(1, fz_id);
			preparedstatement.executeUpdate();
		} catch (SQLException exp) {
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}

	}

	@Override
	public List<Mautabschnitt> getTrackInformations(String abschnittstyp) {
		// TODO Auto-generated method stub
		PreparedStatement preparedstatement = null;
		ResultSet resultSet = null;
		String query = "SELECT * FROM MAUTABSCHNITT WHERE ABSCHNITTSTYP = ?";
		List<Mautabschnitt> abschnitte = new ArrayList<>();
		try {
			preparedstatement = getConnection().prepareStatement(query);
			preparedstatement.setString(1, abschnittstyp);
			resultSet = preparedstatement.executeQuery();
			while (resultSet.next()) {
				Mautabschnitt a = new Mautabschnitt(
						resultSet.getInt("ABSCHNITTS_ID"),
						resultSet.getInt("LAENGE"),
						resultSet.getString("ABSCHNITTSTYP"),
						resultSet.getString("NAME"),
						resultSet.getString("START_KOORDINATE"),
						resultSet.getString("ZIEL_KOORDINATE"));
				abschnitte.add(a);
			}
		} catch (SQLException exp) {
			throw new RuntimeException(exp);
		} catch (NullPointerException exp) {
			throw new RuntimeException(exp);
		}
		return abschnitte;
	}

	/*  Aus der Übung!
	@Override
	public List<Mautabschnitt> getTrackInformations(String abschnittstyp) {
		List<Mautabschnitt> m = new ArrayList<Mautabschnitt>();
		m.add(null);
		return null;
	}
	 */

}
