package edulink.service;

import java.util.List;

import edulink.model.entity.event.Evenement;
import edulink.model.request.CreateEvenementFromPresetFieldsRequest;

public interface PresetService {
    public List<Evenement> getPresets();
    public Evenement getPresetById(long id);
    public Evenement getPresetByEvenementId(long idEvent);
    public Evenement createPresetFromEvenementIdWithName(long idEvent, String namePreset);
    public Evenement updatePresetFromEvenementId(long idEvent, String namePreset);
    public void deletePreset(long id);
    public Evenement createEvenementFromPresetId(long idPreset);
    public Evenement createEvenementFromPresetIdAndFieldsRequest(long idPreset, CreateEvenementFromPresetFieldsRequest evenementPresetFieldsRequest);
}
