/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.Pemasukan;
import view.pemasukanView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 *
 * @author aisya
 */
public class pemasukanController {

    private static final String BASE_URL = "http://localhost:8080/api/pemasukan";

    private final pemasukanView view;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public pemasukanController(pemasukanView view) {
        this.view = view;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();

        loadTable();

        view.addSimpanListener(e -> simpanPemasukan());
        view.addHapusListener(e -> hapusPemasukan());
    }

    private void simpanPemasukan() {
        try {
            String namaBarang = view.getTextNamaBarang().getText().trim();
            String jumlahText = view.getTextJumlah().getText().trim();
            String hargaText = view.getTextHarga().getText().trim();
            String metodePembayaran = view.getTextMetodePembayaran().getText().trim();

            if (namaBarang.isEmpty() || jumlahText.isEmpty() || hargaText.isEmpty() || metodePembayaran.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Semua data harus diisi!");
                return;
            }

            int jumlah = Integer.parseInt(jumlahText);
            int harga = Integer.parseInt(hargaText);

            if (jumlah <= 0 || harga < 0) {
                JOptionPane.showMessageDialog(view, "Jumlah harus lebih dari 0 dan harga tidak boleh negatif!");
                return;
            }

            Pemasukan pemasukan = new Pemasukan(namaBarang, jumlah, harga, metodePembayaran);
            String jsonBody = objectMapper.writeValueAsString(pemasukan);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201 || response.statusCode() == 200) {
                JOptionPane.showMessageDialog(view, "Data pemasukan berhasil disimpan!");
                kosongkanForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(view, "Data pemasukan gagal disimpan! (Status: " + response.statusCode() + ")");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "Jumlah dan harga harus berupa angka!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal terhubung ke server Backend: " + e.getMessage());
        }
    }

    private void hapusPemasukan() {
        int selectedRow = view.getTable().getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(view, "Pilih data yang ingin dihapus!");
            return;
        }

        int modelRow = view.getTable().convertRowIndexToModel(selectedRow);
        int idPemasukan = Integer.parseInt(view.getTableModel().getValueAt(modelRow, 0).toString());

        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Apakah kamu yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/" + idPemasukan))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 204 || response.statusCode() == 200) {
                JOptionPane.showMessageDialog(view, "Data pemasukan berhasil dihapus!");
                loadTable();
            } else {
                JOptionPane.showMessageDialog(view, "Data gagal dihapus atau tidak ditemukan!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal terhubung ke server Backend: " + e.getMessage());
        }
    }

    private void loadTable() {
        DefaultTableModel tableModel = view.getTableModel();
        tableModel.setRowCount(0);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<Pemasukan> daftarPemasukan = objectMapper.readValue(
                        response.body(),
                        new TypeReference<List<Pemasukan>>() {
                }
                );

                for (Pemasukan p : daftarPemasukan) {
                    tableModel.addRow(new Object[]{
                        p.getIdPemasukan(),
                        p.getNamaBarang(),
                        p.getJumlah(),
                        p.getHarga(),
                        p.getMetodePembayaran()
                    });
                }
            } else {
                JOptionPane.showMessageDialog(view, "Gagal memuat data! (Status: " + response.statusCode() + ")");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Gagal terhubung ke server Backend: " + e.getMessage());
        }
    }

    private void kosongkanForm() {
        view.getTextNamaBarang().setText("");
        view.getTextJumlah().setText("");
        view.getTextHarga().setText("");
        view.getTextMetodePembayaran().setText("");
    }
}
