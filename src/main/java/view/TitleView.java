package view;

import interface_adapter.continue_game.ContinueGameController;
import interface_adapter.continue_game.TitleViewModel;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Title screen: start a new game or continue the saved one.
 */
public class TitleView extends JPanel {
  /**
   * Builds the title screen.
   *
   * @param viewModel the title screen view model
   * @param continueController loads the saved game
   * @param onNewGame what to do when the player starts a new game
   */
  public TitleView(TitleViewModel viewModel, ContinueGameController continueController,
      Runnable onNewGame) {
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JLabel title = new JLabel("Stressdew Valley");
    JButton newGameButton = new JButton("New Game");
    JButton continueButton = new JButton("Continue");
    JLabel messageLabel = new JLabel();

    newGameButton.addActionListener(e -> onNewGame.run());
    continueButton.addActionListener(e -> continueController.execute());

    for (JComponent c : new JComponent[]{title, newGameButton, continueButton, messageLabel}) {
      c.setAlignmentX(Component.LEFT_ALIGNMENT);
      add(c);
    }

    viewModel.addPropertyChangeListener(evt -> messageLabel.setText(viewModel.getMessage()));
  }
}
