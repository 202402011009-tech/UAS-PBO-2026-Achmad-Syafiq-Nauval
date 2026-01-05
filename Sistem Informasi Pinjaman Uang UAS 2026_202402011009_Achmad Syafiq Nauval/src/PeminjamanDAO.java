package GUI;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class PeminjamanDAO {

    public static void simpanPinjaman(Peminjaman p) throws Exception {

        String sql = """
            INSERT INTO peminjaman
            (nama, jumlah, lama, total, cicilan)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.nama);
            ps.setDouble(2, p.jumlah);
            ps.setInt(3, p.lama);
            ps.setDouble(4, p.total);
            ps.setDouble(5, p.cicilan);

            ps.executeUpdate();
        }
    }
}
