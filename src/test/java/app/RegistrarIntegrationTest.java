package app;

import data_access.CampusMapResourceLoader;
import data_access.major.UoftMajorCatalog;
import entity.Building;
import entity.CampusMap;
import entity.TilePosition;
import entity.Walker;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.choose_major.MajorData;
import view.map.MapView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RegistrarIntegrationTest {
    @TempDir Path directory;

    @Test
    void registrarShowsEightMajorsAndPassesTheConfirmedCoursesToLectureHall() throws Exception {
        UoftMajorCatalog catalogue = new UoftMajorCatalog(uri -> {
            assertFalse(SwingUtilities.isEventDispatchThread(), "Fetching majors must run off the Swing thread");
            if (uri.getPath().endsWith("/asmaj1689")) {
                return "<h1 class='page-title'>Computer Science Major (Science Program) - ASMAJ1689</h1>";
            }
            throw new IOException("Simulated unavailable program page");
        }, Clock.systemUTC());
        AtomicReference<JPanel> root = new AtomicReference<>();
        CampusMap map = CampusMapResourceLoader.load(CampusMapResourceLoader.DEFAULT_MAP);
        TilePosition home = map.doorOf(Building.RESIDENCE);
        TilePosition registrar = map.doorOf(Building.REGISTRAR);

        SwingUtilities.invokeAndWait(() -> {
            root.set(Main.createView(directory.resolve("checkpoint.json"), (topic, purpose, count) -> {
                fail("Entering Lecture Hall must not fetch questions");
                return List.of();
            }, catalogue));
            button(page(root.get()), "New Game").doClick();
            enter(root.get(), map, new TilePosition(home.getCol(), home.getRow() + 1), registrar);
            assertEquals("registrar", page(root.get()).getName());
        });

        awaitList(root.get(), 8);
        SwingUtilities.invokeAndWait(() -> {
            JList<?> majors = list(page(root.get()));
            List<String> playable = new ArrayList<>();
            List<String> displayOnly = new ArrayList<>();
            for (int index = 0; index < majors.getModel().getSize(); index++) {
                MajorData major = (MajorData) majors.getModel().getElementAt(index);
                (major.isPlayable() ? playable : displayOnly).add(major.getId());
            }
            assertEquals(List.of("cs", "biology", "history"), playable);
            assertEquals(List.of("mathematics", "economics", "psychology", "sociology", "philosophy"), displayOnly);
            assertEquals("Fetched from U of T Academic Calendar",
                    ((MajorData) majors.getModel().getElementAt(0)).getSourceLabel());
            assertEquals("Local fallback - live page not loaded",
                    ((MajorData) majors.getModel().getElementAt(1)).getSourceLabel());

            JButton confirm = button(page(root.get()), "Confirm Major");
            for (int index = 3; index < 8; index++) {
                majors.setSelectedIndex(index);
                assertFalse(confirm.isEnabled());
            }
            majors.setSelectedIndex(1);
            assertTrue(confirm.isEnabled(), "A playable major must still be selectable on fallback");
            majors.setSelectedIndex(0);
            assertTrue(confirm.isEnabled());
            confirm.doClick();
            button(page(root.get()), "Back to Street").doClick();
            enter(root.get(), map, registrar, map.doorOf(Building.LECTURE_HALL));
            assertEquals("lecture", page(root.get()).getName());
        });

        awaitList(root.get(), 2);
        SwingUtilities.invokeAndWait(() -> {
            JList<?> courses = list(page(root.get()));
            assertTrue(courses.getModel().getElementAt(0).toString().startsWith("Programming Foundation"));
            assertTrue(courses.getModel().getElementAt(1).toString().startsWith("Software Design"));
        });
    }

    private static void enter(JPanel root, CampusMap map, TilePosition start, TilePosition door) {
        MapView street = (MapView) page(root);
        Map<TilePosition, TilePosition> previous = new HashMap<>();
        ArrayDeque<TilePosition> queue = new ArrayDeque<>();
        previous.put(start, null);
        queue.add(start);
        while (!queue.isEmpty() && !previous.containsKey(door)) {
            TilePosition tile = queue.remove();
            for (int[] direction : new int[][]{{0, 1}, {0, -1}, {-1, 0}, {1, 0}}) {
                TilePosition next = new TilePosition(tile.getCol() + direction[0], tile.getRow() + direction[1]);
                if (!map.isSolid(next.getCol(), next.getRow()) && !previous.containsKey(next)) {
                    previous.put(next, tile);
                    queue.add(next);
                }
            }
        }
        assertTrue(previous.containsKey(door), "The building must be reachable");
        List<TilePosition> path = new ArrayList<>();
        for (TilePosition tile = door; tile != null; tile = previous.get(tile)) {
            path.add(tile);
        }
        Collections.reverse(path);
        for (int index = 1; index < path.size(); index++) {
            TilePosition from = path.get(index - 1);
            TilePosition to = path.get(index);
            street.walk(to.getCol() - from.getCol(), to.getRow() - from.getRow(), Walker.TILE_SIZE / Walker.SPEED);
        }
        street.interact();
    }

    private static void awaitList(JPanel root, int size) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        AtomicBoolean ready = new AtomicBoolean();
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> {
                JList<?> list = list(page(root));
                ready.set(list != null && list.isEnabled() && list.getModel().getSize() == size);
            });
            if (ready.get()) {
                return;
            }
            Thread.sleep(10);
        }
        fail("The list did not finish loading " + size + " entries");
    }

    private static Container page(JPanel root) {
        for (Component component : ((Container) root.getComponent(0)).getComponents()) {
            if (component.isVisible()) {
                return (Container) component;
            }
        }
        throw new AssertionError("No active game page");
    }

    private static JList<?> list(Container parent) {
        return find(parent, JList.class, list -> true);
    }

    private static JButton button(Container parent, String label) {
        JButton result = find(parent, JButton.class, button -> label.equals(button.getText()));
        assertNotNull(result, label);
        return result;
    }

    private static <T extends Component> T find(Container parent, Class<T> type,
                                                 java.util.function.Predicate<T> matches) {
        for (Component component : parent.getComponents()) {
            if (type.isInstance(component) && matches.test(type.cast(component))) {
                return type.cast(component);
            }
            if (component instanceof Container) {
                T found = find((Container) component, type, matches);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
