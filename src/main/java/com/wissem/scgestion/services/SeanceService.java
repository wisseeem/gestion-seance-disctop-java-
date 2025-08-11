package com.wissem.scgestion.services;

import com.wissem.scgestion.model.Seance;
import com.wissem.scgestion.util.MyConnectionW;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeanceService implements ServicesW<Seance> {

    @Override
    public void add(Seance seance) {
        String sql = "INSERT INTO seance (cour_id, date, professeur) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, seance.getCour_id());
            stmt.setDate(2, new java.sql.Date(seance.getDate().getTime()));
            stmt.setString(3, seance.getProfesseur());

            stmt.executeUpdate();
            System.out.println("Séance ajoutée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la séance : " + e.getMessage());
        }
    }

    @Override
    public void delete(Seance seance) {
        String sql = "DELETE FROM seance WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, seance.getId());
            stmt.executeUpdate();
            System.out.println("Séance supprimée avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la séance : " + e.getMessage());
        }
    }

    @Override
    public void update(Seance seance) {
        String sql = "UPDATE seance SET cour_id = ?, date = ?, professeur = ? WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, seance.getCour_id());
            stmt.setDate(2, new java.sql.Date(seance.getDate().getTime()));
            stmt.setString(3, seance.getProfesseur());
            stmt.setInt(4, seance.getId());

            stmt.executeUpdate();
            System.out.println("Séance mise à jour avec succès !");
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la séance : " + e.getMessage());
        }
    }

    public Seance findById(int id) {
        String sql = "SELECT * FROM seance WHERE id = ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Seance(
                        rs.getInt("id"),
                        rs.getInt("cour_id"),
                        rs.getDate("date"),
                        rs.getString("professeur")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de la séance : " + e.getMessage());
        }
        return null;
    }
    @Override
    public List<Seance> getAll() {
        List<Seance> seances = new ArrayList<>();
        String sql = "SELECT * FROM seance";
        try (Statement stmt = MyConnectionW.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Seance seance = new Seance(
                        rs.getInt("id"),
                        rs.getInt("cour_id"),
                        rs.getDate("date"),
                        rs.getString("professeur")
                );
                seances.add(seance);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des séances : " + e.getMessage());
        }
        return seances;
    }

    @Override
    public List<Seance> getAllByid(int cour_id) {
        List<Seance> seances = new ArrayList<>();
        String sql = "SELECT * FROM seance WHERE cour_id= ?";
        try (PreparedStatement stmt = MyConnectionW.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, cour_id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Seance seance = new Seance(
                        rs.getInt("id"),
                        rs.getInt("cour_id"),
                        rs.getDate("date"),
                        rs.getString("professeur")
                );
                seances.add(seance);
                System.out.println(rs.getDate("date"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des séances : " + e.getMessage());
        }
        return seances;
    }
}
