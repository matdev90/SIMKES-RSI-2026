package rekammedis;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Engine bersama untuk grafik partograf interaktif dan gambar laporan.
 *
 * Satu query menghasilkan satu Snapshot. Snapshot yang sama dapat dirender ke
 * canvas Swing maupun BufferedImage tanpa mengulang query. Seluruh waktu memakai
 * titik awal yang sama dan disimpan sebagai jam desimal agar observasi dalam
 * satu jam tidak bertumpuk pada satu koordinat.
 */
public final class PartografGrafikEngine {
    private static final Color CERVIX_COLOR = new Color(33, 150, 243);
    private static final Color DESCENT_COLOR = new Color(76, 175, 80);
    private static final Color ALERT_COLOR = new Color(255, 152, 0);
    private static final Color ACTION_COLOR = new Color(244, 67, 54);
    private static final Color PULSE_COLOR = new Color(255, 87, 34);
    private static final Color BP_COLOR = new Color(233, 30, 99);
    private static final Color GRID_COLOR = new Color(232, 235, 232);
    private static final Color TEXT_COLOR = new Color(35, 45, 35);
    private static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 15);
    private static final Font FONT_SUBTITLE = new Font("Arial", Font.BOLD, 12);
    private static final Font FONT_NORMAL = new Font("Arial", Font.PLAIN, 11);
    private static final Font FONT_SMALL = new Font("Arial", Font.PLAIN, 9);
    private static final Pattern NUMBER_PATTERN = Pattern.compile("[-+]?\\d+(?:[.,]\\d+)?");
    private static final Pattern TENSI_PATTERN = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*[/\\-]\\s*(\\d+(?:[.,]\\d+)?)");
    private static final int COMBINED_CHART_HEIGHT = 250;
    private static final int COMBINED_CHART_GAP = 58;

    private PartografGrafikEngine() {
    }

    public enum ChartKind {
        CERVIX, DJJ, VITAL, CONTRACTIONS, TEMPERATURE, SUPPORT
    }

    /** Model satu baris observasi. Field sengaja sederhana agar mudah diuji. */
    public static final class Observation {
        public LocalDateTime dateTime;
        public Double cervix;
        public Double descent;
        public Double djj;
        public Double systolic;
        public Double diastolic;
        public Double pulse;
        public Double contractionFrequency;
        public Double contractionDuration;
        public Double oxytocin;
        public Double temperature;
        public Double urineVolume;
        public String amnioticFluid = "";
        public String moulding = "";
        public String otherMedication = "";
        public String intravenousFluid = "";
        public String urineProtein = "";

        public Observation() {
        }

        public Observation(LocalDateTime dateTime) {
            this.dateTime = dateTime;
        }
    }

    /** Snapshot immutable-by-convention setelah diserahkan ke UI/renderer. */
    public static final class Snapshot {
        public String noRawat = "";
        public String namaPasien = "";
        public final List<Observation> observations = new ArrayList<>();
        private LocalDateTime startTime;

        public boolean isEmpty() {
            return observations.isEmpty();
        }

        public int size() {
            return observations.size();
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void addObservation(Observation observation) {
            if (observation == null || observation.dateTime == null) {
                return;
            }
            observations.add(observation);
            observations.sort(Comparator.comparing(o -> o.dateTime));
            if (startTime == null || observation.dateTime.isBefore(startTime)) {
                startTime = observation.dateTime;
            }
        }

        public double hours(Observation observation) {
            if (observation == null || observation.dateTime == null || startTime == null) {
                return 0;
            }
            return Duration.between(startTime, observation.dateTime).toMillis() / 3_600_000.0;
        }

        public double maxHours() {
            double max = 12;
            for (Observation observation : observations) {
                max = Math.max(max, Math.ceil(hours(observation) + 1));
            }
            Observation first = firstCervix(this);
            if (first != null) {
                max = Math.max(max, Math.ceil(hours(first) + 8));
            }
            return max;
        }
    }

    private static final class Area {
        final double x;
        final double y;
        final double width;
        final double height;

        Area(int width, int height) {
            x = 66;
            y = 24;
            this.width = Math.max(20, width - 104);
            this.height = Math.max(20, height - 70);
        }
    }

    /** Mengambil seluruh kolom grafik dengan satu PreparedStatement. */
    public static Snapshot load(Connection connection, String noRawat, String namaPasien) throws SQLException {
        if (connection == null) {
            throw new SQLException("Koneksi database tidak tersedia");
        }
        String sql = "SELECT tgl_perawatan, jam_rawat, pembukaan_serviks, penurunan_kepala, djj, "
                + "tensi, nadi, kontraksi_freq, kontraksi_durasi, oksitosin, obat_lain, cairan_iv, "
                + "suhu, air_ketuban, moulage, protein_urin, volume_urin "
                + "FROM partograf_kala12 WHERE no_rawat=? ORDER BY tgl_perawatan, jam_rawat";
        Snapshot snapshot = new Snapshot();
        snapshot.noRawat = noRawat == null ? "" : noRawat;
        snapshot.namaPasien = namaPasien == null ? "" : namaPasien;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, snapshot.noRawat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date date = rs.getDate("tgl_perawatan");
                    java.sql.Time time = rs.getTime("jam_rawat");
                    if (date == null || time == null) {
                        continue;
                    }
                    Observation observation = new Observation(LocalDateTime.of(date.toLocalDate(), time.toLocalTime()));
                    observation.cervix = validNumber(rs.getString("pembukaan_serviks"), 0, 10);
                    observation.descent = validNumber(rs.getString("penurunan_kepala"), 0, 5);
                    observation.djj = validNumber(rs.getString("djj"), 30, 300);
                    observation.pulse = validNumber(rs.getString("nadi"), 20, 300);
                    observation.contractionFrequency = validNumber(rs.getString("kontraksi_freq"), 0, 30);
                    observation.contractionDuration = validNumber(rs.getString("kontraksi_durasi"), 0, 600);
                    observation.oxytocin = validNumber(rs.getString("oksitosin"), 0, 100000);
                    observation.temperature = validNumber(rs.getString("suhu"), 25, 50);
                    observation.urineVolume = validNumber(rs.getString("volume_urin"), 0, 100000);
                    observation.amnioticFluid = clean(rs.getString("air_ketuban"));
                    observation.moulding = clean(rs.getString("moulage"));
                    observation.otherMedication = clean(rs.getString("obat_lain"));
                    observation.intravenousFluid = clean(rs.getString("cairan_iv"));
                    observation.urineProtein = clean(rs.getString("protein_urin"));
                    Double[] bloodPressure = parseBloodPressure(rs.getString("tensi"));
                    if (bloodPressure != null) {
                        observation.systolic = bloodPressure[0];
                        observation.diastolic = bloodPressure[1];
                    }
                    snapshot.addObservation(observation);
                }
            }
        }
        return snapshot;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static Double validNumber(String value, double minimum, double maximum) {
        Double number = parseNumber(value);
        if (number == null || number < minimum || number > maximum) {
            return null;
        }
        return number;
    }

    public static Double parseNumber(String value) {
        if (value == null) {
            return null;
        }
        Matcher matcher = NUMBER_PATTERN.matcher(value.replace(',', '.'));
        if (!matcher.find()) {
            return null;
        }
        try {
            return Double.valueOf(matcher.group().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** Hasil [sistol, diastol], masing-masing null bila tidak valid. */
    public static Double[] parseBloodPressure(String value) {
        if (value == null) {
            return null;
        }
        Matcher matcher = TENSI_PATTERN.matcher(value.replace(',', '.'));
        if (!matcher.find()) {
            return null;
        }
        try {
            double systolic = Double.parseDouble(matcher.group(1));
            double diastolic = Double.parseDouble(matcher.group(2));
            if (systolic < 60 || systolic > 250 || diastolic < 30 || diastolic > 150 || systolic <= diastolic) {
                return new Double[]{null, null};
            }
            return new Double[]{systolic, diastolic};
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static BufferedImage renderReport(Snapshot snapshot, int width) {
        int height = combinedHeight(snapshot);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        configure(graphics);
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        renderCombined(graphics, snapshot, width, height);
        graphics.dispose();
        return image;
    }

    public static int combinedHeight(Snapshot snapshot) {
        int supportRows = supportObservations(snapshot).size();
        int supportHeight = Math.max(105, 62 + supportRows * 23);
        return 112 + 5 * (COMBINED_CHART_HEIGHT + COMBINED_CHART_GAP) + supportHeight + 70;
    }

    public static int chartOffset(int chartNumber) {
        if (chartNumber <= 1) {
            return 90;
        }
        return 90 + (chartNumber - 1) * (COMBINED_CHART_HEIGHT + COMBINED_CHART_GAP);
    }

    public static void renderCombined(Graphics2D graphics, Snapshot snapshot, int width, int height) {
        configure(graphics);
        graphics.setColor(TEXT_COLOR);
        graphics.setFont(FONT_TITLE);
        graphics.drawString("GRAFIK PARTOGRAF WHO", 36, 30);
        graphics.setFont(FONT_NORMAL);
        String patient = snapshot == null ? "" : snapshot.namaPasien;
        String noRawat = snapshot == null ? "" : snapshot.noRawat;
        int count = snapshot == null ? 0 : snapshot.size();
        graphics.drawString("Pasien: " + safe(patient) + "   |   No.Rawat: " + safe(noRawat)
                + "   |   Observasi: " + count, 36, 54);
        if (snapshot != null && snapshot.getStartTime() != null) {
            graphics.drawString("Waktu mulai: " + formatDateTime(snapshot.getStartTime())
                    + "   |   Sumbu waktu memakai jam desimal dari observasi pertama", 36, 75);
        }

        ChartKind[] kinds = {ChartKind.CERVIX, ChartKind.DJJ, ChartKind.VITAL,
            ChartKind.CONTRACTIONS, ChartKind.TEMPERATURE};
        String[] titles = {"1. PEMBUKAAN SERVIKS & PENURUNAN KEPALA", "2. DENYUT JANTUNG JANIN",
            "3. TEKANAN DARAH & NADI MATERNAL", "4. KONTRAKSI", "5. SUHU MATERNAL"};
        int y = 94;
        for (int i = 0; i < kinds.length; i++) {
            graphics.setColor(TEXT_COLOR);
            graphics.setFont(FONT_SUBTITLE);
            graphics.drawString(titles[i], 36, y + 14);
            Graphics2D child = (Graphics2D) graphics.create(0, y + 22, width, COMBINED_CHART_HEIGHT);
            renderChart(child, snapshot, kinds[i], width, COMBINED_CHART_HEIGHT);
            child.dispose();
            y += COMBINED_CHART_HEIGHT + COMBINED_CHART_GAP;
        }

        graphics.setColor(TEXT_COLOR);
        graphics.setFont(FONT_SUBTITLE);
        graphics.drawString("6. OBSERVASI PENDUKUNG", 36, y + 14);
        Graphics2D child = (Graphics2D) graphics.create(0, y + 22, width, Math.max(90, height - y - 30));
        renderChart(child, snapshot, ChartKind.SUPPORT, width, Math.max(90, height - y - 30));
        child.dispose();
    }

    public static void renderChart(Graphics2D graphics, Snapshot snapshot, ChartKind kind, int width, int height) {
        configure(graphics);
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        if (kind == ChartKind.SUPPORT) {
            renderSupport(graphics, snapshot, width, height);
            return;
        }
        Area area = new Area(width, height);
        switch (kind) {
            case CERVIX:
                renderCervix(graphics, snapshot, area);
                break;
            case DJJ:
                renderDJJ(graphics, snapshot, area);
                break;
            case VITAL:
                renderVital(graphics, snapshot, area);
                break;
            case CONTRACTIONS:
                renderContractions(graphics, snapshot, area);
                break;
            case TEMPERATURE:
                renderTemperature(graphics, snapshot, area);
                break;
            default:
                break;
        }
    }

    private static void renderCervix(Graphics2D graphics, Snapshot snapshot, Area area) {
        drawGrid(graphics, snapshot, area, 0, 10, 10, "Pembukaan (cm)");
        if (snapshot == null) {
            empty(graphics, area);
            return;
        }
        drawWhoLines(graphics, snapshot, area);
        List<Point> cervix = points(snapshot, 1);
        List<Point> descent = points(snapshot, 2);
        drawSeries(graphics, snapshot, area, cervix, 0, 10, CERVIX_COLOR, 'X');
        drawSeries(graphics, snapshot, area, descent, 0, 5, DESCENT_COLOR, 'O');
        graphics.setFont(FONT_SMALL);
        graphics.setColor(DESCENT_COLOR);
        for (int i = 0; i <= 5; i++) {
            double rightY = y(i, 0, 5, area);
            graphics.drawString(String.valueOf(i), (float) (area.x + area.width + 6), (float) rightY + 4);
        }
        graphics.drawString("Penurunan", (float) (area.x + area.width - 28), 15);
        graphics.setColor(CERVIX_COLOR);
        graphics.drawString("X Pembukaan", (float) area.x, (float) (area.y + area.height + 34));
        graphics.setColor(DESCENT_COLOR);
        graphics.drawString("O Penurunan", (float) area.x + 105, (float) (area.y + area.height + 34));
        if (cervix.isEmpty() && descent.isEmpty()) {
            empty(graphics, area);
        }
    }

    private static void renderDJJ(Graphics2D graphics, Snapshot snapshot, Area area) {
        drawGrid(graphics, snapshot, area, 80, 200, 6, "DJJ (bpm)");
        if (snapshot != null) {
            double top = y(160, 80, 200, area);
            double bottom = y(110, 80, 200, area);
            graphics.setColor(new Color(76, 175, 80, 28));
            graphics.fillRect((int) area.x, (int) top, (int) area.width, Math.max(1, (int) (bottom - top)));
            drawSeries(graphics, snapshot, area, points(snapshot, 3), 80, 200, DESCENT_COLOR, 'D');
            if (points(snapshot, 3).isEmpty()) {
                empty(graphics, area);
            }
        } else {
            empty(graphics, area);
        }
        graphics.setFont(FONT_SMALL);
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("Zona hijau: 110–160 bpm", (float) area.x, (float) (area.y + area.height + 34));
    }

    private static void renderVital(Graphics2D graphics, Snapshot snapshot, Area area) {
        drawGrid(graphics, snapshot, area, 40, 220, 6, "TD / Nadi");
        if (snapshot == null) {
            empty(graphics, area);
            return;
        }
        graphics.setStroke(new BasicStroke(2));
        boolean hasVital = false;
        for (Observation observation : snapshot.observations) {
            if (observation.systolic != null && observation.diastolic != null) {
                hasVital = true;
                double x = x(snapshot.hours(observation), snapshot.maxHours(), area);
                double ys = y(observation.systolic, 40, 220, area);
                double yd = y(observation.diastolic, 40, 220, area);
                graphics.setColor(BP_COLOR);
                graphics.drawLine((int) x, (int) ys, (int) x, (int) yd);
                triangle(graphics, x, ys, true);
                triangle(graphics, x, yd, false);
            }
        }
        List<Point> pulse = points(snapshot, 4);
        drawSeries(graphics, snapshot, area, pulse, 40, 220, PULSE_COLOR, 'D');
        if (!hasVital && pulse.isEmpty()) {
            empty(graphics, area);
        }
        graphics.setFont(FONT_SMALL);
        graphics.setColor(BP_COLOR);
        graphics.drawString("▲ Sistol  ▼ Diastol", (float) area.x, (float) (area.y + area.height + 34));
        graphics.setColor(PULSE_COLOR);
        graphics.drawString("● Nadi", (float) area.x + 125, (float) (area.y + area.height + 34));
    }

    private static void renderContractions(Graphics2D graphics, Snapshot snapshot, Area area) {
        drawGrid(graphics, snapshot, area, 0, 60, 6, "Durasi (detik)");
        if (snapshot == null) {
            empty(graphics, area);
            return;
        }
        boolean hasData = false;
        graphics.setFont(FONT_SMALL);
        for (Observation observation : snapshot.observations) {
            if (observation.contractionDuration == null) {
                continue;
            }
            hasData = true;
            double x = x(snapshot.hours(observation), snapshot.maxHours(), area);
            double y = y(observation.contractionDuration, 0, 60, area);
            double duration = observation.contractionDuration;
            graphics.setColor(duration < 20 ? CERVIX_COLOR : duration <= 40 ? ALERT_COLOR : ACTION_COLOR);
            if (duration < 20) {
                graphics.draw(new Ellipse2D.Double(x - 5, y - 5, 10, 10));
            } else if (duration <= 40) {
                graphics.draw(new Rectangle2D.Double(x - 5, y - 5, 10, 10));
            } else {
                graphics.fill(new Rectangle2D.Double(x - 5, y - 5, 10, 10));
            }
            if (observation.contractionFrequency != null) {
                graphics.drawString(formatNumber(observation.contractionFrequency) + "/10m", (int) x + 8, (int) y - 7);
            }
        }
        if (!hasData) {
            empty(graphics, area);
        }
        graphics.setColor(TEXT_COLOR);
        graphics.drawString("○ <20 dtk   □ 20–40 dtk   ■ >40 dtk", (float) area.x, (float) (area.y + area.height + 34));
    }

    private static void renderTemperature(Graphics2D graphics, Snapshot snapshot, Area area) {
        drawGrid(graphics, snapshot, area, 35, 42, 7, "Suhu (°C)");
        if (snapshot == null) {
            empty(graphics, area);
            return;
        }
        List<Point> temperature = points(snapshot, 5);
        drawSeries(graphics, snapshot, area, temperature, 35, 42, new Color(0, 150, 136), 'D');
        if (temperature.isEmpty()) {
            empty(graphics, area);
        }
    }

    private static void renderSupport(Graphics2D graphics, Snapshot snapshot, int width, int height) {
        graphics.setColor(TEXT_COLOR);
        graphics.setFont(FONT_NORMAL);
        int[] columns = {36, 175, 285, 395, 505, 790};
        String[] headers = {"Waktu", "Ketuban", "Moulage", "Oksitosin", "Obat / Cairan IV", "Protein / Volume"};
        graphics.setFont(FONT_SUBTITLE);
        for (int i = 0; i < headers.length; i++) {
            graphics.drawString(headers[i], columns[i], 24);
        }
        graphics.setColor(GRID_COLOR);
        graphics.drawLine(30, 34, Math.max(40, width - 30), 34);
        List<Observation> rows = supportObservations(snapshot);
        if (rows.isEmpty()) {
            graphics.setColor(Color.GRAY);
            graphics.setFont(FONT_NORMAL);
            graphics.drawString("Tidak ada observasi pendukung.", 36, 62);
            return;
        }
        int y = 58;
        graphics.setFont(FONT_NORMAL);
        for (Observation observation : rows) {
            graphics.setColor(TEXT_COLOR);
            String medication = join(observation.otherMedication, observation.intravenousFluid);
            String urine = join(observation.urineProtein, observation.urineVolume == null ? "" : formatNumber(observation.urineVolume) + " ml");
            String[] values = {formatDateTime(observation.dateTime), safe(observation.amnioticFluid), safe(observation.moulding),
                observation.oxytocin == null ? "-" : formatNumber(observation.oxytocin), medication, urine};
            for (int i = 0; i < values.length; i++) {
                int maxWidth = i == values.length - 1 ? Math.max(30, width - columns[i] - 20)
                        : columns[i + 1] - columns[i] - 8;
                drawClipped(graphics, values[i], columns[i], y, maxWidth);
            }
            y += 23;
            if (y > height - 5) {
                break;
            }
        }
    }

    private static List<Observation> supportObservations(Snapshot snapshot) {
        List<Observation> rows = new ArrayList<>();
        if (snapshot == null) {
            return rows;
        }
        for (Observation observation : snapshot.observations) {
            if (!safe(observation.amnioticFluid).isEmpty() || !safe(observation.moulding).isEmpty()
                    || observation.oxytocin != null || !safe(observation.otherMedication).isEmpty()
                    || !safe(observation.intravenousFluid).isEmpty() || !safe(observation.urineProtein).isEmpty()
                    || observation.urineVolume != null) {
                rows.add(observation);
            }
        }
        return rows;
    }

    private static void drawGrid(Graphics2D graphics, Snapshot snapshot, Area area,
            double minimum, double maximum, int horizontalDivisions, String yLabel) {
        graphics.setFont(FONT_SMALL);
        graphics.setStroke(new BasicStroke(1));
        double maxHours = snapshot == null ? 12 : snapshot.maxHours();
        for (int i = 0; i <= 12; i++) {
            double hour = maxHours * i / 12.0;
            double x = x(hour, maxHours, area);
            graphics.setColor(GRID_COLOR);
            graphics.drawLine((int) x, (int) area.y, (int) x, (int) (area.y + area.height));
            graphics.setColor(TEXT_COLOR);
            graphics.drawString(formatNumber(hour) + " j", (int) x - 10, (int) (area.y + area.height + 17));
        }
        for (int i = 0; i <= horizontalDivisions; i++) {
            double value = minimum + (maximum - minimum) * i / horizontalDivisions;
            double y = y(value, minimum, maximum, area);
            graphics.setColor(GRID_COLOR);
            graphics.drawLine((int) area.x, (int) y, (int) (area.x + area.width), (int) y);
            graphics.setColor(TEXT_COLOR);
            graphics.drawString(formatNumber(value), 24, (int) y + 4);
        }
        graphics.setColor(TEXT_COLOR);
        graphics.drawString(yLabel, 5, 15);
        graphics.drawRect((int) area.x, (int) area.y, (int) area.width, (int) area.height);
    }

    private static final class Point {
        final double hours;
        final double value;

        Point(double hours, double value) {
            this.hours = hours;
            this.value = value;
        }
    }

    /** type: 1 cervix, 2 descent, 3 DJJ, 4 pulse, 5 temperature. */
    private static List<Point> points(Snapshot snapshot, int type) {
        List<Point> points = new ArrayList<>();
        for (Observation observation : snapshot.observations) {
            Double value = null;
            switch (type) {
                case 1: value = observation.cervix; break;
                case 2: value = observation.descent; break;
                case 3: value = observation.djj; break;
                case 4: value = observation.pulse; break;
                case 5: value = observation.temperature; break;
                default: break;
            }
            if (value != null) {
                points.add(new Point(snapshot.hours(observation), value));
            }
        }
        return points;
    }

    private static void drawSeries(Graphics2D graphics, Snapshot snapshot, Area area, List<Point> points,
            double minimum, double maximum, Color color, char marker) {
        if (points.isEmpty()) {
            return;
        }
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke(2));
        for (int i = 0; i < points.size() - 1; i++) {
            Point first = points.get(i);
            Point second = points.get(i + 1);
            graphics.drawLine((int) x(first.hours, snapshot.maxHours(), area), (int) y(first.value, minimum, maximum, area),
                    (int) x(second.hours, snapshot.maxHours(), area), (int) y(second.value, minimum, maximum, area));
        }
        for (Point point : points) {
            double px = x(point.hours, snapshot.maxHours(), area);
            double py = y(point.value, minimum, maximum, area);
            if (marker == 'X') {
                graphics.drawLine((int) px - 5, (int) py - 5, (int) px + 5, (int) py + 5);
                graphics.drawLine((int) px - 5, (int) py + 5, (int) px + 5, (int) py - 5);
            } else if (marker == 'O') {
                graphics.draw(new Ellipse2D.Double(px - 5, py - 5, 10, 10));
            } else {
                graphics.fill(new Ellipse2D.Double(px - 4, py - 4, 8, 8));
            }
        }
    }

    private static void drawWhoLines(Graphics2D graphics, Snapshot snapshot, Area area) {
        Observation first = firstCervix(snapshot);
        if (first == null) {
            return;
        }
        double start = snapshot.hours(first);
        double initial = first.cervix;
        double endAlert = start + 4;
        double endAction = start + 8;
        graphics.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 4}, 0));
        graphics.setColor(ALERT_COLOR);
        graphics.drawLine((int) x(start, snapshot.maxHours(), area), (int) y(initial, 0, 10, area),
                (int) x(endAlert, snapshot.maxHours(), area), (int) y(10, 0, 10, area));
        graphics.setColor(ACTION_COLOR);
        graphics.drawLine((int) x(endAlert, snapshot.maxHours(), area), (int) y(initial, 0, 10, area),
                (int) x(endAction, snapshot.maxHours(), area), (int) y(10, 0, 10, area));
        graphics.setFont(FONT_SMALL);
        graphics.drawString("ALERT", (int) x(start, snapshot.maxHours(), area) + 5, (int) y(initial, 0, 10, area) - 7);
        graphics.drawString("ACTION", (int) x(endAlert, snapshot.maxHours(), area) + 5, (int) y(initial, 0, 10, area) - 7);
        graphics.setStroke(new BasicStroke(1));
    }

    private static Observation firstCervix(Snapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        for (Observation observation : snapshot.observations) {
            if (observation.cervix != null) {
                return observation;
            }
        }
        return null;
    }

    /** Nilai Alert Line pada jam desimal; NaN bila belum masuk rentang. */
    public static double alertValueAt(Snapshot snapshot, double hours) {
        Observation first = firstCervix(snapshot);
        if (first == null) {
            return Double.NaN;
        }
        double start = snapshot.hours(first);
        if (hours < start) {
            return Double.NaN;
        }
        double rate = (10 - first.cervix) / 4.0;
        return first.cervix + rate * (hours - start);
    }

    /** Nilai Action Line pada jam desimal; NaN sebelum Action Line dimulai. */
    public static double actionValueAt(Snapshot snapshot, double hours) {
        Observation first = firstCervix(snapshot);
        if (first == null) {
            return Double.NaN;
        }
        double start = snapshot.hours(first) + 4;
        if (hours < start) {
            return Double.NaN;
        }
        double rate = (10 - first.cervix) / 4.0;
        return first.cervix + rate * (hours - start);
    }

    public static String whoStatusAt(Snapshot snapshot, Observation observation) {
        if (observation == null || observation.cervix == null) {
            return "";
        }
        double hours = snapshot.hours(observation);
        if (observation == firstCervix(snapshot)) {
            return "Baseline garis WHO";
        }
        double action = actionValueAt(snapshot, hours);
        if (!Double.isNaN(action) && observation.cervix <= action) {
            return "Mencapai/melewati Action Line";
        }
        double alert = alertValueAt(snapshot, hours);
        if (!Double.isNaN(alert) && hours > snapshot.hours(firstCervix(snapshot)) && observation.cervix <= alert) {
            return "Mencapai/melewati Alert Line";
        }
        return "Di atas Alert Line";
    }

    private static double x(double hours, double maxHours, Area area) {
        return area.x + hours / maxHours * area.width;
    }

    private static double y(double value, double minimum, double maximum, Area area) {
        return area.y + area.height - (value - minimum) / (maximum - minimum) * area.height;
    }

    private static void triangle(Graphics2D graphics, double x, double y, boolean up) {
        int[] xs = {(int) x, (int) x - 5, (int) x + 5};
        int[] ys = up ? new int[]{(int) y - 5, (int) y + 4, (int) y + 4}
                : new int[]{(int) y + 5, (int) y - 4, (int) y - 4};
        graphics.fillPolygon(xs, ys, 3);
    }

    private static void empty(Graphics2D graphics, Area area) {
        graphics.setColor(Color.GRAY);
        graphics.setFont(FONT_NORMAL);
        graphics.drawString("Tidak ada data untuk bagian ini", (int) (area.x + area.width / 2 - 90),
                (int) (area.y + area.height / 2));
    }

    private static void configure(Graphics2D graphics) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static String join(String first, String second) {
        String a = safe(first);
        String b = safe(second);
        if (a.isEmpty() && b.isEmpty()) return "-";
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a + " / " + b;
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "" : value.trim();
    }

    public static String formatNumber(double value) {
        if (Math.rint(value) == value) {
            return String.valueOf((int) value);
        }
        return String.format(java.util.Locale.ROOT, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    private static void drawClipped(Graphics2D graphics, String value, int x, int y, int maxWidth) {
        String text = safe(value);
        if (text.isEmpty()) {
            text = "-";
        }
        java.awt.FontMetrics metrics = graphics.getFontMetrics();
        if (metrics.stringWidth(text) > maxWidth) {
            while (text.length() > 1 && metrics.stringWidth(text + "…") > maxWidth) {
                text = text.substring(0, text.length() - 1);
            }
            text += "…";
        }
        graphics.drawString(text, x, y);
    }
}
