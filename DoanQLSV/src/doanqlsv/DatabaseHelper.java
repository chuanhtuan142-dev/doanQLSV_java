package doanqlsv;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DatabaseHelper {

    private static final String FILE_NAME = "sinhvien_data.txt";

    private static class StudentRecord {
        String maSV;
        String hoTen;
        String ngaySinh;
        String gioiTinh;
        String lop;
        String diemTB;

        StudentRecord(String maSV, String hoTen, String ngaySinh, String gioiTinh, String lop, String diemTB) {
            this.maSV = maSV;
            this.hoTen = hoTen;
            this.ngaySinh = ngaySinh;
            this.gioiTinh = gioiTinh;
            this.lop = lop;
            this.diemTB = diemTB;
        }
    }

    private static synchronized List<StudentRecord> readAll() {
        List<StudentRecord> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return list;
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 6) {
                    list.add(new StudentRecord(
                            unescape(parts[0]),
                            unescape(parts[1]),
                            unescape(parts[2]),
                            unescape(parts[3]),
                            unescape(parts[4]),
                            unescape(parts[5])
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    private static synchronized void writeAll(List<StudentRecord> list) throws SQLException {
        File file = new File(FILE_NAME);
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (StudentRecord r : list) {
                bw.write(
                        escape(r.maSV) + "|"
                        + escape(r.hoTen) + "|"
                        + escape(r.ngaySinh) + "|"
                        + escape(r.gioiTinh) + "|"
                        + escape(r.lop) + "|"
                        + escape(r.diemTB)
                );
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SQLException("Khong ghi duoc file du lieu: " + e.getMessage(), e);
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ").replace("\r", "");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                sb.append(s.charAt(i + 1));
                i++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static Connection getConnection() {
        try {
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("prepareStatement".equals(name) && args != null && args.length >= 1) {
                            return createPreparedStatement(String.valueOf(args[0]));
                        }
                        if ("close".equals(name) || "isClosed".equals(name)) {
                            return "isClosed".equals(name) ? Boolean.FALSE : null;
                        }
                        if ("isValid".equals(name)) {
                            return Boolean.TRUE;
                        }
                        return defaultValue(method.getReturnType());
                    }
            );
        } catch (Exception e) {
            return null;
        }
    }

    private static PreparedStatement createPreparedStatement(String sql) {
        final String upper = sql.trim().toUpperCase();
        final List<Object> params = new ArrayList<>();

        return (PreparedStatement) java.lang.reflect.Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.startsWith("set") && args != null && args.length >= 2) {
                        int idx = (Integer) args[0];
                        while (params.size() < idx) {
                            params.add(null);
                        }
                        params.set(idx - 1, args[1]);
                        return null;
                    }
                    if ("executeQuery".equals(name)) {
                        return executeSelect(sql, params);
                    }
                    if ("executeUpdate".equals(name)) {
                        return executeModify(upper, params);
                    }
                    if ("close".equals(name)) {
                        return null;
                    }
                    return defaultValue(method.getReturnType());
                }
        );
    }

    private static int executeModify(String upperSql, List<Object> params) throws SQLException {
        List<StudentRecord> list = readAll();

        if (upperSql.startsWith("INSERT")) {
            String maSV = str(params, 0);
            for (StudentRecord r : list) {
                if (r.maSV.equalsIgnoreCase(maSV)) {
                    throw new SQLException("Trung MaSV: " + maSV);
                }
            }
            list.add(new StudentRecord(
                    maSV,
                    str(params, 1),
                    str(params, 2),
                    str(params, 3),
                    str(params, 4),
                    str(params, 5)
            ));
            writeAll(list);
            return 1;
        }

        if (upperSql.startsWith("UPDATE")) {
            String maSV = str(params, 5);
            for (StudentRecord r : list) {
                if (r.maSV.equals(maSV)) {
                    r.hoTen = str(params, 0);
                    r.ngaySinh = str(params, 1);
                    r.gioiTinh = str(params, 2);
                    r.lop = str(params, 3);
                    r.diemTB = str(params, 4);
                    writeAll(list);
                    return 1;
                }
            }
            return 0;
        }

        if (upperSql.startsWith("DELETE")) {
            String maSV = str(params, 0);
            boolean removed = list.removeIf(r -> r.maSV.equals(maSV));
            if (removed) {
                writeAll(list);
                return 1;
            }
            return 0;
        }

        return 0;
    }

    private static ResultSet executeSelect(String sql, List<Object> params) {
        List<StudentRecord> source = readAll();
        List<StudentRecord> filtered = new ArrayList<>();

        String upper = sql.toUpperCase();
        if (upper.contains("WHERE") && !params.isEmpty()) {
            String rawPattern = str(params, 0).replace("%", "").trim().toLowerCase();
            for (StudentRecord r : source) {
                if (r.maSV.toLowerCase().contains(rawPattern) || r.hoTen.toLowerCase().contains(rawPattern)) {
                    filtered.add(r);
                }
            }
        } else {
            filtered.addAll(source);
        }

        List<String> cols = extractSelectColumns(sql);
        final int[] cursor = {-1};

        return (ResultSet) java.lang.reflect.Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("next".equals(name)) {
                        cursor[0]++;
                        return cursor[0] < filtered.size();
                    }
                    if ("getString".equals(name) && args != null && args.length >= 1) {
                        if (cursor[0] < 0 || cursor[0] >= filtered.size()) {
                            return null;
                        }
                        StudentRecord rec = filtered.get(cursor[0]);
                        Object key = args[0];
                        String colName;
                        if (key instanceof Integer) {
                            int i = (Integer) key - 1;
                            colName = (i >= 0 && i < cols.size()) ? cols.get(i) : "";
                        } else {
                            colName = String.valueOf(key);
                        }
                        return getFieldByColumn(rec, colName);
                    }
                    if ("close".equals(name)) {
                        return null;
                    }
                    return defaultValue(method.getReturnType());
                }
        );
    }

    private static List<String> extractSelectColumns(String sql) {
        List<String> cols = new ArrayList<>();
        Matcher m = Pattern.compile("(?is)SELECT\\s+(.*?)\\s+FROM").matcher(sql);
        if (m.find()) {
            for (String part : m.group(1).split(",")) {
                cols.add(part.trim());
            }
        }
        return cols;
    }

    private static String getFieldByColumn(StudentRecord r, String col) {
        switch (col.trim().toLowerCase()) {
            case "masv":
                return r.maSV;
            case "hoten":
                return r.hoTen;
            case "ngaysinh":
                return r.ngaySinh;
            case "gioitinh":
                return r.gioiTinh;
            case "lop":
                return r.lop;
            case "diemtb":
                return r.diemTB;
            default:
                return "";
        }
    }

    private static String str(List<Object> params, int idx) {
        if (idx < 0 || idx >= params.size() || params.get(idx) == null) {
            return "";
        }
        return String.valueOf(params.get(idx));
    }

    private static Object defaultValue(Class<?> returnType) {
        if (returnType == boolean.class) return false;
        if (returnType == byte.class) return (byte) 0;
        if (returnType == short.class) return (short) 0;
        if (returnType == int.class) return 0;
        if (returnType == long.class) return 0L;
        if (returnType == float.class) return 0f;
        if (returnType == double.class) return 0d;
        if (returnType == char.class) return '\0';
        return null;
    }
}