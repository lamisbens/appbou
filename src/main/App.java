package main;

import dao.VenteDAO;
import java.util.Scanner;
import model.Client;
import model.Produit;

public class App {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        VenteDAO dao = new VenteDAO();

        try {
            System.out.print("Entrez votre email de connexion : ");
            String email = sc.nextLine();
            Client user = dao.getClientByEmail(email);

            if (user == null) {
                System.out.println("Utilisateur non trouvé.");
                return;
            }

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                int choix;
                do {
                    System.out.println("\n=== MENU ADMINISTRATION ===");
                    System.out.println("1. Voir les produits");
                    System.out.println("2. Ajouter un produit");
                    System.out.println("3. Voir la liste des clients");
                    System.out.println("4. Voir le côté client (historique d'un client)");
                    System.out.println("0. Quitter");
                    System.out.print("Votre choix : ");
                    choix = Integer.parseInt(sc.nextLine());

                    switch (choix) {
                        case 1 -> dao.afficherProduits();
                        case 2 -> {
                            System.out.print("Réf : "); String ref = sc.nextLine();
                            System.out.print("Désignation : "); String des = sc.nextLine();
                            System.out.print("Prix unitaire : "); double prix = Double.parseDouble(sc.nextLine());
                            dao.ajouterProduit(new Produit(ref, des, prix));
                        }
                        case 3 -> dao.listerTousLesClients();
                        case 4 -> {
                            System.out.print("Email du client à inspecter : ");
                            String cible = sc.nextLine();
                            dao.afficherHistoriqueClient(cible);
                        }
                    }
                } while (choix != 0);

            } else {
                int choix;
                do {
                    System.out.println("\n=== MENU CLIENT (" + user.getNom() + ") ===");
                    System.out.println("1. Voir le catalogue");
                    System.out.println("2. Acheter un produit");
                    System.out.println("3. Mon historique d'achats");
                    System.out.println("0. Quitter");
                    System.out.print("Votre choix : ");
                    choix = Integer.parseInt(sc.nextLine());

                    switch (choix) {
                        case 1 -> dao.afficherProduits();
                        case 2 -> {
                            System.out.print("Réf du produit : "); String ref = sc.nextLine();
                            System.out.print("Quantité : "); int qte = Integer.parseInt(sc.nextLine());
                            dao.passerAchat(user.getEmail(), ref, qte);
                        }
                        case 3 -> dao.afficherHistoriqueClient(user.getEmail());
                    }
                } while (choix != 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}