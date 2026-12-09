package dao;

import db.DatabaseConnection;
import model.Client;
import model.Produit;

import java.sql.*;
import java.time.LocalDate;

public class VenteDAO {

    // Authentifier ou récupérer un utilisateur par email
    public Client getClientByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM client WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Client(rs.getString("email"), rs.getString("nom"), rs.getString("role"));
            }
        }
        return null;
    }

    // Lister tous les produits (Client & Admin)
    public void afficherProduits() throws SQLException {
        String sql = "SELECT * FROM produit";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- CATALOGUE PRODUITS ---");
            while (rs.next()) {
                System.out.printf("[%s] %s - %.2f DA%n",
                        rs.getString("ref"), rs.getString("designation"), rs.getDouble("prixUnit"));
            }
        }
    }

    // Ajouter un produit (Admin uniquement)
    public void ajouterProduit(Produit p) throws SQLException {
        String sql = "INSERT INTO produit (ref, designation, prixUnit) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getRef());
            ps.setString(2, p.getDesignation());
            ps.setDouble(3, p.getPrixUnit());
            ps.executeUpdate();
            System.out.println("Produit ajouté avec succès.");
        }
    }

    // Effectuer un achat (Client)
    public void passerAchat(String emailClient, String refProduit, int qte) throws SQLException {
        String sqlPrix = "SELECT prixUnit FROM produit WHERE ref = ?";
        String sqlInsert = "INSERT INTO achat (idClient, ref, date_achat, qte, prixTotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            double prixUnit = 0;
            try (PreparedStatement ps1 = conn.prepareStatement(sqlPrix)) {
                ps1.setString(1, refProduit);
                ResultSet rs = ps1.executeQuery();
                if (rs.next()) {
                    prixUnit = rs.getDouble("prixUnit");
                } else {
                    System.out.println("Produit introuvable.");
                    return;
                }
            }

            double prixTotal = prixUnit * qte;
            try (PreparedStatement ps2 = conn.prepareStatement(sqlInsert)) {
                ps2.setString(1, emailClient);
                ps2.setString(2, refProduit);
                ps2.setDate(3, Date.valueOf(LocalDate.now()));
                ps2.setInt(4, qte);
                ps2.setDouble(5, prixTotal);
                ps2.executeUpdate();
                System.out.printf("Achat enregistré ! Total : %.2f DA%n", prixTotal);
            }
        }
    }

    // Historique d'un client précis (utilisé par le Client ET par l'Admin)
    public void afficherHistoriqueClient(String emailClient) throws SQLException {
        String sql = """
            SELECT a.numA, p.designation, a.date_achat, a.qte, a.prixTotal
            FROM achat a
            JOIN produit p ON a.ref = p.ref
            WHERE a.idClient = ?
            ORDER BY a.date_achat DESC
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailClient);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n--- HISTORIQUE D'ACHATS POUR : " + emailClient + " ---");
            while (rs.next()) {
                System.out.printf("N°%d | %s | Date: %s | Qté: %d | Total: %.2f DA%n",
                        rs.getInt("numA"),
                        rs.getString("designation"),
                        rs.getDate("date_achat"),
                        rs.getInt("qte"),
                        rs.getDouble("prixTotal"));
            }
        }
    }

    // Vue globale de tous les clients (Admin)
    public void listerTousLesClients() throws SQLException {
        String sql = "SELECT email, nom FROM client WHERE role = 'CLIENT'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- LISTE DES CLIENTS ---");
            while (rs.next()) {
                System.out.println("- " + rs.getString("nom") + " (" + rs.getString("email") + ")");
            }
        }
    }
}