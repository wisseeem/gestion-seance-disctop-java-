package com.wissem.scgestion.services;

import com.wissem.scgestion.model.Cour;
import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.util.MyConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourService implements Services<Cour> {

    @Override
    public void add(Cour cour) {
        String sql = "INSERT INTO cour (nom, description, duree, user_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = MyConnection.getConnection().prepareStatement(sql)) {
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
        try (PreparedStatement stmt = MyConnection.getConnection().prepareStatement(sql)) {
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
        try (PreparedStatement stmt = MyConnection.getConnection().prepareStatement(sql)) {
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
        try (PreparedStatement stmt = MyConnection.getConnection().prepareStatement(sql)) {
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
        try (Statement stmt = MyConnection.getConnection().createStatement()) {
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
}
