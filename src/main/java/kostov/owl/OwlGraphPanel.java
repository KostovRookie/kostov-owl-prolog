package kostov.owl;

import kostov.i18n.L;
import org.jetbrains.annotations.Nullable;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public final class OwlGraphPanel extends JPanel {
    private static final int BOX_W = 150;
    private static final int BOX_H = 34;
    private static final int COLS = 3;

    private OwlIndex index;
    private final Map<String, Point2D.Double> shown = new HashMap<>();
    private final Map<String, Point2D.Double> targets = new HashMap<>();
    private final Set<String> collapsed = new HashSet<>();
    private final List<Box> boxes = new ArrayList<>();
    private final Timer motion = new Timer(16, event -> step());
    private double zoom = 1;
    private double panX = 24;
    private double panY = 24;
    private Point press;
    private Point2D.Double pressWorld;
    private String dragName;
    private boolean moved;
    private Consumer<OwlIndex.Entity> onSelect = entity -> {
    };

    public OwlGraphPanel() {
        setOpaque(true);
        setFocusable(true);
        Mouse mouse = new Mouse();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public void setOnSelect(Consumer<OwlIndex.Entity> onSelect) {
        this.onSelect = onSelect;
    }

    public void setIndex(@Nullable OwlIndex index) {
        this.index = index;
        shown.clear();
        targets.clear();
        collapsed.clear();
        if (index != null) {
            for (OwlIndex.Entity entity : index.classes.values()) {
                if (hasChildren(entity.name)) {
                    collapsed.add(entity.name);
                }
            }
        }
        layoutGraph();
        fit();
    }

    public void zoomBy(double factor) {
        zoomAt(getWidth() / 2.0, getHeight() / 2.0, factor);
    }

    public void fit() {
        layoutGraph();
        if (boxes.isEmpty()) {
            zoom = 1;
            panX = 24;
            panY = 24;
            repaint();
            return;
        }
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = 1;
        double maxY = 1;
        for (Box box : boxes) {
            minX = Math.min(minX, box.x);
            minY = Math.min(minY, box.y);
            maxX = Math.max(maxX, box.x + BOX_W);
            maxY = Math.max(maxY, box.y + BOX_H);
        }
        int width = Math.max(getWidth(), 320);
        int height = Math.max(getHeight(), 220);
        zoom = Math.max(0.15, Math.min(2.2, Math.min((width - 36) / (maxX - minX), (height - 36) / (maxY - minY))));
        panX = 18 - minX * zoom;
        panY = 18 - minY * zoom;
        repaint();
    }

    public void expandAll() {
        collapsed.clear();
        layoutGraph();
        repaint();
    }

    public void collapseAll() {
        collapsed.clear();
        if (index != null) {
            for (OwlIndex.Entity entity : index.classes.values()) {
                if (hasChildren(entity.name)) {
                    collapsed.add(entity.name);
                }
            }
        }
        layoutGraph();
        repaint();
    }

    private void zoomAt(double sx, double sy, double factor) {
        double next = Math.max(0.15, Math.min(3.5, zoom * factor));
        Point2D.Double before = toWorld(sx, sy);
        zoom = next;
        panX = sx - before.x * zoom;
        panY = sy - before.y * zoom;
        repaint();
    }

    private void layoutGraph() {
        boxes.clear();
        targets.clear();
        if (index == null) {
            return;
        }
        double y = 0;
        Set<String> seen = new HashSet<>();
        List<OwlIndex.Entity> roots = new ArrayList<>();
        for (OwlIndex.Entity entity : index.classes.values()) {
            if (isRoot(entity)) {
                roots.add(entity);
            }
        }
        roots.sort(Comparator.comparing(entity -> entity.name));
        for (OwlIndex.Entity root : roots) {
            double height = place(root, 0, y, seen)[1];
            y += height + 28;
        }
        for (Map.Entry<String, Point2D.Double> entry : targets.entrySet()) {
            if (shown.containsKey(entry.getKey())) {
                continue;
            }
            Point2D.Double start = new Point2D.Double(entry.getValue().x, entry.getValue().y);
            OwlIndex.Entity entity = index.classes.get(entry.getKey());
            if (entity != null) {
                for (String parent : entity.parents) {
                    Point2D.Double parentPoint = shown.get(parent);
                    if (parentPoint != null) {
                        start = new Point2D.Double(parentPoint.x, parentPoint.y);
                        break;
                    }
                }
            }
            shown.put(entry.getKey(), start);
        }
        shown.keySet().retainAll(targets.keySet());
        syncBoxes();
        if (!motion.isRunning()) {
            motion.start();
        }
    }

    private double[] place(OwlIndex.Entity entity, double left, double top, Set<String> seen) {
        if (!seen.add(entity.name)) {
            return new double[]{0, 0};
        }
        List<OwlIndex.Entity> kids = children(entity.name);
        if (kids.isEmpty() || collapsed.contains(entity.name)) {
            put(entity, left, top);
            return new double[]{BOX_W + 16, BOX_H + 8};
        }
        double gridTop = top + BOX_H + 42;
        double y = gridTop;
        double width = BOX_W;
        for (int i = 0; i < kids.size(); ) {
            double x = left;
            double rowHeight = 0;
            int used = 0;
            while (used < COLS && i < kids.size()) {
                double[] size = place(kids.get(i), x, y, seen);
                if (size[0] == 0 && size[1] == 0) {
                    i++;
                    continue;
                }
                x += size[0];
                rowHeight = Math.max(rowHeight, size[1]);
                i++;
                used++;
            }
            width = Math.max(width, x - left);
            y += rowHeight + 12;
        }
        put(entity, left + Math.max(0, width - BOX_W) / 2, top);
        return new double[]{width, y - top};
    }

    private void put(OwlIndex.Entity entity, double x, double y) {
        targets.put(entity.name, new Point2D.Double(x, y));
    }

    private void step() {
        boolean moving = false;
        for (Map.Entry<String, Point2D.Double> entry : targets.entrySet()) {
            Point2D.Double current = shown.computeIfAbsent(entry.getKey(), key -> new Point2D.Double(entry.getValue().x, entry.getValue().y));
            Point2D.Double target = entry.getValue();
            double dx = target.x - current.x;
            double dy = target.y - current.y;
            if (Math.abs(dx) > 0.6 || Math.abs(dy) > 0.6) {
                current.x += dx * 0.28;
                current.y += dy * 0.28;
                moving = true;
            } else {
                current.setLocation(target);
            }
        }
        syncBoxes();
        repaint();
        if (!moving) {
            motion.stop();
        }
    }

    private void syncBoxes() {
        boxes.clear();
        if (index == null) {
            return;
        }
        for (OwlIndex.Entity entity : index.classes.values()) {
            Point2D.Double point = shown.get(entity.name);
            if (point != null && targets.containsKey(entity.name)) {
                boxes.add(new Box(entity, point.x, point.y));
            }
        }
    }

    private List<OwlIndex.Entity> children(String name) {
        List<OwlIndex.Entity> kids = new ArrayList<>();
        for (OwlIndex.Entity entity : index.classes.values()) {
            if (entity.parents.contains(name)) {
                kids.add(entity);
            }
        }
        kids.sort(Comparator.comparing(entity -> entity.name));
        return kids;
    }

    private boolean isRoot(OwlIndex.Entity entity) {
        for (String parent : entity.parents) {
            if (index.classes.containsKey(parent)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasChildren(String name) {
        return !children(name).isEmpty();
    }

    private void toggle(String name) {
        if (!collapsed.remove(name)) {
            collapsed.add(name);
        }
        layoutGraph();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color background = color("Panel.background", new Color(0x2B2B2B));
        Color foreground = color("Label.foreground", Color.WHITE);
        Color fill = color("TextField.background", new Color(0x3C3F41));
        Color line = color("Component.borderColor", new Color(0x6B6B6B));
        g.setColor(background);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.translate(panX, panY);
        g.scale(zoom, zoom);
        if (boxes.isEmpty()) {
            g.setColor(foreground);
            g.drawString(L.t("No classes. Open an .owl file.", "Няма класове. Отвори .owl файл."), 8, 24);
            g.dispose();
            return;
        }
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(line);
        for (Box child : boxes) {
            for (String parentName : child.entity.parents) {
                Box parent = boxNamed(parentName);
                if (parent != null) {
                    g.drawLine((int) (parent.x + BOX_W / 2.0), (int) (parent.y + BOX_H),
                            (int) (child.x + BOX_W / 2.0), (int) child.y);
                }
            }
        }
        for (Box box : boxes) {
            g.setColor(fill);
            g.fillRoundRect((int) box.x, (int) box.y, BOX_W, BOX_H, 12, 12);
            g.setColor(line);
            g.drawRoundRect((int) box.x, (int) box.y, BOX_W, BOX_H, 12, 12);
            g.setColor(foreground);
            String title = box.entity.name;
            if (g.getFontMetrics().stringWidth(title) > BOX_W - 28) {
                title = title.substring(0, Math.min(14, title.length())) + "…";
            }
            g.drawString(title, (int) box.x + 8, (int) box.y + 22);
            if (hasChildren(box.entity.name)) {
                g.drawString(collapsed.contains(box.entity.name) ? "+" : "−", (int) box.x + BOX_W - 16, (int) box.y + 22);
            }
        }
        g.dispose();
    }

    private Point2D.Double toWorld(double x, double y) {
        return new Point2D.Double((x - panX) / zoom, (y - panY) / zoom);
    }

    private @Nullable Box boxAt(Point2D.Double world) {
        for (int i = boxes.size() - 1; i >= 0; i--) {
            Box box = boxes.get(i);
            if (world.x >= box.x && world.x <= box.x + BOX_W && world.y >= box.y && world.y <= box.y + BOX_H) {
                return box;
            }
        }
        return null;
    }

    private @Nullable Box boxNamed(String name) {
        for (Box box : boxes) {
            if (box.entity.name.equals(name)) {
                return box;
            }
        }
        return null;
    }

    private static Color color(String key, Color fallback) {
        Color value = UIManager.getColor(key);
        return value != null ? value : fallback;
    }

    private record Box(OwlIndex.Entity entity, double x, double y) {
    }

    private final class Mouse extends MouseAdapter {
        @Override
        public void mouseEntered(MouseEvent event) {
            requestFocusInWindow();
        }

        @Override
        public void mousePressed(MouseEvent event) {
            requestFocusInWindow();
            press = event.getPoint();
            pressWorld = toWorld(event.getX(), event.getY());
            moved = false;
            Box box = boxAt(pressWorld);
            dragName = box == null ? null : box.entity.name;
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            if (press == null) {
                return;
            }
            moved = moved || press.distance(event.getPoint()) > 4;
            if (dragName != null) {
                Point2D.Double world = toWorld(event.getX(), event.getY());
                Point2D.Double point = shown.computeIfAbsent(dragName, key -> new Point2D.Double(pressWorld.x, pressWorld.y));
                Point2D.Double target = targets.computeIfAbsent(dragName, key -> new Point2D.Double(point.x, point.y));
                double dx = world.x - pressWorld.x;
                double dy = world.y - pressWorld.y;
                point.x += dx;
                point.y += dy;
                target.x += dx;
                target.y += dy;
                pressWorld = world;
                syncDragged();
            } else {
                panX += event.getX() - press.x;
                panY += event.getY() - press.y;
                press = event.getPoint();
            }
            repaint();
        }

        @Override
        public void mouseClicked(MouseEvent event) {
            if (moved) {
                return;
            }
            Box box = boxAt(toWorld(event.getX(), event.getY()));
            if (box == null) {
                return;
            }
            if (event.getClickCount() == 2 && hasChildren(box.entity.name)) {
                toggle(box.entity.name);
            }
            onSelect.accept(box.entity);
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent event) {
            event.consume();
            double rotation = event.getPreciseWheelRotation();
            if (rotation == 0) {
                rotation = event.getWheelRotation();
            }
            if (rotation == 0) {
                return;
            }
            zoomAt(event.getX(), event.getY(), Math.pow(0.9, rotation));
        }
    }

    private void syncDragged() {
        boxes.clear();
        if (index == null) {
            return;
        }
        for (OwlIndex.Entity entity : index.classes.values()) {
            Point2D.Double point = shown.get(entity.name);
            if (point != null && targets.containsKey(entity.name)) {
                boxes.add(new Box(entity, point.x, point.y));
            }
        }
    }
}
