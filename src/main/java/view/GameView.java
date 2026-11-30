package view;

import interface_adapter.ViewManagerModel;
import java.awt.CardLayout;
import java.util.Objects;
import javax.swing.JPanel;

public class GameView extends JPanel {
    private final CardLayout layout = new CardLayout();

    public GameView(TitleView title, ResidenceView residence, ViewManagerModel navigation) {
        this(title, residence, navigation, defaultLecture(navigation));
    }

    /** Allows the composition root to supply UC2's page with the shared state already injected. */
    public GameView(TitleView title, ResidenceView residence, ViewManagerModel navigation,
                    JPanel lecture) {
        this(title, residence, navigation, lecture, new BuildingView("Registrar's Office",
                "Choose your major at Sidney Smith.", () -> navigation.setActiveView("street")));
    }

    public GameView(TitleView title, ResidenceView residence, ViewManagerModel navigation,
                    JPanel lecture, JPanel registrar) {
        setLayout(layout);
        addPage("title", title);
        addPage("street", new StreetView(navigation::setActiveView));
        addPage("registrar", Objects.requireNonNull(registrar, "Registrar page is required"));
        addPage("lecture", Objects.requireNonNull(lecture, "Lecture Hall page is required"));
        addPage("exam", new BuildingView("Exam Centre",
                "Take exams for your courses.", () -> navigation.setActiveView("street")));
        addPage("residence", residence);
        navigation.addPropertyChangeListener(event -> layout.show(this, navigation.getActiveView()));
    }

    public static JPanel defaultLecture(ViewManagerModel navigation) {
        return new BuildingView("Lecture Hall", "Complete class challenges at Bahen Centre.",
                () -> navigation.setActiveView("street"));
    }

    private void addPage(String name, JPanel page) {
        page.setName(name);
        add(page, name);
    }
}
