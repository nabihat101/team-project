package interface_adapter.emailgeneration;

/** Receives notifications when the email generation state changes. */
public interface EmailGenerationViewModelListener {

  /** Called when the email generation state changes. */
  void stateChanged();
}
