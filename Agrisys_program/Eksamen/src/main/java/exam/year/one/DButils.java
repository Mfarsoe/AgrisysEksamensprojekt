/* Henrik */
package exam.year.one;

import java.io.FileInputStream;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.DateUtil;

public class DButils {
    private static Connection connection;

    private static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                if (loadJdbcDriver()) {
                    openConnection("henrikflensborg_dk_db_agrisys");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    private static boolean loadJdbcDriver() {
        try {

            // Indlæs JDBC-driveren til SQL Server
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            return true;
        } catch (ClassNotFoundException e) {
            System.out.println("Could not load JDBC driver!");
            e.printStackTrace();
            return false;
        }
    }

    // Forbindelse til databasen
    private static boolean openConnection(String databaseName) {
        String connectionString = "jdbc:sqlserver://mssql3.unoeuro.com:1433;databaseName=" + databaseName;
        // Miljøvariabel så username og password ikke er tilgængeligt og ligger på git
        String username = System.getenv("root");
        String password = System.getenv("rootPW");

        try {

            // Opret forbindelse
            connection = DriverManager.getConnection(connectionString, username, password);

            return true;
        } catch (SQLException e) {
            System.out.println("Could not connect to database!");
            e.printStackTrace();

            return false;
        }
    }

    //Import DB
    public static boolean excelUploader(String filePath) {

        try (
                FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis);
        ) {
            getConnection().setAutoCommit(false);

            // --- AnimalData upload ---
            String animalSQL = """
                INSERT INTO AnimalData (Responder, Location, Sex, StartWeight, TotalFeedIntake, EndWeight, CompletedDaysInTest)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

            PreparedStatement animalStmt = getConnection().prepareStatement(animalSQL);
            Sheet animalSheet = workbook.getSheet("Animal data");

            int animalBatchSize = 0;

            for (Row row : animalSheet) {
                if (row.getRowNum() == 0) continue;

                long responder = getLongCellValue(row.getCell(2)); // Responder
                if (responder == 0) continue;

                animalStmt.setLong(1, responder);
                animalStmt.setInt(2, getIntCellValue(row.getCell(0))); // Location
                animalStmt.setString(3, getStringCellValue(row.getCell(3))); // Sex
                animalStmt.setDouble(4, getDoubleCellValue(row.getCell(5))); // StartWeight
                animalStmt.setDouble(5, getDoubleCellValue(row.getCell(6))); // TotalFeedIntake
                animalStmt.setDouble(6, getDoubleCellValue(row.getCell(8))); // EndWeight
                animalStmt.setInt(7, getIntCellValue(row.getCell(9))); // CompletedDaysInTest

                animalStmt.addBatch();
                animalBatchSize++;

                if (animalBatchSize % 500 == 0) {
                    animalStmt.executeBatch();
                }
            }
            animalStmt.executeBatch();

            // --- VisitData upload ---
            String visitSQL = """
                INSERT INTO VisitData (Location, Responder, VisitDate, Duration, FeedAmount)
                VALUES (?, ?, ?, ?, ?)
            """;

            PreparedStatement visitStmt = getConnection().prepareStatement(visitSQL);
            Sheet visitSheet = workbook.getSheet("Visit data");

            int visitBatchSize = 0;

            for (Row row : visitSheet) {
                if (row.getRowNum() == 0) continue;

                visitStmt.setInt(1, getIntCellValue(row.getCell(1)));     // Location
                visitStmt.setLong(2, getLongCellValue(row.getCell(2)));   // Responder

                // VisitDate
                Cell visitDateCell = row.getCell(3);
                if (visitDateCell != null) {
                    if (visitDateCell.getCellType() == CellType.NUMERIC) {
                        java.util.Date javaDate = DateUtil.getJavaDate(visitDateCell.getNumericCellValue());
                        visitStmt.setDate(3, new java.sql.Date(javaDate.getTime()));
                    } else if (visitDateCell.getCellType() == CellType.STRING) {
                        try {
                            LocalDate date = LocalDate.parse(visitDateCell.getStringCellValue(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                            visitStmt.setDate(3, java.sql.Date.valueOf(date));
                        } catch (Exception e) {
                            visitStmt.setNull(3, Types.DATE);
                        }
                    } else {
                        visitStmt.setNull(3, Types.DATE);
                    }
                } else {
                    visitStmt.setNull(3, Types.DATE);
                }

                // Duration
                Cell durationCell = row.getCell(4);
                if (durationCell != null) {
                    if (durationCell.getCellType() == CellType.NUMERIC) {
                        double fractionalDay = durationCell.getNumericCellValue() % 1.0;
                        int totalSeconds = (int) Math.round(fractionalDay * 24 * 60 * 60);
                        int minutes = (totalSeconds % 3600) / 60;
                        int seconds = totalSeconds % 60;
                        visitStmt.setString(4, String.format("%02d:%02d", minutes, seconds));
                    } else if (durationCell.getCellType() == CellType.STRING) {
                        visitStmt.setString(4, durationCell.getStringCellValue());
                    } else {
                        visitStmt.setNull(4, Types.VARCHAR);
                    }
                } else {
                    visitStmt.setNull(4, Types.VARCHAR);
                }

                // FeedAmount
                visitStmt.setInt(5, getIntCellValue(row.getCell(5)));

                visitStmt.addBatch();
                visitBatchSize++;

                if (visitBatchSize % 500 == 0) {
                    visitStmt.executeBatch();
                }
            }
            visitStmt.executeBatch();

            getConnection().commit();
            System.out.println("Data uploadet OK!");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Hjælpemetoder ---
    private static long getLongCellValue(Cell cell) {
        if (cell == null) return 0;
        try {
            if (cell.getCellType() == CellType.STRING) {
                return Long.parseLong(cell.getStringCellValue().trim());
            } else if (cell.getCellType() == CellType.NUMERIC) {
                return (long) cell.getNumericCellValue();
            }
        } catch (Exception e) {
            return 0;
        }
        return 0;
    }

    private static int getIntCellValue(Cell cell) {
        if (cell == null) return 0;
        try {
            if (cell.getCellType() == CellType.STRING) {
                return Integer.parseInt(cell.getStringCellValue().trim());
            } else if (cell.getCellType() == CellType.NUMERIC) {
                return (int) cell.getNumericCellValue();
            }
        } catch (Exception e) {
            return 0;
        }
        return 0;
    }

    private static double getDoubleCellValue(Cell cell) {
        if (cell == null) return 0.0;
        try {
            if (cell.getCellType() == CellType.STRING) {
                return Double.parseDouble(cell.getStringCellValue().trim());
            } else if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getNumericCellValue();
            }
        } catch (Exception e) {
            return 0.0;
        }
        return 0.0;
    }

    private static String getStringCellValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        }
        return "";
    }


    //STORED PROCEDURES FRA ANIMALDATA

    public static List<AnimalData> getFcr() {
        List<AnimalData> fcr = new ArrayList<>();
        String sql = "EXEC GetFCR";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData data = AnimalData.builder()
                        .responder(rs.getLong("Responder"))
                        .fcr(rs.getDouble("FCR"))
                        .build();
                fcr.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fcr;
    } //den opdaterede KPI

    public static Double getAvgFcr() {
        Double avgFcr = 0.0;
        String sql = "EXEC GetAvgFcr";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                avgFcr = rs.getDouble("AvgFCR");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avgFcr;
    } //opdateret KPI

    public static List<AnimalData> getAvgFcrByLocation() {
        List<AnimalData> locationFcrList = new ArrayList<>();
        String sql = "EXEC GetAvgFcrByLocation";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData data = AnimalData.builder()
                        .location(rs.getInt("location"))
                        .fcr(rs.getDouble("AvgFCR"))
                        .build();
                locationFcrList.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locationFcrList;
    } //opdateret KPI

    public static List<AnimalData> getResponderCountByLocation() {
        List<AnimalData> locationCountList = new ArrayList<>();
        String sql = "EXEC GetResponderCountByLocation";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData data = AnimalData.builder()
                        .location(rs.getInt("location"))
                        .responderCount(rs.getInt("ResponderCount"))
                        .build();
                locationCountList.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locationCountList;
    } //opdateret KPI

    public static List<AnimalData> getAvgDailyGainPerResponder() {
        List<AnimalData> responderGainList = new ArrayList<>();
        String sql = "EXEC GetAvgDailyGainPerResponder";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData data = AnimalData.builder()
                        .responder(rs.getLong("responder"))
                        .avgDailyGain(rs.getDouble("AvgDailyGain"))
                        .build();
                responderGainList.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return responderGainList;
    } //opdateret KPI

    public static List<AnimalData> getSex() {
        List<AnimalData> sexListe = new ArrayList<>();
        String sql = "EXEC getSex";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData animal = AnimalData.builder()
                        .responder(rs.getLong("Responder"))
                        .sex(rs.getString("Sex"))
                        .build();
                sexListe.add(animal);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return sexListe;
    } //KPI

    public static Integer getPigCount() {
        Integer pigCount = 0;
        String sql = "EXEC GetPigCount";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                pigCount = rs.getInt("PigCount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return pigCount;
    } //Opdateret KPI

    public static Integer getLocationCount() {
        Integer locationCount = 0;
        String sql = "EXEC GetLocationCount";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                locationCount = rs.getInt("LocationCount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locationCount;
    } //Opdateret KPI

    public static Double getAvgWeight() {
        Double avgWeight = 0.0;
        String sql = "EXEC GetAvgWeight";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                avgWeight = rs.getDouble("AvgWeight");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avgWeight;
    } //opdateret KPI

    public static Integer getPigsAboveWeight() {
        Integer pigsAboveWeight = 0;
        String sql = "EXEC GetPigsAboveWeight";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                pigsAboveWeight = rs.getInt("PigsAboveWeight");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return pigsAboveWeight;
    } //Opdateret KPI

    public static Double getPositiveFCR() {
        Double positiveFCRPercentage = 0.0;
        String sql = "EXEC GetPositiveFCR";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                positiveFCRPercentage = rs.getDouble("PositiveFCRPercentage");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return positiveFCRPercentage;
    } //Opdateret KPI

    public static Double getNegativeFCR() {
        Double negativeFCRPercentage = 0.0;
        String sql = "EXEC GetNegativeFCR";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                negativeFCRPercentage = rs.getDouble("NegativeFCRPercentage");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return negativeFCRPercentage;
    } // Opdateret KPI

    public static List<AnimalData> getFcrDistribution() {
        List<AnimalData> fcrDistributionList = new ArrayList<>();
        String sql = "EXEC GetFcrDistribution";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql)) {

            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                AnimalData fcrData = new AnimalData.Builder()
                        .fcr(rs.getDouble("GroupedFCR"))
                        .count(rs.getInt("Count"))
                        .build();

                fcrDistributionList.add(fcrData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fcrDistributionList;
    } //Opdateret KPI

    public static List<AnimalData> getAvgDailyGainDistribution() {
        List<AnimalData> adgDistributionList = new ArrayList<>();
        String sql = "EXEC GetAvgDailyGainDistribution";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql)) {

            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                AnimalData adgData = new AnimalData.Builder()
                        .avgDailyGain(rs.getDouble("GroupedADG"))
                        .count(rs.getInt("Count"))
                        .build();

                adgDistributionList.add(adgData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return adgDistributionList;
    } //opdateret KPI

    // STORED PROCEDURES fra VISITDATA

    public static List<VisitData> getTotalFeedPrDay() {
        List<VisitData> totalFeedDayListe = new ArrayList<>();
        String sql = "EXEC GetTotalFeedPrDay";

        try (
             PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Date visitDate = rs.getDate("VisitDate");
                int totalFeedAmount = rs.getInt("TotalFeedAmount");

                VisitData vd = new VisitData.Builder()
                        .visitDate(visitDate)
                        .feedAmount(totalFeedAmount)
                        .build();

                totalFeedDayListe.add(vd);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalFeedDayListe;
    } //opdateret KPI

    public static List<VisitData> getTotalFeedPrDayPrLocation() {
        List<VisitData> totalFeedDayPrLocationListe = new ArrayList<>();
        String sql = "EXEC getTotalFeedPrDayPrLocation";

        try (
             PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Date visitDate = rs.getDate("VisitDate");
                int location = rs.getInt("Location");
                int totalFeedAmount = rs.getInt("TotalFeedAmount");

                VisitData vd = new VisitData.Builder()
                        .visitDate(visitDate)
                        .location(location)
                        .feedAmount(totalFeedAmount)
                        .build();

                totalFeedDayPrLocationListe.add(vd);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalFeedDayPrLocationListe;
    } //opdateret KPI

    public static List<VisitData> getAvgFeedPrDayPrPig() {
        List<VisitData> avgFeedPrDayPrPigListe = new ArrayList<>();
        String sql = "EXEC getAvgFeedPrDayPrPig";
        try (
             PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Date visitDate = rs.getDate("VisitDate");
                long responder = rs.getLong("Responder");
                int avgFeedAmount = rs.getInt("AvgFeedAmount");

                VisitData vd = new VisitData.Builder()
                        .visitDate(visitDate)
                        .responder(responder)
                        .feedAmount(avgFeedAmount)
                        .build();
                avgFeedPrDayPrPigListe.add(vd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return avgFeedPrDayPrPigListe;
    } //opdateret KPI

    public static List<VisitData> getTotalFeedPrDayPrPig() {
        List<VisitData> totalFeedPrDayPrPigListe = new ArrayList<>();
        String sql = "EXEC getTotalFeedPrDayPrPig";
        try (
             PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Date visitDate = rs.getDate("VisitDate");
                long responder = rs.getLong("Responder");
                int totalFeedAmount = rs.getInt("TotalFeedAmount");

                VisitData vd = new VisitData.Builder()
                        .visitDate(visitDate)
                        .responder(responder)
                        .feedAmount(totalFeedAmount)
                        .build();
                totalFeedPrDayPrPigListe.add(vd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totalFeedPrDayPrPigListe;
    } //opdateret KPI

    public static List<VisitData> getDailyVisitsByLocation() {
        List<VisitData> visitList = new ArrayList<>();
        String sql = "EXEC GetDailyVisitsByLocation";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                VisitData visit = new VisitData.Builder()
                        .visitDate(rs.getDate("VisitDate"))
                        .visitCount(rs.getInt("VisitCount"))
                        .location(rs.getInt("Location"))
                        .build();

                visitList.add(visit);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return visitList;
    } //opdateret KPI

    public static double getAvgDuration() {
        double avgDuration = 0.0;
        String sql = "EXEC GetAvgDuration";

        try (
             PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                avgDuration = rs.getDouble("AvgDurationSeconds");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avgDuration;
    } //opdateret KPI

    public static List<VisitData> getAvgDurationPrLocation() {
        List<VisitData> avgDurationPrLocationListe = new ArrayList<>();
        String sql = "EXEC GetAvgDurationPrLocation";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql)) {

            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                VisitData visit = new VisitData.Builder()
                        .location(rs.getInt("Location"))
                        .duration(String.valueOf(rs.getDouble("AvgDurationSeconds")))
                        .build();

                avgDurationPrLocationListe.add(visit);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avgDurationPrLocationListe;
    } //opdateret KPI

    public static List<VisitData> getAvgDurationPrResponder() {
        List<VisitData> avgDurationPrResponderListe = new ArrayList<>();
        String sql = "EXEC GetAvgDurationPrResponder";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql)) {

            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                VisitData visit = new VisitData.Builder()
                        .responder(rs.getLong("Responder"))
                        .duration(String.valueOf(rs.getDouble("AvgDurationSeconds")))
                        .build();

                avgDurationPrResponderListe.add(visit);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avgDurationPrResponderListe;
    } //opdaterert KPI

    public static Double getTotalFeed() {
        Double totalFeedInKg = 0.0;
        String sql = "EXEC GetTotalFeed";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                totalFeedInKg = rs.getDouble("TotalFeedInKg");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalFeedInKg;
    } //opdateret KPI

    //Advarsel KPI'er

    public static List<AnimalData> getLowFcr() {
        List<AnimalData> lowFcrList = new ArrayList<>();
        String sql = "EXEC GetLowFcr";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                AnimalData data = AnimalData.builder()
                        .responder(rs.getLong("Responder"))
                        .fcr(rs.getDouble("FCR"))
                        .build();
                lowFcrList.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lowFcrList;
    } //opdateret KPI

    public static List<VisitData> getLast3DayFeedByResponder() {
        List<VisitData> resultList = new ArrayList<>();
        String sql = "EXEC GetLast3DayFeedByResponder";
        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                VisitData data = new VisitData.Builder()
                        .responder(rs.getLong("Responder"))
                        .feedAmount(rs.getInt("Last3DaysFeed"))
                        .build();
                resultList.add(data);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultList;
    } //opdateret KPI

    public static List<VisitData> getLowFeedConsumptionPrLocation() {
        List<VisitData> getLowFeedConsumptionPrLocationListe = new ArrayList<>();
        String sql = "EXEC GetLowFeedConsumptionPrLocation";
        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                VisitData data = new VisitData.Builder()
                        .location(rs.getInt("Location"))
                        .feedAmount(rs.getInt("Last3DaysFeed"))
                        .build();
                getLowFeedConsumptionPrLocationListe.add(data);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return getLowFeedConsumptionPrLocationListe;
    } //opdateret KPI


    //HashMaps til KPI
    public static HashMap<Integer, String> getKpiTitleMap() {
        HashMap<Integer, String> kpiTitleMap = new HashMap<>();
        String sql = "{CALL GetKpiTitle}";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs =  statement.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("KPI");
                String name = rs.getString("Name");
                kpiTitleMap.put(id, name);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return kpiTitleMap;
    }

    public static HashMap<Integer, Boolean> getKpiEnabledMap() {
        HashMap<Integer, Boolean> kpiEnabledMap = new HashMap<>();
        String sql = "{CALL GetKpiEnabledStatus}";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql);
             ResultSet rs =  statement.executeQuery())
        {

            while (rs.next()) {
                int kpiId = rs.getInt("KPI");
                boolean isEnabled = rs.getBoolean("Enabled");
                kpiEnabledMap.put(kpiId, isEnabled);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return kpiEnabledMap;
    }

    public static void updateKpiStatus(HashMap<Integer, Boolean> kpiStatusMap) {
        String sql = "{CALL UpdateKpiEnabledStatus(?, ?)}";

        try (
             PreparedStatement statement = getConnection().prepareStatement(sql))

        {
            for (Map.Entry<Integer, Boolean> entry : kpiStatusMap.entrySet()) {
                statement.setInt(1, entry.getKey());
                statement.setBoolean(2, entry.getValue());
                statement.addBatch();
            }

            statement.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //PasswordHash ud fra username
    public static String getPasswordHash(String username) {
        String passwordHash = null;

        try {
            String sql = "{call GetPasswordHash(?)}";
            CallableStatement stmt = getConnection().prepareCall(sql);
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                passwordHash = rs.getString("PasswordHash");
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return passwordHash;
    }

}

