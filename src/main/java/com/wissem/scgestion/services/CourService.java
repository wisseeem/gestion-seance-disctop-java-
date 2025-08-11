package com.wissem.scgestion.services;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.util.MyConnectionW;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourService implements ServicesW<Cour> {

    @Override
    public void add(Cour cour) {
        String sql = "INSERT INTO cour (nom, description, duree, user_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setString(1, cour.getNom());
            stmt.setString(2, cour.getDescription());
            stmt.setString(3, cour.getDuree());
            stmt.setInt(4, cour.getUser_id());

            stmt.executeUpdate();
            System.out.println("Cours ajouté avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du cours : " + e.getMessage());
        }
    }

    @Override
    public void delete(Cour cour) {
        String sql = "DELETE FROM cour WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, cour.getId());
            stmt.executeUpdate();
            System.out.println("Cours supprimé avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du cours : " + e.getMessage());
        }
    }

    @Override
    public void update(Cour cour) {
        String sql = "UPDATE cour SET nom = ?, description = ?, duree = ?, user_id = ? WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setString(1, cour.getNom());
            stmt.setString(2, cour.getDescription());
            stmt.setString(3, cour.getDuree());
            stmt.setInt(4, cour.getUser_id());
            stmt.setInt(5, cour.getId());

            stmt.executeUpdate();
            System.out.println("Cours mis à jour avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du cours : " + e.getMessage());
        }
    }

    public Cour findById(int id) {
        String sql = "SELECT * FROM cour WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Cour(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getString("duree"),
                        rs.getInt("user_id")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du cours : " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Cour> getAll() {
        List<Cour> cours = new ArrayList<>();
        String sql = "SELECT * FROM cour";
        try (Statement stmt = MyConnectionW.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Cour cour = new Cour(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getString("duree"),
                        rs.getInt("user_id")
                );
                cours.add(cour);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des cours : " + e.getMessage());
        }
        return cours;
    }
    @Override
    public List<Seance> getAllByid(int cour_id){
        return null;
    }

    public boolean ajouteraufavoris(int id_user,int id_cour){
        String sql = "INSERT INTO cour_favoris (id_user, id_cour) VALUES (?, ?)";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1,id_user);
            stmt.setInt(2, id_cour);


            stmt.executeUpdate();
            System.out.println("Cours ajouté au favoris avec succès !");
            return true;
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du cours au favoris : " + e.getMessage());
            return false ;
        }
    }
    public List<Cour> getFavorisCours(int id_user) {
        List<Cour> coursFavoris = new ArrayList<>();
        String sql = "SELECT c.* FROM cour c JOIN cour_favoris cf ON c.id = cf.id_cour WHERE cf.id_user = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id_user);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Cour cour = new Cour(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getString("duree"),
                        rs.getInt("user_id")
                );
                coursFavoris.add(cour);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des cours favoris : " + e.getMessage());
        }
        return coursFavoris;
    }
}
