package sn.l3gl.biblio.dao.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface FournisseurConnexion {
    Connection getConnexion() throws SQLException;
}
