/* Martin */
//***********************************************************************************************//
// Model klasse til oversættelse fra AnimalData/VisitData til diverse DTO'er.
// AnimalData/VisitData bliver hentet fra databasen, med de specifikke data vi ønsker til de pågældende KPI'er.
// DTO'er består af forskellige elementer der undersøtter den visuelle representation af data.
// Model sørger for opsætningen af hvert enkelt KPI, og bruges af GUIController i samarbejde med ViewFactory.
//***********************************************************************************************//

package exam.year.one;

import javafx.collections.FXCollections;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Model {
    // Hashmaps til at holde styr på hvilke KPI'er der er aktiverede og deres titler.
    private HashMap<Integer, Boolean> isEnabledMap;
    private HashMap<Integer, String> kpiTitleMap;

    //Public Constructor
    public Model(){
        // Initialiserer hashmaps med data hentet fra database
        isEnabledMap = DButils.getKpiEnabledMap();
        kpiTitleMap = DButils.getKpiTitleMap();
    }

    //KPI 1 - FCR per pig - LineDTO med scroll
    public DataTransferObject getFcrDTO() {
        // Opret DTO
        LineDTO dto = new LineDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_FCR_PER_PIG);
        dto.title = kpiTitleMap.get(KPIID.KPI_FCR_PER_PIG);

        // Vis data med scroll
        dto.scroll = true;

        // X-Y Labels
        dto.xLabel = "Pigs";
        dto.yLabel = "Feed Consumption Ratio";

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Henter data fra database: FCR for hver gris
        List<AnimalData> animalDataList = DButils.getFcr();

        // Fylder dataserien med data fra animalDataList
        for (AnimalData animalData : animalDataList) {
            if (animalData.getResponder() != null && animalData.getFcr() != null) {
                series.getData().add(new XYChart.Data<>(String.valueOf(animalData.getResponder()), animalData.getFcr()));
            }
        }
        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    // KPI 2 - Average FCR - LabelDTO
    public DataTransferObject getAvgFcrDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_FCR);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_FCR);

        // Hent data fra database: Gennemsnit FCR
        dto.val = String.valueOf(DButils.getAvgFcr());

        return dto;
    }

    // KPI 3 - FCR per location - BarDTO
    public DataTransferObject getFcrPrLocationDTO() {
        // Opret DTO
        BarDTO dto = new BarDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_FCR_PER_LOCATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_FCR_PER_LOCATION);
        // X-Y Labels
        dto.xLabel = "Location";
        dto.yLabel = "Feed Consumption Ratio";

        // Opret dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: FCR pr lokation
        List<AnimalData> avgFcrByLocationList = DButils.getAvgFcrByLocation();

        // Fylder dataserien med data fra avgFcrByLocationList
        for (AnimalData animalData : avgFcrByLocationList) {
            if (animalData.getFcr() != null) {
                series.getData().add(new XYChart.Data<>(
                        String.valueOf(animalData.getLocation()), animalData.getFcr()));
            }
        }

        // Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //Kpi 4 - Pigs per location - BarDTO
    public DataTransferObject getResponderCountByLocationDTO() {
        // Opret DTO
        BarDTO dto = new BarDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_PIGS_PER_LOCATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_PIGS_PER_LOCATION);
        // X-Y Labels
        dto.xLabel = "Location";
        dto.yLabel = "Pig Count";

        // Opret dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Grise per lokation
        List<AnimalData> responderCountList = DButils.getResponderCountByLocation();

        // Fylder dataserien med data fra responderCountList
        for (AnimalData animalData : responderCountList) {
            if (animalData.getResponderCount() != null) {
                series.getData().add(new XYChart.Data<>(
                        String.valueOf(animalData.getLocation()), animalData.getResponderCount()));
            }
        }

        // Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 5 - Daily gain per pig - BarDTO
    public DataTransferObject getAvgDailyGainPerResponderDTO(){
        // Opret DTO
        LineDTO dto = new LineDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_DAILY_GAIN_PER_PIG);
        dto.title = kpiTitleMap.get(KPIID.KPI_DAILY_GAIN_PER_PIG);

        // X-Y Labels
        dto.xLabel = "Pigs";
        dto.yLabel = "Daily Gain";

        // Vis data med scroll
        dto.scroll = true;

        // Opret dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Daglig vægtforøgelse per gris
        List<AnimalData> avgDailyGainList = DButils.getAvgDailyGainPerResponder();

        // Fylder dataserien med data fra avgDailyGainList
        for (AnimalData animalData : avgDailyGainList) {
            if (animalData.getResponder() != null) {
                series.getData().add(new XYChart.Data<>(
                        String.valueOf(animalData.getResponder()), animalData.getAvgDailyGain()));
            }
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 6 - Sex - PieChart
    public DataTransferObject getSexDTO() {
        // Opret DTO
        PieDTO dto = new PieDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_SEX_DISTRIBUTION);
        dto.title = kpiTitleMap.get(KPIID.KPI_SEX_DISTRIBUTION);

        // Initialisér datastrukturen til PieChart med en observerbar liste
        dto.data = FXCollections.observableArrayList();

        // Hent data fra database: Grisekøn
        List<AnimalData> animals = DButils.getSex();

        // Kortlægning af køn -> antal
        Map<String, Integer> sexCount = new HashMap<>();

        // Gennemgå alle dyr og tæl hvor mange der er af hvert køn
        for (AnimalData animalData : animals) {
            String sex = animalData.getSex();

            // Hvis køn er null eller tomt, kategoriseres det som "Unknown"
            if (sex == null || sex.trim().isEmpty()) {
                sex = "Unknown";
            }

            // Opdater tælleren for det pågældende køn
            sexCount.put(sex, sexCount.getOrDefault(sex, 0) + 1);
        }

        // Konvertér kortet til PieChart-data (ét segment per køn)
        for (Map.Entry<String, Integer> entry : sexCount.entrySet()) {
            dto.data.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        return dto;
    }

    //KPI 7 - Total feed per day - Line
    public DataTransferObject getTotalFeedPrDayDTO() {
        // Opret DTO
        LineDTO dto = new LineDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_TOTAL_FEED_PER_DAY);
        dto.title = kpiTitleMap.get(KPIID.KPI_TOTAL_FEED_PER_DAY);

        // X-Y Labels
        dto.xLabel = "Day";
        dto.yLabel = "Total Feed";

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Total fodder per dag
        List<VisitData> feedPerDay = DButils.getTotalFeedPrDay();

        // Fylder dataserien med data fra feedPerDay
        for (VisitData visitData : feedPerDay) {
            if (visitData.getVisitDate() != null) {
                // Konverter datoen til en streng og tilføj værdien til serien
                series.getData().add(
                        new XYChart.Data<>(String.valueOf(visitData.getVisitDate()), visitData.getFeedAmount())
                );
            }
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 8 - Total feed per location per day - Line
    public DataTransferObject getFeedLineDTO() {
        // Opret DTO
        LineDTO dto = new LineDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_FEED_PER_DAY_PER_LOCATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_FEED_PER_DAY_PER_LOCATION);

        // X-Y Labels
        dto.xLabel = "Date";
        dto.yLabel = "Feed Amount";

        // ArrayListe initialiseres
        dto.data = new ArrayList<>();

        // Hent data fra database: Total fodder per dag per lokation
        List<VisitData> feedDataList = DButils.getTotalFeedPrDayPrLocation();

        // Brug TreeSet til at holde datoerne sorteret og uden dubletter
        Set<LocalDate> uniqueDates = new TreeSet<>();

        // Map til at gemme foderdata fordelt på lokation og dato
        Map<Integer, Map<LocalDate, Integer>> locationDataMap = new HashMap<>();

        // Gennemløb alle besøgsdata og organiser dem efter lokation og dato
        for (VisitData visit : feedDataList) {
            int location = visit.getLocation(); // Lokations-ID
            LocalDate date = visit.getVisitDate().toLocalDate(); // Dato for besøg
            int feedAmount = visit.getFeedAmount(); // Fodermængde

            uniqueDates.add(date); // Tilføj dato til sættet af unikke datoer

            // Indsæt fodermængde i kortet, initialiser hvis nødvendigt
            locationDataMap
                    .computeIfAbsent(location, k -> new HashMap<>())
                    .put(date, feedAmount);
        }

        // Formatter til at konvertere datoer til strenge i format yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Lav liste over de sorterede datoer i tekstformat
        List<String> sortedDateStrings = uniqueDates.stream()
                .map(formatter::format)
                .collect(Collectors.toList());

        // For hver lokation, opret en dataserie til grafen
        for (Map.Entry<Integer, Map<LocalDate, Integer>> entry : locationDataMap.entrySet()) {
            int location = entry.getKey();
            Map<LocalDate, Integer> feedByDate = entry.getValue();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(String.valueOf(location)); // Brug lokations-ID som serienavn

            // Tilføj datapunkter for hver dato (inkl. 0 hvis der mangler data for den dato)
            for (LocalDate date : uniqueDates) {
                String dateStr = formatter.format(date);
                int value = feedByDate.getOrDefault(date, 0); // Standard 0 hvis ingen data
                series.getData().add(new XYChart.Data<>(dateStr, value));
            }

            // Tilføj serien til DTO’en
            dto.data.add(series);
        }

        // Returnér DTO med alle dataserier
        return dto;
    }

    //KPI 9 - Average feed per visit per day per pig - Combo
    public DataTransferObject getAvgFeedPrDayPrPigDTO() {
        // Opret DTO
        ComboDTO dto = new ComboDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_FEED_PER_DAY_PER_PIG);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_FEED_PER_DAY_PER_PIG);

        // X-Y Labels
        dto.xLabel = "Date";
        dto.yLabel = "Avg Feed Amount";

        // Tekst til combo-boksen
        dto.comboText = "Select Pig ";

        // Vis data som søjlediagram
        dto.bar = true;

        // Initialisér lister til data og navne i combo-box
        dto.data = new ArrayList<>();
        dto.comboNames = new ArrayList<>();

        // Hent data fra database: Gennemsnit fodder per dag per gris
        List<VisitData> feedDataList = DButils.getAvgFeedPrDayPrPig();

        // Kortlægning fra grisens ID (responder) til dataserie
        Map<Long, XYChart.Series<String, Number>> seriesByResponder = new HashMap<>();

        // Gennemløb foderdata og byg dataserier
        for (VisitData vd : feedDataList) {
            long responder = vd.getResponder(); // Grisens ID
            String dateStr = vd.getVisitDate().toString(); // Dato som streng
            int avgFeed = vd.getFeedAmount(); // Gennemsnitlig fodermængde

            // Find eksisterende serie eller opret ny for gris
            XYChart.Series<String, Number> series = seriesByResponder.computeIfAbsent(responder, id -> {
                XYChart.Series<String, Number> s = new XYChart.Series<>();
                s.setName("" + id); // Navngiv serien med grisens ID
                return s;
            });

            // Tilføj datapunkt til serien
            series.getData().add(new XYChart.Data<>(dateStr, avgFeed));
        }

        // Tilføj alle dataserier til DTO’en
        dto.data.addAll(seriesByResponder.values());

        // Tilføj grisens ID’er til combo-boxen
        for (Long responderId : seriesByResponder.keySet()) {
            dto.comboNames.add("" + responderId);
        }

        return dto;
    }

    //KPI 10 - Feed per day per pig - Combo
    public DataTransferObject getTotalFeedPrDayPrPigDTO() {
        // Opret DTO
        ComboDTO dto = new ComboDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_TOTAL_FEED_PER_DAY_PER_PIG);
        dto.title = kpiTitleMap.get(KPIID.KPI_TOTAL_FEED_PER_DAY_PER_PIG);

        // X-Y Labels
        dto.xLabel = "Date";
        dto.yLabel = "Total Feed";

        // Vis data som søjlediagram
        dto.bar = true;

        // Tekst til combo-box
        dto.comboText = "Select Pig ";

        // Initialisér lister til data og navne i combo-box
        dto.comboNames = new ArrayList<>();
        dto.data = new ArrayList<>();

        // Hent data fra databasen: total fodermængde pr. dag pr. gris
        List<VisitData> feedDataList = DButils.getTotalFeedPrDayPrPig();

        // Kortlægning: gris-ID (responder) -> dataserie
        Map<Long, XYChart.Series<String, Number>> seriesByResponder = new HashMap<>();

        // Byg dataserier for hver gris
        for (VisitData vd : feedDataList) {
            long responder = vd.getResponder();             // Grisens ID
            String dateStr = vd.getVisitDate().toString();  // Dato som tekst
            int totalFeed = vd.getFeedAmount();             // Total fodermængde

            // Hent eller opret dataserie for grisen
            XYChart.Series<String, Number> series = seriesByResponder.computeIfAbsent(responder, id -> {
                XYChart.Series<String, Number> s = new XYChart.Series<>();
                s.setName("" + id); // Navngiv serien med grisens ID
                dto.comboNames.add("" + id); // Tilføj gris-ID til combo-box
                return s;
            });

            // Tilføj datapunkt til den respektive serie
            series.getData().add(new XYChart.Data<>(dateStr, totalFeed));
        }

        // Tilføj alle dataserier til DTO
        dto.data.addAll(seriesByResponder.values());

        return dto;
    }

    //KPI 11 - Daily visits per location - Combo
    public DataTransferObject getDailyVisitsByLocationDTO() {
        // Opret DTO
        ComboDTO dto = new ComboDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_DAILY_VISITS_PER_LOCATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_DAILY_VISITS_PER_LOCATION);

        // X-Y Labels
        dto.xLabel = "Date";
        dto.yLabel = "Visits";

        // Vis data som søjlediagram
        dto.bar = true;

        // Tekst til combo-box
        dto.comboText = "Location ";

        // Initialisér lister
        dto.data = new ArrayList<>();
        dto.comboNames = new ArrayList<>();

        // Hent data fra database: Antal besøg pr. dag pr. lokation
        List<VisitData> visitList = DButils.getDailyVisitsByLocation();

        // Kortlægning: lokation → dataserie
        Map<Integer, XYChart.Series<String, Number>> seriesByLocation = new HashMap<>();

        // Gennemgå alle besøgsposter og opbyg dataserier
        for (VisitData visit : visitList) {
            String dateStr = visit.getVisitDate().toString();  // Konverter dato til streng
            int location = visit.getLocation();                // Lokations-ID
            int count = visit.getVisitCount();                 // Antal besøg

            // Opret dataserie for lokationen, hvis den ikke allerede findes
            seriesByLocation.computeIfAbsent(location, loc -> {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("" + loc); // Navngiv serien med lokations-ID
                return series;
            });

            // Tilføj datapunkt til den korrekte serie (dato → antal besøg)
            seriesByLocation.get(location).getData().add(new XYChart.Data<>(dateStr, count));
        }

        // Tilføj alle dataserier og deres tilhørende navne til DTO'en
        for (XYChart.Series<String, Number> series : seriesByLocation.values()) {
            dto.data.add(series);                 // Tilføj serien til grafen
            dto.comboNames.add(series.getName()); // Tilføj lokation til combo-box
        }

        return dto;
    }

    //KPI 12 - Average Feed Duration - label
    public DataTransferObject getAvgDurationDTO(){
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_FEED_DURATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_FEED_DURATION);

        // Hent data fra database: Gennemsnits foddertid - Castes som int for at undgå decimal tal. Divideres med 60 for at få minutter
        dto.val = ((int)DButils.getAvgDuration() / 60 ) + "m";

        return dto;
    }

    //KPI 13 - Average duration per location - BarPlot
    public DataTransferObject getAvgDurationPrLocationDTO(){
        // Opret DTO
        BarDTO dto = new BarDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_DURATION_PER_LOCATION);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_DURATION_PER_LOCATION);

        // X-Y Labels
        dto.xLabel = "Location";
        dto.yLabel = "Seconds";

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Gennemsnits fodringstid per lokation
        List<VisitData> visitDataList = DButils.getAvgDurationPrLocation();

        // Fylder dataserien med data fra visitDataList
        for (VisitData visit : visitDataList) {
            String location = String.valueOf(visit.getLocation());
            Number duration = Double.parseDouble(visit.getDuration());
            series.getData().add(new XYChart.Data<>(location, duration));
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 14 - Average eating time per pig - Barplot scroll
    public DataTransferObject getAvgDurationPerPigDTO(){
        // Opret DTO
        BarDTO dto = new BarDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_DURATION_PER_PIG);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_DURATION_PER_PIG);

        // X-Y Labels
        dto.xLabel = "Pig";
        dto.yLabel = "Duration";

        // Vis data med scroll
        dto.scroll = true;

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Gennemsnits fodringstid per gris
        List<VisitData> visitDataList = DButils.getAvgDurationPrResponder();

        // Fylder dataserien med data fra visitDataList
        for (VisitData visit : visitDataList) {
            String responder = String.valueOf(visit.getResponder());
            Number duration = Double.parseDouble(visit.getDuration());
            series.getData().add(new XYChart.Data<>(responder, duration));
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 15 - Low FCR Alarm - List<LabelDTO>
    public List<LabelDTO> getLowFcrDTO() {
        // Hent data fra database: Lav FCR
        List<AnimalData> lowFcrList = DButils.getLowFcr();

        // Opret liste til at gemme resultaterne som LabelDTO
        List<LabelDTO> labelList = new ArrayList<>();

        // Fylder labelList med data fra lowFcrList - Opretter ny LabelDTO og indsætter værdier som tilføjes til labelList
        for (AnimalData data : lowFcrList) {
            LabelDTO label = new LabelDTO();
            label.title = "ResponderID: " + data.getResponder();
            label.val = "FCR: " + String.format("%.2f", data.getFcr());
            // Indlæs om KPI'en er aktiveret
            label.enabled = isEnabledMap.get(KPIID.KPI_LOW_FCR_ALARM);

            labelList.add(label);
        }

        return labelList;
    }

    //KPI 16 - Daily Consumption Alarm - List<LabelDTO>
    public List<LabelDTO> getFeedAlarmLabels() {
        // Hent data fra database: Fodder Alarm
        List<VisitData> feedList = DButils.getLast3DayFeedByResponder();

        // Opret liste til at gemme resultaterne som LabelDTO
        List<LabelDTO> labelList = new ArrayList<>();

        // Fylder labelList med data fra feedList
        for (VisitData data : feedList) {
            LabelDTO label = new LabelDTO();
            label.title = "ResponderID: " + data.getResponder();
            label.val = "Feed amount: " + data.getFeedAmount() + "g";
            // Indlæs om KPI'en er aktiveret
            label.enabled = isEnabledMap.get(KPIID.KPI_DAILY_CONSUMPTION_ALARM);

            labelList.add(label);
        }

        return labelList;
    }

    //KPI 17 - Location Consumption Alarm - List<LabelDTO>
    public List<LabelDTO> getLowFeedConsumptionLabels() {
        // Hent data fra database: Fodder Alarm Lokation
        List<VisitData> feedList = DButils.getLowFeedConsumptionPrLocation();

        // Opret liste til at gemme resultaterne som LabelDTO
        List<LabelDTO> labelList = new ArrayList<>();

        // Fylder labelList med data fra feedList
        for (VisitData data : feedList) {
            LabelDTO label = new LabelDTO();
            label.title = "Location: " + data.getLocation();
            label.val = "Feed amount: " + (data.getFeedAmount()/1000.0) + "kg";
            // Indlæs om KPI'en er aktiveret
            label.enabled = isEnabledMap.get(KPIID.KPI_LOW_FEED_CONSUMPTION_LOCATION);

            labelList.add(label);
        }

        return labelList;
    }

    //KPI 18 - FCR Distribution - AreaDTO
    public DataTransferObject getFcrDistributionDTO(){
        // Opret DTO
        AreaDTO dto = new AreaDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_FCR_DISTRIBUTION);
        dto.title = kpiTitleMap.get(KPIID.KPI_FCR_DISTRIBUTION);

        // X-Y Labels
        dto.xLabel = "FCR";
        dto.yLabel = "Pigs";

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: FCR Distribution
        List<AnimalData> fcrList = DButils.getFcrDistribution();

        // Fylder dataserien med data fra fcrList
        for (AnimalData data : fcrList) {
            String fcrGroup = String.format("%.2f", data.getFcr());
            int count = data.getCount();
            series.getData().add(new XYChart.Data<>(fcrGroup, count));
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }
    //KPI 19 - Average daily gain Distribution - AreaDTO
    public DataTransferObject getAvgDailyGainDistributionDTO() {
        // Opret DTO
        AreaDTO dto = new AreaDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_DAILY_GAIN_DISTRIBUTION);
        dto.title = kpiTitleMap.get(KPIID.KPI_DAILY_GAIN_DISTRIBUTION);

        // X-Y Labels
        dto.xLabel = "Average Daily Gain";
        dto.yLabel = "Pigs";

        // Opretter dataserie
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Hent data fra database: Gennemsnits vægtforøgelses distribution
        List<AnimalData> adgList = DButils.getAvgDailyGainDistribution();

        // Fylder dataserien med data fra adgList
        for (AnimalData data : adgList) {
            String adgGroup = String.format("%.2f", data.getAvgDailyGain());
            int count = data.getCount();
            series.getData().add(new XYChart.Data<>(adgGroup, count));
        }

        //Indsætter data i ArrayListe som bruges i DTO
        dto.data = new ArrayList<>();
        dto.data.add(series);

        return dto;
    }

    //KPI 20 - Number of pigs - LabelDTO
    public DataTransferObject getPigCountDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_TOTAL_PIG_COUNT);
        dto.title = kpiTitleMap.get(KPIID.KPI_TOTAL_PIG_COUNT);

        // Hent data fra database: Griseantal
        dto.val = String.valueOf(DButils.getPigCount());

        return dto;
    }

    //KPI 21 - Number of locations - LabelDTO
    public DataTransferObject getLocationCountDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();
        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_TOTAL_LOCATION_COUNT);
        dto.title = kpiTitleMap.get(KPIID.KPI_TOTAL_LOCATION_COUNT);

        // Hent data fra database: Lokationsantal
        dto.val = String.valueOf(DButils.getLocationCount());

        return dto;
    }

    //KPI 22 - Total amount of feed - LabelDTO
    public DataTransferObject getTotalFeedDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_TOTAL_FEED_AMOUNT);
        dto.title = kpiTitleMap.get(KPIID.KPI_TOTAL_FEED_AMOUNT);

        // Hent data fra database: Total fodder forbrug
        dto.val = DButils.getTotalFeed() + "kg";

        return dto;
    }

    //KPI 23 - Positive FCR - LabelDTO
    public DataTransferObject getPositiveFCRDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_POSITIVE_FCR);
        dto.title = kpiTitleMap.get(KPIID.KPI_POSITIVE_FCR);

        // Hent data fra database: Posetiv FCR
        dto.val = DButils.getPositiveFCR() + "%";

        return dto;
    }

    //KPI 24 - Negative FCR - LabelDTO
    public DataTransferObject getNegativeFCRDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_NEGATIVE_FCR);
        dto.title = kpiTitleMap.get(KPIID.KPI_NEGATIVE_FCR);

        // Hent data fra database: Negativ FCR
        dto.val = DButils.getNegativeFCR() + "%";

        return dto;
    }

    //KPI 25 - Average weight - LabelDTO
    public DataTransferObject getAvgWeightDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_AVG_WEIGHT);
        dto.title = kpiTitleMap.get(KPIID.KPI_AVG_WEIGHT);

        // Hent data fra database: Gennemsnitsvægt
        dto.val = String.format(Locale.US,"%.2f", DButils.getAvgWeight()) + "kg";

        return dto;
    }

    //KPI 26 - Pigs above 82kg - LabelDTO
    public DataTransferObject getPigsAboveWeightDTO() {
        // Opret DTO
        LabelDTO dto = new LabelDTO();

        // Indlæs om KPI'en er aktiveret og hvilken titel den skal have
        dto.enabled = isEnabledMap.get(KPIID.KPI_PIGS_ABOVE_WEIGHT);
        dto.title = kpiTitleMap.get(KPIID.KPI_PIGS_ABOVE_WEIGHT);

        // Hent data fra database: Grise Over 82kg
        dto.val = String.valueOf(DButils.getPigsAboveWeight());

        return dto;
    }

    //KeyNumbers Metode
    public List<DataTransferObject> getKeyNumbers(){
        List<DataTransferObject> keyNumbers = new ArrayList<>();
        // KPI'er tilføjes til vores keyNumbers og returneres som liste
        keyNumbers.add(getAvgFcrDTO());
        keyNumbers.add(getAvgDurationDTO());
        keyNumbers.add(getPigCountDTO());
        keyNumbers.add(getLocationCountDTO());
        keyNumbers.add(getTotalFeedDTO());
        keyNumbers.add(getPositiveFCRDTO());
        keyNumbers.add(getNegativeFCRDTO());
        keyNumbers.add(getAvgWeightDTO());
        keyNumbers.add(getPigsAboveWeightDTO());

        return keyNumbers;
    }

    // Fodrer view med strings
    public String importExcel(File filepath){
        boolean success = DButils.excelUploader(filepath.getPath());
        return (success) ? "Upload Successful":"Upload Failed";
    }

    //KPI Export laver 4 lists og kalder CSVUtil
    public void kpiExport(File filepath){
        //List Keynumbers
        List<LabelDTO> keyNumbers = new ArrayList<>();
        keyNumbers.add((LabelDTO) getAvgFcrDTO());
        keyNumbers.add((LabelDTO) getAvgDurationDTO());
        keyNumbers.add((LabelDTO) getPigCountDTO());
        keyNumbers.add((LabelDTO) getLocationCountDTO());
        keyNumbers.add((LabelDTO) getTotalFeedDTO());
        keyNumbers.add((LabelDTO) getPositiveFCRDTO());
        keyNumbers.add((LabelDTO) getNegativeFCRDTO());
        keyNumbers.add((LabelDTO) getAvgWeightDTO());
        keyNumbers.add((LabelDTO) getPigsAboveWeightDTO());

        //Alarm Lists
        List<LabelDTO> lowFcr = getLowFcrDTO();                     // KPI 15
        List<LabelDTO> dailyAlarms = getFeedAlarmLabels();         // KPI 16
        List<LabelDTO> locationAlarms = getLowFeedConsumptionLabels(); // KPI 17

        CSVUtil.exportToCsv(keyNumbers, lowFcr, dailyAlarms, locationAlarms,
                filepath.getPath());
    }

    //Hashmap metoder til at get/set og til at uploade til db
    public String getTitleFromMap(int id){
        return kpiTitleMap.get(id);
    }

    public boolean getIsEnabledMap(int id){
        return isEnabledMap.get(id);
    }

    public void setEnabledMap(int id, boolean isEnabled){
        isEnabledMap.put(id, isEnabled);
    }

    public void uploadKPIStatus(){
        DButils.updateKpiStatus(isEnabledMap);
    }


}
