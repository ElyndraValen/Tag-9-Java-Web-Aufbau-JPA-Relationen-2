package com.fleetdata.config;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.ejb.Singleton;

/**
 * Eingebettete H2-Datenbank im Speicher, damit die Demo ohne MySQL läuft.
 * Für MySQL: in persistence.xml jta-data-source auf "jdbc/jpadb" umstellen
 * (Connection Pool im Payara anlegen, siehe README / sql/mysql-setup.sql).
 * Die Daten sind nach einem Neustart weg. MODE=LEGACY: EclipseLink erzeugt
 * für H2 noch "BIGINT IDENTITY", das H2 2.x nur im Legacy-Modus versteht.
 */
@Singleton
@DataSourceDefinition(
        name = "java:app/jdbc/tag09",
        className = "org.h2.jdbcx.JdbcDataSource",
        url = "jdbc:h2:mem:tag09;DB_CLOSE_DELAY=-1;MODE=LEGACY",
        user = "sa",
        password = "")
public class DemoDataSource {
}
