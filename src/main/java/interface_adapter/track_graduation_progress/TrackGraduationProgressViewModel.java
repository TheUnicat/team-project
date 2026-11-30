package interface_adapter.track_graduation_progress;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * Stores the requirement status text and notifies the view when it changes.
 */
public class TrackGraduationProgressViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private String statusText = "Not checked";
    private List<String> requirementRows = List.of();

    public String getStatusText() {
        return statusText;
    }

    public List<String> getRequirementRows() {
        return requirementRows;
    }

    public void setRequirementRows(List<String> rows) {
        List<String> previousRows = requirementRows;
        requirementRows = List.copyOf(rows);
        changes.firePropertyChange("requirementRows", previousRows, requirementRows);
    }

    public void addRequirementRowsChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("requirementRows", listener);
    }

    public void setStatusText(String statusText) {
        String previousStatus = this.statusText;
        this.statusText = statusText;
        changes.firePropertyChange("statusText", previousStatus, statusText);
    }

    public void addStatusChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("statusText", listener);
    }
}